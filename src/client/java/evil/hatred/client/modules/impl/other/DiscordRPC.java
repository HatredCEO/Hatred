package evil.hatred.client.modules.impl.other;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.utils.discord.DiscordIPC;
import evil.hatred.api.utils.discord.RichPresence;
import ru.metaculture.profile.Profile;

@ModuleRegister(name = "Discord RPC", category = Category.OTHER)
public class DiscordRPC extends Module {
    private static final DiscordRPC INSTANCE = new DiscordRPC();
    private static final long APPLICATION_ID = 1479502403190394983L;

    private long startTime;
    private String lastDetails = "";
    private String lastState = "";

    private DiscordRPC() {
    }

    @Override
    public void onEnable() {
        this.startTime = System.currentTimeMillis() / 1000L;
        this.lastDetails = "";
        this.lastState = "";

        DiscordIPC.setOnError((code, message) -> {
            if (this.isEnabled()) {
                this.setEnabled(false);
            }
        });

        if (!DiscordIPC.start(APPLICATION_ID, this::updateActivity)) {
            this.setEnabled(false);
        }
    }

    @Override
    public void onDisable() {
        DiscordIPC.stop();
    }

    @Override
    public void onEvent() {
        EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<TickEvent>(event -> this.updateActivity()));
        this.addEvents(tickEvent);
    }

    private void updateActivity() {
        if (!DiscordIPC.isConnected()) {
            return;
        }

        String details = this.getDetails();
        String state = this.getState();
        if (details.equals(this.lastDetails) && state.equals(this.lastState)) {
            return;
        }

        this.lastDetails = details;
        this.lastState = state;

        RichPresence presence = new RichPresence();
        presence.setStart(this.startTime);
        presence.setDetails(details);
        presence.setState(state);
        presence.setLargeImage("logo", "Hatred");
        DiscordIPC.setActivity(presence);
    }

    private String getDetails() {
        return "User: " + getLauncherUsername();
    }

    private String getState() {
        return "UID: " + Profile.getUid();
    }

    private String getLauncherUsername() {
        String username = Profile.getUsername();
        if (username != null && !username.isBlank()) {
            return username;
        }
        if (mc.getSession() != null && mc.getSession().getUsername() != null && !mc.getSession().getUsername().isBlank()) {
            return mc.getSession().getUsername();
        }
        if (mc.player != null) {
            return mc.player.getName().getString();
        }
        return "Unknown";
    }

    public static DiscordRPC getInstance() {
        return INSTANCE;
    }
}
