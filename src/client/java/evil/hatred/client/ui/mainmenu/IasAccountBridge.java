package evil.hatred.client.ui.mainmenu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Optional bridge to the installed In-Game Account Switcher mod.
 * IAS owns the OAuth flow, encrypted tokens, storage, and session replacement.
 */
final class IasAccountBridge {
    record MicrosoftAccount(Object handle, String name, UUID uuid) {
    }

    private static final String ACCOUNT_CLASS = "ru.vidtu.ias.account.Account";
    private static final String MICROSOFT_ACCOUNT_CLASS = "ru.vidtu.ias.account.MicrosoftAccount";
    private static final String STORAGE_CLASS = "ru.vidtu.ias.config.IASStorage";
    private static final String IAS_CLASS = "ru.vidtu.ias.IAS";
    private static final String MICROSOFT_CRYPT_SCREEN =
            "ru.vidtu.ias.screen.MicrosoftCryptPopupScreen";
    private static final String LOGIN_SCREEN = "ru.vidtu.ias.screen.LoginPopupScreen";
    private static final String LOGIN_HANDLER = "ru.vidtu.ias.auth.handlers.LoginHandler";

    private IasAccountBridge() {
    }

    static boolean available() {
        try {
            Class.forName(MICROSOFT_ACCOUNT_CLASS);
            Class.forName(STORAGE_CLASS);
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }

    static List<MicrosoftAccount> accounts() {
        if (!available()) {
            return List.of();
        }
        try {
            Class<?> microsoftClass = Class.forName(MICROSOFT_ACCOUNT_CLASS);
            List<?> stored = storageAccounts();
            List<MicrosoftAccount> result = new ArrayList<>();
            for (Object account : stored) {
                if (!microsoftClass.isInstance(account)) {
                    continue;
                }
                result.add(describe(account));
            }
            return List.copyOf(result);
        } catch (ReflectiveOperationException exception) {
            return List.of();
        }
    }

    static void openMicrosoftLogin(
            MinecraftClient client,
            Screen parent,
            Consumer<MicrosoftAccount> success,
            Consumer<String> status
    ) {
        if (!available()) {
            status.accept("IAS is not installed");
            return;
        }
        try {
            Class<?> popupClass = Class.forName(MICROSOFT_CRYPT_SCREEN);
            Constructor<?> constructor = popupClass.getDeclaredConstructor(Screen.class, Consumer.class);
            constructor.setAccessible(true);
            Consumer<Object> handler = account -> {
                try {
                    List<Object> stored = storageAccounts();
                    stored.remove(account);
                    stored.add(account);
                    saveStorage();
                    MicrosoftAccount description = describe(account);
                    success.accept(description);
                    status.accept("Microsoft account added");
                } catch (ReflectiveOperationException exception) {
                    status.accept("Unable to save Microsoft account");
                }
            };
            Screen popup = (Screen) constructor.newInstance(parent, handler);
            client.setScreen(popup);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            status.accept("Unable to open Microsoft login");
        }
    }

    static void login(MinecraftClient client, Screen parent, Object account, Consumer<String> status) {
        try {
            Class<?> popupClass = Class.forName(LOGIN_SCREEN);
            Class<?> handlerClass = Class.forName(LOGIN_HANDLER);
            Class<?> accountClass = Class.forName(ACCOUNT_CLASS);
            Constructor<?> constructor = popupClass.getDeclaredConstructor(Screen.class);
            constructor.setAccessible(true);
            Screen popup = (Screen) constructor.newInstance(parent);
            Method login = accountClass.getMethod("login", handlerClass);
            client.setScreen(popup);
            login.invoke(account, popup);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            status.accept("Unable to switch Microsoft account");
        }
    }

    static void delete(Object account) throws ReflectiveOperationException {
        storageAccounts().remove(account);
        saveStorage();
    }

    static void clearMicrosoftAccounts() throws ReflectiveOperationException {
        Class<?> microsoftClass = Class.forName(MICROSOFT_ACCOUNT_CLASS);
        storageAccounts().removeIf(microsoftClass::isInstance);
        saveStorage();
    }

    @SuppressWarnings("unchecked")
    private static List<Object> storageAccounts() throws ReflectiveOperationException {
        Class<?> storageClass = Class.forName(STORAGE_CLASS);
        return (List<Object>) storageClass.getField("ACCOUNTS").get(null);
    }

    private static MicrosoftAccount describe(Object account) throws ReflectiveOperationException {
        Class<?> accountClass = Class.forName(ACCOUNT_CLASS);
        String name = (String) accountClass.getMethod("name").invoke(account);
        UUID uuid = (UUID) accountClass.getMethod("uuid").invoke(account);
        return new MicrosoftAccount(account, name, uuid);
    }

    private static void saveStorage() throws ReflectiveOperationException {
        Class.forName(IAS_CLASS).getMethod("saveStorage").invoke(null);
    }
}
