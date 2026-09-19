#!/usr/bin/env python3
"""Train and export the Hatred GRU rotation model."""

from __future__ import annotations

import argparse
import csv
import io
import json
import math
import random
import shutil
import struct
import sys
import time
import zlib
import zipfile
from dataclasses import dataclass
from pathlib import Path
from typing import Iterable

try:
    import numpy as np
    import torch
    from torch import nn
    from torch.utils.data import DataLoader, Dataset
except ImportError as exc:
    print("Missing dependency:", exc)
    print("Install dependencies first: python -m pip install torch numpy")
    raise


INPUT_SIZE = 22
HIDDEN_SIZE = 64
COMPONENTS = 3
PARAMS_PER_COMPONENT = 5
OUTPUT_SIZE = COMPONENTS * PARAMS_PER_COMPONENT
MAGIC = b"HGRU"
OTND_MAGIC = b"ONETAPND"
OTND_VERSION = 3
OTND_HEADER_SIZE = 40
OTND_RECORD_SIZE = 168
FORMAT_VERSION = 1
MIN_BINARY_SEQUENCE_RECORDS = 70
NON_NORMALIZED_FEATURES = {0, 1, 19, 20, 21}
FLAG_CONTINUOUS = 1
FLAG_SELF_ON_GROUND = 1 << 1
FLAG_TARGET_ON_GROUND = 1 << 3
FLAG_TARGET_SWITCH = 1 << 15

FEATURE_COLUMNS = (
    "sinYawError",
    "cosYawError",
    "pitchError",
    "angularWidth",
    "angularHeight",
    "targetYawVelocity",
    "targetPitchVelocity",
    "logDistance",
    "selfHorizontalSpeed",
    "selfVerticalSpeed",
    "targetHorizontalSpeed",
    "targetVerticalSpeed",
    "previousTurnX",
    "previousTurnY",
    "yawAcceleration",
    "pitchAcceleration",
    "dt",
    "targetAgeSeconds",
    "margin",
    "switched",
    "selfOnGround",
    "targetOnGround",
)

FEATURE_ALIASES = (
    ("sinYawError", "sin_yaw_error"),
    ("cosYawError", "cos_yaw_error"),
    ("pitchError", "pitch_error", "pitch_error_rad"),
    ("angularWidth", "angular_width", "angular_width_rad"),
    ("angularHeight", "angular_height", "angular_height_rad"),
    ("targetYawVelocity", "target_yaw_velocity", "target_yaw_velocity_rad_s"),
    ("targetPitchVelocity", "target_pitch_velocity", "target_pitch_velocity_rad_s"),
    ("logDistance", "logDistance", "log1p_distance"),
    ("selfHorizontalSpeed", "self_horizontal_speed"),
    ("selfVerticalSpeed", "self_vertical_speed"),
    ("targetHorizontalSpeed", "target_horizontal_speed"),
    ("targetVerticalSpeed", "target_vertical_speed"),
    ("previousTurnX", "previous_yaw_counts", "previousYawCounts"),
    ("previousTurnY", "previous_pitch_counts", "previousPitchCounts"),
    ("yawAcceleration", "yaw_hand_acceleration"),
    ("pitchAcceleration", "pitch_hand_acceleration"),
    ("dt", "dt_seconds"),
    ("targetAgeSeconds", "nextTargetAge", "target_age_seconds", "targetAge"),
    ("margin", "signed_hitbox_margin"),
    ("switched", "targetSwitch", "target_switch"),
    ("selfOnGround", "self_on_ground"),
    ("targetOnGround", "target_on_ground"),
)

TARGET_YAW_ALIASES = ("target_Diffyaw_step", "target_diff_yaw_step", "target_yaw_step", "yaw_step")
TARGET_PITCH_ALIASES = ("target_Diffpitch_step", "target_diff_pitch_step", "target_pitch_step", "pitch_step")
META_COLUMNS = {"session_id", "timestamp_ms", "player_age", "tick", "time", "timestamp"}


@dataclass
class Row:
    session_id: str
    age: int
    features: list[float]
    target: list[float]


class RotationWindowDataset(Dataset):
    def __init__(self, x: np.ndarray, y: np.ndarray):
        self.x = torch.tensor(x, dtype=torch.float32)
        self.y = torch.tensor(y, dtype=torch.float32)

    def __len__(self) -> int:
        return len(self.x)

    def __getitem__(self, idx: int):
        return self.x[idx], self.y[idx]


class MouseGru(nn.Module):
    def __init__(self, input_size: int = INPUT_SIZE, hidden_size: int = HIDDEN_SIZE):
        super().__init__()
        self.gru = nn.GRU(input_size, hidden_size, batch_first=True)
        self.head = nn.Linear(hidden_size, OUTPUT_SIZE)

    def forward(self, x: torch.Tensor, hidden: torch.Tensor | None = None):
        out, hidden = self.gru(x, hidden)
        return self.head(out), hidden


def prompt(text: str, default: str) -> str:
    raw = input(f"{text} ({default}): ").strip()
    return raw or default


def ask_bool(text: str, default: bool) -> bool:
    suffix = "yes" if default else "no"
    raw = prompt(text, suffix).lower()
    return raw in {"y", "yes", "d", "da", "1", "true"}


