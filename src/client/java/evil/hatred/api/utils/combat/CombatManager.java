/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.effect.StatusEffects
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.util.Hand
 *  net.minecraft.util.hit.EntityHitResult
 */
package evil.hatred.api.utils.combat;

import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.move.SprintEvent;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.combat.ClickScheduler;
import evil.hatred.api.utils.combat.CombatExecutor;
import evil.hatred.api.utils.combat.ShieldBreakManager;
import evil.hatred.api.utils.combat.SprintManager;
import evil.hatred.api.utils.player.PlayerUtil;
import evil.hatred.api.utils.rotation.RaytracingUtil;
import evil.hatred.api.utils.rotation.rotations.FunTimeRotation;
import evil.hatred.client.modules.impl.movement.Sprint;
import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

public class CombatManager
implements QuickImports {
    private final ClickScheduler clickScheduler = new ClickScheduler();
    private final SprintManager sprintManager = new SprintManager(SprintManager.SprintType.LEGIT);
    private final ShieldBreakManager shieldBreakManager = new ShieldBreakManager();
    private CombatExecutor.CombatConfigurable configurable;

    public CombatManager() {
        SprintEvent.getInstance().subscribe(new Listener<SprintEvent.SprintEventData>(1, event -> {
            boolean oneTick = this.clickScheduler.isOneTickBeforeAttack();
            boolean rule = this.configurable != null && this.configurable.target != null && this.configurable.onlyCrits && !CombatManager.mc.player.isOnGround() && !this.shouldCancelCrit() && oneTick && CombatManager.mc.player.getVelocity().y <= 0.16477328182606651;
            this.sprintManager.legitSprint((SprintEvent.SprintEventData)event, rule);
        }));
    }

    public void handleAttack() {
        this.sprintManager.sprintType = switch ((String)Sprint.getInstance().mode.getValue()) {
            case "Packet" -> SprintManager.SprintType.PACKET;
            case "Legit" -> SprintManager.SprintType.LEGIT;
            default -> SprintManager.SprintType.NONE;
        };
        FunTimeRotation.updateAttackState(this.canAttack());
        if (this.canAttack()) {
            if (this.isRaytraceFailed(this.getRaytraceEntity())) {
                return;
            }
            if (CombatManager.mc.player.isBlocking() && this.configurable.alwaysShield) {
                CombatManager.mc.interactionManager.stopUsingItem((PlayerEntity)CombatManager.mc.player);
            }
            boolean wasSprinting = CombatManager.mc.player.isSprinting();
            if (this.sprintManager.sprintType == SprintManager.SprintType.PACKET) {
                this.sprintManager.packetSprint(false);
                CombatManager.mc.player.setSprinting(false);
            }
            CombatManager.mc.interactionManager.attackEntity((PlayerEntity)CombatManager.mc.player, (Entity)this.configurable.target);
            CombatManager.mc.player.swingHand(Hand.MAIN_HAND);
            if (this.sprintManager.sprintType == SprintManager.SprintType.PACKET) {
                CombatManager.mc.player.setSprinting(wasSprinting);
                this.sprintManager.packetSprint(true);
            }
            this.clickScheduler.recalculate(500L);
            ++FunTimeRotation.attackCount;
        }
    }

    public boolean canAttack() {
        PlayerEntity player;
        LivingEntity livingEntity;
        if (this.isCooldownNotComplete()) {
            return false;
        }
        if (this.configurable.noAttackIfEat && PlayerUtil.isEating()) {
            return false;
        }
        if (this.configurable.shieldBreak && (livingEntity = this.configurable.target) instanceof PlayerEntity && this.shieldBreakManager.shouldBreakShield(player = (PlayerEntity)livingEntity)) {
            return true;
        }
        if (!this.configurable.onlyCrits) {
            return true;
        }
        if (evil.hatred.client.modules.impl.combat.BoatCrits.getInstance().isEnabled() && (!evil.hatred.client.modules.impl.combat.BoatCrits.getInstance().isOnlyInBoat() || evil.hatred.client.modules.impl.combat.BoatCrits.getInstance().isInBoat())) {
            return true;
        }
        if (this.shouldCancelCrit()) {
            return true;
        }
        if (PlayerUtil.isAboveWater()) {
            return true;
        }
        if (CombatManager.mc.player.isOnGround()) {
            if (this.configurable.smartCrits) {
                return !CombatManager.mc.options.jumpKey.isPressed();
            }
            return false;
        }
        return CombatManager.mc.player.fallDistance > 0.0f;
    }

    private boolean isRaytraceFailed(Entity targetEntity) {
        return this.configurable.raytrace && targetEntity != this.configurable.target && !CombatManager.mc.player.isGliding();
    }

    private boolean isCooldownNotComplete() {
        return !this.clickScheduler.isCooldownComplete();
    }

    private boolean shouldCancelCrit() {
        return CombatManager.mc.player.hasStatusEffect(StatusEffects.BLINDNESS) || CombatManager.mc.player.hasStatusEffect(StatusEffects.LEVITATION) || CombatManager.mc.player.hasStatusEffect(StatusEffects.SLOW_FALLING) || PlayerUtil.isInWeb() || CombatManager.mc.player.isInLava() || CombatManager.mc.player.isClimbing() || CombatManager.mc.player.isRiding() || CombatManager.mc.player.hasVehicle() || CombatManager.mc.player.isSubmergedInWater() || CombatManager.mc.player.hasNoGravity() || CombatManager.mc.player.getAbilities().flying;
    }

    private Entity getRaytraceEntity() {
        EntityHitResult entityHitResult = RaytracingUtil.raytraceEntity(this.configurable.distance, this.configurable.rotation, this.configurable.ignoreWalls);
        if (entityHitResult != null) {
            return entityHitResult.getEntity();
        }
        return null;
    }

    @Generated
    public ClickScheduler clickScheduler() {
        return this.clickScheduler;
    }

    @Generated
    public SprintManager sprintManager() {
        return this.sprintManager;
    }

    @Generated
    public ShieldBreakManager shieldBreakManager() {
        return this.shieldBreakManager;
    }

    @Generated
    public CombatExecutor.CombatConfigurable configurable() {
        return this.configurable;
    }

    @Generated
    public CombatManager configurable(CombatExecutor.CombatConfigurable configurable) {
        this.configurable = configurable;
        return this;
    }
}

