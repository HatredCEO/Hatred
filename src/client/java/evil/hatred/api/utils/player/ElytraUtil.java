package evil.hatred.api.utils.player;

import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.other.NetworkUtil;
import evil.hatred.api.utils.other.SlownessManager;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.consume.UseAction;
import net.minecraft.util.Hand;
import net.minecraft.util.PlayerInput;

public final class ElytraUtil implements QuickImports {
    private ElytraUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static void swapWithBypassGrim(Runnable runnable) {
        if (mc.player == null || mc.getNetworkHandler() == null || runnable == null) {
            return;
        }

        try {
            stopMovementForSwap();
            runnable.run();
            NetworkUtil.sendSilentPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
            restoreMovementAfterSwap();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public static void swapWithBypassPolar(Runnable runnable) {
        swapWithBypassPolar(runnable, 100L);
    }

    public static void swapWithBypassPolar(Runnable runnable, long duration) {
        if (mc.player == null || mc.getNetworkHandler() == null || runnable == null) {
            return;
        }

        try {
            SlownessManager.applySlowness(duration, () -> {
                if (mc.player == null) {
                    return;
                }
                if (mc.player.isUsingItem()) {
                    mc.interactionManager.stopUsingItem(mc.player);
                }
                runnable.run();
                NetworkUtil.sendSilentPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
            });
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public static void swapAndUseHvH(Item item) {
        if (mc.player == null || mc.interactionManager == null || item == null) {
            return;
        }
        if (mc.player.getItemCooldownManager().isCoolingDown(item.getDefaultStack())) {
            return;
        }

        int slot = searchItem(item, 9, 36);
        int slotHotbar = searchItem(item, 0, 9);
        int previousSlot = mc.player.getInventory().selectedSlot;

        if (mc.player.getMainHandStack().isOf(item)) {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            return;
        }

        if (mc.player.getOffHandStack().isOf(item)) {
            mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND);
            return;
        }

        if (slotHotbar != -1) {
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slotHotbar));
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(previousSlot));
            return;
        }

        if (slot == -1) {
            return;
        }

        int slotCorrectable = findCorrectableHotbarSlot();
        if (slotCorrectable == -1) {
            slotCorrectable = 8;
        }

        int syncId = mc.player.currentScreenHandler.syncId;
        stopMovementForSwap();
        mc.interactionManager.clickSlot(syncId, slot, slotCorrectable, SlotActionType.SWAP, mc.player);
        NetworkUtil.sendSilentPacket(new CloseHandledScreenC2SPacket(syncId));
        mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slotCorrectable));
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(previousSlot));

        if (findCorrectableHotbarSlot() != -1) {
            mc.interactionManager.clickSlot(syncId, slot, slotCorrectable, SlotActionType.SWAP, mc.player);
            NetworkUtil.sendSilentPacket(new CloseHandledScreenC2SPacket(syncId));
        }

        restoreMovementAfterSwap();
    }

    public static void swapAndUseLegit(Item item) {
        if (mc.player == null || mc.interactionManager == null || item == null) {
            return;
        }
        if (mc.player.getItemCooldownManager().isCoolingDown(item.getDefaultStack())) {
            return;
        }

        int slot = searchItem(item, 9, 36);
        int slotHotbar = searchItem(item, 0, 9);
        int previousSlot = mc.player.getInventory().selectedSlot;

        if (mc.player.getMainHandStack().isOf(item)) {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            return;
        }

        if (mc.player.getOffHandStack().isOf(item)) {
            mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND);
            return;
        }

        if (slotHotbar != -1) {
            mc.player.getInventory().selectedSlot = slotHotbar;
            mc.interactionManager.syncSelectedSlot();
            mc.interactionManager.sendSequencedPacket(mc.world, sequence ->
                    new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, sequence, mc.player.getYaw(), mc.player.getPitch()));
            mc.player.getInventory().selectedSlot = previousSlot;
            mc.interactionManager.syncSelectedSlot();
            return;
        }

        if (slot == -1) {
            return;
        }

        int slotCorrectable = findCorrectableHotbarSlot();
        boolean revertSwap = slotCorrectable != -1;
        int targetHotbarSlot = revertSwap ? slotCorrectable : 8;
        int syncId = mc.player.currentScreenHandler.syncId;

        stopMovementForSwap();
        mc.interactionManager.clickSlot(syncId, slot, targetHotbarSlot, SlotActionType.SWAP, mc.player);
        NetworkUtil.sendSilentPacket(new CloseHandledScreenC2SPacket(syncId));
        mc.player.getInventory().selectedSlot = targetHotbarSlot;
        mc.interactionManager.syncSelectedSlot();
        mc.interactionManager.sendSequencedPacket(mc.world, sequence ->
                new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, sequence, mc.player.getYaw(), mc.player.getPitch()));
        mc.player.getInventory().selectedSlot = previousSlot;
        mc.interactionManager.syncSelectedSlot();

        if (revertSwap) {
            mc.interactionManager.clickSlot(syncId, slot, targetHotbarSlot, SlotActionType.SWAP, mc.player);
            NetworkUtil.sendSilentPacket(new CloseHandledScreenC2SPacket(syncId));
        }

        restoreMovementAfterSwap();
    }

    public static int findBestElytraSlot() {
        if (mc.player == null || mc.world == null) {
            return -1;
        }

        int bestSlot = -1;
        double bestScore = -1.0;

        RegistryEntry<Enchantment> protection = mc.world.getRegistryManager()
                .getOptional(RegistryKeys.ENCHANTMENT).orElseThrow()
                .getEntry(Enchantments.PROTECTION.getValue()).orElse(null);
        RegistryEntry<Enchantment> unbreaking = mc.world.getRegistryManager()
                .getOptional(RegistryKeys.ENCHANTMENT).orElseThrow()
                .getEntry(Enchantments.UNBREAKING.getValue()).orElse(null);
        RegistryEntry<Enchantment> mending = mc.world.getRegistryManager()
                .getOptional(RegistryKeys.ENCHANTMENT).orElseThrow()
                .getEntry(Enchantments.MENDING.getValue()).orElse(null);

        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = mc.player.getInventory().getStack(slot);
            if (!stack.isOf(Items.ELYTRA)) {
                continue;
            }

            int protectionLevel = protection != null ? EnchantmentHelper.getLevel(protection, stack) : 0;
            int unbreakingLevel = unbreaking != null ? EnchantmentHelper.getLevel(unbreaking, stack) : 0;
            int mendingLevel = mending != null ? EnchantmentHelper.getLevel(mending, stack) : 0;

            int maxDurability = stack.getMaxDamage();
            int currentDamage = stack.getDamage();
            double durabilityRatio = maxDurability > 0 ? (maxDurability - currentDamage) / (double) maxDurability : 0.0;

            double score = protectionLevel * 100
                    + unbreakingLevel * 10
                    + mendingLevel
                    + durabilityRatio * 10;

            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }

        return bestSlot;
    }

    public static int findBestChestplateSlot() {
        if (mc.player == null || mc.world == null) {
            return -1;
        }

        int bestSlot = -1;
        double bestScore = -1.0;

        RegistryEntry<Enchantment> protection = mc.world.getRegistryManager()
                .getOptional(RegistryKeys.ENCHANTMENT).orElseThrow()
                .getEntry(Enchantments.PROTECTION.getValue()).orElse(null);
        RegistryEntry<Enchantment> unbreaking = mc.world.getRegistryManager()
                .getOptional(RegistryKeys.ENCHANTMENT).orElseThrow()
                .getEntry(Enchantments.UNBREAKING.getValue()).orElse(null);
        RegistryEntry<Enchantment> mending = mc.world.getRegistryManager()
                .getOptional(RegistryKeys.ENCHANTMENT).orElseThrow()
                .getEntry(Enchantments.MENDING.getValue()).orElse(null);

        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = mc.player.getInventory().getStack(slot);
            if (!(stack.getItem() instanceof ArmorItem armor)) {
                continue;
            }

            int armorTypePriority = getChestplatePriority(armor);
            if (armorTypePriority <= 0) {
                continue;
            }

            int protectionLevel = protection != null ? EnchantmentHelper.getLevel(protection, stack) : 0;
            int unbreakingLevel = unbreaking != null ? EnchantmentHelper.getLevel(unbreaking, stack) : 0;
            int mendingLevel = mending != null ? EnchantmentHelper.getLevel(mending, stack) : 0;

            int maxDurability = stack.getMaxDamage();
            int currentDamage = stack.getDamage();
            double durabilityRatio = maxDurability > 0 ? (maxDurability - currentDamage) / (double) maxDurability : 0.0;

            double score = armorTypePriority * 10000
                    + protectionLevel * 100
                    + unbreakingLevel * 10
                    + mendingLevel
                    + durabilityRatio * 10;

            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }

        return bestSlot;
    }

    private static int searchItem(Item item, int start, int end) {
        if (mc.player == null) {
            return -1;
        }

        int from = Math.max(0, start);
        int to = Math.min(36, end);
        for (int i = from; i < to; i++) {
            if (mc.player.getInventory().getStack(i).isOf(item)) {
                return i;
            }
        }
        return -1;
    }

    private static int findCorrectableHotbarSlot() {
        for (int slot = 0; slot < 8; slot++) {
            ItemStack stack = mc.player.getInventory().getStack(slot);
            if (stack.isEmpty() || stack.getUseAction() == UseAction.NONE) {
                return slot;
            }
        }
        return -1;
    }

    private static void stopMovementForSwap() {
        mc.getNetworkHandler().sendPacket(new PlayerInputC2SPacket(new PlayerInput(false, false, false, false, false, false, false)));
        if (mc.player.isSprinting()) {
            mc.player.setSprinting(false);
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
        }
    }

    private static void restoreMovementAfterSwap() {
        mc.getNetworkHandler().sendPacket(new PlayerInputC2SPacket(mc.player.input.playerInput));
    }

    private static int getChestplatePriority(Item item) {
        if (item == Items.NETHERITE_CHESTPLATE) {
            return 6;
        }
        if (item == Items.DIAMOND_CHESTPLATE) {
            return 5;
        }
        if (item == Items.IRON_CHESTPLATE) {
            return 4;
        }
        if (item == Items.CHAINMAIL_CHESTPLATE) {
            return 3;
        }
        if (item == Items.GOLDEN_CHESTPLATE) {
            return 2;
        }
        if (item == Items.LEATHER_CHESTPLATE) {
            return 1;
        }
        return 0;
    }
}