def discover_datasets(root: Path) -> list[Path]:
    search_roots = [
        root / "datasets",
        root / "data",
        root / "Hatred" / "ai_models",
        root / "run" / "Hatred" / "ai_models",
        root / "rotation_recordings",
        root / "run" / "rotation_recordings",
    ]
    found: list[Path] = []
    for base in search_roots:
        if base.exists():
            found.extend(base.rglob("*.otnd"))
            found.extend(base.rglob("*.csv"))
    return sorted({p.resolve() for p in found if p.is_file()})


def resolve_datasets(selection: str, root: Path) -> list[Path]:
    selection = selection.strip().strip('"')
    if selection.lower() == "all":
        return discover_datasets(root)

    path = Path(selection)
    if not path.is_absolute():
        path = root / path
    if path.is_dir():
        return sorted(list(path.rglob("*.otnd")) + list(path.rglob("*.csv")))
    if path.is_file():
        return [path]
    raise FileNotFoundError(f"Dataset path not found: {path}")


def read_text_payload(path: Path) -> str:
    data = path.read_bytes()
    if zipfile.is_zipfile(io.BytesIO(data)):
        with zipfile.ZipFile(io.BytesIO(data)) as archive:
            names = [
                name
                for name in archive.namelist()
                if name.lower().endswith((".csv", ".txt", ".json", ".jsonl"))
            ]
            if not names:
                raise ValueError(f"{path} is a zip-like .otnd, but contains no CSV/JSON payload")
            data = archive.read(names[0])
    for encoding in ("utf-8-sig", "utf-8", "cp1251"):
        try:
            return data.decode(encoding)
        except UnicodeDecodeError:
            pass
    return data.decode("utf-8", errors="replace")


@dataclass
class BinaryRecord:
    sequence: int
    tick: int
    turn_samples: int
    flags: int
    elapsed_ns: int
    target_most: int
    target_least: int
    current_yaw: float
    current_pitch: float
    delta_yaw: float
    delta_pitch: float
    turn_x: float
    turn_y: float
    target_yaw: float
    target_pitch: float
    aim_dx: float
    aim_dy: float
    aim_dz: float
    box_min_dx: float
    box_min_dy: float
    box_min_dz: float
    box_max_dx: float
    box_max_dy: float
    box_max_dz: float
    self_vx: float
    self_vy: float
    self_vz: float
    target_vx: float
    target_vy: float
    target_vz: float
    sensitivity: float
    attack_strength: float
    fall_distance: float
    attack_readiness: float
    input_forward: float
    input_backward: float
    input_left: float
    input_right: float
    input_jump: float


def parse_binary_otnd(path: Path) -> list[Row]:
    data = path.read_bytes()
    if len(data) < OTND_HEADER_SIZE:
        raise ValueError(f"{path}: truncated .otnd header")
    magic, version, header_size, record_size, started_at, sensitivity, tick_seconds, flags = struct.unpack_from(
        ">8siiiqffi", data, 0
    )
    if magic != OTND_MAGIC or version != OTND_VERSION or header_size != OTND_HEADER_SIZE or record_size != OTND_RECORD_SIZE:
        raise ValueError(f"{path}: unsupported .otnd header")
    if flags != 0:
        raise ValueError(f"{path}: reserved header flags must be 0")
    if not (0.0 <= sensitivity <= 1.0) or not math.isfinite(tick_seconds):
        raise ValueError(f"{path}: invalid header values")
    payload_len = len(data) - header_size
    if payload_len % record_size != 0:
        raise ValueError(f"{path}: payload is not aligned to {record_size}-byte records")
    count = payload_len // record_size
    if count < 2:
        return []

    records: list[BinaryRecord] = []
    fmt = ">iiiiqQQ32f"
    for idx in range(count):
        unpacked = struct.unpack_from(fmt, data, header_size + idx * record_size)
        ints = unpacked[:7]
        floats = unpacked[7:]
        record = BinaryRecord(*ints, *floats)
        validate_binary_record(record, path, idx)
        records.append(record)

    sequence_counts: dict[int, int] = {}
    for record in records:
        sequence_counts[record.sequence] = sequence_counts.get(record.sequence, 0) + 1
    records = [record for record in records if sequence_counts.get(record.sequence, 0) >= MIN_BINARY_SEQUENCE_RECORDS]

    rows: list[Row] = []
    first_elapsed_by_sequence: dict[int, int] = {}
    previous_by_sequence: dict[int, BinaryRecord] = {}
    for idx, record in enumerate(records):
        first_elapsed_by_sequence.setdefault(record.sequence, record.elapsed_ns)
        previous = previous_by_sequence.get(record.sequence)
        features, target = build_row_from_binary_record(
            record,
            previous,
            max(0.0, (record.elapsed_ns - first_elapsed_by_sequence[record.sequence]) / 1_000_000_000.0),
            tick_seconds,
        )
        previous_by_sequence[record.sequence] = record
        if features is None or target is None:
            continue
        row = Row(f"{path.stem}:{record.sequence}", record.tick if record.tick >= 0 else idx, features, target)
        if row_is_valid(row):
            rows.append(row)
    return rows


