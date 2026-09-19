package evil.hatred.api.utils.player.combat;

import ru.metaculture.sdk.Compile;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.player.other.WorldUtils;
import evil.hatred.client.modules.impl.combat.BoatCrits;
import evil.hatred.client.modules.impl.combat.KillAura;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.SwordItem;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class IdealHitUtils implements QuickImports {
    private static final IdealHitUtils INSTANCE = new IdealHitUtils();

    private float fallDistance;

    private IdealHitUtils() {
    }

    @Compile
    public static IdealHitUtils getInstance() {
        return INSTANCE;
    }

    @Compile
    public void load() {
        TickEvent.getInstance().subscribe(new Listener<>(event -> this.onTick()));
    }

    private void onTick() {
        if (mc.player == null) return;

        double y = mc.player.prevY - mc.player.getY();
        if (mc.player.isOnGround()) {
            fallDistance = 0.0f;
        } else if (y > 0.0) {
            fallDistance += (float) y;
        }
    }

    public boolean cooldownIsReached(boolean toSprinting) {
        if (mc.player == null) return false;

        float cooldown = 0.0f;
        if (mc.player.getMainHandStack().isEmpty()) cooldown = 0.9f;
        if (mc.player.getMainHandStack().getItem() instanceof SwordItem) cooldown = 0.52f;
        if (toSprinting) cooldown -= 0.15f;

        return mc.gameRenderer.firstPersonRenderer.equipProgressMainHand > cooldown;
    }

    public boolean canAIFall() {
        if (mc.player == null || mc.world == null) return false;

        return (getBlock(0, 3, 0) == Blocks.AIR && getBlock(0, 2, 0) == Blocks.AIR && getBlock(0, 1, 0) == Blocks.AIR)
                || fallDistance < (getBlock(0, 2, 0) != Blocks.AIR ? 0.08f : 0.6f)
                || fallDistance > 1.2f;
    }

    public boolean canCritical() {
        if (mc.player == null) return false;

        if (BoatCrits.getInstance().isEnabled() && (!BoatCrits.getInstance().isOnlyInBoat() || BoatCrits.getInstance().isInBoat())) {
            return true;
        }

        if (isCriticalUnavailable()) {
            return true;
        }

        if (mc.player.isOnGround()) {
            return !mc.options.jumpKey.isPressed() && !KillAura.getInstance().onlyCrits.getValue();
        }

        return mc.player.fallDistance > 0.0f || fallDistance > 0.0f;
    }

    public float getTrackedFallDistance() {
        return fallDistance;
    }

    public boolean isCriticalUnavailableForAttack() {
        return mc.player != null && isCriticalUnavailable();
    }

    public boolean shouldUseTargetHurtCooldown() {
        if (mc.player == null) return false;

        return mc.player.isClimbing()
                || mc.player.isTouchingWater()
                || mc.player.isSubmergedIn(FluidTags.WATER)
                || mc.player.isInLava();
    }

    public boolean isTargetReadyForNextHit(LivingEntity target) {
        return target != null && target.hurtTime <= 0;
    }

    private boolean isCriticalUnavailable() {
        return mc.player.isInLava()
                || mc.player.isClimbing()
                || mc.player.isSubmergedIn(FluidTags.WATER)
                || mc.player.isTouchingWater()
                || mc.player.hasStatusEffect(StatusEffects.LEVITATION)
                || mc.player.hasStatusEffect(StatusEffects.SLOW_FALLING)
                || mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
                || WorldUtils.isInWeb()
                || mc.player.isGliding()
                || mc.player.hasVehicle()
                || mc.player.getAbilities().flying;
    }

    public Block getBlock(double x, double y, double z) {
        return mc.world.getBlockState(mc.player.getBlockPos().add((int) x, (int) y, (int) z)).getBlock();
    }

    public boolean findFall(float fallDistance) {
        if (mc.player == null) return false;

        Vec3d rotationVec = mc.player.getRotationVector();
        double tempVelocityX = mc.player.getVelocity().x;
        double tempVelocityY = mc.player.getVelocity().y;
        double tempVelocityZ = mc.player.getVelocity().z;

        float n = MathHelper.cos(mc.player.getPitch() * 0.017453292f);
        n = (float) (n * n * Math.min(rotationVec.length() / 0.4, 1.0));

        Vec3d vec3d = new Vec3d(tempVelocityX, tempVelocityY, tempVelocityZ).add(0.0, 0.08 * (-1.0 + n * 0.75), 0.0);
        tempVelocityY = vec3d.y * 0.9800000190734863;

        return tempVelocityY < fallDistance;
    }
}
