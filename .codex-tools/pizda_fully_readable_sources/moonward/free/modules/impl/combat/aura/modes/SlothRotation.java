/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.option.Perspective
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.util.math.Vec2f
 *  net.minecraft.util.math.Vec3d
 */
package moonward.free.modules.impl.combat.aura.modes;

import java.util.concurrent.ThreadLocalRandom;
import moonward.free.modules.impl.combat.Aura;
import moonward.free.modules.impl.combat.aura.AbstractAuraRotation;
import moonward.free.modules.impl.combat.aura.AuraSettings;
import moonward.free.modules.impl.combat.kilka.gcd.RotationGcd;
import moonward.free.utils.rotations.Rotation;
import moonward.free.utils.rotations.RotationController;
import moonward.free.utils.rotations.RotationUtil;
import moonward.free.utils.world.WorldUtil01;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class SlothRotation
extends AbstractAuraRotation {
    public static final String[] supportedServers = new String[]{"whiterise", "wellmine", "cakeworld", "toolrise", "magicworld"};
    public static final String[] excludedServers = new String[]{"postmarketOs"};
    public boolean accelerating;
    public LivingEntity target;
    public float smoothedYaw;
    public float smoothedPitch;
    public float yawVelocity;
    public float pitchVelocity;
    public float speedScale = 1.0f;
    public float accelerationProgress;
    public long lastNoiseUpdate;

    @Override
    public void resetRotation() {
        super.resetRotation();
        this.accelerating = false;
        this.target = null;
        this.smoothedYaw = this.currentYaw;
        this.smoothedPitch = this.currentPitch;
        this.yawVelocity = 0.0f;
        this.pitchVelocity = 0.0f;
        this.speedScale = 1.0f;
        this.accelerationProgress = 0.0f;
        this.lastNoiseUpdate = 0L;
    }

    @Override
    public void updateRotation(LivingEntity livingEntity, AuraSettings auraSettings) {
        if (!this.isAvailable()) {
            this.resetRotation();
            Aura.RotationMode.LONY_GRIEF.strategy.updateRotation(livingEntity, auraSettings);
            return;
        }
        boolean bl = SlothRotation.client.player.getAttackCooldownProgress(1.0f) >= 0.95f;
        Vec3d vec3d = this.getAimPoint(livingEntity, auraSettings);
        Vec2f vec2f = RotationUtil.createVec2f02(vec3d);
        this.updateSlothRotation(new Rotation(vec2f.x, vec2f.y), livingEntity.getId(), bl, livingEntity, auraSettings);
    }

    public boolean isAvailable() {
        return true;
    }

    public void updateSlothRotation(Rotation rotation, int n, boolean bl, LivingEntity livingEntity, AuraSettings auraSettings) {
        float f;
        float f2;
        float f3;
        float f4;
        float f5;
        boolean bl2 = SlothRotation.client.player.isGliding();
        float f6 = this.getElytraSpeedMultiplier(auraSettings, bl2, livingEntity);
        float f7 = rotation.getFloatValue();
        float f8 = rotation.getFloatValue2();
        float f9 = Math.abs(MathHelper.wrapDegrees((float)(f7 - SlothRotation.client.player.getYaw())));
        float f10 = Math.abs(f8 - SlothRotation.client.player.getPitch());
        boolean bl3 = this.isCrosshairInsideTarget(livingEntity, auraSettings, -0.1, -0.2, -0.1);
        float f11 = (float)ThreadLocalRandom.current().nextDouble(-0.005f, 0.005f);
        double d = (double)System.currentTimeMillis() / (bl2 ? 54.0 : 62.0);
        float f12 = (float)Math.sin(d + (double)((float)n * 0.18f));
        float f13 = Math.max((float)Math.sin(d * 0.92 + (double)((float)n * 0.14f)), 0.0f);
        float f14 = (float)Math.cos(d * 1.46 + (double)((float)n * 0.09f));
        float f15 = MathHelper.clamp((float)(f9 / (bl2 ? 52.0f : 26.0f)), (float)0.0f, (float)1.0f);
        float f16 = MathHelper.clamp((float)(f10 / (bl2 ? 20.0f : 12.0f)), (float)0.0f, (float)1.0f);
        float f17 = Math.signum(MathHelper.wrapDegrees((float)(f7 - SlothRotation.client.player.getYaw())));
        if (!this.accelerating || this.target != livingEntity) {
            this.accelerating = true;
            this.target = livingEntity;
            this.smoothedYaw = SlothRotation.client.player.getYaw();
            this.smoothedPitch = SlothRotation.client.player.getPitch();
            this.yawVelocity = f17 * MathHelper.clamp((float)(f9 * 0.011f), (float)0.0f, (float)(bl2 ? 1.05f : 0.58f));
            this.pitchVelocity = Math.signum(f8 - SlothRotation.client.player.getPitch()) * MathHelper.clamp((float)(f10 * 0.006f), (float)0.0f, (float)(bl2 ? 0.22f : 0.1f));
            this.speedScale = 0.96f;
            this.lastNoiseUpdate = System.currentTimeMillis();
        }
        if (!this.rotating) {
            float f18 = f5 = bl3 ? 0.0047f : 0.0074f;
            f5 = f9 > 48.0f ? (f5 += 0.0122f + f13 * 0.0048f + f11) : (f9 > 16.0f ? (f5 += 0.0067f + Math.abs(f14) * 0.0027f + f11 * 0.75f) : (f5 += 0.0024f + Math.abs(f12) * 0.0017f + f11 * 0.45f));
            if (bl) {
                f5 += 0.0038f + f15 * 0.0026f;
            }
            if (bl2) {
                f5 *= 1.18f;
            }
            this.accelerationProgress += f5 * (bl3 ? 1.08f : 1.34f) * f6;
            float f19 = bl2 ? 0.245f : (bl3 ? 0.136f : 0.176f);
            if (this.accelerationProgress >= f19) {
                this.rotating = true;
            }
        } else {
            f5 = bl ? 0.0128f : 0.0104f;
            this.accelerationProgress -= (f5 += bl3 ? 0.0032f : 0.0016f) * (f12 > -0.08f ? 1.0f : 0.9f);
            float f20 = bl3 ? -0.02f : -0.034f;
            if (this.accelerationProgress <= f20) {
                this.rotating = false;
            }
        }
        if (System.currentTimeMillis() - this.lastNoiseUpdate > this.getNoiseUpdateDelay(bl3, bl2, f6)) {
            f5 = (0.012f + f15 * (bl3 ? 0.022f : (bl2 ? 0.11f : 0.16f))) * (float)ThreadLocalRandom.current().nextDouble(0.64, 1.0);
            f4 = (0.004f + f16 * (bl3 ? 0.008f : (bl2 ? 0.03f : 0.04f))) * (float)ThreadLocalRandom.current().nextDouble(0.6, 1.0);
            this.yawVelocity = f17 * f5 * (ThreadLocalRandom.current().nextBoolean() ? 1.0f : (bl2 ? 0.8f : 0.66f));
            this.pitchVelocity = Math.signum(f8 - SlothRotation.client.player.getPitch()) * f4 * (ThreadLocalRandom.current().nextBoolean() ? 1.0f : (bl2 ? 0.78f : 0.62f));
            this.speedScale = bl3 ? 0.95f : (float)ThreadLocalRandom.current().nextDouble(bl2 ? 1.0 : 1.02, bl2 ? 1.08 : 1.14);
            this.lastNoiseUpdate = System.currentTimeMillis();
        } else {
            this.yawVelocity *= bl3 ? 0.34f : (bl2 ? 0.62f : 0.68f);
            this.pitchVelocity *= bl3 ? 0.28f : (bl2 ? 0.54f : 0.6f);
            this.speedScale += (1.0f - this.speedScale) * 0.18f;
        }
        float f21 = bl3 ? 0.28f : (f5 = bl2 ? 0.4f * f6 : 0.36f);
        f4 = bl3 ? 0.2f : (bl2 ? 0.3f * f6 : 0.26f);
        this.smoothedYaw += MathHelper.wrapDegrees((float)(f7 - this.smoothedYaw)) * Math.min(f5, 1.0f);
        this.smoothedPitch += (f8 - this.smoothedPitch) * Math.min(f4, 1.0f);
        float f22 = MathHelper.clamp((float)this.accelerationProgress, (float)0.0f, (float)(bl2 ? Math.min(0.47f * f6, 1.0f) : 0.34f));
        if (!bl3 && f15 > 0.58f) {
            f22 = Math.min(f22 + (bl2 ? 0.022f * f6 : 0.022f), bl2 ? Math.min(0.5f * f6, 1.0f) : 0.37f);
        }
        if (bl) {
            float f23 = f3 = bl3 ? 0.042f : 0.07f;
            if (bl2) {
                f3 *= f6;
            }
            f22 = Math.min(f22 + f3, bl2 ? Math.min(0.53f * f6, 1.0f) : 0.41f);
        }
        f22 = Math.min(f22 * this.speedScale, bl2 ? Math.min(0.55f * f6, 1.0f) : 0.43f);
        f3 = f12 * (bl3 ? 0.012f : (bl2 ? 0.05f : 0.065f)) + f14 * (bl3 ? 0.009f : (bl2 ? 0.034f : 0.046f));
        float f24 = f14 * (bl3 ? 0.004f : (bl2 ? 0.014f : 0.019f)) + f12 * (bl3 ? 0.003f : (bl2 ? 0.009f : 0.012f));
        float f25 = f17 * f15 * (bl3 ? 0.01f : (bl2 ? 0.12f + f13 * 0.06f : 0.16f + f13 * 0.1f));
        float f26 = bl3 ? (bl2 ? 2.4f : 1.35f) : (bl2 ? 4.4f : 2.2f);
        float f27 = this.smoothedYaw + this.yawVelocity + f3 + f25;
        float f28 = this.smoothedPitch + this.pitchVelocity + f24;
        if (f9 < f26) {
            f27 = f7 + this.yawVelocity * 0.22f + f3 * 0.24f;
            f28 = f8 + this.pitchVelocity * 0.18f + f24 * 0.22f;
        }
        float f29 = MathHelper.wrapDegrees((float)(f27 - SlothRotation.client.player.getYaw()));
        float f30 = f28 - SlothRotation.client.player.getPitch();
        float f31 = bl2 ? 52.0f * f6 : (f2 = (bl ? 33.0f : 24.0f) + f15 * 6.0f);
        float f32 = bl2 ? 17.8f * f6 : (f = (bl ? 12.4f : 9.2f) + f16 * 2.35f);
        if (bl3) {
            f2 *= 0.74f;
            f *= 0.7f;
        }
        f29 = MathHelper.clamp((float)f29, (float)(-f2), (float)f2);
        f30 = MathHelper.clamp((float)f30, (float)(-f), (float)f);
        float f33 = f22 * (Math.abs(f29) > (bl3 ? 2.6f : 7.2f) ? 1.0f : 0.84f);
        float f34 = f22 * (bl ? 0.88f : 0.75f);
        if (bl2) {
            f33 = Math.min(f33 * f6, 1.0f);
            f34 = Math.min(f34 * f6, 1.0f);
        }
        if (!bl3 && f15 > 0.74f) {
            f33 = Math.min(f33 + 0.03f, bl2 ? 0.5f : 0.42f);
        }
        if (f9 < f26) {
            f33 *= 0.64f;
            f34 *= 0.6f;
        }
        float f35 = SlothRotation.client.player.getYaw() + f29 * f33;
        float f36 = SlothRotation.client.player.getPitch() + f30 * f34 * 0.58f;
        float f37 = RotationGcd.calculateValue02();
        if (f37 > 0.0f) {
            f35 = SlothRotation.client.player.getYaw() + (float)Math.round((f35 - SlothRotation.client.player.getYaw()) / f37) * f37;
            f36 = SlothRotation.client.player.getPitch() + (float)Math.round((f36 - SlothRotation.client.player.getPitch()) / f37) * f37;
        }
        f36 = MathHelper.clamp((float)f36, (float)-89.0f, (float)89.0f);
        Rotation rotation2 = new Rotation(f35, f36);
        float f38 = MathHelper.wrapDegrees((float)(SlothRotation.client.gameRenderer.getCamera().getYaw() - this.currentYaw));
        float f39 = SlothRotation.client.gameRenderer.getCamera().getPitch() - this.currentPitch;
        if (SlothRotation.client.options.getPerspective() == Perspective.THIRD_PERSON_FRONT) {
            f38 = MathHelper.wrapDegrees((float)(SlothRotation.client.gameRenderer.getCamera().getYaw() - 180.0f - this.currentYaw));
            f39 = -SlothRotation.client.gameRenderer.getCamera().getPitch() - this.currentPitch;
        }
        float f40 = Math.abs(f38) > 3.0f || Math.abs(f39) > 3.0f ? 0.0f : 360.0f;
        RotationController.getRotationController(rotation2, 360.0f, 360.0f, f40, f40, 0, 1, false);
        this.currentYaw = rotation2.getFloatValue();
        this.currentPitch = rotation2.getFloatValue2();
    }

    @Override
    public Vec3d getAimPoint(LivingEntity livingEntity, AuraSettings auraSettings) {
        if (((Boolean)auraSettings.elytraRotation.getObject()).booleanValue() && SlothRotation.client.player.isGliding() && livingEntity.isGliding()) {
            return this.getAimPoint(livingEntity, auraSettings);
        }
        return WorldUtil01.createVec3d01((Entity)livingEntity);
    }

    public float getElytraSpeedMultiplier(AuraSettings auraSettings, boolean bl, LivingEntity livingEntity) {
        if (!bl || livingEntity == null || !livingEntity.isGliding()) {
            return 1.0f;
        }
        if (!((Boolean)auraSettings.slothElytraAcceleration.getObject()).booleanValue()) {
            return 1.0f;
        }
        return ((Float)auraSettings.slothAccelerationMultiplier.getObject()).floatValue();
    }

    public long getNoiseUpdateDelay(boolean bl, boolean bl2, float f) {
        long l;
        long l2 = bl ? 150L : (l = bl2 ? 90L : 106L);
        if (!bl2 || f <= 1.0f) {
            return l;
        }
        return Math.max(25L, (long)((float)l / f));
    }
}