def validate_binary_record(record: BinaryRecord, path: Path, idx: int) -> None:
    values = [
        record.current_yaw,
        record.current_pitch,
        record.delta_yaw,
        record.delta_pitch,
        record.turn_x,
        record.turn_y,
        record.target_yaw,
        record.target_pitch,
        record.aim_dx,
        record.aim_dy,
        record.aim_dz,
        record.box_min_dx,
        record.box_min_dy,
        record.box_min_dz,
        record.box_max_dx,
        record.box_max_dy,
        record.box_max_dz,
        record.self_vx,
        record.self_vy,
        record.self_vz,
        record.target_vx,
        record.target_vy,
        record.target_vz,
        record.sensitivity,
        record.attack_strength,
        record.fall_distance,
        record.attack_readiness,
        record.input_forward,
        record.input_backward,
        record.input_left,
        record.input_right,
        record.input_jump,
    ]
    if not all(math.isfinite(v) for v in values):
        raise ValueError(f"{path}: NaN/Infinity in record {idx}")
    if record.flags & ~0xFFFF:
        raise ValueError(f"{path}: unknown flags in record {idx}")
    if not (-90.0 <= record.current_pitch <= 90.0):
        raise ValueError(f"{path}: pitch out of range in record {idx}")
    if not (0.0 <= record.sensitivity <= 1.0):
        raise ValueError(f"{path}: sensitivity out of range in record {idx}")
    if not (0.0 <= record.attack_readiness <= 1.0):
        raise ValueError(f"{path}: attack_readiness out of range in record {idx}")
    if record.box_min_dx > record.box_max_dx or record.box_min_dy > record.box_max_dy or record.box_min_dz > record.box_max_dz:
        raise ValueError(f"{path}: invalid box bounds in record {idx}")
    for value in (record.input_forward, record.input_backward, record.input_left, record.input_right, record.input_jump):
        if value not in (0.0, 1.0):
            raise ValueError(f"{path}: input field is not binary in record {idx}")


def build_row_from_binary_record(
    record: BinaryRecord,
    previous: BinaryRecord | None,
    target_age_seconds: float,
    tick_seconds: float,
) -> tuple[list[float] | None, list[float] | None]:
    continuous = (record.flags & FLAG_CONTINUOUS) != 0 and previous is not None
    if continuous:
        dt = max(0.001, (record.elapsed_ns - previous.elapsed_ns) / 1_000_000_000.0)
        previous_target_yaw = previous.target_yaw
        previous_target_pitch = previous.target_pitch
        previous_turn_x = previous.turn_x * 0.15
        previous_turn_y = previous.turn_y * 0.15
        previous_previous = previous
    else:
        dt = tick_seconds if math.isfinite(tick_seconds) and tick_seconds > 0.0 else 0.05
        previous_target_yaw = record.target_yaw
        previous_target_pitch = record.target_pitch
        previous_turn_x = 0.0
        previous_turn_y = 0.0
        previous_previous = None

    angular_width, angular_height, margin = angular_box_features(record)
    yaw_error = math.radians(wrap_degrees(record.target_yaw - record.current_yaw))
    pitch_error = math.radians(record.target_pitch - record.current_pitch)
    target_yaw_velocity = math.radians(wrap_degrees(record.target_yaw - previous_target_yaw)) / dt
    target_pitch_velocity = math.radians(record.target_pitch - previous_target_pitch) / dt
    if previous_previous is not None and (previous.flags & FLAG_CONTINUOUS) != 0:
        earlier_turn_x = 0.0
        earlier_turn_y = 0.0
    else:
        earlier_turn_x = 0.0
        earlier_turn_y = 0.0
    yaw_acceleration = (previous_turn_x - earlier_turn_x) / dt
    pitch_acceleration = (previous_turn_y - earlier_turn_y) / dt
    distance = math.sqrt(record.aim_dx * record.aim_dx + record.aim_dy * record.aim_dy + record.aim_dz * record.aim_dz)
    features = [
        math.sin(yaw_error),
        math.cos(yaw_error),
        pitch_error,
        angular_width,
        angular_height,
        target_yaw_velocity,
        target_pitch_velocity,
        math.log1p(distance),
        math.hypot(record.self_vx, record.self_vz),
        record.self_vy,
        math.hypot(record.target_vx, record.target_vz),
        record.target_vy,
        previous_turn_x,
        previous_turn_y,
        yaw_acceleration,
        pitch_acceleration,
        dt,
        target_age_seconds,
        margin,
        1.0 if (record.flags & FLAG_TARGET_SWITCH) else 0.0,
        1.0 if (record.flags & FLAG_SELF_ON_GROUND) else 0.0,
        1.0 if (record.flags & FLAG_TARGET_ON_GROUND) else 0.0,
    ]
    target = [record.turn_x * 0.15, record.turn_y * 0.15]
    return features, target


def angular_box_features(record: BinaryRecord) -> tuple[float, float, float]:
    corners = [
        (record.box_min_dx, record.box_min_dy, record.box_min_dz),
        (record.box_min_dx, record.box_min_dy, record.box_max_dz),
        (record.box_min_dx, record.box_max_dy, record.box_min_dz),
        (record.box_min_dx, record.box_max_dy, record.box_max_dz),
        (record.box_max_dx, record.box_min_dy, record.box_min_dz),
        (record.box_max_dx, record.box_min_dy, record.box_max_dz),
        (record.box_max_dx, record.box_max_dy, record.box_min_dz),
        (record.box_max_dx, record.box_max_dy, record.box_max_dz),
    ]
    yaw_values = []
    pitch_values = []
    for x, y, z in corners:
        yaw, pitch = rotation_from_vector(x, y, z)
        yaw_values.append(wrap_degrees(yaw - record.current_yaw))
        pitch_values.append(pitch - record.current_pitch)
    min_yaw, max_yaw = min(yaw_values), max(yaw_values)
    min_pitch, max_pitch = min(pitch_values), max(pitch_values)
    yaw_width = max(1.0e-4, max_yaw - min_yaw)
    pitch_height = max(1.0e-4, max_pitch - min_pitch)
    yaw_margin = axis_margin(min_yaw, max_yaw, yaw_width)
    pitch_margin = axis_margin(min_pitch, max_pitch, pitch_height)
    return math.radians(yaw_width), math.radians(pitch_height), clamp(min(yaw_margin, pitch_margin), -4.0, 1.0)


