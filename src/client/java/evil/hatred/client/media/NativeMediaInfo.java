package evil.hatred.client.media;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.win32.StdCallLibrary;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

public final class NativeMediaInfo {
    private static final String RESOURCE_PATH = "/win32-x86-64/rabbids-media.dll";
    private static volatile MediaLibrary library;
    private static volatile boolean loadAttempted;
    private static volatile String loadError = "";

    private NativeMediaInfo() {}

    public static MediaInfo getCurrentMedia() {
        MediaLibrary loaded = library();
        if (loaded == null) return new MediaInfo(false, false, "", "", "", "", "", "", false, 0L, 0L, loadError);
        try {
            Pointer pointer = loaded.GetCurrentMediaJson();
            return pointer == null ? MediaInfo.EMPTY : parse(pointer.getString(0, StandardCharsets.UTF_8.name()));
        } catch (Throwable throwable) {
            return new MediaInfo(false, false, "", "", "", "", "", "", false, 0L, 0L, throwable.toString());
        }
    }

    public static boolean control(String action) {
        MediaLibrary loaded = library();
        if (loaded == null || action == null || action.isBlank()) return false;
        try { return loaded.ControlCurrentMedia(action.toLowerCase(Locale.ROOT)) != 0; }
        catch (Throwable ignored) { return false; }
    }

    private static synchronized MediaLibrary library() {
        if (library != null || loadAttempted) return library;
        loadAttempted = true;
        try { library = Native.load(extractDll().toString(), MediaLibrary.class); }
        catch (Throwable throwable) { loadError = throwable.toString(); }
        return library;
    }

    private static Path extractDll() throws IOException {
        InputStream stream = NativeMediaInfo.class.getResourceAsStream(RESOURCE_PATH);
        if (stream == null) throw new IOException("Missing " + RESOURCE_PATH);
        Path directory = Path.of(System.getProperty("java.io.tmpdir"), "hatred-media", Long.toString(ProcessHandle.current().pid()));
        Files.createDirectories(directory);
        Path dll = directory.resolve("rabbids-media.dll");
        try (stream) { Files.copy(stream, dll, StandardCopyOption.REPLACE_EXISTING); }
        dll.toFile().deleteOnExit();
        return dll;
    }

    private static MediaInfo parse(String json) {
        JsonObject o = JsonParser.parseString(json).getAsJsonObject();
        return new MediaInfo(bool(o,"ok"), bool(o,"hasSession"), str(o,"title"), str(o,"artist"), str(o,"album"),
                str(o,"coverBase64"), str(o,"sourceApp"), str(o,"status"), bool(o,"isPlaying"),
                number(o,"positionSeconds"), number(o,"durationSeconds"), str(o,"error"));
    }

    private static String str(JsonObject o, String key) { return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : ""; }
    private static boolean bool(JsonObject o, String key) { return o.has(key) && !o.get(key).isJsonNull() && o.get(key).getAsBoolean(); }
    private static long number(JsonObject o, String key) { return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsLong() : 0L; }

    private interface MediaLibrary extends StdCallLibrary {
        Pointer GetCurrentMediaJson();
        int ControlCurrentMedia(String action);
    }
}
