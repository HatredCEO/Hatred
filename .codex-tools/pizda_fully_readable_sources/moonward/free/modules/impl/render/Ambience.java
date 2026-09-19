package moonward.free.modules.impl.render;

import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.HudRenderEvent;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;

public class Ambience extends Module {
   public final SettingGroup<Inner01> settingGroup;
   public final BooleanSetting booleanSetting;
   public final SliderSetting sliderSetting;
   public final InfinityAnimation infinityAnimation;

   public Ambience() {
      super("Ambience", ModuleCategory.RENDER);
      this.settingGroup = new SettingGroup<Inner01>("Время мира", Ambience.Inner01.VALUE_1);
      this.booleanSetting = new BooleanSetting("Туман", false);
      this.sliderSetting = new SliderSetting("Дистанция тумана", 50.0F, 10.0F, 200.0F, 1.0F);
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_7);
   }

   @EventHandler
   public void getInfinityAnimation(HudRenderEvent ignored) {
      if (!isInputBlocked()) {
         long var2 = (long)this.infinityAnimation.setTimestamp((double)((Inner01)this.settingGroup.getObject()).getTime(), 400L);
         client.world.setTime(var2, var2, false);
      }
   }

   @EventHandler
   public void onEvent01(PacketSendEvent e) {
      if (e.getPacket() instanceof WorldTimeUpdateS2CPacket) {
         e.cancel();
      }

   }

   public boolean isBooleanSetting() {
      return (Boolean)this.booleanSetting.getObject();
   }

   public float getSliderSetting() {
      return (Float)this.sliderSetting.getObject();
   }

   public static enum Inner01 implements SettingVisibility {
      VALUE_1("Утро", 0),
      VALUE_2("День", 6000),
      VALUE_3("Закат", 12500),
      VALUE_4("Ночь", 18000);

      public final String text;
      public final int index;

      public String getName() {
         return this.text;
      }

      @Generated
      public int getTime() {
         return this.index;
      }

      @Generated
      public Inner01(final String name, final int time) {
         this.text = name;
         this.index = time;
      }
   }
}