def rotation_from_vector(x: float, y: float, z: float) -> tuple[float, float]:
    horizontal = math.sqrt(x * x + z * z)
    yaw = math.degrees(math.atan2(z, x)) - 90.0
    pitch = -math.degrees(math.atan2(y, horizontal))
    return yaw, clamp(pitch, -90.0, 90.0)


def axis_margin(min_value: float, max_value: float, span: float) -> float:
    if min_value <= 0.0 <= max_value:
        return min(-min_value, max_value) / max(span * 0.5, 1.0e-4)
    outside = min_value if min_value > 0.0 else -max_value
    return -outside / max(span * 0.5, 1.0e-4)


def wrap_degrees(value: float) -> float:
    value = math.fmod(value, 360.0)
    if value >= 180.0:
        value -= 360.0
    if value < -180.0:
        value += 360.0
    return value


def clamp(value: float, low: float, high: float) -> float:
    return max(low, min(high, value))


def looks_like_header(cells: list[str]) -> bool:
    return any(not is_float(cell) for cell in cells)


def is_float(value: str) -> bool:
    try:
        float(value.strip().replace(",", "."))
        return True
    except (TypeError, ValueError):
        return False


def to_float(value: str) -> float:
    return float(value.strip().replace(",", "."))


def parse_json_rows(payload: str, source: Path) -> list[Row]:
    obj = json.loads(payload)
    samples = obj.get("samples") or obj.get("rows") or obj.get("data") if isinstance(obj, dict) else obj
    if not isinstance(samples, list):
        raise ValueError(f"{source}: JSON must contain a list, samples, rows, or data")

    rows: list[Row] = []
    for idx, sample in enumerate(samples):
        if not isinstance(sample, dict):
            continue
        features = sample.get("features") or sample.get("x")
        target = sample.get("target") or sample.get("y")
        if not isinstance(features, list) or not isinstance(target, list):
            continue
        if len(features) < INPUT_SIZE or len(target) < 2:
            continue
        row = Row(
            str(sample.get("session_id", source.stem)),
            int(sample.get("player_age", idx)),
            [float(v) for v in features[:INPUT_SIZE]],
            [float(target[0]), float(target[1])],
        )
        if row_is_valid(row):
            rows.append(row)
    return rows


def parse_csv_rows(payload: str, source: Path) -> list[Row]:
    sample = payload[:4096]
    try:
        dialect = csv.Sniffer().sniff(sample, delimiters=",;\t") if sample.strip() else csv.excel
    except csv.Error:
        dialect = csv.excel
    reader = csv.reader(io.StringIO(payload), dialect)
    lines = [line for line in reader if line and any(cell.strip() for cell in line)]
    if not lines:
        return []

    header = lines[0] if looks_like_header(lines[0]) else None
    body = lines[1:] if header else lines
    rows: list[Row] = []

    if header:
        names = [cell.strip() for cell in header]
        yaw_idx = first_index(names, TARGET_YAW_ALIASES)
        pitch_idx = first_index(names, TARGET_PITCH_ALIASES)
        session_idx = first_index(names, ("session_id",))
        age_idx = first_index(names, ("player_age", "tick"))
        feature_indexes = [first_index(names, aliases) for aliases in FEATURE_ALIASES]
        if yaw_idx is None or pitch_idx is None:
            raise ValueError(f"{source}: target yaw/pitch columns not found")
        if any(idx is None for idx in feature_indexes):
            fallback = [
                idx
                for idx, name in enumerate(names)
                if idx not in {yaw_idx, pitch_idx, session_idx, age_idx}
                and name.lower() not in META_COLUMNS
            ][:INPUT_SIZE]
            if len(fallback) < INPUT_SIZE:
                missing = [FEATURE_COLUMNS[i] for i, idx in enumerate(feature_indexes) if idx is None]
                raise ValueError(f"{source}: missing feature columns: {', '.join(missing)}")
            feature_indexes = fallback

        for line_no, cells in enumerate(body, start=2):
            try:
                session = cells[session_idx] if session_idx is not None and session_idx < len(cells) else source.stem
                age = int(float(cells[age_idx])) if age_idx is not None and age_idx < len(cells) and is_float(cells[age_idx]) else line_no
                features = [to_float(cells[idx]) for idx in feature_indexes if idx is not None]
                age_feature_idx = feature_indexes[17]
                if age_feature_idx is not None and names[age_feature_idx].lower() in {"nexttargetage", "targetage"}:
                    features[17] *= 0.05
                target = [to_float(cells[yaw_idx]), to_float(cells[pitch_idx])]
                row = Row(str(session), age, features, target)
                if row_is_valid(row):
                    rows.append(row)
            except (IndexError, ValueError):
                continue
    else:
        for line_no, cells in enumerate(body, start=1):
            nums = [to_float(cell) for cell in cells if is_float(cell)]
            if len(nums) >= INPUT_SIZE + 5:
                features = nums[3 : 3 + INPUT_SIZE]
                target = nums[-2:]
            elif len(nums) >= INPUT_SIZE + 2:
                features = nums[:INPUT_SIZE]
                target = nums[-2:]
            else:
                continue
            row = Row(source.stem, line_no, features, target)
            if row_is_valid(row):
                rows.append(row)
    return rows


