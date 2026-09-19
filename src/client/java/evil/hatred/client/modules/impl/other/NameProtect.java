package evil.hatred.client.modules.impl.other;

import lombok.Getter;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.module.setting.StringSetting;
import evil.hatred.api.system.configs.FriendManager;

@ModuleRegister(name = "Info Protect", category = Category.OTHER)
public class NameProtect extends Module {
    @Getter private static final NameProtect instance = new NameProtect();

    private static final String DEFAULT_SCOREBOARD_VALUE = "666";
    private static final String MONEY_LABEL = "Pieni\u0105dze";
    private static final String KILLS_LABEL = "Zab\u00F3jstwa";
    private static final String DEATHS_LABEL = "\u015Amierci";

    @Getter
    private final MultiBooleanSetting hide = new MultiBooleanSetting("Hides").value(
            new BooleanSetting("Name").value(true),
            new BooleanSetting("Hide friends").value(true),
            new BooleanSetting("Other Players").value(false)
    );

    @Getter
    private final ModeSetting nick = new ModeSetting("Nick")
            .value("Default")
            .values("Default", "Custom");

    @Getter
    private final StringSetting customNick = new StringSetting("Custom Nick")
            .value("Hatred")
            .setVisible(() -> nick.is("Custom"));

    @Getter
    private final MultiBooleanSetting scoreboard = new MultiBooleanSetting("Scoreboard").value(
            new BooleanSetting("Ranga").value(false),
            new BooleanSetting("ELO").value(false),
            new BooleanSetting("K/D").value(false),
            new BooleanSetting("Klan").value(false),
            new BooleanSetting("Serca").value(false),
            new BooleanSetting("Czas gry").value(false),
            new BooleanSetting(MONEY_LABEL).value(false),
            new BooleanSetting(KILLS_LABEL).value(false),
            new BooleanSetting(DEATHS_LABEL).value(false)
    );

    @Getter
    private final ModeSetting scoreboardMode = new ModeSetting("Scoreboard Mode")
            .value("Default")
            .values("Default", "Custom");

    @Getter
    private final StringSetting customRanga = new StringSetting("Custom Ranga")
            .value(DEFAULT_SCOREBOARD_VALUE)
            .setVisible(() -> scoreboardMode.is("Custom") && scoreboard.isEnabled("Ranga"));

    @Getter
    private final StringSetting customElo = new StringSetting("Custom ELO")
            .value(DEFAULT_SCOREBOARD_VALUE)
            .setVisible(() -> scoreboardMode.is("Custom") && scoreboard.isEnabled("ELO"));

    @Getter
    private final StringSetting customKD = new StringSetting("Custom K/D")
            .value(DEFAULT_SCOREBOARD_VALUE)
            .setVisible(() -> scoreboardMode.is("Custom") && scoreboard.isEnabled("K/D"));

    @Getter
    private final StringSetting customClan = new StringSetting("Custom Klan")
            .value(DEFAULT_SCOREBOARD_VALUE)
            .setVisible(() -> scoreboardMode.is("Custom") && scoreboard.isEnabled("Klan"));

    @Getter
    private final StringSetting customHearts = new StringSetting("Custom Serca")
            .value(DEFAULT_SCOREBOARD_VALUE)
            .setVisible(() -> scoreboardMode.is("Custom") && scoreboard.isEnabled("Serca"));

    @Getter
    private final StringSetting customPlayTime = new StringSetting("Custom Czas gry")
            .value(DEFAULT_SCOREBOARD_VALUE)
            .setVisible(() -> scoreboardMode.is("Custom") && scoreboard.isEnabled("Czas gry"));

    @Getter
    private final StringSetting customMoney = new StringSetting("Custom " + MONEY_LABEL)
            .value(DEFAULT_SCOREBOARD_VALUE)
            .setVisible(() -> scoreboardMode.is("Custom") && scoreboard.isEnabled(MONEY_LABEL));

    @Getter
    private final StringSetting customKills = new StringSetting("Custom " + KILLS_LABEL)
            .value(DEFAULT_SCOREBOARD_VALUE)
            .setVisible(() -> scoreboardMode.is("Custom") && scoreboard.isEnabled(KILLS_LABEL));

    @Getter
    private final StringSetting customDeaths = new StringSetting("Custom " + DEATHS_LABEL)
            .value(DEFAULT_SCOREBOARD_VALUE)
            .setVisible(() -> scoreboardMode.is("Custom") && scoreboard.isEnabled(DEATHS_LABEL));

