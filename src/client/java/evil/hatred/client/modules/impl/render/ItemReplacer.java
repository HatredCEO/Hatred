package evil.hatred.client.modules.impl.render;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.RunSetting;
import evil.hatred.api.module.setting.StringSetting;
import evil.hatred.client.ui.mainmenu.ItemReplacerScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@ModuleRegister(name = "Item Replacer", category = Category.RENDER)
public class ItemReplacer extends Module {
    private static final String[] MODELS = {
            "Abominable Blade",
            "Abominable Great Saber",
            "Abominable Scythe",
            "Acidic Cleaver",
            "Amethyst Shuriken",
            "Ancient Royal Great Sword",
            "Aquatic Sacred Blade",
            "Arcanethyst",
            "Ashura's Blade",
            "Awakened Lichblade",
            "Blood Edge",
            "Bloody Death",
            "Bramblethorn",
            "Brimstone Claymore",
            "Carian Knight's Sword",
            "Chrono Blade",
            "Corrupted Mythic Blade",
            "Creation Splitter",
            "Crescent Rose",
            "Cyber Katana",
            "Cyber Mantis Blade",
            "Cyber Sword",
            "Cybernetic Chainsaw Blade",
            "Cybernetic Katana",
            "Cybernetic Knife",
            "Dainsleif",
            "Dark Blade",
            "Dark Cleaver",
            "Death Knight's Dagger",
            "Death Knight's Sword",
            "Demigod's Unholy Blade",
            "Demigod's Unholy Halberd",
            "Demon Lord's Great Axe",
            "Demon Lord's Sword",
            "Demonic Blade",
            "Demonic Cleaver",
            "Divine Axe Rhitta",
            "Divine Justice",
            "Divine Punisher",
            "Divine Reaper",
            "Dragon Slaying blade",
            "Edge Of The Astral Plane",
            "Emberblade",
            "Enigma",
            "Epic Sword",
            "Estoc",
            "Fallen God's Spear",
            "Fallen God's Sword",
            "Floral Longsword",
            "Floral Sabre",
            "Forest Guardian's Glaive",
            "Frost Axe",
            "Frost Blade",
            "Frost Scythe",
            "Hearthflame",
            "Hero Sword",
            "Holy Moonlight Sword",
            "Hornet's Needle",
            "Icewhisper",
            "Jade Halberd",
            "Katana",
            "Legendary Sword",
            "Longsword",
            "Magi Scythe",
            "Masamune",
            "Mjolnir",
            "Molten Blade",
            "Molten Sword",
            "Muramasa",
            "Mystical Spellblade",
            "Mythic Blade",
            "Ocean's Rage",
            "Partisan",
            "Pharaoh's Treasure",
            "Pheonix Grace",
            "Plague Longsword",
            "Power Fuse Hammer",
            "Power Fuse Sword",
            "Requiem of the Ninth Abyss",
            "Ribbon Cleaver",
            "Righteous Relic",
            "Rivers Of Blood",
            "Royal Chakram",
            "Royal Rapier",
            "Sabre",
            "Scissor Blade",
            "Sculk Cleaver",
            "Sculk Scythe",
            "Sculk Sword",
            "Sentinel's Will",
            "Silverine Blade",
            "Soul Claws",
            "Soul Collector",
            "Soul Devourer",
            "Soul Edge",
            "Soul Harvester",
            "Soul Stealer",
            "Soulrender",
            "Star's Edge",
            "Steel Sword",
            "Stop Sign",
            "Storm Bringer",
            "Storm's Edge",
            "Sunbreak",
            "Tengen's Blade",
            "Terra Blade",
            "Thousand Demon Daggers",
            "Thunder Bringer",
            "Thunderbrand",
            "True Excalibur",
            "Vampiric Needle",
            "Wakizashi",
            "Watcher Claymore",
            "Watching Warglaive",
            "Waxweaver",
            "Whisperwind",
            "Wickpiercer",
            "Wraith Scythe",
            "Yoru"
    };
    private static final ItemReplacer INSTANCE = new ItemReplacer();

    private final RunSetting openMenu = new RunSetting("Open Menu").value(this::openMenu);
    private final StringSetting targetItem = new StringSetting("Target Item")
            .value("minecraft:diamond_sword")
            .setVisible(() -> false);
    private final ModeSetting model = new ModeSetting("Model")
            .value("Katana")
            .values(MODELS)
            .setVisible(() -> false);

    private ItemReplacer() {
        this.addSettings(openMenu, targetItem, model);
    }

    public ItemStack getRenderStack(ItemStack stack) {
        if (!isEnabled() || stack.isEmpty() || !isTargetItem(stack.getItem())) {
            return stack;
        }

        ItemStack copy = stack.copy();
        applyModel(copy);
        return copy;
    }

    @Override
    public void onEvent() {
    }

    public static ItemReplacer getInstance() {
        return INSTANCE;
    }

    public List<String> getAvailableModels() {
        return Arrays.asList(MODELS);
    }

    public String getSelectedModel() {
        return model.getValue();
    }

    public void setSelectedModel(String value) {
        if (value != null && getAvailableModels().contains(value)) {
            model.setValue(value);
        }
    }

    public String getTargetItemId() {
        List<String> ids = getTargetItemIds();
        return ids.isEmpty() ? "" : ids.getFirst();
    }

    public List<String> getTargetItemIds() {
        return parseTargetItems();
    }

    public boolean hasTargetItem(String value) {
        String normalized = normalizeItemId(value);
        return normalized != null && parseTargetItems().contains(normalized);
    }

    public void setTargetItemId(String value) {
        String normalized = normalizeItemId(value);
        if (normalized != null) {
            targetItem.setValue(normalized);
        }
    }

    public void toggleTargetItemId(String value) {
        String normalized = normalizeItemId(value);
        if (normalized == null) {
            return;
        }

        Set<String> ids = new LinkedHashSet<>(parseTargetItems());
        if (!ids.add(normalized)) {
            ids.remove(normalized);
        }
        targetItem.setValue(String.join(",", ids));
    }

    public ItemStack createPreviewStack(Item item, String modelName) {
        ItemStack stack = new ItemStack(item);
        applyModel(stack, modelName);
        return stack;
    }

    private void openMenu() {
        Screen parent = mc.currentScreen;
        mc.setScreen(new ItemReplacerScreen(parent));
    }

    private void applyModel(ItemStack stack) {
        applyModel(stack, model.getValue());
    }

    private void applyModel(ItemStack stack, String modelName) {
        stack.set(DataComponentTypes.CUSTOM_MODEL_DATA, new CustomModelDataComponent(
                List.of(),
                List.of(),
                List.of(modelName),
                List.of()
        ));
    }

    private boolean isTargetItem(Item item) {
        Identifier id = Registries.ITEM.getId(item);
        return id != null && parseTargetItems().contains(id.toString());
    }

    private List<String> parseTargetItems() {
        String value = targetItem.getValue();
        if (value == null || value.isBlank()) {
            return List.of();
        }

        Set<String> ids = new LinkedHashSet<>();
        for (String raw : value.split(",")) {
            String normalized = normalizeItemId(raw.strip());
            if (normalized != null) {
                ids.add(normalized);
            }
        }
        return List.copyOf(ids);
    }

    private String normalizeItemId(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String normalized = value.contains(":") ? value : "minecraft:" + value;
        Identifier id = Identifier.tryParse(normalized);
        return id == null ? null : id.toString();
    }
}
