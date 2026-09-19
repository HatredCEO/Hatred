package moonward.free.modules.impl.render;

import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.HeldItemRenderEvent;
import moonward.free.api.mixins.accessors.IHeldItemRenderer;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.impl.combat.Aura;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.modules.settings.impl.SliderSetting;
import net.minecraft.item.CrossbowItem;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class SwingAnimations extends Module {
   public final SettingGroup<Inner01> settingGroup;
   public final SliderSetting sliderSetting;
   public final SliderSetting sliderSetting2;
   public final SliderSetting sliderSetting3;
   public final SliderSetting sliderSetting4;
   public final SliderSetting sliderSetting5;
   public final SliderSetting sliderSetting6;
   public final SliderSetting sliderSetting7;
   public final BooleanSetting booleanSetting;
   public final BooleanSetting booleanSetting2;

   public SwingAnimations() {
      super("SwingAnimations", ModuleCategory.RENDER);
      this.settingGroup = new SettingGroup<Inner01>("Мод", SwingAnimations.Inner01.VALUE_1);
      this.sliderSetting = new SliderSetting("Сила", 3.0F, 0.0F, 10.0F, 1.0F, () -> !this.settingGroup.createString01().equals("Pander") && !this.settingGroup.createString01().equals("Forward") && !this.settingGroup.createString01().equals("Curt"));
      this.sliderSetting2 = new SliderSetting("Скорость", 7.0F, 0.0F, 10.0F, 1.0F);
      this.sliderSetting3 = new SliderSetting("Угол", 90.0F, 0.0F, 360.0F, 5.0F, () -> this.settingGroup.createString01().equals("Self") || this.settingGroup.createString01().equals("Self 2"));
      this.sliderSetting4 = new SliderSetting("X", 0.0F, -2.0F, 2.0F, 0.1F);
      this.sliderSetting5 = new SliderSetting("Y", 0.0F, -2.0F, 2.0F, 0.1F);
      this.sliderSetting6 = new SliderSetting("Z", 0.0F, -2.0F, 2.0F, 0.1F);
      this.sliderSetting7 = new SliderSetting("Scale", 1.0F, 0.1F, 2.0F, 0.1F);
      this.booleanSetting = new BooleanSetting("Только при ударе", false);
      this.booleanSetting2 = new BooleanSetting("Проверка на таргет", false);
   }

   @EventHandler
   public void getBooleanSetting(HeldItemRenderEvent event) {
      int var2 = event.arm == Arm.RIGHT ? 1 : -1;
      if (var2 == 1 && !(client.player.getMainHandStack().getItem() instanceof CrossbowItem)) {
         float var3 = client.player.getHandSwingProgress(client.getRenderTickCounter().getTickDelta(true));
         float var4 = (float)Math.sin((double)var3 * 1.5707963267948966 * 2.0);
         float var5 = MathHelper.sin(MathHelper.sqrt(var3) * 3.1415927F);
         float var6 = MathHelper.sin(MathHelper.sqrt(var3) * 3.1415927F);
         boolean var7 = true;
         if ((Boolean)this.booleanSetting.getObject() && var3 == 0.0F) {
            var7 = false;
         }

         if ((Boolean)this.booleanSetting2.getObject()) {
            Aura var8 = (Aura)Moonward.instance.moduleManager.getList(Aura.class);
            if (var8 == null || !var8.isEnabled() || var8.getTarget() == null) {
               var7 = false;
            }
         }

         if (var7 && event.inner01 == HeldItemRenderEvent.Inner01.VALUE_3) {
            if (this.settingGroup.createString01().equals("Self 2")) {
               event.matrixStack.translate((Float)this.sliderSetting4.getObject() * (float)var2 + 0.5F, (Float)this.sliderSetting5.getObject(), (Float)this.sliderSetting6.getObject() - 0.5F);
               event.matrixStack.translate((float)var2 * 0.56F, -0.52F, -0.72F);
               event.matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
               event.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-30.0F));
               event.matrixStack.translate(0.0F, (Float)this.sliderSetting.getObject() / 48.0F * var5, 0.0F);
               event.matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-(Float)this.sliderSetting3.getObject() - (Float)this.sliderSetting.getObject() * 10.0F * var5));
               event.matrixStack.scale((Float)this.sliderSetting7.getObject(), (Float)this.sliderSetting7.getObject(), (Float)this.sliderSetting7.getObject());
            } else if (this.settingGroup.createString01().equals("Smooth")) {
               event.matrixStack.translate((Float)this.sliderSetting4.getObject() * (float)var2, (Float)this.sliderSetting5.getObject(), (Float)this.sliderSetting6.getObject());
               event.matrixStack.translate((float)var2 * 0.56F, -0.52F, -0.72F);
               float var11 = (Float)this.sliderSetting.getObject() * 10.0F;
               float var9 = MathHelper.sin(var3 * var3 * 3.1415927F);
               event.matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var2 * (45.0F + var9 * (-var11 / 4.0F))));
               float var10 = MathHelper.sin(MathHelper.sqrt(var3 * var3) * 3.1415927F);
               event.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)var2 * var10 * -(var11 / 4.0F)));
               event.matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var10 * -var11));
               event.matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var2 * -45.0F));
               event.matrixStack.scale((Float)this.sliderSetting7.getObject(), (Float)this.sliderSetting7.getObject(), (Float)this.sliderSetting7.getObject());
            } else if (this.settingGroup.createString01().equals("Forward")) {
               float var15 = 35.0F;
               event.matrixStack.translate((Float)this.sliderSetting4.getObject() * (float)var2, (Float)this.sliderSetting5.getObject(), (Float)this.sliderSetting6.getObject());
               event.matrixStack.translate((float)var2 * 0.56F, -0.52F, -0.72F);
               event.matrixStack.translate(0.0, 0.0, -0.3 * (double)var5);
               event.matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var5 * -var15));
               event.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var5 * var15));
               event.matrixStack.scale((Float)this.sliderSetting7.getObject(), (Float)this.sliderSetting7.getObject(), (Float)this.sliderSetting7.getObject());
            } else if (this.settingGroup.createString01().equals("Self")) {
               event.matrixStack.translate((Float)this.sliderSetting4.getObject() * (float)var2 + 0.5F, (Float)this.sliderSetting5.getObject(), (Float)this.sliderSetting6.getObject() - 0.5F);
               event.matrixStack.translate((float)var2 * 0.56F, -0.52F, -0.72F);
               event.matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
               event.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-60.0F));
               event.matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-(Float)this.sliderSetting3.getObject() - (Float)this.sliderSetting.getObject() * 10.0F * var4));
               event.matrixStack.scale((Float)this.sliderSetting7.getObject(), (Float)this.sliderSetting7.getObject(), (Float)this.sliderSetting7.getObject());
            } else if (this.settingGroup.createString01().equals("Down")) {
               event.matrixStack.translate((Float)this.sliderSetting4.getObject() * (float)var2 + 0.5F, (Float)this.sliderSetting5.getObject() - var4 * (Float)this.sliderSetting.getObject() / 20.0F, (Float)this.sliderSetting6.getObject() - 0.5F);
               event.matrixStack.translate((float)var2 * 0.56F, -0.52F, -0.72F);
               event.matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
               event.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-30.0F));
               event.matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F));
               event.matrixStack.scale((Float)this.sliderSetting7.getObject(), (Float)this.sliderSetting7.getObject(), (Float)this.sliderSetting7.getObject());
            } else if (this.settingGroup.createString01().equals("Curt")) {
               event.matrixStack.translate((Float)this.sliderSetting4.getObject() * (float)var2 + 0.5F, (Float)this.sliderSetting5.getObject(), (Float)this.sliderSetting6.getObject() - 0.5F);
               event.matrixStack.translate((float)var2 * 0.56F, -0.52F, -0.72F);
               float var12 = MathHelper.sqrt(var3);
               float var16 = MathHelper.sin(var12 * 3.1415927F);
               float var18 = MathHelper.sin(var3 * 3.1415927F);
               event.matrixStack.translate(0.4F - var16 * 0.2F, -0.2F + var16 * 0.3F, -0.5F - var18 * 0.2F);
               event.matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(91.0F));
               event.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-40.0F + var16 * -100.0F));
               event.matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-60.0F));
               event.matrixStack.scale((Float)this.sliderSetting7.getObject(), (Float)this.sliderSetting7.getObject(), (Float)this.sliderSetting7.getObject());
            } else if (this.settingGroup.createString01().equals("Pander")) {
               event.matrixStack.translate((Float)this.sliderSetting4.getObject() * (float)var2 + 0.5F, (Float)this.sliderSetting5.getObject(), (Float)this.sliderSetting6.getObject() - 0.5F);
               event.matrixStack.translate((float)var2 * 0.56F, -0.52F, -0.72F);
               float var13 = 1.0F - MathHelper.lerp(client.getRenderTickCounter().getTickDelta(true), ((IHeldItemRenderer)client.gameRenderer.firstPersonRenderer).getPrevEquipProgressMainHand(), ((IHeldItemRenderer)client.gameRenderer.firstPersonRenderer).getEquipProgressMainHand());
               event.matrixStack.translate(0.3 - (double)(var4 * 0.15F), (double)(0.2F - var13 * 0.12F), (double)(-0.15F - var4 * 0.13F));
               event.matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(76.0F - 10.0F * var4));
               event.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-16.0F - 8.0F * var4));
               event.matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-83.0F - 26.0F * var4));
               event.matrixStack.scale(0.8F * (Float)this.sliderSetting7.getObject(), 0.8F * (Float)this.sliderSetting7.getObject(), 0.8F * (Float)this.sliderSetting7.getObject());
            } else if (this.settingGroup.createString01().equals("BlockHit") && var3 > 0.0F) {
               event.matrixStack.translate((Float)this.sliderSetting4.getObject() * (float)var2, (Float)this.sliderSetting5.getObject(), (Float)this.sliderSetting6.getObject());
               event.matrixStack.translate(0.56F, -0.52F, -0.71999997F);
               float var14 = MathHelper.sin((float)((double)(var3 * var3) * 3.141592653589793));
               event.matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45.0F));
               float var17 = MathHelper.sin((float)((double)MathHelper.sqrt(var3) * 3.141592653589793));
               event.matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var14 * -20.0F));
               event.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var17 * -20.0F));
               event.matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var17 * -80.0F));
               event.matrixStack.translate(0.4F, 0.2F, 0.2F);
               event.matrixStack.translate(-0.5F, 0.08F, 0.0F);
               event.matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(20.0F));
               event.matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-80.0F));
               event.matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(20.0F));
               event.matrixStack.scale((Float)this.sliderSetting7.getObject(), (Float)this.sliderSetting7.getObject(), (Float)this.sliderSetting7.getObject());
               event.cancel();
            }

            if (!this.settingGroup.createString01().equals("BlockHit")) {
               event.cancel();
            }
         }

      }
   }

   public static enum Inner01 implements SettingVisibility {
      VALUE_1("Smooth"),
      VALUE_2("Self"),
      VALUE_3("Self 2"),
      VALUE_4("Down"),
      VALUE_5("Forward"),
      VALUE_6("Pander"),
      VALUE_7("Curt"),
      VALUE_8("BlockHit");

      public final String text;

      public String getName() {
         return this.text;
      }

      @Generated
      public Inner01(final String name) {
         this.text = name;
      }
   }
}