    public NameProtect() {
        addSettings(
                hide, nick, customNick,
                scoreboard, scoreboardMode,
                customRanga, customElo, customKD, customClan, customHearts, customPlayTime, customMoney, customKills, customDeaths
        );
    }

    public String getReplacementNick() {
        if (!nick.is("Custom")) {
            return "Hatred";
        }

        String value = customNick.getValue();
        if (value == null) {
            return "Hatred";
        }

        String trimmed = value.trim();
        return trimmed.isEmpty() ? "Hatred" : trimmed;
    }

    public boolean shouldReplaceOwnName() {
        return isEnabled() && hide.isEnabled("Name");
    }

    public boolean shouldReplaceFriends() {
        return isEnabled() && hide.isEnabled("Hide friends");
    }

    public boolean shouldReplaceOtherPlayers() {
        return isEnabled() && hide.isEnabled("Other Players");
    }

    public String getProtectedName() {
        return shouldReplaceOwnName() ? getReplacementNick() : mc.getSession().getUsername();
    }

    public String getProtectedFriendName(String name) {
        if (!shouldReplaceFriends()) {
            return name;
        }
        return FriendManager.getInstance().contains(name) ? getReplacementNick() : name;
    }

    public String getCustomName(String name) {
        if (name == null) {
            return getReplacementNick();
        }
        if (shouldReplaceOwnName() && name.equals(mc.getSession().getUsername())) {
            return getReplacementNick();
        }
        if (shouldReplaceFriends() && FriendManager.getInstance().contains(name)) {
            return getReplacementNick();
        }
        return shouldReplaceOtherPlayers() ? getReplacementNick() : name;
    }

    public boolean shouldReplaceScoreboardRanga() {
        return isEnabled() && scoreboard.isEnabled("Ranga");
    }

    public boolean shouldReplaceScoreboardElo() {
        return isEnabled() && scoreboard.isEnabled("ELO");
    }

    public boolean shouldReplaceScoreboardKD() {
        return isEnabled() && scoreboard.isEnabled("K/D");
    }

    public boolean shouldReplaceScoreboardClan() {
        return isEnabled() && scoreboard.isEnabled("Klan");
    }

    public boolean shouldReplaceScoreboardHearts() {
        return isEnabled() && scoreboard.isEnabled("Serca");
    }

    public boolean shouldReplaceScoreboardPlayTime() {
        return isEnabled() && scoreboard.isEnabled("Czas gry");
    }

    public boolean shouldReplaceScoreboardMoney() {
        return isEnabled() && scoreboard.isEnabled(MONEY_LABEL);
    }

    public boolean shouldReplaceScoreboardKills() {
        return isEnabled() && scoreboard.isEnabled(KILLS_LABEL);
    }

    public boolean shouldReplaceScoreboardDeaths() {
        return isEnabled() && scoreboard.isEnabled(DEATHS_LABEL);
    }

    public String getScoreboardRangaReplacement() {
        return getScoreboardValue(customRanga.getValue());
    }

    public String getScoreboardEloReplacement() {
        return getScoreboardValue(customElo.getValue());
    }

    public String getScoreboardKDReplacement() {
        return getScoreboardValue(customKD.getValue());
    }

    public String getScoreboardClanReplacement() {
        return getScoreboardValue(customClan.getValue());
    }

    public String getScoreboardHeartsReplacement() {
        return getScoreboardValue(customHearts.getValue());
    }

    public String getScoreboardPlayTimeReplacement() {
        return getScoreboardValue(customPlayTime.getValue());
    }

    public String getScoreboardMoneyReplacement() {
        return getScoreboardValue(customMoney.getValue());
    }

    public String getScoreboardKillsReplacement() {
        return getScoreboardValue(customKills.getValue());
    }

    public String getScoreboardDeathsReplacement() {
        return getScoreboardValue(customDeaths.getValue());
    }

    private String getScoreboardValue(String customValue) {
        if (!scoreboardMode.is("Custom")) {
            return DEFAULT_SCOREBOARD_VALUE;
        }

        if (customValue == null) {
            return DEFAULT_SCOREBOARD_VALUE;
        }

        String trimmed = customValue.trim();
        return trimmed.isEmpty() ? DEFAULT_SCOREBOARD_VALUE : trimmed;
    }

    @Override
    public void onEvent() {
    }
}