def first_index(header: list[str], names: Iterable[str]) -> int | None:
    normalized = {name.lower(): idx for idx, name in enumerate(header)}
    for name in names:
        idx = normalized.get(name.lower())
        if idx is not None:
            return idx
    return None


def row_is_valid(row: Row) -> bool:
    values = row.features + row.target
    return len(row.features) == INPUT_SIZE and len(row.target) == 2 and all(math.isfinite(v) for v in values)


def load_rows(paths: list[Path]) -> list[Row]:
    all_rows: list[Row] = []
    for path in paths:
        raw = path.read_bytes()
        if raw.startswith(OTND_MAGIC):
            rows = parse_binary_otnd(path)
            print(f"Loaded {len(rows):>7} binary rows from {path}")
            all_rows.extend(rows)
            continue
        payload = read_text_payload(path)
        stripped = payload.lstrip()
        rows = parse_json_rows(payload, path) if stripped.startswith(("{", "[")) else parse_csv_rows(payload, path)
        print(f"Loaded {len(rows):>7} rows from {path}")
        all_rows.extend(rows)
    return all_rows


def make_windows(rows: list[Row], sequence_length: int):
    by_session: dict[str, list[Row]] = {}
    for row in rows:
        by_session.setdefault(row.session_id, []).append(row)

    x_parts: list[np.ndarray] = []
    y_parts: list[np.ndarray] = []
    session_ids: list[str] = []
    for session_id, session_rows in by_session.items():
        session_rows.sort(key=lambda row: row.age)
        if len(session_rows) < sequence_length:
            continue
        feats = np.asarray([row.features for row in session_rows], dtype=np.float32)
        targets = np.asarray([row.target for row in session_rows], dtype=np.float32)
        for end in range(sequence_length - 1, len(session_rows)):
            start = end - sequence_length + 1
            x_parts.append(feats[start : end + 1])
            y_parts.append(targets[start : end + 1])
            session_ids.append(session_id)

    if not x_parts:
        raise ValueError("No trainable windows. Need more rows per session.")
    return np.stack(x_parts), np.stack(y_parts), np.asarray(session_ids)


def split_train_val(x: np.ndarray, y: np.ndarray, session_ids: np.ndarray, val_ratio: float = 0.2):
    unique_sessions = sorted(set(session_ids.tolist()))
    random.shuffle(unique_sessions)
    if len(unique_sessions) >= 2:
        val_count = max(1, int(len(unique_sessions) * val_ratio))
        val_sessions = set(unique_sessions[:val_count])
        val_mask = np.asarray([sid in val_sessions for sid in session_ids])
    else:
        indexes = np.arange(len(x))
        np.random.shuffle(indexes)
        val_count = max(1, int(len(indexes) * val_ratio))
        val_mask = np.zeros(len(x), dtype=bool)
        val_mask[indexes[:val_count]] = True
    train_mask = ~val_mask
    return x[train_mask], y[train_mask], x[val_mask], y[val_mask]


def normalize_features(train_x: np.ndarray, val_x: np.ndarray):
    mean = train_x.reshape(-1, train_x.shape[-1]).mean(axis=0)
    std = train_x.reshape(-1, train_x.shape[-1]).std(axis=0)
    std = np.where(std < 1e-6, 1.0, std)
    for idx in NON_NORMALIZED_FEATURES:
        mean[idx] = 0.0
        std[idx] = 1.0
    train_norm = np.clip((train_x - mean) / std, -8.0, 8.0)
    val_norm = np.clip((val_x - mean) / std, -8.0, 8.0)
    return train_norm, val_norm, mean.astype(np.float32), std.astype(np.float32)


def normalize_labels(train_y: np.ndarray, val_y: np.ndarray, output_limit: float):
    clipped_train = np.clip(train_y, -output_limit, output_limit)
    clipped_val = np.clip(val_y, -output_limit, output_limit)
    mean = clipped_train.reshape(-1, 2).mean(axis=0)
    scale = clipped_train.reshape(-1, 2).std(axis=0)
    scale = np.where(scale < 1e-4, 1.0, scale)
    return (clipped_train - mean) / scale, (clipped_val - mean) / scale, mean.astype(np.float32), scale.astype(np.float32)


def mixture_loss(pred: torch.Tensor, target: torch.Tensor) -> torch.Tensor:
    params = pred.view(*pred.shape[:-1], COMPONENTS, PARAMS_PER_COMPONENT)
    logits = params[..., 0]
    means = params[..., 1:3]
    log_std = torch.clamp(params[..., 3:5], -5.0, 2.0)
    std = torch.exp(log_std)
    target_expanded = target.unsqueeze(-2)
    squared = ((target_expanded - means) / std).pow(2).sum(dim=-1)
    log_det = log_std.sum(dim=-1)
    log_prob = -0.5 * squared - log_det - math.log(2.0 * math.pi)
    weighted = torch.log_softmax(logits, dim=-1) + log_prob
    return -torch.logsumexp(weighted, dim=-1).mean()


