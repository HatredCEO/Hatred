/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
 *  net.fabricmc.fabric.api.client.screen.v1.Screens
 *  net.fabricmc.loader.api.FabricLoader
 *  net.fabricmc.loader.api.ModContainer
 *  net.fabricmc.loader.api.Version
 *  net.fabricmc.loader.api.metadata.ModMetadata
 *  net.minecraft.class_327
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 *  net.minecraft.class_500
 */
package ru.vidtu.ias;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.minecraft.class_327;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_500;
import ru.vidtu.ias.IAS;
import ru.vidtu.ias.IASMinecraft;

public final class IASFabric
implements ClientModInitializer {
    public void onInitializeClient() {
        String modVersion = FabricLoader.getInstance().getModContainer("ias").map(ModContainer::getMetadata).map(ModMetadata::getVersion).map(Version::getFriendlyString).orElse("UNKNOWN");
        String loaderVersion = FabricLoader.getInstance().getModContainer("fabricloader").map(ModContainer::getMetadata).map(ModMetadata::getVersion).map(Version::getFriendlyString).orElse("UNKNOWN");
        IASMinecraft.init(FabricLoader.getInstance().getGameDir(), FabricLoader.getInstance().getConfigDir(), "Fabric", modVersion, loaderVersion);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> IAS.close());
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            IASMinecraft.onInit(client, screen, Screens.getButtons((class_437)screen)::add);
            if (screen instanceof class_442 || screen instanceof class_500) {
                class_327 font = client.field_1772;
                ScreenEvents.afterRender((class_437)screen).register((scr, graphics, mouseX, mouseY, delta) -> IASMinecraft.onDraw(scr, font, graphics));
            }
        });
    }
}

