package evil.hatred.client.modules.impl.combat;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.event.events.render.Render3DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.rotation.FreeLookComponent;
import evil.hatred.api.utils.rotation.GCDFixer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;

@ModuleRegister(
        name = "KB Displacement",
        category = Category.COMBAT,
        description = "Ванильно поворачивает голову перед ударом для смещения отдачи противника"
)
public class KBDisplacement extends Module {
    private static final KBDisplacement INSTANCE = new KBDisplacement();

    private final ModeSetting mode = new ModeSetting("Mode")
            .value("Vanilla")
            .values("Vanilla", "Instant");

    private final SliderSetting angle = new SliderSetting("Angle")
            .value(45.0f)
            .range(1.0f, 180.0f)
            .step(1.0f);

    private final ModeSetting direction = new ModeSetting("Direction")
            .value("Right")
            .values("Right", "Left", "Random", "Alternate");

    public final BooleanSetting clientLook = new BooleanSetting("Client Look")
            .value(true);

    private final SliderSetting ticks = new SliderSetting("Ticks")
            .value(1.0f)
            .range(0.5f, 5.0f)
            .step(0.5f);

    private final ModeSetting hitTiming = new ModeSetting("Hit Timing")
            .value("At Peak")
            .values("At Peak", "Instant", "Before Return", "After Return");

    private final BooleanSetting smartCrits = new BooleanSetting("Smart Crits")
            .value(true);

    private final BooleanSetting smartSprint = new BooleanSetting("Smart Sprint")
            .value(true);

    private boolean isFlicking;
    private boolean isAttacking;
    private Entity target;
    private long startTime;
    private float totalOffset;
    private float appliedOffset;
    private float originalYaw;
    private float originalPitch;
    private boolean attackExecuted;
    private boolean alternateFlag;
    private int instantTickCounter;

    private KBDisplacement() {
        this.addSettings(this.mode, this.angle, this.direction, this.clientLook, this.ticks, this.hitTiming, this.smartCrits, this.smartSprint);
    }

