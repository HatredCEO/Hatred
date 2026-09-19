/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package evil.hatred.mixins.client;

import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.yggdrasil.ProfileResult;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.SocialInteractionsManager;
import net.minecraft.client.session.ProfileKeys;
import net.minecraft.client.session.Session;
import net.minecraft.client.session.report.AbuseReportContext;
import net.minecraft.client.session.telemetry.TelemetryManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.concurrent.CompletableFuture;

@Mixin(value={MinecraftClient.class})
public interface IMinecraftClientAccessor {
    @Accessor(value="itemUseCooldown")
    public int hatred$getItemUseCooldown();

    @Accessor(value="itemUseCooldown")
    public void hatred$setItemUseCooldown(int var1);

    @Mutable
    @Accessor("session")
    void hatred$setSession(Session session);

    @Mutable
    @Accessor("gameProfileFuture")
    void hatred$setGameProfileFuture(CompletableFuture<ProfileResult> future);

    @Mutable
    @Accessor("userApiService")
    void hatred$setUserApiService(UserApiService service);

    @Mutable
    @Accessor("userPropertiesFuture")
    void hatred$setUserPropertiesFuture(
            CompletableFuture<UserApiService.UserProperties> future
    );

    @Mutable
    @Accessor("socialInteractionsManager")
    void hatred$setSocialInteractionsManager(SocialInteractionsManager manager);

    @Mutable
    @Accessor("telemetryManager")
    void hatred$setTelemetryManager(TelemetryManager manager);

    @Mutable
    @Accessor("profileKeys")
    void hatred$setProfileKeys(ProfileKeys profileKeys);

    @Accessor("abuseReportContext")
    void hatred$setAbuseReportContext(AbuseReportContext context);
}
