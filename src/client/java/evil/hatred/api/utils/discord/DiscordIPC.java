package evil.hatred.api.utils.discord;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.Closeable;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.Channels;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;

public final class DiscordIPC {
    private static final int HANDSHAKE = 0;
    private static final int FRAME = 1;
    private static final int CLOSE = 2;
    private static final int PING = 3;
    private static final int PONG = 4;
    private static final int MAX_PACKET_SIZE = 1_048_576;

    private static BiConsumer<Integer, String> errorHandler = (code, message) ->
            System.err.printf("Discord IPC error %d: %s%n", code, message);
    private static Transport transport;
    private static Runnable readyHandler;
    private static JsonObject queuedActivity;
    private static boolean ready;

    private DiscordIPC() {
    }

    public static synchronized void setOnError(BiConsumer<Integer, String> handler) {
        errorHandler = handler == null ? (code, message) -> {
        } : handler;
    }

    public static synchronized boolean start(long applicationId, Runnable onReady) {
        stop();

        try {
            transport = openTransport();
            readyHandler = onReady;

            JsonObject handshake = new JsonObject();
            handshake.addProperty("v", 1);
            handshake.addProperty("client_id", Long.toString(applicationId));
            writePacket(transport, HANDSHAKE, handshake);

            Transport activeTransport = transport;
            Thread.ofPlatform()
                    .name("hatred-discord-ipc")
                    .daemon(true)
                    .start(() -> readPackets(activeTransport));
            return true;
        } catch (IOException exception) {
            closeTransport();
            return false;
        }
    }

    public static synchronized boolean isConnected() {
        return transport != null;
    }

    public static synchronized void setActivity(RichPresence presence) {
        if (transport == null || presence == null) {
            return;
        }

        queuedActivity = presence.toJson();
        if (ready) {
            sendQueuedActivity();
        }
    }

    public static synchronized void stop() {
        closeTransport();
        readyHandler = null;
        queuedActivity = null;
        ready = false;
    }