def mdn_expected_mean(pred: torch.Tensor) -> torch.Tensor:
    params = pred.view(*pred.shape[:-1], COMPONENTS, PARAMS_PER_COMPONENT)
    weights = torch.softmax(params[..., 0], dim=-1).unsqueeze(-1)
    return (weights * params[..., 1:3]).sum(dim=-2)


def scheduled_forward(
    model: MouseGru,
    xb: torch.Tensor,
    label_mean: torch.Tensor,
    label_scale: torch.Tensor,
    feature_mean: torch.Tensor,
    feature_std: torch.Tensor,
    theta: float,
) -> torch.Tensor:
    if theta <= 0.0 or xb.shape[1] <= 1:
        return model(xb)[0]

    frames = []
    hidden = None
    previous_raw = None
    previous_previous_raw = None
    for t in range(xb.shape[1]):
        frame = xb[:, t, :].clone()
        if t > 0 and previous_raw is not None:
            mask = (torch.rand(xb.shape[0], device=xb.device) < theta).float().unsqueeze(-1)
            teacher_prev = xb[:, t, 12:14] * feature_std[12:14] + feature_mean[12:14]
            mixed_prev = teacher_prev * (1.0 - mask) + previous_raw * mask
            frame[:, 12:14] = (mixed_prev - feature_mean[12:14]) / feature_std[12:14]
            dt = torch.clamp(xb[:, t, 16:17] * feature_std[16:17] + feature_mean[16:17], 0.001, 1.0)
            teacher_acc = xb[:, t, 14:16] * feature_std[14:16] + feature_mean[14:16]
            if previous_previous_raw is None:
                generated_acc = torch.zeros_like(teacher_acc)
            else:
                generated_acc = (previous_raw - previous_previous_raw) / dt
            mixed_acc = teacher_acc * (1.0 - mask) + generated_acc * mask
            frame[:, 14:16] = (mixed_acc - feature_mean[14:16]) / feature_std[14:16]
            frame = torch.clamp(frame, -8.0, 8.0)

        pred, hidden = model(frame.unsqueeze(1), hidden)
        step = pred[:, 0, :]
        frames.append(step)
        expected_norm = mdn_expected_mean(step)
        previous_previous_raw = previous_raw
        previous_raw = expected_norm.detach() * label_scale + label_mean
    return torch.stack(frames, dim=1)


