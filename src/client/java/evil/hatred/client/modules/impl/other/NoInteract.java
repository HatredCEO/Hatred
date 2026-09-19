package evil.hatred.client.modules.impl.other;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.client.modules.impl.combat.KillAura;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.FurnaceMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;

@ModuleRegister(name = "No Interact", category = Category.OTHER, description = "Блокирует случайное взаимодействие с контейнерами и блоками")
public class NoInteract extends Module {
    private static final NoInteract INSTANCE = new NoInteract();

    private final BooleanSetting onlyAura = new BooleanSetting("Only Aura").value(true);

    private NoInteract() {
        this.addSettings(this.onlyAura);
    }

    public boolean shouldCancelBlockInteraction(Block block) {
        return this.shouldCancelInteraction()
                && (block == Blocks.CHEST
                || block == Blocks.TRAPPED_CHEST
                || block == Blocks.FURNACE
                || block == Blocks.ANVIL
                || block == Blocks.CRAFTING_TABLE
                || block == Blocks.HOPPER
                || block == Blocks.JUKEBOX
                || block == Blocks.NOTE_BLOCK
                || block == Blocks.ENDER_CHEST
                || block == Blocks.DISPENSER
                || block == Blocks.DROPPER
                || block instanceof ShulkerBoxBlock
                || block instanceof FenceBlock
                || block instanceof FenceGateBlock
                || block instanceof TrapdoorBlock);
    }

    public boolean shouldCancelEntityInteraction(Entity entity) {
        return this.shouldCancelInteraction()
                && (entity instanceof MinecartEntity || entity instanceof FurnaceMinecartEntity);
    }

    private boolean shouldCancelInteraction() {
        return this.isEnabled() && (!this.onlyAura.getValue() || KillAura.getInstance().isEnabled());
    }

    @Override
    public void onEvent() {
    }

    public static NoInteract getInstance() {
        return INSTANCE;
    }
}
