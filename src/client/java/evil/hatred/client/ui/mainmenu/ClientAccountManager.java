package evil.hatred.client.ui.mainmenu;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.mojang.authlib.minecraft.UserApiService;
import evil.hatred.api.system.backend.ClientInfo;
import evil.hatred.mixins.client.IMinecraftClientAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.SocialInteractionsManager;
import net.minecraft.client.session.ProfileKeys;
import net.minecraft.client.session.Session;
import net.minecraft.client.session.report.AbuseReportContext;
import net.minecraft.client.session.report.ReporterEnvironment;
import net.minecraft.client.session.telemetry.TelemetryManager;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

final class ClientAccountManager {
    record AccountInfo(
            String name,
            UUID uuid,
            boolean online,
            boolean pinned,
            long createdAt,
            Object handle
    ) {
    }

    private record StoredAccount(String name, UUID uuid, boolean pinned, boolean online, long createdAt) {
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type ACCOUNT_LIST_TYPE = new TypeToken<List<StoredAccount>>() {
    }.getType();
    private static final Path STORAGE_FILE =
            Path.of(ClientInfo.CONFIG_PATH_MAIN, "accounts.json");
    private static final List<StoredAccount> ACCOUNTS = new ArrayList<>();
    private static boolean loaded;

    private ClientAccountManager() {
    }

    static synchronized List<AccountInfo> accounts() {
        load();
        List<AccountInfo> result = new ArrayList<>();
        ACCOUNTS.stream()
                .filter(account -> !account.online())
                .map(account -> new AccountInfo(
                        account.name(),
                        account.uuid(),
                        false,
                        account.pinned(),
                        account.createdAt(),
                        null
                ))
                .forEach(result::add);
        boolean metadataChanged = false;
        for (IasAccountBridge.MicrosoftAccount account : IasAccountBridge.accounts()) {
            StoredAccount metadata = ACCOUNTS.stream()
                    .filter(stored -> stored.online() && stored.uuid().equals(account.uuid()))
                    .findFirst()
                    .orElse(null);
            if (metadata == null) {
                metadata = new StoredAccount(
                        account.name(),
                        account.uuid(),
                        false,
                        true,
                        System.currentTimeMillis()
                );
                ACCOUNTS.add(metadata);
                metadataChanged = true;
            }
            result.add(new AccountInfo(
                    account.name(),
                    account.uuid(),
                    true,
                    metadata.pinned(),
                    metadata.createdAt(),
                    account.handle()
            ));
        }
        if (metadataChanged) {
            try {
                save();
            } catch (IOException ignored) {
            }
        }
        return result.stream()
                .sorted(Comparator.comparing(AccountInfo::pinned).reversed())
                .toList();
    }

    static synchronized void addOffline(String name) throws IOException {
        load();
        UUID uuid = offlineUuid(name);
        boolean pinned = ACCOUNTS.stream()
                .filter(account -> !account.online() && account.name().equalsIgnoreCase(name))
                .findFirst()
                .map(StoredAccount::pinned)
                .orElse(false);
        long createdAt = ACCOUNTS.stream()
                .filter(account -> !account.online() && account.name().equalsIgnoreCase(name))
                .findFirst()
                .map(StoredAccount::createdAt)
                .orElseGet(System::currentTimeMillis);
        ACCOUNTS.removeIf(account -> !account.online() && account.name().equalsIgnoreCase(name));
        ACCOUNTS.add(new StoredAccount(name, uuid, pinned, false, createdAt));
        save();
    }

    static synchronized void delete(AccountInfo account) throws IOException {
        load();
        if (account.online() && account.handle() != null) {
            try {
                IasAccountBridge.delete(account.handle());
            } catch (ReflectiveOperationException exception) {
                throw new IOException("Unable to delete IAS account", exception);
            }
        }
        ACCOUNTS.removeIf(stored ->
                stored.online() == account.online() && stored.uuid().equals(account.uuid()));
        save();
    }

    static synchronized void pin(AccountInfo account) throws IOException {
        load();
        for (int index = 0; index < ACCOUNTS.size(); index++) {
            StoredAccount stored = ACCOUNTS.get(index);
            if (stored.online() != account.online() || !stored.uuid().equals(account.uuid())) {
                continue;
            }
            ACCOUNTS.set(index, new StoredAccount(
                    stored.name(),
                    stored.uuid(),
                    !stored.pinned(),
                    stored.online(),
                    stored.createdAt()
            ));
            save();
            return;
        }
        ACCOUNTS.add(new StoredAccount(
                account.name(),
                account.uuid(),
                true,
                account.online(),
                account.createdAt()
        ));
        save();
    }

