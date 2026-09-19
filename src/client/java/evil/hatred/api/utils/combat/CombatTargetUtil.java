package evil.hatred.api.utils.combat;

import evil.hatred.api.system.configs.FriendManager;
import evil.hatred.api.system.interfaces.QuickImports;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MaceItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public final class CombatTargetUtil implements QuickImports {
    public static boolean isWeapon(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        return item instanceof SwordItem || item instanceof AxeItem || item instanceof MaceItem || item instanceof TridentItem;
    }

    public static boolean hasArmor(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        for (ItemStack stack : entity.getArmorItems()) {
            if (!stack.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public static boolean isFriend(Entity entity) {
        return entity instanceof PlayerEntity player && FriendManager.getInstance().contains(player.getName().getString());
    }

    public static boolean matchesType(LivingEntity entity, boolean players, boolean mobs, boolean animals) {
        if (entity instanceof PlayerEntity) {
            return players;
        }
        if (entity instanceof AnimalEntity) {
            return animals;
        }
        if (entity instanceof MobEntity) {
            return mobs;
        }
        return !players && !mobs && !animals;
    }

    public static boolean canSee(Vec3d from, Vec3d to, Entity source) {
        if (mc.world == null) {
            return false;
        }
        return mc.world.raycast(new RaycastContext(from, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, source)).getType() == net.minecraft.util.hit.HitResult.Type.MISS;
    }

    public static Vec3d getAimPoint(LivingEntity entity, float heightFactor, double offsetX, double offsetY, double offsetZ) {
        Box box = entity.getBoundingBox();
        double x = MathHelper.clamp(entity.getX() + offsetX, box.minX, box.maxX);
        double y = MathHelper.clamp(box.minY + entity.getHeight() * heightFactor + offsetY, box.minY + 0.05, box.maxY - 0.05);
        double z = MathHelper.clamp(entity.getZ() + offsetZ, box.minZ, box.maxZ);
        return new Vec3d(x, y, z);
    }

    public static Vec3d clampToBox(Vec3d point, Box box) {
        return new Vec3d(
            MathHelper.clamp(point.x, box.minX, box.maxX),
            MathHelper.clamp(point.y, box.minY, box.maxY),
            MathHelper.clamp(point.z, box.minZ, box.maxZ)
        );
    }

    private CombatTargetUtil() {
        throw new UnsupportedOperationException("Utility");
    }
}
