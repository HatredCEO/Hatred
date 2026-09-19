package evil.hatred.client.figura;

import net.minecraft.client.MinecraftClient;

import java.io.IOException;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Enumeration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public final class FiguraAvatarInstaller {
    private static final String RESOURCE_ROOT = "figura_avatars";
    private static final String LOCALE_CACHE_ROOT = "figura_locale_cache";
    private static final AtomicBoolean RUNNING = new AtomicBoolean();
    private static final AtomicInteger INSTALLED_FILES = new AtomicInteger();
    private static final AtomicInteger SKIPPED_FILES = new AtomicInteger();
    private static final AtomicInteger REPLACED_FILES = new AtomicInteger();

    private static volatile boolean finished;
    private static volatile Throwable lastError;

    private FiguraAvatarInstaller() {
    }

    public static void installAsync(Runnable completion) {
        if (!RUNNING.compareAndSet(false, true)) {
            return;
        }

        Thread thread = new Thread(() -> {
            try {
                resetState();
                installNow();
                finished = true;
            } catch (Throwable throwable) {
                lastError = throwable;
            } finally {
                RUNNING.set(false);
                MinecraftClient client = MinecraftClient.getInstance();
                if (completion != null && client != null) {
                    client.execute(completion);
                }
            }
        }, "Hatred-Figura-Avatar-Installer");
        thread.setDaemon(true);
        thread.start();
    }

    public static boolean isRunning() {
        return RUNNING.get();
    }

    public static boolean isFinished() {
        return finished;
    }

    public static int getInstalledFiles() {
        return INSTALLED_FILES.get();
    }

    public static int getSkippedFiles() {
        return SKIPPED_FILES.get();
    }

    public static int getReplacedFiles() {
        return REPLACED_FILES.get();
    }

    public static Throwable getLastError() {
        return lastError;
    }

    private static void resetState() {
        finished = false;
        lastError = null;
        INSTALLED_FILES.set(0);
        SKIPPED_FILES.set(0);
        REPLACED_FILES.set(0);
    }

    private static void installNow() throws Exception {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.runDirectory == null) {
            throw new IllegalStateException("Minecraft run directory is unavailable");
        }

        Path avatarsDirectory = client.runDirectory.toPath()
                .resolve("figura")
                .resolve("avatars")
                .normalize();
        Files.createDirectories(avatarsDirectory);
        Path localeCacheDirectory = client.runDirectory.toPath()
                .resolve("figura")
                .resolve("data")
                .resolve("Gakuto1112")
                .resolve("FiguraBlueArchiveCrafters")
                .resolve("locales")
                .normalize();
        Files.createDirectories(localeCacheDirectory);

        copyPackagedResources(RESOURCE_ROOT, avatarsDirectory);
        copyPackagedResources(LOCALE_CACHE_ROOT, localeCacheDirectory);
    }

    private static void copyPackagedResources(String resourceRoot, Path outputDirectory) throws Exception {
        ClassLoader loader = FiguraAvatarInstaller.class.getClassLoader();
        Enumeration<URL> roots = loader.getResources(resourceRoot);
        boolean found = false;
        while (roots.hasMoreElements()) {
            found = true;
            copyResourceRoot(roots.nextElement(), resourceRoot, outputDirectory);
        }

        if (!found) {
            copyFromCodeSource(resourceRoot, outputDirectory);
        }
    }

    private static void copyResourceRoot(URL root, String resourceRoot, Path outputDirectory) throws Exception {
        if ("file".equalsIgnoreCase(root.getProtocol())) {
            copyDirectory(Path.of(root.toURI()).normalize(), outputDirectory);
            return;
        }

        if ("jar".equalsIgnoreCase(root.getProtocol())) {
            JarURLConnection connection = (JarURLConnection) root.openConnection();
            String entryName = connection.getEntryName();
            try (JarFile jar = connection.getJarFile()) {
                copyFromJar(jar, entryName == null || entryName.isBlank() ? resourceRoot : entryName,
                        outputDirectory);
            }
        }
    }

    private static void copyFromCodeSource(String resourceRoot, Path outputDirectory) throws Exception {
        URL location = FiguraAvatarInstaller.class.getProtectionDomain().getCodeSource().getLocation();
        if (location == null) {
            return;
        }

        URI uri = location.toURI();
        Path path = Path.of(uri).normalize();
        if (Files.isDirectory(path)) {
            copyDirectory(path.resolve(resourceRoot).normalize(), outputDirectory);
        } else if (Files.isRegularFile(path)) {
            try (JarFile jar = new JarFile(path.toFile())) {
                copyFromJar(jar, resourceRoot, outputDirectory);
            }
        }
    }

    private static void copyDirectory(Path root, Path avatarsDirectory) throws IOException {
        if (!Files.isDirectory(root)) {
            return;
        }

        Path normalizedRoot = root.normalize();
        Path normalizedOutput = avatarsDirectory.normalize();
        try (var files = Files.walk(normalizedRoot)) {
            files.filter(Files::isRegularFile).forEach(file -> {
                try {
                    Path relative = normalizedRoot.relativize(file.normalize()).normalize();
                    if (relative.isAbsolute() || startsWithParentTraversal(relative)) {
                        return;
                    }
                    copyFile(file, normalizedOutput.resolve(relative).normalize(), normalizedOutput);
                } catch (IOException ignored) {
                }
            });
        }
    }

    private static void copyFromJar(JarFile jar, String rootEntry, Path avatarsDirectory) throws IOException {
        Path normalizedOutput = avatarsDirectory.normalize();
        String prefix = rootEntry.endsWith("/") ? rootEntry : rootEntry + "/";
        Enumeration<JarEntry> entries = jar.entries();
        while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            if (entry.isDirectory() || !entry.getName().startsWith(prefix)) {
                continue;
            }

            String relativeName = entry.getName().substring(prefix.length());
            if (relativeName.isBlank() || relativeName.contains("\\")) {
                continue;
            }

            Path relative = Path.of(relativeName).normalize();
            if (relative.isAbsolute() || startsWithParentTraversal(relative)) {
                continue;
            }

            Path output = normalizedOutput.resolve(relative).normalize();
            if (!output.startsWith(normalizedOutput)) {
                continue;
            }

            try (InputStream input = jar.getInputStream(entry)) {
                copyStream(input, output, normalizedOutput, entry.getSize());
            }
        }
    }

    private static boolean startsWithParentTraversal(Path path) {
        return path.getNameCount() > 0 && "..".equals(path.getName(0).toString());
    }

    private static void copyFile(Path input, Path output, Path avatarsDirectory) throws IOException {
        if (!output.startsWith(avatarsDirectory)) {
            return;
        }
        Files.createDirectories(output.getParent());
        long size = Files.size(input);
        if (Files.exists(output) && Files.size(output) == size) {
            SKIPPED_FILES.incrementAndGet();
            return;
        }
        markWrite(output);
        Files.copy(input, output, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
    }

    private static void copyStream(
            InputStream input,
            Path output,
            Path avatarsDirectory,
            long sourceSize
    ) throws IOException {
        if (!output.startsWith(avatarsDirectory)) {
            return;
        }
        Files.createDirectories(output.getParent());
        if (Files.exists(output) && sourceSize >= 0L && Files.size(output) == sourceSize) {
            SKIPPED_FILES.incrementAndGet();
            return;
        }
        markWrite(output);
        Files.copy(input, output, StandardCopyOption.REPLACE_EXISTING);
    }

    private static void markWrite(Path output) {
        if (Files.exists(output)) {
            REPLACED_FILES.incrementAndGet();
        } else {
            INSTALLED_FILES.incrementAndGet();
        }
    }
}