    static synchronized void clear() throws IOException {
        load();
        if (IasAccountBridge.available()) {
            try {
                IasAccountBridge.clearMicrosoftAccounts();
            } catch (ReflectiveOperationException exception) {
                throw new IOException("Unable to clear IAS accounts", exception);
            }
        }
        ACCOUNTS.clear();
        save();
    }

    static void login(MinecraftClient client, AccountInfo account, Consumer<String> status) {
        if (account.online() && account.handle() != null) {
            IasAccountBridge.login(client, client.currentScreen, account.handle(), status);
            return;
        }
        if (client.player != null
                || client.world != null
                || client.getNetworkHandler() != null
                || client.isConnectedToLocalServer()) {
            status.accept("Leave the world before switching");
            return;
        }

        status.accept("Switching account...");
        try {
            Session session = new Session(
                    account.name(),
                    account.uuid(),
                    "",
                    Optional.empty(),
                    Optional.empty(),
                    Session.AccountType.LEGACY
            );
            UserApiService userApiService = UserApiService.OFFLINE;
            IMinecraftClientAccessor accessor = (IMinecraftClientAccessor) client;

            TelemetryManager oldTelemetry = client.getTelemetryManager();
            if (oldTelemetry != null) {
                oldTelemetry.close();
            }

            accessor.hatred$setSession(session);
            accessor.hatred$setGameProfileFuture(java.util.concurrent.CompletableFuture.completedFuture(null));
            accessor.hatred$setUserApiService(userApiService);
            accessor.hatred$setUserPropertiesFuture(
                    java.util.concurrent.CompletableFuture.completedFuture(UserApiService.OFFLINE_PROPERTIES)
            );
            accessor.hatred$setSocialInteractionsManager(
                    new SocialInteractionsManager(client, userApiService)
            );
            accessor.hatred$setTelemetryManager(
                    new TelemetryManager(client, userApiService, session)
            );
            accessor.hatred$setProfileKeys(
                    ProfileKeys.create(userApiService, session, client.runDirectory.toPath())
            );
            accessor.hatred$setAbuseReportContext(
                    AbuseReportContext.create(ReporterEnvironment.ofIntegratedServer(), userApiService)
            );
            client.updateWindowTitle();
            status.accept("");
        } catch (RuntimeException exception) {
            status.accept("Unable to switch account");
        }
    }

    static UUID offlineUuid(String name) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
    }

    private static void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        if (!Files.isRegularFile(STORAGE_FILE)) {
            return;
        }

        try {
            List<StoredAccount> stored = GSON.fromJson(Files.readString(STORAGE_FILE), ACCOUNT_LIST_TYPE);
            if (stored == null) {
                return;
            }
            for (StoredAccount account : stored) {
                if (account == null || account.name() == null || account.name().isBlank()) {
                    continue;
                }
                UUID uuid = account.uuid() == null ? offlineUuid(account.name()) : account.uuid();
                long createdAt = account.createdAt() > 0L
                        ? account.createdAt()
                        : Files.getLastModifiedTime(STORAGE_FILE).toMillis();
                ACCOUNTS.add(new StoredAccount(
                        account.name(),
                        uuid,
                        account.pinned(),
                        account.online(),
                        createdAt
                ));
            }
        } catch (IOException | JsonParseException exception) {
            System.err.printf("Failed to load accounts: %s%n", exception.getMessage());
        }
    }

    private static void save() throws IOException {
        Files.createDirectories(STORAGE_FILE.getParent());
        Path temporaryFile = STORAGE_FILE.resolveSibling(STORAGE_FILE.getFileName() + ".tmp");
        Files.writeString(temporaryFile, GSON.toJson(ACCOUNTS, ACCOUNT_LIST_TYPE));
        try {
            Files.move(
                    temporaryFile,
                    STORAGE_FILE,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
            );
        } catch (AtomicMoveNotSupportedException ignored) {
            Files.move(temporaryFile, STORAGE_FILE, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