    private static void readPackets(Transport activeTransport) {
        try {
            while (isCurrent(activeTransport)) {
                byte[] header = activeTransport.input().readNBytes(8);
                if (header.length == 0) {
                    throw new IOException("Discord closed the IPC connection");
                }
                if (header.length != 8) {
                    throw new IOException("Incomplete Discord IPC header");
                }

                ByteBuffer headerBuffer = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN);
                int opcode = headerBuffer.getInt();
                int length = headerBuffer.getInt();
                if (length < 0 || length > MAX_PACKET_SIZE) {
                    throw new IOException("Invalid Discord IPC packet length: " + length);
                }

                byte[] payload = activeTransport.input().readNBytes(length);
                if (payload.length != length) {
                    throw new IOException("Incomplete Discord IPC packet");
                }

                JsonObject data = JsonParser.parseString(new String(payload, StandardCharsets.UTF_8)).getAsJsonObject();
                handlePacket(activeTransport, opcode, data);
            }
        } catch (Exception exception) {
            fail(activeTransport, -1, exception.getMessage());
        }
    }

    private static synchronized void handlePacket(Transport activeTransport, int opcode, JsonObject data) throws IOException {
        if (transport != activeTransport) {
            return;
        }

        if (opcode == PING) {
            writePacket(activeTransport, PONG, data);
            return;
        }

        if (opcode == CLOSE) {
            fail(activeTransport, getInt(data, "code", -1), getString(data, "message", "Discord closed the IPC connection"));
            return;
        }

        if (opcode != FRAME) {
            return;
        }

        if ("ERROR".equals(getString(data, "evt", ""))) {
            JsonObject error = data.has("data") && data.get("data").isJsonObject()
                    ? data.getAsJsonObject("data")
                    : data;
            fail(activeTransport, getInt(error, "code", -1), getString(error, "message", "Unknown Discord IPC error"));
            return;
        }

        if ("DISPATCH".equals(getString(data, "cmd", ""))) {
            ready = true;
            Runnable callback = readyHandler;
            readyHandler = null;
            if (callback != null) {
                callback.run();
            }
            sendQueuedActivity();
        }
    }

    private static void sendQueuedActivity() {
        if (transport == null || queuedActivity == null) {
            return;
        }

        JsonObject args = new JsonObject();
        args.addProperty("pid", ProcessHandle.current().pid());
        args.add("activity", queuedActivity);

        JsonObject request = new JsonObject();
        request.addProperty("cmd", "SET_ACTIVITY");
        request.add("args", args);
        request.addProperty("nonce", UUID.randomUUID().toString());

        try {
            writePacket(transport, FRAME, request);
            queuedActivity = null;
        } catch (IOException exception) {
            fail(transport, -1, exception.getMessage());
        }
    }

    private static synchronized boolean isCurrent(Transport activeTransport) {
        return transport == activeTransport;
    }

    private static synchronized void fail(Transport activeTransport, int code, String message) {
        if (transport != activeTransport) {
            return;
        }

        closeTransport();
        BiConsumer<Integer, String> callback = errorHandler;
        if (callback != null) {
            callback.accept(code, message == null ? "Unknown Discord IPC error" : message);
        }
    }

    private static void writePacket(Transport target, int opcode, JsonObject data) throws IOException {
        byte[] payload = data.toString().getBytes(StandardCharsets.UTF_8);
        ByteBuffer packet = ByteBuffer.allocate(8 + payload.length).order(ByteOrder.LITTLE_ENDIAN);
        packet.putInt(opcode);
        packet.putInt(payload.length);
        packet.put(payload);

        synchronized (target.output()) {
            target.output().write(packet.array());
            target.output().flush();
        }
    }

    private static Transport openTransport() throws IOException {
        if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
            return openWindowsTransport();
        }
        return openUnixTransport();
    }

    private static Transport openWindowsTransport() throws IOException {
        IOException lastError = null;
        for (int index = 0; index < 10; index++) {
            try {
                RandomAccessFile pipe = new RandomAccessFile("\\\\.\\pipe\\discord-ipc-" + index, "rw");
                return new Transport(new FileInputStream(pipe.getFD()), new FileOutputStream(pipe.getFD()), pipe);
            } catch (IOException exception) {
                lastError = exception;
            }
        }
        throw lastError == null ? new IOException("Discord IPC pipe was not found") : lastError;
    }

    private static Transport openUnixTransport() throws IOException {
        IOException lastError = null;
        for (Path socketPath : unixSocketCandidates()) {
            if (!Files.exists(socketPath)) {
                continue;
            }

            try {
                SocketChannel channel = SocketChannel.open(StandardProtocolFamily.UNIX);
                channel.connect(UnixDomainSocketAddress.of(socketPath));
                return new Transport(Channels.newInputStream(channel), Channels.newOutputStream(channel), channel);
            } catch (IOException exception) {
                lastError = exception;
            }
        }
        throw lastError == null ? new IOException("Discord IPC socket was not found") : lastError;
    }

    private static List<Path> unixSocketCandidates() {
        List<Path> paths = new ArrayList<>();
        List<String> roots = new ArrayList<>();
        addEnvironmentPath(roots, "XDG_RUNTIME_DIR");
        addEnvironmentPath(roots, "TMPDIR");
        addEnvironmentPath(roots, "TMP");
        addEnvironmentPath(roots, "TEMP");
        roots.add("/tmp");

        for (String root : roots) {
            for (int index = 0; index < 10; index++) {
                paths.add(Path.of(root, "discord-ipc-" + index));
                paths.add(Path.of(root, "app", "com.discordapp.Discord", "discord-ipc-" + index));
            }
        }
        return paths;
    }

    private static void addEnvironmentPath(List<String> roots, String name) {
        String value = System.getenv(name);
        if (value != null && !value.isBlank() && !roots.contains(value)) {
            roots.add(value);
        }
    }

    private static int getInt(JsonObject object, String key, int fallback) {
        return object.has(key) ? object.get(key).getAsInt() : fallback;
    }

    private static String getString(JsonObject object, String key, String fallback) {
        return object.has(key) ? object.get(key).getAsString() : fallback;
    }

    private static void closeTransport() {
        Transport activeTransport = transport;
        transport = null;
        if (activeTransport != null) {
            try {
                activeTransport.closeable().close();
            } catch (IOException ignored) {
            }
        }
    }

    private record Transport(InputStream input, OutputStream output, Closeable closeable) {
    }
}
