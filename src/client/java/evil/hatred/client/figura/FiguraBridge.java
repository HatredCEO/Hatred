package evil.hatred.client.figura;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

public final class FiguraBridge {
    private static final ConcurrentMap<Path, PreviewAvatar> PREVIEW_AVATARS = new ConcurrentHashMap<>();

    private FiguraBridge() {
    }

    public static boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded("figura");
    }

    public static boolean apply(Path avatarPath) {
        if (!isLoaded() || avatarPath == null) {
            return false;
        }

        try {
            Class<?> manager = Class.forName("org.figuramc.figura.avatar.AvatarManager");
            resetPanic(manager);

            Method method = findExactMethod(manager, "loadLocalAvatar", Path.class);
            if (method != null && invoke(method, avatarPath)) {
                return true;
            }

            method = findExactMethod(manager, "loadLocalAvatar", String.class, Path.class);
            if (method != null && invoke(method, avatarPath.getFileName().toString(), avatarPath)) {
                return true;
            }

            method = findExactMethod(manager, "loadLocalAvatar", Path.class, boolean.class);
            if (method != null && invoke(method, avatarPath, true)) {
                return true;
            }

            for (Method candidate : manager.getDeclaredMethods()) {
                String name = candidate.getName().toLowerCase(Locale.ROOT);
                if (!name.contains("loadlocalavatar") || !Modifier.isStatic(candidate.getModifiers())) {
                    continue;
                }

                Class<?>[] parameters = candidate.getParameterTypes();
                if (parameters.length == 1 && Path.class.isAssignableFrom(parameters[0])
                        && invoke(candidate, avatarPath)) {
                    return true;
                }
                if (parameters.length == 2 && parameters[0] == String.class
                        && Path.class.isAssignableFrom(parameters[1])
                        && invoke(candidate, avatarPath.getFileName().toString(), avatarPath)) {
                    return true;
                }
                if (parameters.length == 2 && Path.class.isAssignableFrom(parameters[0])
                        && (parameters[1] == boolean.class || parameters[1] == Boolean.class)
                        && invoke(candidate, avatarPath, true)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static boolean clear() {
        if (!isLoaded()) {
            return false;
        }

        try {
            Class<?> manager = Class.forName("org.figuramc.figura.avatar.AvatarManager");
            resetPanic(manager);

            Method loadLocalAvatar = findExactMethod(manager, "loadLocalAvatar", Path.class);
            if (loadLocalAvatar != null && invoke(loadLocalAvatar, (Object) null)) {
                return true;
            }

            Method clearAvatars = findExactMethod(manager, "clearAvatars", java.util.UUID.class);
            MinecraftClient client = MinecraftClient.getInstance();
            return clearAvatars != null && client.player != null
                    && invoke(clearAvatars, client.player.getUuid());
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isLocalAvatarReady() {
        if (!isLoaded()) {
            return false;
        }

        try {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null) {
                return false;
            }
            Class<?> manager = Class.forName("org.figuramc.figura.avatar.AvatarManager");
            resetPanic(manager);
            Method method = findExactMethod(manager, "getAvatarForPlayer", java.util.UUID.class);
            if (method == null) {
                return false;
            }
            method.setAccessible(true);
            return method.invoke(null, client.player.getUuid()) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean requestPreview(Path avatarPath) {
        PreviewAvatar preview = preview(avatarPath);
        return preview != null && preview.ready();
    }

    public static boolean isPreviewReady(Path avatarPath) {
        PreviewAvatar preview = existingPreview(avatarPath);
        return preview != null && preview.ready();
    }

    public static boolean withPreviewAvatar(Path avatarPath, Runnable action) {
        return withPreviewAvatar(avatarPath, false, action);
    }

    public static boolean withPreviewAvatar(Path avatarPath, boolean freezeAnimations, Runnable action) {
        if (action == null) {
            return false;
        }

        PreviewAvatar preview = existingPreview(avatarPath);
        if (preview == null || !preview.ready()) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return false;
        }

        try {
            Class<?> manager = Class.forName("org.figuramc.figura.avatar.AvatarManager");
            Field loadedUsersField = manager.getDeclaredField("LOADED_USERS");
            Field fetchedUsersField = manager.getDeclaredField("FETCHED_USERS");
            loadedUsersField.setAccessible(true);
            fetchedUsersField.setAccessible(true);

            @SuppressWarnings("unchecked")
            Map<UUID, Object> loadedUsers = (Map<UUID, Object>) loadedUsersField.get(null);
            @SuppressWarnings("unchecked")
            Set<UUID> fetchedUsers = (Set<UUID>) fetchedUsersField.get(null);

            UUID playerId = client.player.getUuid();
            Object previousUser = loadedUsers.put(playerId, preview.userData);
            boolean wasFetched = fetchedUsers.contains(playerId);
            fetchedUsers.add(playerId);
            AnimationFreeze animationFreeze = freezeAnimations
                    ? AnimationFreeze.freeze(preview.mainAvatar())
                    : AnimationFreeze.NONE;
            try {
                action.run();
            } finally {
                animationFreeze.restore();
                if (previousUser == null) {
                    loadedUsers.remove(playerId);
                } else {
                    loadedUsers.put(playerId, previousUser);
                }
                if (!wasFetched) {
                    fetchedUsers.remove(playerId);
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final class AnimationFreeze {
        private static final AnimationFreeze NONE = new AnimationFreeze(null, null, null, List.of());

        private final Object avatar;
        private final Method clearAnimations;
        private final Method applyAnimations;
        private final List<AnimationSnapshot> snapshots;

        private AnimationFreeze(
                Object avatar,
                Method clearAnimations,
                Method applyAnimations,
                List<AnimationSnapshot> snapshots
        ) {
            this.avatar = avatar;
            this.clearAnimations = clearAnimations;
            this.applyAnimations = applyAnimations;
            this.snapshots = snapshots;
        }

        private static AnimationFreeze freeze(Object avatar) {
            if (avatar == null) {
                return NONE;
            }

            try {
                Field animationsField = avatar.getClass().getField("animations");
                Object animationsValue = animationsField.get(avatar);
                if (!(animationsValue instanceof Map<?, ?> animations) || animations.isEmpty()) {
                    return NONE;
                }

                Method clearAnimations = avatar.getClass().getDeclaredMethod("clearAnimations");
                Method applyAnimations = avatar.getClass().getDeclaredMethod("applyAnimations");
                clearAnimations.setAccessible(true);
                applyAnimations.setAccessible(true);

                List<AnimationSnapshot> snapshots = new ArrayList<>();
                for (Object animation : animations.values()) {
                    AnimationSnapshot snapshot = AnimationSnapshot.create(animation);
                    if (snapshot != null) {
                        snapshots.add(snapshot);
                    }
                }
                if (snapshots.isEmpty()) {
                    return NONE;
                }

                AnimationFreeze freeze = new AnimationFreeze(avatar, clearAnimations, applyAnimations, snapshots);
                for (AnimationSnapshot snapshot : snapshots) {
                    snapshot.freeze();
                }
                freeze.applyPose();
                return freeze;
            } catch (Throwable ignored) {
                return NONE;
            }
        }

        private void restore() {
            if (this == NONE) {
                return;
            }

            for (AnimationSnapshot snapshot : snapshots) {
                snapshot.restore();
            }
            applyPose();
        }

        private void applyPose() {
            try {
                clearAnimations.invoke(avatar);
                applyAnimations.invoke(avatar);
            } catch (Throwable ignored) {
            }
        }
    }

    private static final class AnimationSnapshot {
        private final Object animation;
        private final Field playStateField;
        private final Method setTime;
        private final float time;
        private final Object playState;
        private final Object pausedState;

        private AnimationSnapshot(
                Object animation,
                Field playStateField,
                Method setTime,
                float time,
                Object playState,
                Object pausedState
        ) {
            this.animation = animation;
            this.playStateField = playStateField;
            this.setTime = setTime;
            this.time = time;
            this.playState = playState;
            this.pausedState = pausedState;
        }

        private static AnimationSnapshot create(Object animation) {
            if (animation == null) {
                return null;
            }

            try {
                Method getTime = animation.getClass().getMethod("getTime");
                Method setTime = animation.getClass().getMethod("setTime", float.class);
                Field playStateField = animation.getClass().getField("playState");
                getTime.setAccessible(true);
                setTime.setAccessible(true);
                playStateField.setAccessible(true);

                Object playState = playStateField.get(animation);
                if (playState == null || "STOPPED".equals(playState.toString())) {
                    return null;
                }

                @SuppressWarnings({"unchecked", "rawtypes"})
                Object pausedState = Enum.valueOf((Class<? extends Enum>) playStateField.getType().asSubclass(Enum.class), "PAUSED");
                return new AnimationSnapshot(
                        animation,
                        playStateField,
                        setTime,
                        ((Number) getTime.invoke(animation)).floatValue(),
                        playState,
                        pausedState
                );
            } catch (Throwable ignored) {
                return null;
            }
        }

        private void freeze() {
            try {
                setTime.invoke(animation, 0.0f);
                playStateField.set(animation, pausedState);
            } catch (Throwable ignored) {
            }
        }

        private void restore() {
            try {
                setTime.invoke(animation, time);
                playStateField.set(animation, playState);
            } catch (Throwable ignored) {
            }
        }
    }

    public static void clearPreviewCache() {
        for (PreviewAvatar preview : PREVIEW_AVATARS.values()) {
            preview.clean();
        }
        PREVIEW_AVATARS.clear();
    }

    private static PreviewAvatar preview(Path avatarPath) {
        if (!isLoaded() || avatarPath == null) {
            return null;
        }
        Path key = normalize(avatarPath);
        return PREVIEW_AVATARS.computeIfAbsent(key, PreviewAvatar::new);
    }

    private static PreviewAvatar existingPreview(Path avatarPath) {
        if (!isLoaded() || avatarPath == null) {
            return null;
        }
        return PREVIEW_AVATARS.get(normalize(avatarPath));
    }

    private static Path normalize(Path path) {
        return path.toAbsolutePath().normalize();
    }

    private static Method findExactMethod(Class<?> type, String name, Class<?>... parameters) {
        try {
            Method method = type.getDeclaredMethod(name, parameters);
            return Modifier.isStatic(method.getModifiers()) ? method : null;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static boolean invoke(Method method, Object... arguments) {
        try {
            method.setAccessible(true);
            Object result = method.invoke(null, arguments);
            return !(result instanceof Boolean booleanResult) || booleanResult;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void resetPanic(Class<?> manager) {
        try {
            Field field = manager.getDeclaredField("panic");
            if (!Modifier.isStatic(field.getModifiers())) {
                return;
            }
            field.setAccessible(true);
            if (field.getType() == boolean.class || field.getType() == Boolean.class) {
                field.setBoolean(null, false);
            } else if (field.get(null) instanceof AtomicBoolean panic) {
                panic.set(false);
            }
        } catch (Throwable ignored) {
        }
    }

    private static final class PreviewAvatar {
        private final Path path;
        private Object userData;
        private boolean failed;

        private PreviewAvatar(Path path) {
            this.path = path;
            start();
        }

        private void start() {
            try {
                Class<?> userDataClass = Class.forName("org.figuramc.figura.avatar.UserData");
                Class<?> loaderClass = Class.forName("org.figuramc.figura.avatar.local.LocalAvatarLoader");
                UUID id = UUID.nameUUIDFromBytes(("hatred-preview:" + path).getBytes(StandardCharsets.UTF_8));
                userData = userDataClass.getConstructor(UUID.class).newInstance(id);

                Method loadAvatar = loaderClass.getDeclaredMethod("loadAvatar", Path.class, userDataClass);
                if (!invoke(loadAvatar, path, userData)) {
                    failed = true;
                }
            } catch (Throwable ignored) {
                failed = true;
            }
        }

        private boolean ready() {
            if (failed || userData == null) {
                return false;
            }

            Object avatar = mainAvatar();
            if (avatar == null) {
                return false;
            }

            try {
                Field loaded = avatar.getClass().getField("loaded");
                Field renderer = avatar.getClass().getField("renderer");
                Field nbt = avatar.getClass().getField("nbt");
                return loaded.getBoolean(avatar)
                        && renderer.get(avatar) != null
                        && nbt.get(avatar) != null;
            } catch (Throwable ignored) {
                return false;
            }
        }

        private Object mainAvatar() {
            try {
                Method method = userData.getClass().getDeclaredMethod("getMainAvatar");
                method.setAccessible(true);
                return method.invoke(userData);
            } catch (Throwable ignored) {
                return null;
            }
        }

        private void clean() {
            if (userData == null) {
                return;
            }
            try {
                Method method = userData.getClass().getDeclaredMethod("clear");
                method.setAccessible(true);
                method.invoke(userData);
            } catch (Throwable ignored) {
            }
        }
    }
}
