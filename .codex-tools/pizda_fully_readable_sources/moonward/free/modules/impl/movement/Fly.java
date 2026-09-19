package moonward.free.modules.impl.movement;

import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.movement.MovementUtil02;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.math.Vec3d;

public class Fly extends Module {
   public final SettingGroup<Inner02> settingGroup;
   public final SliderSetting sliderSetting;
   public final SliderSetting sliderSetting2;
   public final Inner01 inner01;

   public Fly() {
      super("Fly", ModuleCategory.MOVEMENT);
      this.settingGroup = new SettingGroup<Inner02>("Режим", Fly.Inner02.VALUE_1);
      this.sliderSetting = new SliderSetting("Скорость", 1.0F, 0.1F, 5.0F, 0.1F, () -> this.settingGroup.getObject() == Fly.Inner02.VALUE_1);
      this.sliderSetting2 = new SliderSetting("Скорость Y", 2.0F, 0.1F, 2.0F, 0.05F, () -> false);
      this.inner01 = new Inner01();
   }

   @EventHandler
   public void getSettingGroup(ClientStopEvent event) {
      if (!isInputBlocked()) {
         if (this.settingGroup.getObject() == Fly.Inner02.VALUE_1) {
            this.getSliderSetting();
         } else if (this.settingGroup.getObject() == Fly.Inner02.VALUE_2) {
            this.getSliderSetting2();
         }

      }
   }

   public void getSliderSetting() {
      client.player.getAbilities().flying = true;
      client.player.getAbilities().setFlySpeed((Float)this.sliderSetting.getObject() * 0.05F);
      if (MovementUtil02.checkCondition01()) {
         double var1 = Math.toRadians((double)client.player.getYaw());
         double var3 = -Math.sin(var1) * (double)(Float)this.sliderSetting.getObject() * 0.2;
         double var5 = Math.cos(var1) * (double)(Float)this.sliderSetting.getObject() * 0.2;
         client.player.setVelocity(var3, client.player.getVelocity().y, var5);
      }

      if (client.options.jumpKey.isPressed()) {
         client.player.setVelocity(client.player.getVelocity().x, (double)(Float)this.sliderSetting2.getObject() * 0.5, client.player.getVelocity().z);
      } else if (client.options.sneakKey.isPressed()) {
         client.player.setVelocity(client.player.getVelocity().x, (double)(-(Float)this.sliderSetting2.getObject()) * 0.5, client.player.getVelocity().z);
      }

   }

   public void getSliderSetting2() {
      if (client.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
         Vec3d var1 = client.player.getVelocity();
         if (var1.x == 0.0 && var1.z == 0.0 && var1.y >= 0.0) {
            if (client.player.isOnGround()) {
               client.options.jumpKey.setPressed(true);
            } else if (!client.player.isGliding()) {
               client.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(client.player, Mode.START_FALL_FLYING));
            }
         }

         if (client.player.isGliding()) {
            double var2 = var1.y;
            double var4 = (double)(Float)this.sliderSetting2.getObject();
            double var6 = 0.06;
            long var8 = 0L;
            client.player.setPitch(-4.0F);
            if (this.inner01.isTimestamp(var8)) {
               double var10 = Math.min(var2 + var6, var4);
               client.player.setVelocity(0.0, var10, 0.0);
               this.inner01.setTimestamp();
            }

            client.options.jumpKey.setPressed(false);
         }

      }
   }

   public void onDisable() {
      super.onDisable();
      if (client.player != null && this.settingGroup.getObject() == Fly.Inner02.VALUE_1) {
         client.player.getAbilities().flying = false;
         client.player.getAbilities().setFlySpeed(0.05F);
      }

   }

   public static class Inner01 {
      public long timestamp = System.currentTimeMillis();

      public void setTimestamp() {
         this.timestamp = System.currentTimeMillis();
      }

      public boolean isTimestamp(long ms) {
         return System.currentTimeMillis() - this.timestamp >= ms;
      }
   }

   public static enum Inner02 implements SettingVisibility {
      VALUE_1("Vanilla"),
      VALUE_2("Elytra");

      public final String text;

      public String getName() {
         return this.text;
      }

      @Generated
      public Inner02(final String name) {
         this.text = name;
      }
   }
}
