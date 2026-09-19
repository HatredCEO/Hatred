/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.decoration.ArmorStandEntity
 *  net.minecraft.entity.mob.MobEntity
 *  net.minecraft.entity.passive.AnimalEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.util.math.Vec3d
 */
package evil.hatred.api.utils.combat;

import evil.hatred.api.system.configs.FriendManager;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.rotation.RotationUtil;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class TargetManager
implements QuickImports {
    private LivingEntity currentTarget;
    private Stream<LivingEntity> potentialTargets;

    public void lockTarget(LivingEntity target) {
        if (this.currentTarget == null) {
            this.currentTarget = target;
        }
    }

    public void releaseTarget() {
        this.currentTarget = null;
    }

    public void validateTarget(Predicate<LivingEntity> predicate) {
        this.findFirstMatch(predicate).ifPresent(this::lockTarget);
        if (this.currentTarget != null && !predicate.test(this.currentTarget)) {
            this.releaseTarget();
        }
    }

    public void searchTargets(Iterable<Entity> entities, float maxDistance) {
        if (this.isTargetOutOfRange(maxDistance)) {
            this.releaseTarget();
        }
        this.potentialTargets = this.createStreamFromEntities(entities, maxDistance);
    }

    private boolean isTargetOutOfRange(float maxDistance) {
        return this.currentTarget != null && RotationUtil.getSpot((Entity)this.currentTarget).distanceTo(TargetManager.mc.player.getEyePos()) > (double)maxDistance;
    }

    private Stream<LivingEntity> createStreamFromEntities(Iterable<Entity> entities, float maxDistance) {
        return StreamSupport.stream(entities.spliterator(), false).filter(LivingEntity.class::isInstance).map(LivingEntity.class::cast).filter(it -> {
            Vec3d spot = RotationUtil.getSpot((Entity)it);
            return TargetManager.mc.player.getEyePos().distanceTo(spot) <= (double)maxDistance;
        }).sorted(Comparator.comparingDouble(it -> {
            Vec3d spot = RotationUtil.getSpot((Entity)it);
            return TargetManager.mc.player.getEyePos().distanceTo(spot);
        }));
    }

    private Optional<LivingEntity> findFirstMatch(Predicate<LivingEntity> predicate) {
        return this.potentialTargets != null ? this.potentialTargets.filter(predicate).findFirst() : Optional.empty();
    }

    @Generated
    public LivingEntity getCurrentTarget() {
        return this.currentTarget;
    }

    public static class EntityFilter
    implements QuickImports {
        public List<String> targetSettings;
        public boolean needFriends = false;

        public EntityFilter(List<String> targetSettings) {
            this.targetSettings = targetSettings;
        }

        public boolean isValid(LivingEntity entity) {
            if (this.isLocalPlayer(entity)) {
                return false;
            }
            if (this.isInvalidHealth(entity)) {
                return false;
            }
            if (this.isBotPlayer(entity)) {
                return false;
            }
            return this.isValidEntityType(entity);
        }

        private boolean isLocalPlayer(LivingEntity entity) {
            return entity == EntityFilter.mc.player;
        }

        private boolean isInvalidHealth(LivingEntity entity) {
            return !entity.isAlive() || entity.getHealth() <= 0.0f;
        }

        private boolean isBotPlayer(LivingEntity entity) {
            return entity == EntityFilter.mc.player.getControllingVehicle();
        }

        private boolean isValidEntityType(LivingEntity entity) {
            if (entity instanceof PlayerEntity) {
                PlayerEntity player = (PlayerEntity)entity;
                if (FriendManager.getInstance().contains(player.getName().getString()) && !this.needFriends) {
                    return false;
                }
                return this.targetSettings.contains("Players");
            }
            if (entity instanceof AnimalEntity) {
                return this.targetSettings.contains("Animals");
            }
            if (entity instanceof MobEntity) {
                return this.targetSettings.contains("Mobs");
            }
            return !(entity instanceof ArmorStandEntity);
        }
    }
}

