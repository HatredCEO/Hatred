package evil.hatred.client.modules.impl.other;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import net.minecraft.entity.LivingEntity;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.scoreboard.ScoreHolder;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;

@ModuleRegister(name = "HP Fixer", category = Category.OTHER)
public class HPFixer extends Module {
    private static final HPFixer INSTANCE = new HPFixer();

    private final ModeSetting mode = new ModeSetting("Mode")
            .value("GulPvP")
            .values("GulPvP", "Wellmine");

    private HPFixer() {
        addSettings(mode);
    }

    @Override
    public void onEvent() {
    }

    public float getHealth(LivingEntity entity, boolean absorption) {
        float health = entity.getHealth();
        Float fixedHealth = getFixedHealth(entity);
        if (fixedHealth != null) {
            health = fixedHealth;
        }

        return health + (absorption ? entity.getAbsorptionAmount() : 0.0f);
    }

    private Float getFixedHealth(LivingEntity entity) {
        if (!isEnabled()) {
            return null;
        }

        if (mode.is("GulPvP")) {
            return getGulPvpHealth(entity);
        }

        return null;
    }

    private Float getGulPvpHealth(LivingEntity entity) {
        if (mc.world == null) {
            return null;
        }

        Scoreboard scoreboard = mc.world.getScoreboard();
        ScoreboardObjective objective = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME);
        if (objective == null) {
            return null;
        }

        ReadableScoreboardScore score = scoreboard.getScore(ScoreHolder.fromName(entity.getNameForScoreboard()), objective);
        if (score == null) {
            return null;
        }

        return Math.max(0.0f, score.getScore());
    }

    public static HPFixer getInstance() {
        return INSTANCE;
    }
}
