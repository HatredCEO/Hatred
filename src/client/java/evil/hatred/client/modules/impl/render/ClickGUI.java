/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package evil.hatred.client.modules.impl.render;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.client.ui.clickgui.ClickGuiFrame;
import evil.hatred.client.ui.deltagui.DeltaClickGuiFrame;
import net.minecraft.client.gui.screen.Screen;

@ModuleRegister(name="Menu", category=Category.RENDER, bind=344)
public class ClickGUI
extends Module {
    private static final ClickGUI instance = new ClickGUI();
    private final ModeSetting type = new ModeSetting("Mode").value("Type 1").values("Type 1", "Type 2");
    private ClickGuiFrame clickGuiFrame;
    private DeltaClickGuiFrame deltaClickGuiFrame;

    private ClickGUI() {
        addSettings(type);
    }

    @Override
    public void onEnable() {
        if (ClickGUI.mc.currentScreen != null) {
            return;
        }
        if (type.is("Type 2")) {
            if (this.deltaClickGuiFrame == null) {
                this.deltaClickGuiFrame = new DeltaClickGuiFrame();
            }
            mc.setScreen(this.deltaClickGuiFrame);
        } else {
            if (this.clickGuiFrame == null) {
                this.clickGuiFrame = new ClickGuiFrame();
            }
            mc.setScreen((Screen)this.clickGuiFrame);
        }
    }

    @Override
    public void onEvent() {
        this.toggle();
    }
    public static ClickGUI getInstance() {
        return instance;
    }
}