def train(args) -> dict:
    random.seed(args.seed)
    np.random.seed(args.seed)
    torch.manual_seed(args.seed)

    root = Path.cwd()
    dataset_paths = resolve_datasets(args.dataset, root)
    if not dataset_paths:
        raise FileNotFoundError("No .otnd/.csv datasets found")

    rows = load_rows(dataset_paths)
    print(f"Total valid rows: {len(rows)}")
    x, y, session_ids = make_windows(rows, args.sequence_length)
    print(f"Windows: {len(x)} | sequence_length={args.sequence_length} | input_size={x.shape[-1]}")

    train_x_raw, train_y_raw, val_x_raw, val_y_raw = split_train_val(x, y, session_ids)
    print(f"Split: train_windows={len(train_x_raw)} | val_windows={len(val_x_raw)}")
    train_x, val_x, feature_mean, feature_std = normalize_features(train_x_raw, val_x_raw)
    train_y, val_y, label_mean, label_scale = normalize_labels(train_y_raw, val_y_raw, args.output_limit)

    train_loader = DataLoader(RotationWindowDataset(train_x, train_y), batch_size=args.batch_size, shuffle=True)
    val_loader = DataLoader(RotationWindowDataset(val_x, val_y), batch_size=args.batch_size, shuffle=False)

    device = torch.device("cuda" if torch.cuda.is_available() and not args.cpu else "cpu")
    print(f"Device: {device}")
    model = MouseGru(INPUT_SIZE, args.hidden_size).to(device)
    optimizer = torch.optim.AdamW(model.parameters(), lr=args.lr, weight_decay=args.weight_decay)
    feature_mean_t = torch.tensor(feature_mean, dtype=torch.float32, device=device)
    feature_std_t = torch.tensor(feature_std, dtype=torch.float32, device=device)
    label_mean_t = torch.tensor(label_mean, dtype=torch.float32, device=device)
    label_scale_t = torch.tensor(label_scale, dtype=torch.float32, device=device)

    best_state = None
    best_val = float("inf")
    stale_epochs = 0
    for epoch in range(1, args.epochs + 1):
        theta = min(args.scheduled_max, args.scheduled_max * epoch / max(1, args.scheduled_epochs))
        model.train()
        train_loss = 0.0
        for xb, yb in train_loader:
            xb = xb.to(device)
            yb = yb.to(device)
            optimizer.zero_grad(set_to_none=True)
            pred = scheduled_forward(model, xb, label_mean_t, label_scale_t, feature_mean_t, feature_std_t, theta)
            loss = mixture_loss(pred, yb)
            loss.backward()
            nn.utils.clip_grad_norm_(model.parameters(), 1.0)
            optimizer.step()
            train_loss += loss.item() * len(xb)
        train_loss /= max(1, len(train_loader.dataset))

        metrics = evaluate(model, val_loader, device, label_mean_t, label_scale_t)
        print(
            f"Epoch {epoch:03d}/{args.epochs} | theta={theta:.3f} | "
            f"train={train_loss:.6f} | val_nll={metrics['nll']:.6f} | "
            f"mae={metrics['mae']:.3f} | p95={metrics['p95']:.3f} | acf1={metrics['acf1']:.3f}"
        )

        if metrics["nll"] < best_val:
            best_val = metrics["nll"]
            stale_epochs = 0
            best_state = {key: value.detach().cpu().clone() for key, value in model.state_dict().items()}
        else:
            stale_epochs += 1
            if args.early_stop and stale_epochs >= args.patience:
                print(f"Early stopping: no validation improvement for {args.patience} epochs")
                break

    if best_state is not None:
        model.load_state_dict(best_state)

    out_dir = Path(args.output_dir)
    out_dir.mkdir(parents=True, exist_ok=True)
    stamp = time.strftime("%Y%m%d-%H%M%S")
    base = out_dir / f"hatred_neuro_gru_{stamp}"
    checkpoint_path = base.with_suffix(".pt")
    json_path = base.with_suffix(".json")
    bin_path = out_dir / "gru.bin"

    config = {
        "model_name": "hatred_neuro_gru",
        "format": "gru_mdn_bin_v1",
        "input_size": INPUT_SIZE,
        "hidden_size": args.hidden_size,
        "output_size": OUTPUT_SIZE,
        "components": COMPONENTS,
        "feature_mean": feature_mean.astype(float).tolist(),
        "feature_inv_std": (1.0 / feature_std).astype(float).tolist(),
        "label_mean": label_mean.astype(float).tolist(),
        "label_scale": label_scale.astype(float).tolist(),
        "feature_columns": list(FEATURE_COLUMNS),
        "target_columns": ["target_Diffyaw_step", "target_Diffpitch_step"],
        "source_datasets": [str(path) for path in dataset_paths],
        "best_val_nll": best_val,
        "temperature": args.temperature,
        "output_limit": args.output_limit,
    }

    torch.save({"config": config, "state_dict": model.state_dict()}, checkpoint_path)
    export_debug_json(model, config, json_path)
    export_gru_bin(model, feature_mean, feature_std, label_mean, label_scale, val_x_raw, args, bin_path)
    runtime_model_path = Path("run") / "Hatred" / "ai_models" / "gru.bin"
    runtime_model_path.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(bin_path, runtime_model_path)
    print(f"Saved checkpoint: {checkpoint_path}")
    print(f"Saved JSON debug export: {json_path}")
    print(f"Saved binary model: {bin_path}")
    print(f"Copied runtime model: {runtime_model_path}")
    return {"checkpoint": str(checkpoint_path), "bin": str(bin_path), "best_val_nll": best_val}


def evaluate(model: MouseGru, loader: DataLoader, device: torch.device, label_mean: torch.Tensor, label_scale: torch.Tensor):
    model.eval()
    total_loss = 0.0
    total = 0
    abs_errors = []
    generated = []
    with torch.no_grad():
        for xb, yb in loader:
            xb = xb.to(device)
            yb = yb.to(device)
            pred, _ = model(xb)
            loss = mixture_loss(pred, yb)
            expected = mdn_expected_mean(pred)
            raw_expected = expected * label_scale + label_mean
            raw_target = yb * label_scale + label_mean
            error = (raw_expected - raw_target).abs().reshape(-1, 2)
            abs_errors.append(error.detach().cpu())
            generated.append(raw_expected.reshape(-1, 2).detach().cpu())
            total_loss += loss.item() * len(xb)
            total += len(xb)
    errors = torch.cat(abs_errors, dim=0)
    gen = torch.cat(generated, dim=0)
    acf1 = lag1_acf(gen[:, 0]) * 0.5 + lag1_acf(gen[:, 1]) * 0.5
    return {
        "nll": total_loss / max(1, total),
        "mae": float(errors.mean().item()),
        "p95": float(torch.quantile(errors, 0.95).item()),
        "p99": float(torch.quantile(errors, 0.99).item()),
        "acf1": float(acf1),
    }


def lag1_acf(values: torch.Tensor) -> float:
    if values.numel() < 2:
        return 0.0
    a = values[:-1] - values[:-1].mean()
    b = values[1:] - values[1:].mean()
    denom = torch.sqrt((a.pow(2).sum() * b.pow(2).sum()).clamp_min(1e-12))
    return float((a * b).sum().div(denom).item())


def tensor_to_list(tensor: torch.Tensor):
    return tensor.detach().cpu().numpy().astype(float).tolist()


