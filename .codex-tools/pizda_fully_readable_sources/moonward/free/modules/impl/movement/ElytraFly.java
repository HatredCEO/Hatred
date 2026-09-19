package moonward.free.modules.impl.movement;

import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.PlayerJumpEvent;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.api.events.impl.rotations.VelocityRotationEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class ElytraFly extends Module {
   public final BooleanSetting booleanSetting = new BooleanSetting("Использовать фейерверк", true);
   public final BooleanSetting booleanSetting2 = new BooleanSetting("Свапать нагрудник", true);
   public final BooleanSetting booleanSetting3 = new BooleanSetting("Юзать бустер", false);
   public float floatValue = 0.0F;
   public float floatValue2 = 0.0F;
   public float floatValue3 = 0.0F / 0.0F;
   public float floatValue4 = 0.0F / 0.0F;
   public final Inner01 inner01 = new Inner01();
   public ItemStack itemStack;

   public ElytraFly() {
      super("ElytraFly", ModuleCategory.MOVEMENT);
      this.itemStack = ItemStack.EMPTY;
   }

   public void onEnable() {
      super.onEnable();
      if ((Boolean)this.booleanSetting2.getObject() && client.player != null) {
         ItemStack var1 = client.player.getEquippedStack(EquipmentSlot.CHEST);
         if (!var1.isEmpty() && !var1.isOf(Items.ELYTRA)) {
            this.itemStack = var1.copy();
         } else {
            this.itemStack = ItemStack.EMPTY;
         }

         if (!var1.isOf(Items.ELYTRA)) {
            int var2 = this.calculateValue02(Items.ELYTRA);
            if (var2 != -1) {
               this.perform02(var2);
            }
         }

      }
   }

   public void onDisable() {
      super.onDisable();
      if ((Boolean)this.booleanSetting2.getObject() && client.player != null) {
         if (!this.itemStack.isEmpty() && client.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            int var1 = this.calculateValue02(this.itemStack.getItem());
            if (var1 != -1) {
               this.perform02(var1);
            }
         }

         this.itemStack = ItemStack.EMPTY;
         this.floatValue3 = 0.0F / 0.0F;
         this.floatValue4 = 0.0F / 0.0F;
      }
   }

   @EventHandler
   public void getFloatValue3(VelocityRotationEvent e) {
      if (!Float.isNaN(this.floatValue3) && !Float.isNaN(this.floatValue4)) {
         e.setFloatValue(this.floatValue3);
         e.setFloatValue2(this.floatValue4);
      }

   }

   @EventHandler
   public void setFloatValue(PlayerMotionEvent e) {
      if (client.player != null && client.world != null) {
         if (!this.checkCondition01()) {
            this.getBooleanSetting();
         } else {
            boolean var2 = client.options.forwardKey.isPressed();
            boolean var3 = client.options.backKey.isPressed();
            boolean var4 = client.options.leftKey.isPressed();
            boolean var5 = client.options.rightKey.isPressed();
            boolean var6 = client.options.jumpKey.isPressed();
            boolean var7 = client.options.sneakKey.isPressed();
            boolean var8 = var2 || var3 || var4 || var5;
            float var9 = client.player.getYaw();
            float var10 = 0.0F;
            if (var8) {
               if (var2) {
                  if (var4) {
                     var10 = -45.0F;
                  } else if (var5) {
                     var10 = 45.0F;
                  }
               } else if (var3) {
                  var10 = 180.0F;
                  if (var4) {
                     var10 = -135.0F;
                  } else if (var5) {
                     var10 = 135.0F;
                  }
               } else if (var4) {
                  var10 = -90.0F;
               } else if (var5) {
                  var10 = 90.0F;
               }

               this.floatValue = var9 + var10;
            } else {
               this.floatValue = var9;
            }

            if (var6) {
               this.floatValue2 = var8 ? -25.0F : -90.0F;
            } else if (var7) {
               this.floatValue2 = var8 ? 25.0F : 90.0F;
            } else if (var2) {
               this.floatValue2 = 0.0F;
            } else {
               this.floatValue2 = 0.0F;
            }

            float var11 = 0.15F;
            float var12 = this.floatValue - (this.floatValue - client.player.getYaw()) % var11;
            float var13 = this.floatValue2 - (this.floatValue2 - client.player.getPitch()) % var11;
            var13 = MathHelper.clamp(var13, -90.0F, 90.0F);
            this.floatValue = var12;
            this.floatValue2 = var13;
            this.floatValue3 = this.floatValue;
            this.floatValue4 = this.floatValue2;
            if (!var8 && !var6 && !var7) {
               client.player.setVelocity(Vec3d.ZERO);
            } else if ((Boolean)this.booleanSetting3.getObject()) {
               ClientPlayerEntity var14 = client.player;
               float var15 = this.floatValue2;
               float var16 = var15 * 0.017453292F;
               float var17 = this.floatValue * 0.017453292F;
               float var18 = MathHelper.cos(-var17);
               float var19 = MathHelper.sin(-var17);
               float var20 = MathHelper.cos(var16);
               float var21 = MathHelper.sin(var16);
               Vec3d var22 = new Vec3d((double)(var19 * var20), (double)(-var21), (double)(var18 * var20));
               Vec3d var23 = ((LivingEntity)var14).getVelocity();
               double var24 = Math.sqrt(var22.x * var22.x + var22.z * var22.z);
               double var26 = var23.horizontalLength();
               boolean var28 = ((LivingEntity)var14).getVelocity().y <= 0.0;
               double var29 = var28 && ((LivingEntity)var14).hasStatusEffect(StatusEffects.SLOW_FALLING) ? Math.min(((LivingEntity)var14).getFinalGravity(), 0.01) : ((LivingEntity)var14).getFinalGravity();
               double var31 = MathHelper.square(Math.cos((double)var16));
               Vec3d var33 = var23.add(0.0, var29 * (-1.0 + var31 * 0.75), 0.0);
               if (var33.y < 0.0 && var24 > 0.0) {
                  double var34 = var33.y * -0.1 * var31;
                  var33 = var33.add(var22.x * var34 / var24, var34, var22.z * var34 / var24);
               }

               if (var16 < 0.0F && var24 > 0.0) {
                  double var42 = var26 * (double)(-MathHelper.sin(var16)) * 0.04;
                  var33 = var33.add(-var22.x * var42 / var24, var42 * 3.2, -var22.z * var42 / var24);
               }

               if (var24 > 0.0) {
                  var33 = var33.add((var22.x / var24 * var26 - var33.x) * 0.1, 0.0, (var22.z / var24 * var26 - var33.z) * 0.1);
               }

               var33 = var33.multiply(0.9900000095367432, 0.9800000190734863, 0.9900000095367432);
               client.player.setVelocity(var33);
            } else {
               double var37 = 0.9;
               double var38 = Math.toRadians((double)this.floatValue);
               double var39 = Math.toRadians((double)this.floatValue2);
               Vec3d var40 = new Vec3d((double)(-MathHelper.sin((float)var38) * MathHelper.cos((float)var39)), (double)(-MathHelper.sin((float)var39)), (double)(MathHelper.cos((float)var38) * MathHelper.cos((float)var39)));
               client.player.setVelocity(var40.normalize().multiply(var37));
            }

            if ((Boolean)this.booleanSetting.getObject() && this.inner01.isTimestamp(750L)) {
               this.perform01();
               this.inner01.setTimestamp();
            }

         }
      }
   }

   @EventHandler
   public void getFloatValue(PlayerJumpEvent e) {
      if (client.player != null) {
         client.player.setYaw(this.floatValue);
         client.player.setPitch(this.floatValue2);
         client.player.headYaw = this.floatValue;
         client.player.bodyYaw = this.floatValue;
      }
   }

   public boolean checkCondition01() {
      return client.player.isGliding();
   }

   public void getBooleanSetting() {
      ItemStack var1 = client.player.getEquippedStack(EquipmentSlot.CHEST);
      if (var1.getItem() == Items.ELYTRA) {
         if (client.player.isOnGround()) {
            client.player.jump();
         } else {
            client.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(client.player, Mode.START_FALL_FLYING));
            if ((Boolean)this.booleanSetting.getObject()) {
               this.perform01();
               this.inner01.setTimestamp();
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

      return -1;
   }

   public int calculateValue02(Item item) {
      for(int var2 = 0; var2 < 36; ++var2) {
         ItemStack var3 = client.player.getInventory().getStack(var2);
         if (!var3.isEmpty() && var3.isOf(item)) {
            return var2;
         }
      }

      return -1;
   }

   public void perform02(int inventorySlot) {
      if (inventorySlot != -1) {
         int var2 = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
         byte var3 = 6;
         client.interactionManager.clickSlot(client.player.playerScreenHandler.syncId, var2, 0, SlotActionType.PICKUP, client.player);
         client.interactionManager.clickSlot(client.player.playerScreenHandler.syncId, var3, 0, SlotActionType.PICKUP, client.player);
         client.interactionManager.clickSlot(client.player.playerScreenHandler.syncId, var2, 0, SlotActionType.PICKUP, client.player);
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
}