    @Override
    public void onEvent() {
        EventListener renderEvent = Render3DEvent.getInstance().subscribe(new Listener<Render3DEvent.Data>(event -> this.onRender3D()));
        EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<TickEvent>(event -> this.onTick()));
        this.addEvents(renderEvent, tickEvent);
    }

    @Override
    public void onEnable() {
        this.reset();
    }

    @Override
    public void onDisable() {
        if (this.isFlicking) {
            this.finishFlick();
        }
        this.reset();
    }

    public boolean onAttack(Entity entity) {
        if (!this.isEnabled() || mc.player == null || mc.world == null) {
            return false;
        }

        if (this.isAttacking) {
            return false;
        }

        if (this.isFlicking) {
            return true;
        }

        if (!(entity instanceof LivingEntity living) || !living.isAlive() || living.isRemoved()) {
            return false;
        }

        this.target = entity;
        this.originalYaw = mc.player.getYaw();
        this.originalPitch = mc.player.getPitch();

        float angleVal = this.angle.getValue();
        float rawOffset = switch (this.direction.getValue()) {
            case "Left" -> -angleVal;
            case "Random" -> (Math.random() < 0.5 ? 1.0f : -1.0f) * angleVal;
            case "Alternate" -> {
                float sign = this.alternateFlag ? 1.0f : -1.0f;
                this.alternateFlag = !this.alternateFlag;
                yield sign * angleVal;
            }
            default -> angleVal;
        };

        this.totalOffset = GCDFixer.getFixRotate(rawOffset);
        this.appliedOffset = 0.0f;
        this.attackExecuted = false;
        this.instantTickCounter = 0;
        this.startTime = System.currentTimeMillis();
        this.isFlicking = true;

        if (!this.clientLook.getValue()) {
            FreeLookComponent.syncToPlayer(this.originalYaw, this.originalPitch);
            FreeLookComponent.setActive(true);
        } else if ("Instant".equals(this.mode.getValue())) {
            mc.player.setYaw(this.originalYaw + this.totalOffset);
        }

        // If Instant timing is selected, execute attack immediately
        if ("Instant".equals(this.hitTiming.getValue())) {
            this.attackExecuted = true;
            this.performAttack(this.target);
            return true;
        }

        // If smartCrits is enabled, check if player is about to land on ground so crit window is not lost
        if (this.smartCrits.getValue() && this.isCritAttempt() && this.isAboutToLand()) {
            this.attackExecuted = true;
            this.performAttack(this.target);
            return true;
        }

        return true;
    }

    private void onRender3D() {
        if (!this.isFlicking || mc.player == null) {
            return;
        }

        if (!"Vanilla".equals(this.mode.getValue())) {
            return;
        }

        long elapsed = System.currentTimeMillis() - this.startTime;
        long duration = Math.max(30L, (long) (this.ticks.getValue() * 50.0f));
        float progress = Math.min(1.0f, (float) elapsed / (float) duration);

        if (this.clientLook.getValue()) {
            float desiredOffset = this.totalOffset * (float) Math.sin(progress * Math.PI);
            float rawDelta = desiredOffset - this.appliedOffset;
            float delta = progress >= 1.0f ? -this.appliedOffset : GCDFixer.getFixRotate(rawDelta);

            this.appliedOffset += delta;
            mc.player.setYaw(mc.player.getYaw() + delta);
            mc.player.prevYaw += delta;
            mc.player.setHeadYaw(mc.player.getYaw());
            mc.player.setBodyYaw(mc.player.getYaw());
            mc.player.prevHeadYaw += delta;
            mc.player.prevBodyYaw += delta;
        }

        String timing = this.hitTiming.getValue();
        if (!this.attackExecuted) {
            if ("At Peak".equals(timing) && progress >= 0.5f) {
                this.attackExecuted = true;
                this.performAttack(this.target);
            } else if ("Before Return".equals(timing) && progress >= 0.85f) {
                this.attackExecuted = true;
                this.performAttack(this.target);
            } else if (this.smartCrits.getValue() && this.isCritAttempt() && this.isAboutToLand()) {
                this.attackExecuted = true;
                this.performAttack(this.target);
            }
        }

        if (progress >= 1.0f) {
            if (!this.attackExecuted) {
                this.attackExecuted = true;
                this.performAttack(this.target);
            }
            this.finishFlick();
        }
    }

    private void onTick() {
        if (mc.player == null || mc.world == null) {
            this.reset();
            return;
        }

        if (!this.isFlicking) {
            return;
        }

        if ("Instant".equals(this.mode.getValue())) {
            this.instantTickCounter++;
            int targetTicks = Math.max(1, (int) Math.floor(this.ticks.getValue()));

            if (!this.attackExecuted) {
                if ("Instant".equals(this.hitTiming.getValue()) || "At Peak".equals(this.hitTiming.getValue())) {
                    this.attackExecuted = true;
                    this.performAttack(this.target);
                } else if (this.smartCrits.getValue() && this.isCritAttempt() && this.isAboutToLand()) {
                    this.attackExecuted = true;
                    this.performAttack(this.target);
                }
            }

            if (this.instantTickCounter >= targetTicks) {
                if (!this.attackExecuted) {
                    this.attackExecuted = true;
                    this.performAttack(this.target);
                }
                this.finishFlick();
            }
            return;
        }

        long elapsed = System.currentTimeMillis() - this.startTime;
        long duration = Math.max(30L, (long) (this.ticks.getValue() * 50.0f));
        if (elapsed > duration + 150L) {
            if (!this.attackExecuted) {
                this.attackExecuted = true;
                this.performAttack(this.target);
            }
            this.finishFlick();
        }
    }

    private void finishFlick() {
        if (mc.player != null) {
            if (this.clientLook.getValue()) {
                if ("Instant".equals(this.mode.getValue())) {
                    mc.player.setYaw(this.originalYaw);
                } else if (Math.abs(this.appliedOffset) > 0.0001f) {
                    float remaining = -this.appliedOffset;
                    mc.player.setYaw(mc.player.getYaw() + remaining);
                    mc.player.prevYaw += remaining;
                    mc.player.setHeadYaw(mc.player.getYaw());
                    mc.player.setBodyYaw(mc.player.getYaw());
                    mc.player.prevHeadYaw += remaining;
                    mc.player.prevBodyYaw += remaining;
                }
            } else {
                FreeLookComponent.setActive(false);
            }
        }

        this.appliedOffset = 0.0f;
        this.reset();
    }

    private void performAttack(Entity targetEntity) {
        if (mc.player == null || mc.interactionManager == null || mc.getNetworkHandler() == null) {
            return;
        }

        if (targetEntity == null || !targetEntity.isAlive() || targetEntity.isRemoved()) {
            return;
        }

        if (mc.player.squaredDistanceTo(targetEntity) > 36.0) {
            return;
        }

        this.isAttacking = true;
        try {
            float displacedYaw = this.originalYaw + this.totalOffset;
            boolean wasSprinting = mc.player.isSprinting();
            boolean isCrit = this.smartCrits.getValue() && this.isCritAttempt();
            boolean isSprint = !isCrit && this.smartSprint.getValue() && (wasSprinting || mc.options.sprintKey.isPressed() || mc.player.isWalking()) && mc.player.canSprint();

            // 1. Prepare Sprint / Crit state
            if (isCrit) {
                // In vanilla Minecraft PlayerEntity.attack, crits are explicitly blocked if isSprinting() is true!
                // Temporarily disable sprint so vanilla critical hit passes both client-side and server-side.
                mc.player.setSprinting(false);
                mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
                mc.player.lastSprinting = false;

                if (mc.player.fallDistance <= 0.0f) {
                    mc.player.fallDistance = 0.1f;
                }
            } else if (isSprint) {
                // Ensure sprint is active and server knows we are sprinting for sprint knockback hit!
                mc.player.setSprinting(true);
                mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
                mc.player.lastSprinting = true;
            }

            // 2. Send rotation packet with displaced yaw to server so knockback direction is displaced!
            mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                    displacedYaw,
                    mc.player.getPitch(),
                    mc.player.isOnGround(),
                    mc.player.horizontalCollision
            ));

            // 3. Temporarily set player yaw to displacedYaw for local client attack calculation
            float currentClientYaw = mc.player.getYaw();
            mc.player.setYaw(displacedYaw);

            // 4. Perform the attack!
            mc.interactionManager.attackEntity(mc.player, targetEntity);
            mc.player.swingHand(Hand.MAIN_HAND);

            // 5. Restore client yaw
            mc.player.setYaw(currentClientYaw);

            // 6. Restore sprint state if needed
            if (isCrit && wasSprinting && (mc.options.sprintKey.isPressed() || mc.player.isWalking()) && mc.player.canSprint()) {
                mc.player.setSprinting(true);
                mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
                mc.player.lastSprinting = true;
            } else if (isSprint && mc.player.canSprint()) {
                mc.player.setSprinting(true);
            }

            // 7. If Client Look is false, restore server rotation immediately
            if (!this.clientLook.getValue()) {
                mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                        this.originalYaw,
                        mc.player.getPitch(),
                        mc.player.isOnGround(),
                        mc.player.horizontalCollision
                ));
            }
        } finally {
            this.isAttacking = false;
        }
    }

    private boolean isCritAttempt() {
        if (mc.player == null) {
            return false;
        }

        boolean inAir = !mc.player.isOnGround()
                && !mc.player.isClimbing()
                && !mc.player.isTouchingWater()
                && !mc.player.isInLava()
                && !mc.player.hasVehicle()
                && !mc.player.hasStatusEffect(StatusEffects.BLINDNESS);

        if (!inAir) {
            return false;
        }

        return mc.player.fallDistance > 0.0f
                || mc.player.getVelocity().y < 0.0
                || (mc.player.prevY - mc.player.getY() > 0.0);
    }

    private boolean isAboutToLand() {
        if (mc.player == null) {
            return false;
        }
        if (mc.player.isOnGround()) {
            return true;
        }

        double velY = mc.player.getVelocity().y;
        return mc.player.fallDistance > 0.35f || velY < -0.25;
    }

    private void reset() {
        this.isFlicking = false;
        this.isAttacking = false;
        this.target = null;
        this.appliedOffset = 0.0f;
        this.instantTickCounter = 0;
        this.attackExecuted = false;
    }

    public static KBDisplacement getInstance() {
        return INSTANCE;
    }
}
