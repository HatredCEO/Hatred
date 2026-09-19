package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.api.events.impl.HudRenderEvent;
import moonward.free.api.events.impl.HudRenderPostEvent;
import moonward.free.api.events.impl.HudRenderPreEvent;
import moonward.free.modules.impl.render.Crosshair;
import moonward.free.modules.impl.render.HUD;
import moonward.free.modules.impl.render.NoRender;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.potion.Potion;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({InGameHud.class})
public abstract class InGameHudMixin {
   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   public void renderPre(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
      HudRenderPreEvent var4 = new HudRenderPreEvent(context, tickCounter);
      Moonward.instance.eventHandler.post(var4);
   }

   @Inject(
      method = {"render"},
      at = {@At("RETURN")}
   )
   public void renderPost(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
      HudRenderEvent var4 = new HudRenderEvent(context, tickCounter);
      Moonward.instance.eventHandler.post(var4);
      HudRenderPostEvent var5 = new HudRenderPostEvent(context, tickCounter);
      Moonward.instance.eventHandler.post(var5);
      this.renderArmorHud(context);
   }

   @Inject(
      method = {"renderStatusEffectOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void renderStatusEffectOverlay(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
      if (((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).isEnabled() && (Boolean)((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).booleanSetting4.getObject()) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"renderCrosshair"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void renderCrosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
      Crosshair var4 = (Crosshair)Moonward.instance.moduleManager.getList(Crosshair.class);
      if (var4 != null && var4.isEnabled()) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void renderScoreboardSidebar(DrawContext drawContext, ScoreboardObjective objective, CallbackInfo ci) {
      if (((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).isEnabled() && (Boolean)((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).booleanSetting5.getObject()) {
         ci.cancel();
      }

   }

   @ModifyArg(
      method = {"renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)I"
),
      index = 1
   )
   private Text modifyScoreboardText(Text text) {
      return text;
   }

   @Unique
   private boolean isPotion(ItemStack stack, StatusEffect status) {
      if (!(stack.getItem() instanceof PotionItem)) {
         return false;
      } else {
         PotionContentsComponent var3 = (PotionContentsComponent)stack.get(DataComponentTypes.POTION_CONTENTS);
         if (var3 == null) {
            return false;
         } else if (var3.potion().isEmpty()) {
            return false;
         } else {
            for(StatusEffectInstance var5 : ((Potion)((RegistryEntry)var3.potion().get()).value()).getEffects()) {
               if (var5.getEffectType().value() == status) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   @Unique
   private void renderArmorHud(DrawContext context) {
      MinecraftClient var2 = MinecraftClient.getInstance();
      if (var2.player != null && !var2.options.hudHidden) {
         HUD var3 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
         if (var3 != null && var3.isEnabled()) {
            BooleanSetting var4 = var3.getMap("armorhud");
            if (var4 == null || (Boolean)var4.getObject()) {
               ItemStack[] var5 = new ItemStack[]{var2.player.getEquippedStack(EquipmentSlot.HEAD), var2.player.getEquippedStack(EquipmentSlot.CHEST), var2.player.getEquippedStack(EquipmentSlot.LEGS), var2.player.getEquippedStack(EquipmentSlot.FEET)};
               boolean var6 = false;

               for(ItemStack var10 : var5) {
                  if (!var10.isEmpty()) {
                     var6 = true;
                     break;
                  }
               }

               if (var6) {
                  float var22 = 16.0F;
                  float var23 = 4.0F;
                  float var24 = 6.5F;
                  float var25 = (float)var5.length * var22 + (float)(var5.length - 1) * var23;
                  float var11 = (float)var2.getWindow().getScaledWidth() / 2.0F + 91.0F - var25;
                  float var12 = (float)var2.getWindow().getScaledHeight() - 56.0F;
                  float var13 = var12 - 7.0F;

                  for(int var14 = 0; var14 < var5.length; ++var14) {
                     ItemStack var15 = var5[var14];
                     float var16 = var11 + (float)var14 * (var22 + var23);
                     if (!var15.isEmpty()) {
                        if (var15.isDamageable()) {
                           int var17 = var15.getMaxDamage() - var15.getDamage();
                           float var18 = (float)var17 / (float)var15.getMaxDamage();
                           String var19 = String.valueOf(var17);
                           int var20 = RenderUtil01.calculateValue06(211, 211, 211, 255.0);
                           if (var18 <= 0.2F) {
                              var20 = RenderUtil01.calculateValue06(212, 45, 43, 255.0);
                           }

                           float var21 = Font01.fontRenderer4.getWidth(var19, var24);
                           RenderUtil02.render33(Font01.fontRenderer4.getFont(var24), var19, var16 + (var22 - var21) / 2.0F, var13, var20);
                        }

                        context.drawItem(var15, (int)var16, (int)var12);
                        context.drawStackOverlay(var2.textRenderer, var15, (int)var16, (int)var12);
                     }
                  }

               }
            }
         }
      }
   }
}
