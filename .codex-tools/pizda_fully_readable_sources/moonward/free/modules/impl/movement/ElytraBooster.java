package moonward.free.modules.impl.movement;

import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.FireworkVelocityEvent;
import moonward.free.api.events.impl.HudRenderEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.impl.combat.Aura;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.combat.PredictionUtil;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import moonward.free.utils.render.fonts.FontLoader;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class ElytraBooster extends Module {
   public final SettingGroup<Inner01> settingGroup;
   public final SliderSetting sliderSetting;
   public final BooleanSetting booleanSetting;
   public static final float floatValue = 1.61F;
   public static final float floatValue2 = 1.5F;
   public static final float[] values = new float[]{1.61F, 1.61F, 1.61F, 1.61F, 1.61F, 1.61F, 1.62F, 1.62F, 1.62F, 1.63F, 1.63F, 1.64F, 1.65F, 1.65F, 1.66F, 1.67F, 1.68F, 1.69F, 1.7F, 1.71F, 1.72F, 1.73F, 1.73F, 1.75F, 1.76F, 1.78F, 1.79F, 1.81F, 1.83F, 1.85F, 1.87F, 1.89F, 1.91F, 1.93F, 1.95F, 1.98F, 2.01F, 2.03F, 2.06F, 2.09F, 2.12F, 2.16F, 2.19F, 2.23F, 2.27F, 2.31F, 2.35F, 2.31F, 2.27F, 2.23F, 2.19F, 2.16F, 2.12F, 2.09F, 2.06F, 2.03F, 2.01F, 1.98F, 1.95F, 1.93F, 1.89F, 1.87F, 1.85F, 1.83F, 1.81F, 1.79F, 1.78F, 1.76F, 1.75F, 1.73F, 1.72F, 1.71F, 1.7F, 1.69F, 1.68F, 1.67F, 1.66F, 1.65F, 1.64F, 1.63F, 1.63F, 1.63F, 1.62F, 1.62F, 1.62F, 1.61F, 1.61F, 1.61F, 1.61F, 1.61F, 1.61F};
   public static final float[] values2 = new float[]{1.61F, 1.61F, 1.61F, 1.62F, 1.62F, 1.62F, 1.63F, 1.63F, 1.64F, 1.65F, 1.65F, 1.66F, 1.67F, 1.68F, 1.69F, 1.7F, 1.71F, 1.72F, 1.73F, 1.73F, 1.75F, 1.76F, 1.78F, 1.79F, 1.81F, 1.83F, 1.85F, 1.87F, 1.89F, 1.91F, 1.93F, 1.95F, 1.98F, 2.01F, 2.03F, 2.06F, 2.09F, 2.12F, 2.16F, 2.19F, 2.23F, 2.24F, 2.21F, 2.21F, 2.21F, 2.23F, 2.23F, 2.19F, 2.16F, 2.12F, 2.09F, 2.06F, 2.03F, 2.01F, 1.98F, 1.95F, 1.93F, 1.89F, 1.87F, 1.85F, 1.83F, 1.81F, 1.79F, 1.78F, 1.76F, 1.75F, 1.73F, 1.72F, 1.71F, 1.7F, 1.69F, 1.68F, 1.67F, 1.66F, 1.65F, 1.64F, 1.63F, 1.63F, 1.63F, 1.62F, 1.62F, 1.62F, 1.61F, 1.61F, 1.61F, 1.61F, 1.61F, 1.61F, 1.61F, 1.61F, 1.61F};

   public static float calculateValue01(float yawAbs) {
      float var1 = yawAbs > 180.0F ? 360.0F - yawAbs : yawAbs;
      return var1 > 90.0F ? 180.0F - var1 : var1;
   }

   public static float calculateValue02(float p) {
      if (p > 90.0F) {
         return 90.0F;
      } else {
         return p < -90.0F ? -90.0F : p;
      }
   }

   public static float getValues(float yawDeg, float pitchDeg) {
      float var2 = Math.abs(MathHelper.wrapDegrees(yawDeg));
      float var3 = calculateValue01(var2);
      float var4 = calculateValue02(pitchDeg);
      float var5 = Math.abs(var4);
      if (var5 >= 70.0F && var5 <= 90.0F) {
         return 1.615F;
      } else {
         float var6 = values[Math.min((int)Math.ceil((double)var3), 90)];
         int var7 = Math.min((int)Math.ceil((double)var5), values2.length - 1);
         float var8 = values2[var7];
         float var9 = var5 >= 75.0F ? var8 : Math.max(var6, var8);
         var9 = Math.max(var9, var5 >= 75.0F ? 1.5F : 1.61F);
         return var9;
      }
   }

   public ElytraBooster() {
      super("ElytraBooster", ModuleCategory.MOVEMENT);
      this.settingGroup = new SettingGroup<Inner01>("Мод", ElytraBooster.Inner01.VALUE_1);
      this.sliderSetting = new SliderSetting("Скорость", 1.5F, 1.3F, 2.5F, 0.01F, () -> this.settingGroup.getObject() == ElytraBooster.Inner01.VALUE_1);
      this.booleanSetting = new BooleanSetting("Выводить скорость", true);
   }

   @EventHandler
   public void getSettingGroup(FireworkVelocityEvent eventElytra) {
      if (!isInputBlocked()) {
         if (this.settingGroup.getObject() == ElytraBooster.Inner01.VALUE_1) {
            eventElytra.setFloatValue((Float)this.sliderSetting.getObject());
         } else if (client.player.isGliding() && eventElytra.getLivingEntity() == client.player) {
            LivingEntity var2 = ((Aura)Moonward.instance.moduleManager.getList(Aura.class)).getTarget();
            if (var2 != null && var2.isGliding()) {
               ElytraForward var3 = (ElytraForward)Moonward.instance.moduleManager.getList(ElytraForward.class);
               float var4 = (Float)var3.sliderSetting.getObject();
               Vec3d var5 = PredictionUtil.extrapolatePosition(var2, var2.getBoundingBox().getCenter(), var4);
               Vec3d var6 = PredictionUtil.relativeOffset(client.player.getEyePos(), var5);
               double var7 = client.player.getEyePos().distanceTo(var6);
               if (var7 <= 1.75) {
                  float var9 = (float)Math.hypot(var2.getX() - var2.prevX, var2.getZ() - var2.prevZ);
                  eventElytra.setFloatValue(var9 * 0.9F);
                  return;
               }
            }

            float var10 = client.player.getYaw();
            float var11 = client.player.getPitch();
            float var12 = getValues(var10, var11);
            eventElytra.setFloatValue(var12);
         }
      }
   }

   @EventHandler
   public void getBooleanSetting(HudRenderEvent e) {
      if (!isInputBlocked()) {
         if (client.player.isGliding()) {
            float var2 = calculateValue03();
            String var3 = String.format("%.2f", var2);
            int var4 = client.getWindow().getScaledWidth();
            int var5 = client.getWindow().getScaledHeight();
            FontLoader var6 = new FontLoader(Font01.fontRenderer4.font(), 12.0F);
            float var7 = var6.getWidth(var3);
            float var8 = (float)var4 / 2.0F - var7 / 2.0F;
            float var9 = (float)var5 / 2.0F + 9.0F;
            if ((Boolean)this.booleanSetting.getObject()) {
               RenderUtil02.render33(var6, var3, var8, var9, -1);
            }

         }
      }
   }

   public static float calculateValue03() {
      double var0 = Math.sqrt(Math.pow(client.player.getX() - client.player.prevX, 2.0) + Math.pow(client.player.getY() - client.player.prevY, 2.0) + Math.pow(client.player.getZ() - client.player.prevZ, 2.0));
      float var2 = (float)(var0 * 20.0);
      return (float)Math.round(var2 * 10.0F) / 10.0F;
   }

   public static enum Inner01 implements SettingVisibility {
      VALUE_1("Кастом"),
      VALUE_2("Авто");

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
