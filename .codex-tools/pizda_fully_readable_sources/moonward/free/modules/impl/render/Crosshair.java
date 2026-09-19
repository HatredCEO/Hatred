package moonward.free.modules.impl.render;

import java.util.Objects;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.HudRenderEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.ColorSetting;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.hit.HitResult.Type;

public class Crosshair extends Module {
   public final SliderSetting sliderSetting = new SliderSetting("Радиус", 3.5F, 1.0F, 10.0F, 0.1F);
   public final SliderSetting sliderSetting2 = new SliderSetting("Толщина", 0.7F, 0.1F, 4.0F, 0.1F);
   public final ColorSetting colorSetting = new ColorSetting("Цвет", RenderUtil01.calculateValue06(255, 255, 255, 255.0));
   public final BooleanSetting booleanSetting = new BooleanSetting("Подсветка при наведении", true);
   public final ColorSetting colorSetting2;
   public final BooleanSetting booleanSetting2;
   public final SliderSetting sliderSetting3;
   public float floatValue;
   public int index;
   public long timestamp;

   public Crosshair() {
      super("Crosshair", ModuleCategory.RENDER);
      int var10004 = RenderUtil01.calculateValue06(255, 0, 0, 255.0);
      BooleanSetting var10006 = this.booleanSetting;
      Objects.requireNonNull(var10006);
      this.colorSetting2 = new ColorSetting("Цвет подсветки", var10004, true, var10006::getObject);
      this.booleanSetting2 = new BooleanSetting("Анимация кд", true);
      BooleanSetting var10008 = this.booleanSetting2;
      Objects.requireNonNull(var10008);
      this.sliderSetting3 = new SliderSetting("Сила анимации", 0.3F, 0.0F, 2.0F, 0.05F, var10008::getObject);
      this.floatValue = 0.0F;
      this.index = -1;
      this.timestamp = 0L;
   }

   @EventHandler
   public void getTimestamp(HudRenderEvent event) {
      if (client.player != null && client.world != null) {
         if (client.currentScreen == null) {
            if (client.options.getPerspective() == Perspective.FIRST_PERSON) {
               long var2 = System.currentTimeMillis();
               if (this.timestamp == 0L) {
                  this.timestamp = var2;
               }

               long var4 = var2 - this.timestamp;
               this.timestamp = var2;
               float var6 = 1.0F - (float)Math.pow(0.8, (double)((float)var4 / 16.6667F));
               float var7 = (float)client.getWindow().getScaledWidth() / 2.0F;
               float var8 = (float)client.getWindow().getScaledHeight() / 2.0F;
               if (this.index == -1) {
                  this.index = (Integer)this.colorSetting.getObject();
               }

               float var9 = (Float)this.sliderSetting.getObject();
               float var10 = 1.0F - client.player.getAttackCooldownProgress(event.getRenderTickCounter().getTickDelta(true));
               float var11 = (float)(-(Math.cos(3.141592653589793 * (double)var10) - 1.0) / 2.0);
               boolean var12 = client.crosshairTarget != null && client.crosshairTarget.getType() == Type.ENTITY;
               int var13 = (Boolean)this.booleanSetting.getObject() && var12 ? (Integer)this.colorSetting2.getObject() : (Integer)this.colorSetting.getObject();
               this.index = RenderUtil01.calculateValue29(this.index, var13, var6);
               float var14 = (Boolean)this.booleanSetting2.getObject() ? var11 * 10.0F * (Float)this.sliderSetting3.getObject() : 0.0F;
               float var15 = var9 + var14;
               if (this.floatValue == 0.0F) {
                  this.floatValue = var15;
               }

               this.floatValue = MathUtil02.calculateValue05(this.floatValue, var15, var6);
               float var16 = this.floatValue * 2.0F;
               RenderUtil02.render08(var7 - this.floatValue, var8 - this.floatValue, var16, var16, this.floatValue, (Float)this.sliderSetting2.getObject(), (Float)this.sliderSetting2.getObject(), this.index);
            }
         }
      }
   }
}
