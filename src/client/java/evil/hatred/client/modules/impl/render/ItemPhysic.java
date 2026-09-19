package evil.hatred.client.modules.impl.render;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;

@ModuleRegister(name = "Item Physic", category = Category.RENDER, description = "Добавляет физику предметам, лежащим на земле")
public final class ItemPhysic extends Module {
    private static final ItemPhysic INSTANCE = new ItemPhysic();

    private final BooleanSetting smallItems = new BooleanSetting("Small Items").value(false);

    private ItemPhysic() {
        addSettings(smallItems);
    }

    @Override
    public void onEvent() {
    }

    public boolean smallItems() {
        return smallItems.getValue();
    }

    public static ItemPhysic getInstance() {
        return INSTANCE;
    }
}
