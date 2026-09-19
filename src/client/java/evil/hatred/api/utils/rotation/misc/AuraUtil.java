/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.util.math.Vec3d
 */
package evil.hatred.api.utils.rotation.misc;

import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.math.MathUtil;
import evil.hatred.api.utils.math.TimerUtil;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.client.modules.impl.combat.KillAura;
import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class AuraUtil
implements QuickImports {
    private static Vec3d dvdPoint = Vec3d.ZERO;
    private static Vec3d dvdMotion = Vec3d.ZERO;
    private static float hitCount = 0.0f;
    private static TimerUtil attackTimer = new TimerUtil();

    public static void onAttack(String mode) {
        switch (mode) {
            case "Spooky Time": {
                float hits = 0.3f;
                hitCount += hits;
                if (!(hitCount >= hits * 2.0f)) break;
                hitCount = -hits;
                break;
            }
            case "Lony Grief": {
                attackTimer.reset();
                break;
            }
            default: {
                hitCount += 1.0f;
                if (!(hitCount >= 3.0f)) break;
                hitCount = 0.0f;
            }
        }
    }

    public static Vec3d getAimpoint(LivingEntity entity, String mode) {
        switch (mode) {
            case "Holy World": {
                return AuraUtil.getDvDPoint((Entity)entity);
            }
            case "Spooky Time": {
                return AuraUtil.getSpookyTimePoint((Entity)entity);
            }
            case "Lony Grief": {
                return AuraUtil.getDistanceBasedPoint((Entity)entity);
            }
            case "Fun Time": {
                return AuraUtil.getDistanceBasedPoint((Entity)entity);
            }
        }
        return RotationUtil.getSpot((Entity)entity);
    }

    public static Vec3d getBestVector(Entity entity, float jitterOnBoxValue) {
        double yExpand = MathHelper.clamp((float)(AuraUtil.mc.player.getEyeHeight(AuraUtil.mc.player.getPose()) - entity.getEyeHeight(entity.getPose())), (float)(entity.getHeight() / 2.0f), (float)entity.getHeight()) / (AuraUtil.mc.player.isGliding() ? 10.0f : (!AuraUtil.mc.options.jumpKey.isPressed() && AuraUtil.mc.player.isOnGround() ? (entity.isSneaking() ? 0.8f : 0.6f) : 1.0f));
        Vec3d finalVector = entity.getPos().add(0.0, yExpand, 0.0);
        return finalVector.add((double)jitterOnBoxValue, (double)(jitterOnBoxValue / 2.0f), (double)jitterOnBoxValue);
    }

    public static Vec3d getSpookyTimePoint(Entity entity) {
        float safe = 0.06f;
        float horValue = entity.getWidth() / 2.0f * hitCount;
        float verValue = entity.getHeight() / 4.0f * (hitCount + 1.0f);
        Box box = entity.getBoundingBox();
        Vec3d best = AuraUtil.getBestVector(entity, 0.0f);
        Vec3d point = new Vec3d(MathHelper.clamp((double)(best.x - (double)horValue), (double)(box.minX + (double)safe), (double)(box.maxX - (double)safe)), MathHelper.clamp((double)(best.y - (double)verValue), (double)(box.minY + (double)safe), (double)(box.maxY - (double)safe)), MathHelper.clamp((double)(best.z + (double)horValue), (double)(box.minZ + (double)safe), (double)(box.maxZ - (double)safe)));
        return point;
    }

    public static Vec3d getDistanceBasedPoint(Entity entity) {
        Vec3d eye = AuraUtil.mc.player.getEyePos();
        Box box = entity.getBoundingBox();
        float attackDistance = KillAura.getInstance().getAttackDistance() + KillAura.getInstance().getPreDistance();
        float distanceFactor = (float)(AuraUtil.mc.player.getPos().distanceTo(entity.getPos()) / (double)attackDistance);
        float minY = (float)(box.maxY - box.minY);
        float clampedY = (float)Math.max(box.minY + (double)(minY * distanceFactor), box.minY + (double)(minY * 0.3f));
        float safePoint = entity.getWidth() * 0.4f;
        Vec3d basePoint = new Vec3d(MathHelper.clamp((double)eye.x, (double)(box.minX + (double)safePoint), (double)(box.maxX - (double)safePoint)), MathHelper.clamp((double)eye.y, (double)box.minY, (double)clampedY), MathHelper.clamp((double)eye.z, (double)(box.minZ + (double)safePoint), (double)(box.maxZ - (double)safePoint)));
        return basePoint;
    }

    public static Vec3d getDvDPoint(Entity entity) {
        float minMotionXZ = 0.003f;
        float maxMotionXZ = 0.04f;
        float minMotionY = 0.001f;
        float maxMotionY = 0.03f;
        double lengthX = entity.getBoundingBox().getLengthX();
        double lengthY = entity.getBoundingBox().getLengthY() * (double)0.8f;
        double lengthZ = entity.getBoundingBox().getLengthZ();
        if (dvdMotion.equals((Object)Vec3d.ZERO)) {
            dvdMotion = new Vec3d((double)MathUtil.randomInRange(-0.05f, 0.05f), (double)MathUtil.randomInRange(-0.05f, 0.05f), (double)MathUtil.randomInRange(-0.05f, 0.05f));
        }
        dvdPoint = dvdPoint.add(dvdMotion);
        if (AuraUtil.dvdPoint.x >= (lengthX - 0.05) / 2.0) {
            dvdMotion = new Vec3d((double)(-MathUtil.randomInRange(minMotionXZ, maxMotionXZ)), dvdMotion.getY(), dvdMotion.getZ());
        }
        if (AuraUtil.dvdPoint.y >= lengthY) {
            dvdMotion = new Vec3d(dvdMotion.getX(), (double)(-MathUtil.randomInRange(minMotionY, maxMotionY)), dvdMotion.getZ());
        }
        if (AuraUtil.dvdPoint.z >= (lengthZ - 0.05) / 2.0) {
            dvdMotion = new Vec3d(dvdMotion.getX(), dvdMotion.getY(), (double)(-MathUtil.randomInRange(minMotionXZ, maxMotionXZ)));
        }
        if (AuraUtil.dvdPoint.x <= -(lengthX - 0.05) / 2.0) {
            dvdMotion = new Vec3d((double)MathUtil.randomInRange(minMotionXZ, 0.03f), dvdMotion.getY(), dvdMotion.getZ());
        }
        if (AuraUtil.dvdPoint.y <= 0.05) {
            dvdMotion = new Vec3d(dvdMotion.getX(), (double)MathUtil.randomInRange(minMotionY, maxMotionY), dvdMotion.getZ());
        }
        if (AuraUtil.dvdPoint.z <= -(lengthZ - 0.05) / 2.0) {
            dvdMotion = new Vec3d(dvdMotion.getX(), dvdMotion.getY(), (double)MathUtil.randomInRange(minMotionXZ, maxMotionXZ));
        }
        dvdPoint.add((double)MathUtil.randomInRange(-0.03f, 0.03f), 0.0, (double)MathUtil.randomInRange(-0.03f, 0.03f));
        Vec3d dvdPointed = entity.getPos().add(dvdPoint);
        Box box = entity.getBoundingBox();
        return new Vec3d(MathHelper.clamp((double)dvdPointed.x, (double)box.minX, (double)box.maxX), MathHelper.clamp((double)dvdPointed.y, (double)box.minY, (double)box.maxY), MathHelper.clamp((double)dvdPointed.z, (double)box.minZ, (double)box.maxZ));
    }

    @Generated
    private AuraUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}


