/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.minecraft.UserApiService
 *  com.mojang.authlib.minecraft.UserApiService$UserProperties
 *  com.mojang.authlib.yggdrasil.ProfileResult
 *  com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService
 *  net.minecraft.class_310
 *  net.minecraft.class_320
 *  net.minecraft.class_5520
 *  net.minecraft.class_6628
 *  net.minecraft.class_7574
 *  net.minecraft.class_7853
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Mutable
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package ru.vidtu.ias.mixins;

import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_310;
import net.minecraft.class_320;
import net.minecraft.class_5520;
import net.minecraft.class_6628;
import net.minecraft.class_7574;
import net.minecraft.class_7853;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={class_310.class})
public interface MinecraftAccessor {
    @Accessor(value="user")
    @Mutable
    public void ias$user(class_320 var1);

    @Accessor(value="profileFuture")
    @Mutable
    public void ias$profileFuture(CompletableFuture<ProfileResult> var1);

    @Accessor(value="authenticationService")
    public YggdrasilAuthenticationService ias$authenticationService();

    @Accessor(value="userApiService")
    @Mutable
    public void ias$userApiService(UserApiService var1);

    @Accessor(value="userPropertiesFuture")
    @Mutable
    public void ias$userPropertiesFuture(CompletableFuture<UserApiService.UserProperties> var1);

    @Accessor(value="playerSocialManager")
    @Mutable
    public void ias$playerSocialManager(class_5520 var1);

    @Accessor(value="telemetryManager")
    @Mutable
    public void ias$telemetryManager(class_6628 var1);

    @Accessor(value="profileKeyPairManager")
    @Mutable
    public void ias$profileKeyPairManager(class_7853 var1);

    @Accessor(value="reportingContext")
    @Mutable
    public void ias$reportingContext(class_7574 var1);
}

