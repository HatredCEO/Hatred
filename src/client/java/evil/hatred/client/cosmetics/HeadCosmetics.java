package evil.hatred.client.cosmetics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Quaternionf;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;

public final class HeadCosmetics {
    private static final ConcurrentMap<Path, HeadModel> MODELS = new ConcurrentHashMap<>();
    private static volatile Path selectedModelPath;
    private static volatile String selectedFolder = "";

    private HeadCosmetics() {
    }

    public static boolean apply(Path avatarPath, String folder) {
        Path modelPath = findModelPath(avatarPath);
        if (modelPath == null) {
            return false;
        }

        Path key = normalize(modelPath);
        HeadModel model = MODELS.computeIfAbsent(key, HeadModel::load);
        if (!model.renderable()) {
            return false;
        }

        selectedModelPath = key;
        selectedFolder = folder == null ? "" : folder;
        return true;
    }

    public static boolean isApplied(String folder) {
        return selectedModelPath != null && selectedFolder.equals(folder);
    }

    public static void clear() {
        selectedModelPath = null;
        selectedFolder = "";
    }

    public static HeadModel selectedModel() {
        Path path = selectedModelPath;
        return path == null ? null : MODELS.get(path);
    }

    private static Path findModelPath(Path avatarPath) {
        if (avatarPath == null || !Files.isDirectory(avatarPath)) {
            return null;
        }

        try (Stream<Path> files = Files.list(avatarPath)) {
            Path direct = files
                    .filter(HeadCosmetics::isBbModel)
                    .filter(path -> !isActionWheelModel(path))
                    .findFirst()
                    .orElse(null);
            if (direct != null) {
                return direct;
            }
        } catch (IOException ignored) {
        }

        try (Stream<Path> files = Files.walk(avatarPath, 3)) {
            return files
                    .filter(HeadCosmetics::isBbModel)
                    .filter(path -> !isActionWheelModel(path))
                    .findFirst()
                    .orElse(null);
        } catch (IOException ignored) {
            return null;
        }
    }

