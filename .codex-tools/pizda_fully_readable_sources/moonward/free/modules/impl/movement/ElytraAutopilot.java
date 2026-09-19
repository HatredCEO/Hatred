package moonward.free.modules.impl.movement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.api.events.impl.rotations.VelocityRotationEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.rotations.RotationUtil;
import moonward.free.utils.world.WorldUtil02;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class ElytraAutopilot extends Module {
   public final SliderSetting sliderSetting = new SliderSetting("Дистанция поиска", 50.0F, 10.0F, 150.0F, 1.0F);
   public final SliderSetting sliderSetting2 = new SliderSetting("Мин. высота (бездна)", -40.0F, -64.0F, 256.0F, 1.0F);
   public final BooleanSetting booleanSetting = new BooleanSetting("Авто фейерверк", true);
   public final SliderSetting sliderSetting3;
   public final SliderSetting sliderSetting4;
   public final BooleanSetting booleanSetting2;
   public final BooleanSetting booleanSetting3;
   public final BooleanSetting booleanSetting4;
   public final Inner01 inner01;
   public float floatValue;
   public float floatValue2;
   public ItemEntity itemEntity;

   public ElytraAutopilot() {
      super("ElytraAutopilot", ModuleCategory.MOVEMENT);
      BooleanSetting var10008 = this.booleanSetting;
      Objects.requireNonNull(var10008);
      this.sliderSetting3 = new SliderSetting("Мин. скорость для буста", 1.2F, 0.2F, 3.0F, 0.1F, var10008::getObject);
      var10008 = this.booleanSetting;
      Objects.requireNonNull(var10008);
      this.sliderSetting4 = new SliderSetting("Задержка буста (мс)", 800.0F, 200.0F, 3000.0F, 100.0F, var10008::getObject);
      this.booleanSetting2 = new BooleanSetting("Авто взлёт", true);
      this.booleanSetting3 = new BooleanSetting("Одевать элитру", true);
      this.booleanSetting4 = new BooleanSetting("Незаметно", false);
      this.inner01 = new Inner01();
      this.floatValue = 0.0F / 0.0F;
      this.floatValue2 = 0.0F / 0.0F;
      this.itemEntity = null;
   }

   public void onDisable() {
      super.onDisable();
      this.floatValue = 0.0F / 0.0F;
      this.floatValue2 = 0.0F / 0.0F;
      this.itemEntity = null;
   }

   @EventHandler
   public void getFloatValue(VelocityRotationEvent e) {
      if (!isInputBlocked()) {
         if (!Float.isNaN(this.floatValue) && !Float.isNaN(this.floatValue2)) {
            e.setFloatValue(this.floatValue);
            e.setFloatValue2(this.floatValue2);
         }

      }
   }

   @EventHandler
   public void getSliderSetting2(PlayerMotionEvent e) {
      if (!isInputBlocked()) {
         ArrayList var2 = new ArrayList();

         for(Entity var4 : client.world.getEntities()) {
            if (var4 instanceof ItemEntity) {
               ItemEntity var5 = (ItemEntity)var4;
               if (var5.isAlive() && var5.getY() > (double)(Float)this.sliderSetting2.getObject() && client.player.getPos().distanceTo(var5.getPos()) <= (double)(Float)this.sliderSetting.getObject()) {
                  var2.add(var5);
               }
            }
         }

         if (var2.isEmpty()) {
            this.floatValue = 0.0F / 0.0F;
            this.floatValue2 = 0.0F / 0.0F;
            this.itemEntity = null;
         } else {
            if ((Boolean)this.booleanSetting3.getObject() && client.player.getEquippedStack(EquipmentSlot.CHEST).getItem() != Items.ELYTRA) {
               int var11 = WorldUtil02.calculateValue07(Items.ELYTRA);
               if (var11 != -1) {
                  if (var11 < 9) {
                     WorldUtil02.perform06(6, var11);
                  } else {
                     WorldUtil02.perform06(var11, 7);
                     WorldUtil02.perform06(6, 7);
                     WorldUtil02.perform06(var11, 7);
                  }
               }
            }

            boolean var12 = client.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.ELYTRA;
            if (var12 && (Boolean)this.booleanSetting2.getObject() && !client.player.isGliding()) {
               if (client.player.isOnGround()) {
                  client.player.jump();
               } else if (client.player.getVelocity().y < 0.0) {
                  client.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(client.player, Mode.START_FALL_FLYING));
                  client.player.startGliding();
               }
            }

            this.itemEntity = (ItemEntity)var2.stream().min(Comparator.comparingDouble((item) -> client.player.squaredDistanceTo(item))).orElse((Object)null);
            if (this.itemEntity != null) {
               Vec3d var13 = this.itemEntity.getPos();
               Vec3d var14 = this.itemEntity.getVelocity();
               if (var14 != null) {
                  var13 = var13.add(var14.multiply(1.5));
               }

               Vec2f var6 = RotationUtil.createVec2f02(var13);
               this.floatValue = var6.x;
               this.floatValue2 = var6.y;
               if (!(Boolean)this.booleanSetting4.getObject()) {
                  client.player.setYaw(this.floatValue);
                  client.player.setPitch(this.floatValue2);
               }

               if ((Boolean)this.booleanSetting.getObject() && client.player.isGliding()) {
                  double var7 = client.player.getVelocity().horizontalLength();
                  double var9 = client.player.getPos().distanceTo(this.itemEntity.getPos());
                  if ((var7 < (double)(Float)this.sliderSetting3.getObject() || var9 > 15.0) && this.inner01.isTimestamp(((Float)this.sliderSetting4.getObject()).longValue())) {
                     this.perform01();
                     this.inner01.setTimestamp();
                  }
               }
            } else {
               this.floatValue = 0.0F / 0.0F;
               this.floatValue2 = 0.0F / 0.0F;
            }

         }
      }
   }

   public void perform01() {
      int var1 = this.calculateValue01();
      if (var1 != -1) {
         int var2 = client.player.getInventory().selectedSlot;
         if (var2 != var1) {
            client.player.getInventory().selectedSlot = var1;
            client.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(var1));
         }

         client.getNetworkHandler().sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, 0, 0.0F, 0.0F));
         if (var2 != var1) {
            client.player.getInventory().selectedSlot = var2;
            client.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(var2));
         }

      }
   }

   public int calculateValue01() {
      for(int var1 = 0; var1 < 9; ++var1) {
         ItemStack var2 = client.player.getInventory().getStack(var1);
         if (!var2.isEmpty() && var2.isOf(Items.FIREWORK_ROCKET)) {
            return var1;
         }
      }

      for(int var3 = 9; var3 < 36; ++var3) {
         ItemStack var4 = client.player.getInventory().getStack(var3);
         if (!var4.isEmpty() && var4.isOf(Items.FIREWORK_ROCKET)) {
            WorldUtil02.perform06(var3, 7);
            return 7;
         }
      }

      return -1;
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
}