def export_debug_json(model: MouseGru, config: dict, path: Path):
    state = model.state_dict()
    payload = {
        "config": config,
        "weights": {
            "gru_weight_ih_l0": tensor_to_list(state["gru.weight_ih_l0"]),
            "gru_weight_hh_l0": tensor_to_list(state["gru.weight_hh_l0"]),
            "gru_bias_ih_l0": tensor_to_list(state["gru.bias_ih_l0"]),
            "gru_bias_hh_l0": tensor_to_list(state["gru.bias_hh_l0"]),
            "head_weight": tensor_to_list(state["head.weight"]),
            "head_bias": tensor_to_list(state["head.bias"]),
        },
    }
    path.write_text(json.dumps(payload, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")


def export_gru_bin(
    model: MouseGru,
    feature_mean: np.ndarray,
    feature_std: np.ndarray,
    label_mean: np.ndarray,
    label_scale: np.ndarray,
    val_x_raw: np.ndarray,
    args,
    path: Path,
):
    model.eval()
    golden_count = min(8, val_x_raw.shape[1] if len(val_x_raw) else 0)
    golden_input = np.zeros((golden_count, INPUT_SIZE), dtype=np.float32)
    golden_output = np.zeros((golden_count, OUTPUT_SIZE), dtype=np.float32)
    if golden_count:
        golden_input[:] = val_x_raw[0, :golden_count]
        normalized = np.clip((golden_input - feature_mean) / feature_std, -8.0, 8.0).astype(np.float32)
        with torch.no_grad():
            pred, _ = model(torch.tensor(normalized, dtype=torch.float32).unsqueeze(0))
        golden_output[:] = pred.squeeze(0).cpu().numpy().astype(np.float32)

    state = model.state_dict()
    feature_inv_std = (1.0 / feature_std).astype(np.float32)
    for idx in NON_NORMALIZED_FEATURES:
        feature_mean[idx] = 0.0
        feature_inv_std[idx] = 1.0

    payload = bytearray()
    write_i32(payload, INPUT_SIZE)
    write_i32(payload, args.hidden_size)
    write_i32(payload, OUTPUT_SIZE)
    write_i32(payload, COMPONENTS)
    write_i32(payload, golden_count)
    write_f32(payload, args.temperature)
    write_f32(payload, args.output_limit)
    write_f32_array(payload, feature_mean)
    write_f32_array(payload, feature_inv_std)
    write_f32_array(payload, label_mean)
    write_f32_array(payload, label_scale)
    write_f32_array(payload, state["gru.weight_ih_l0"].detach().cpu().numpy())
    write_f32_array(payload, state["gru.weight_hh_l0"].detach().cpu().numpy())
    write_f32_array(payload, state["gru.bias_ih_l0"].detach().cpu().numpy())
    write_f32_array(payload, state["gru.bias_hh_l0"].detach().cpu().numpy())
    write_f32_array(payload, state["head.weight"].detach().cpu().numpy())
    write_f32_array(payload, state["head.bias"].detach().cpu().numpy())
    write_f32_array(payload, golden_input)
    write_f32_array(payload, golden_output)

    crc = zlib.crc32(payload) & 0xFFFFFFFF
    blob = bytearray()
    blob.extend(MAGIC)
    write_i32(blob, FORMAT_VERSION)
    write_i32(blob, len(payload))
    blob.extend(payload)
    write_u32(blob, crc)
    path.write_bytes(blob)


def write_i32(buffer: bytearray, value: int):
    buffer.extend(struct.pack("<i", int(value)))


def write_u32(buffer: bytearray, value: int):
    buffer.extend(struct.pack("<I", int(value)))


def write_f32(buffer: bytearray, value: float):
    buffer.extend(struct.pack("<f", float(value)))


def write_f32_array(buffer: bytearray, values):
    arr = np.asarray(values, dtype=np.float32).reshape(-1)
    buffer.extend(arr.astype("<f4", copy=False).tobytes())


def build_parser():
    parser = argparse.ArgumentParser(description="Train Hatred GRU mixture rotation model")
    parser.add_argument("--dataset", default=None, help="'all', file path, or folder path with .otnd/.csv datasets")
    parser.add_argument("--epochs", type=int, default=None)
    parser.add_argument("--early-stop", action="store_true")
    parser.add_argument("--no-early-stop", action="store_true")
    parser.add_argument("--patience", type=int, default=None)
    parser.add_argument("--sequence-length", type=int, default=64)
    parser.add_argument("--batch-size", type=int, default=256)
    parser.add_argument("--hidden-size", type=int, default=64)
    parser.add_argument("--lr", type=float, default=1e-3)
    parser.add_argument("--weight-decay", type=float, default=1e-4)
    parser.add_argument("--output-dir", default="models/hatred_neuro")
    parser.add_argument("--temperature", type=float, default=0.65)
    parser.add_argument("--output-limit", type=float, default=85.0)
    parser.add_argument("--scheduled-max", type=float, default=0.35)
    parser.add_argument("--scheduled-epochs", type=int, default=24)
    parser.add_argument("--seed", type=int, default=42)
    parser.add_argument("--cpu", action="store_true")
    return parser


def fill_interactive_args(args):
    print("Hatred Neuro training")
    print()
    if args.dataset is None:
        args.dataset = prompt("Datasets [all or path to .otnd/folder]", "all")
    if args.epochs is None:
        args.epochs = int(prompt("Epoch count", "80"))
    if args.no_early_stop:
        args.early_stop = False
    elif not args.early_stop:
        args.early_stop = ask_bool("Early stopping yes/no", True)
    if args.patience is None:
        args.patience = int(prompt("Stop after how many epochs without improvement", "15"))
    print()
    return args


def main() -> int:
    parser = build_parser()
    args = fill_interactive_args(parser.parse_args())
    if args.no_early_stop:
        args.early_stop = False
    try:
        train(args)
    except Exception as exc:
        print(f"Training failed: {exc}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