    private static boolean isBbModel(Path path) {
        return Files.isRegularFile(path)
                && path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".bbmodel");
    }

    private static boolean isActionWheelModel(Path path) {
        return path.getFileName().toString().toLowerCase(Locale.ROOT).contains("action_wheel");
    }

    private static Path normalize(Path path) {
        return path.toAbsolutePath().normalize();
    }

    public static final class HeadModel {
        private static final List<String> FACES = List.of("north", "south", "east", "west", "up", "down");
        private final List<Cube> cubes;
        private final Map<Integer, TextureRef> textures;

        private HeadModel(List<Cube> cubes, Map<Integer, TextureRef> textures) {
            this.cubes = cubes;
            this.textures = textures;
        }

        private static HeadModel load(Path path) {
            try {
                JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                Map<Integer, TextureRef> textures = parseTextures(path, root);
                List<Cube> cubes = root.getAsJsonArray("elements").asList().stream()
                        .filter(JsonElement::isJsonObject)
                        .map(JsonElement::getAsJsonObject)
                        .filter(HeadModel::isRenderableCube)
                        .map(HeadModel::parseCube)
                        .filter(cube -> cube != null && !cube.faces.isEmpty())
                        .toList();
                return new HeadModel(cubes, textures);
            } catch (Throwable ignored) {
                return new HeadModel(List.of(), Map.of());
            }
        }

        private boolean renderable() {
            return !cubes.isEmpty();
        }

        public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            for (Cube cube : cubes) {
                cube.render(matrices, vertexConsumers, textures, light);
            }
        }

        private static boolean isRenderableCube(JsonObject element) {
            if (!"cube".equals(string(element, "type", ""))) {
                return false;
            }

            String name = string(element, "name", "");
            return !"Head".equalsIgnoreCase(name) && !"Hat Layer".equalsIgnoreCase(name);
        }

        private static Cube parseCube(JsonObject element) {
            float[] from = vector(element.getAsJsonArray("from"));
            float[] to = vector(element.getAsJsonArray("to"));
            float[] origin = vector(element.getAsJsonArray("origin"));
            float[] rotation = vector(element.getAsJsonArray("rotation"));
            float inflate = number(element, "inflate", 0.0f);

            from[0] -= inflate;
            from[1] -= inflate;
            from[2] -= inflate;
            to[0] += inflate;
            to[1] += inflate;
            to[2] += inflate;

            float pivotX = origin[0];
            float pivotY = 24.0f - origin[1];
            float pivotZ = origin[2];
            float x1 = from[0] - pivotX;
            float x2 = to[0] - pivotX;
            float y1 = origin[1] - to[1];
            float y2 = origin[1] - from[1];
            float z1 = from[2] - pivotZ;
            float z2 = to[2] - pivotZ;

            Map<String, Face> faces = new HashMap<>();
            JsonObject faceRoot = element.getAsJsonObject("faces");
            if (faceRoot != null) {
                for (String name : FACES) {
                    JsonObject face = faceRoot.getAsJsonObject(name);
                    if (face == null || !face.has("uv")) {
                        continue;
                    }
                    faces.put(name, new Face(integer(face, "texture", 0), vector4(face.getAsJsonArray("uv"))));
                }
            }

            return new Cube(pivotX, pivotY, pivotZ, rotation, x1, y1, z1, x2, y2, z2, faces);
        }

        private static Map<Integer, TextureRef> parseTextures(Path modelPath, JsonObject root) {
            JsonArray array = root.getAsJsonArray("textures");
            if (array == null) {
                return Map.of();
            }

            Map<Integer, TextureRef> result = new HashMap<>();
            for (int index = 0; index < array.size(); index++) {
                JsonElement element = array.get(index);
                if (!element.isJsonObject()) {
                    continue;
                }
                JsonObject texture = element.getAsJsonObject();
                TextureRef ref = TextureRef.create(modelPath, index, texture);
                result.put(index, ref);
                result.put(integer(texture, "id", index), ref);
            }
            return result;
        }

        private static String string(JsonObject object, String member, String fallback) {
            JsonElement value = object.get(member);
            return value == null || value.isJsonNull() ? fallback : value.getAsString();
        }

        private static int integer(JsonObject object, String member, int fallback) {
            JsonElement value = object.get(member);
            return value == null || value.isJsonNull() ? fallback : value.getAsInt();
        }

        private static float number(JsonObject object, String member, float fallback) {
            JsonElement value = object.get(member);
            return value == null || value.isJsonNull() ? fallback : value.getAsFloat();
        }

        private static float[] vector(JsonArray array) {
            if (array == null || array.size() < 3) {
                return new float[]{0.0f, 0.0f, 0.0f};
            }
            return new float[]{array.get(0).getAsFloat(), array.get(1).getAsFloat(), array.get(2).getAsFloat()};
        }

        private static float[] vector4(JsonArray array) {
            if (array == null || array.size() < 4) {
                return new float[]{0.0f, 0.0f, 1.0f, 1.0f};
            }
            return new float[]{
                    array.get(0).getAsFloat(),
                    array.get(1).getAsFloat(),
                    array.get(2).getAsFloat(),
                    array.get(3).getAsFloat()
            };
        }
    }

    private record Cube(
            float pivotX,
            float pivotY,
            float pivotZ,
            float[] rotation,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            Map<String, Face> faces
    ) {
        private void render(
                MatrixStack matrices,
                VertexConsumerProvider vertexConsumers,
                Map<Integer, TextureRef> textures,
                int light
        ) {
            matrices.push();
            matrices.translate(pivotX / 16.0f, pivotY / 16.0f, pivotZ / 16.0f);
            matrices.multiply(new Quaternionf().rotateXYZ(
                    radians(-rotation[0]),
                    radians(-rotation[1]),
                    radians(rotation[2])
            ));
            renderFace(matrices, vertexConsumers, textures, light, "north",
                    x2, y2, z1, x1, y2, z1, x1, y1, z1, x2, y1, z1, 0.0f, 0.0f, -1.0f);
            renderFace(matrices, vertexConsumers, textures, light, "south",
                    x1, y2, z2, x2, y2, z2, x2, y1, z2, x1, y1, z2, 0.0f, 0.0f, 1.0f);
            renderFace(matrices, vertexConsumers, textures, light, "west",
                    x1, y2, z1, x1, y2, z2, x1, y1, z2, x1, y1, z1, -1.0f, 0.0f, 0.0f);
            renderFace(matrices, vertexConsumers, textures, light, "east",
                    x2, y2, z2, x2, y2, z1, x2, y1, z1, x2, y1, z2, 1.0f, 0.0f, 0.0f);
            renderFace(matrices, vertexConsumers, textures, light, "up",
                    x1, y1, z1, x1, y1, z2, x2, y1, z2, x2, y1, z1, 0.0f, -1.0f, 0.0f);
            renderFace(matrices, vertexConsumers, textures, light, "down",
                    x1, y2, z2, x1, y2, z1, x2, y2, z1, x2, y2, z2, 0.0f, 1.0f, 0.0f);
            matrices.pop();
        }

        private void renderFace(
                MatrixStack matrices,
                VertexConsumerProvider vertexConsumers,
                Map<Integer, TextureRef> textures,
                int light,
                String name,
                float ax,
                float ay,
                float az,
                float bx,
                float by,
                float bz,
                float cx,
                float cy,
                float cz,
                float dx,
                float dy,
                float dz,
                float normalX,
                float normalY,
                float normalZ
        ) {
            Face face = faces.get(name);
            if (face == null) {
                return;
            }
            TextureRef texture = textures.getOrDefault(face.texture, TextureRef.missing());
            VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(texture.identifier));
            float u0 = face.uv[0] / texture.uvWidth;
            float v0 = face.uv[1] / texture.uvHeight;
            float u1 = face.uv[2] / texture.uvWidth;
            float v1 = face.uv[3] / texture.uvHeight;
            vertex(matrices, buffer, ax, ay, az, u0, v0, light, normalX, normalY, normalZ);
            vertex(matrices, buffer, bx, by, bz, u0, v1, light, normalX, normalY, normalZ);
            vertex(matrices, buffer, cx, cy, cz, u1, v1, light, normalX, normalY, normalZ);
            vertex(matrices, buffer, dx, dy, dz, u1, v0, light, normalX, normalY, normalZ);
        }

        private static void vertex(
                MatrixStack matrices,
                VertexConsumer buffer,
                float x,
                float y,
                float z,
                float u,
                float v,
                int light,
                float normalX,
                float normalY,
                float normalZ
        ) {
            MatrixStack.Entry entry = matrices.peek();
            buffer.vertex(entry, x / 16.0f, y / 16.0f, z / 16.0f)
                    .color(255, 255, 255, 255)
                    .texture(u, v)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(light)
                    .normal(entry, normalX, normalY, normalZ);
        }

        private static float radians(float degrees) {
            return degrees * (float) Math.PI / 180.0f;
        }
    }

    private record Face(int texture, float[] uv) {
    }

    private record TextureRef(Identifier identifier, float uvWidth, float uvHeight) {
        private static TextureRef missing() {
            return new TextureRef(TextureManager.MISSING_IDENTIFIER, 16.0f, 16.0f);
        }

        private static TextureRef create(Path modelPath, int index, JsonObject texture) {
            float uvWidth = Math.max(1.0f, HeadModel.number(texture, "uv_width", 16.0f));
            float uvHeight = Math.max(1.0f, HeadModel.number(texture, "uv_height", 16.0f));
            String source = HeadModel.string(texture, "source", "");
            int comma = source.indexOf(',');
            if (!source.startsWith("data:image") || comma < 0) {
                return new TextureRef(TextureManager.MISSING_IDENTIFIER, uvWidth, uvHeight);
            }

            try {
                byte[] png = Base64.getDecoder().decode(source.substring(comma + 1));
                NativeImage image = NativeImage.read(png);
                NativeImageBackedTexture dynamicTexture = new NativeImageBackedTexture(image);
                String key = Integer.toHexString(modelPath.toAbsolutePath().normalize().toString().hashCode());
                Identifier identifier = Identifier.of("hatred", "dynamic/head_cosmetics/" + key + "/" + index);
                MinecraftClient.getInstance().getTextureManager().registerTexture(identifier, dynamicTexture);
                return new TextureRef(identifier, uvWidth, uvHeight);
            } catch (Throwable ignored) {
                return new TextureRef(TextureManager.MISSING_IDENTIFIER, uvWidth, uvHeight);
            }
        }
    }
}
