/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.util.Hand
 *  net.minecraft.util.math.Vec3d
 */
package evil.hatred.api.utils.combat;

import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.other.SlownessManager;
import evil.hatred.api.utils.player.InventoryUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public class ShieldBreakManager
implements QuickImports {
    public boolean shouldBreakShield(PlayerEntity entity) {
        if (entity.isBlocking() && this.isLookingAtMe(entity)) {
            boolean slowness = SlownessManager.isEnabled();
            int invSlot = InventoryUtil.findAxeInInventory(false);
            int hotBarSlot = InventoryUtil.findAxeInInventory(true);
            if (hotBarSlot == -1 && invSlot != -1) {
                if (!slowness) {
                    return this.shieldBreakAction("Inventory", hotBarSlot, invSlot, entity);
                }
                SlownessManager.applySlowness(10L, () -> this.shieldBreakAction("Inventory", hotBarSlot, invSlot, entity));
                return true;
            }
            if (hotBarSlot != -1) {
                if (!slowness) {
                    this.shieldBreakAction("Hotbar", hotBarSlot, invSlot, entity);
                } else {
                    SlownessManager.applySlowness(150L, () -> this.shieldBreakAction("Hotbar", hotBarSlot, invSlot, entity));
                    return true;
                }
            }
        }
        return false;
    }

    private boolean shieldBreakAction(String action, int hotBarSlot, int invSlot, PlayerEntity entity) {
        int prevSlot = ShieldBreakManager.mc.player.getInventory().selectedSlot;
        switch (action) {
            case "Hotbar": {
                InventoryUtil.swapToSlot(hotBarSlot);
                ShieldBreakManager.mc.interactionManager.attackEntity((PlayerEntity)ShieldBreakManager.mc.player, (Entity)entity);
                ShieldBreakManager.mc.player.swingHand(Hand.MAIN_HAND);
                InventoryUtil.swapToSlot(prevSlot);
                return true;
            }
            case "Inventory": {
                int bestSlot = InventoryUtil.findBestSlotInHotBar();
                InventoryUtil.swapSlots(invSlot, bestSlot);
                InventoryUtil.swapToSlot(bestSlot);
                ShieldBreakManager.mc.interactionManager.attackEntity((PlayerEntity)ShieldBreakManager.mc.player, (Entity)entity);
                ShieldBreakManager.mc.player.swingHand(Hand.MAIN_HAND);
                InventoryUtil.swapSlots(invSlot, bestSlot);
                InventoryUtil.swapToSlot(prevSlot);
                return true;
            }
        }
        return false;
    }

    private boolean isLookingAtMe(PlayerEntity target) {
        Vec3d dirToMe;
        if (ShieldBreakManager.mc.player == null) {
            return false;
        }
        Vec3d lookVec = target.getRotationVec(1.0f).normalize();
        double dot = lookVec.dotProduct(dirToMe = ShieldBreakManager.mc.player.getEyePos().subtract(target.getEyePos()).normalize());
        double angle = Math.toDegrees(Math.acos(dot));
        return angle < 100.0;
    }
}

