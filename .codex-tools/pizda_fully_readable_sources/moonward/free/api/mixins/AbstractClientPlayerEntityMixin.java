package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.managers.FriendManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({AbstractClientPlayerEntity.class})
public class AbstractClientPlayerEntityMixin {
   private static final Identifier CUSTOM_CAPE = Identifier.of("moonward", "textures/entity/cape.png");

   @Inject(
      method = {"getSkinTextures"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetSkinTextures(CallbackInfoReturnable<SkinTextures> cir) {
      if (Moonward.instance == null || !Moonward.instance.panic) {
         AbstractClientPlayerEntity var2 = (AbstractClientPlayerEntity)this;
         String var3 = var2.getGameProfile().getName();
         MinecraftClient var4 = MinecraftClient.getInstance();
         boolean var5 = var4.player != null && var3.equals(var4.player.getGameProfile().getName());
         if (var5 || FriendManager.isList(var3)) {
            SkinTextures var6 = (SkinTextures)cir.getReturnValue();
            cir.setReturnValue(new SkinTextures(var6.texture(), var6.textureUrl(), CUSTOM_CAPE, CUSTOM_CAPE, var6.model(), var6.secure()));
         }

      }
   }
}
