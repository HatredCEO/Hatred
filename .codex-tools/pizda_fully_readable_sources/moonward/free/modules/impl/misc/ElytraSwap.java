package moonward.free.modules.impl.misc;

import java.util.Objects;
import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.KeyboardEvent;
import moonward.free.api.events.impl.MouseButtonEvent;
import moonward.free.api.events.impl.PlayerJumpEvent;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.api.mixins.accessors.IEntity;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.impl.combat.Aura;
import moonward.free.modules.settings.api.Bind;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.modules.settings.impl.BindSetting;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.network.ChatUtil;
import moonward.free.utils.network.PacketUtil;
import moonward.free.utils.world.WorldUtil02;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public class ElytraSwap extends Module {
   public final BindSetting bindSetting = new BindSetting("Клавиша свапа", new Bind(-1, true));
   public final BindSetting bindSetting2 = new BindSetting("Клавиша феерверка", new Bind(-1, true));
   public final SettingGroup<Inner01> settingGroup;
   public final BooleanSetting booleanSetting;
   public final BooleanSetting booleanSetting2;
   public final BooleanSetting booleanSetting3;
   public final SliderSetting sliderSetting;
   public final SliderSetting sliderSetting2;
   public boolean flag;
   public boolean flag2;

   public ElytraSwap() {
      super("ElytraSwap", ModuleCategory.MISC);
      this.settingGroup = new SettingGroup<Inner01>("Режим фейерверка", ElytraSwap.Inner01.VALUE_1);
      this.booleanSetting = new BooleanSetting("Авто взлёт", true);
      this.booleanSetting2 = new BooleanSetting("Замедление", false);
      this.booleanSetting3 = new BooleanSetting("Обход MultiActions", true);
      BooleanSetting var10008 = this.booleanSetting3;
      Objects.requireNonNull(var10008);
      this.sliderSetting = new SliderSetting("Задержка MultiActions", 100.0F, 0.0F, 400.0F, 1.0F, var10008::getObject);
      this.sliderSetting2 = new SliderSetting("Длительность замедления", 55.0F, 0.0F, 150.0F, 1.0F);
   }

   @EventHandler
   public void getBooleanSetting(PlayerMotionEvent ignored) {
      if ((Boolean)this.booleanSetting.getObject()) {
         ItemStack var2 = client.player.getEquippedStack(EquipmentSlot.CHEST);
         double var3 = (double)client.player.getStepHeight();
         Vec3d var5 = new Vec3d(0.0, var3, 0.0);
         Vec3d var6 = ((IEntity)client.player).invokeAdjustMovementForCollisions(var5);
         if (var2.getItem() == Items.ELYTRA && !client.player.isInLava() && !client.player.isTouchingWater() && client.player.isOnGround() && !client.player.hasVehicle() && !client.player.isGliding() && !client.player.isSpectator() && !client.player.hasStatusEffect(StatusEffects.LEVITATION) && !client.options.jumpKey.isPressed()) {
            if (var6.y < (double)client.player.getStepHeight() - 0.5) {
               client.options.sneakKey.setPressed(false);
            }

            client.player.jump();
            return;
         }

         if (var2.getItem() == Items.ELYTRA && !client.player.isInLava() && !client.player.isTouchingWater() && !client.player.isOnGround() && !client.player.hasVehicle() && !client.player.isSpectator() && !client.player.isGliding() && !client.player.hasStatusEffect(StatusEffects.LEVITATION) && var6.y >= (double)client.player.getStepHeight() - 0.5) {
            PacketUtil.sendPacket(new ClientCommandC2SPacket(client.player, Mode.START_FALL_FLYING));
            client.player.startGliding();
         }
      }

   }

   @EventHandler
   public void getBindSetting2(KeyboardEvent e) {
      if (!isInputBlocked() && client.currentScreen == null) {
         if (e.getIndex2() == 1) {
            if (e.getIndex() == ((Bind)this.bindSetting2.getObject()).getIndex() && !((Bind)this.bindSetting2.getObject()).isFlag()) {
               this.flag = true;
            } else if (e.getIndex() == ((Bind)this.bindSetting.getObject()).getIndex() && !((Bind)this.bindSetting.getObject()).isFlag()) {
               this.flag2 = true;
            }
         }

      }
   }

   @EventHandler
   public void getBindSetting2(MouseButtonEvent e) {
      if (!isInputBlocked() && client.currentScreen == null) {
         if (e.getIndex2() == 1) {
            if (e.getIndex() == ((Bind)this.bindSetting2.getObject()).getIndex() && ((Bind)this.bindSetting2.getObject()).isFlag()) {
               this.flag = true;
            } else if (e.getIndex() == ((Bind)this.bindSetting.getObject()).getIndex() && ((Bind)this.bindSetting.getObject()).isFlag()) {
               this.flag2 = true;
            }
         }

      }
   }

   @EventHandler
   public void getFlag2(PlayerJumpEvent e) {
      if (!this.flag2 && !this.flag || !this.isBooleanSetting3()) {
         if (this.flag2) {
            this.getBooleanSetting2();
            this.flag2 = false;
         }

         if (this.flag) {
            this.getSettingGroup();
            this.flag = false;
         }

      }
   }

   public boolean isBooleanSetting3() {
      if (!(Boolean)this.booleanSetting3.getObject()) {
         return false;
      } else {
         Aura var1 = (Aura)Moonward.instance.moduleManager.getList(Aura.class);
         return var1 != null && var1.shouldWaitAfterAttack((long)(Float)this.sliderSetting.getObject());
      }
   }

   public void getSettingGroup() {
      if (this.settingGroup.getObject() == ElytraSwap.Inner01.VALUE_2) {
         this.perform01();
      } else {
         if (!client.player.isGliding()) {
            return;
         }

         WorldUtil02.perform08(Items.FIREWORK_ROCKET);
      }

   }

   public void perform01() {
      if (client.player.isGliding()) {
         if (client.player.getOffHandStack().getItem() == Items.FIREWORK_ROCKET) {
            client.interactionManager.interactItem(client.player, Hand.OFF_HAND);
         } else {
            int var1 = WorldUtil02.calculateValue13(Items.FIREWORK_ROCKET, 0, 35);
            if (var1 != -1) {
               int var2 = var1 < 9 ? 36 + var1 : var1;
               WorldUtil02.perform06(var2, 40);
               client.interactionManager.interactItem(client.player, Hand.OFF_HAND);
               WorldUtil02.perform06(var2, 40);
            }

         }
      }
   }

   public void getBooleanSetting2() {
      boolean var1 = client.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA;
      int var2 = var1 ? WorldUtil02.calculateValue05(9, 45) : WorldUtil02.calculateValue13(Items.ELYTRA, 9, 45);
      int var3 = var1 ? WorldUtil02.calculateValue05(0, 8) : WorldUtil02.calculateValue13(Items.ELYTRA, 0, 8);
      if (var2 == -1 && var3 == -1) {
         ChatUtil.sendClientMessage(var1 ? "Нагрудник не найден в инвентаре." : "Элитра не найдена в инвентаре.");
      } else {
         if ((Boolean)this.booleanSetting2.getObject()) {
            if (var3 != -1) {
               WorldUtil02.perform05(6, var3, (long)(Float)this.sliderSetting2.getObject(), true);
            }

            if (var3 == -1) {
               WorldUtil02.perform05(var2, 7, 65L, true);
               WorldUtil02.perform05(6, 7, 65L, true);
               WorldUtil02.perform05(var2, 7, 65L, true);
            }
         } else {
            if (var3 != -1) {
               WorldUtil02.perform06(6, var3);
               client.player.playerScreenHandler.sendContentUpdates();
            }

            if (var3 == -1) {
               WorldUtil02.perform06(var2, 7);
               WorldUtil02.perform06(6, 7);
               WorldUtil02.perform06(var2, 7);
               client.player.playerScreenHandler.sendContentUpdates();
            }
         }

         ChatUtil.sendClientMessage(var1 ? "Свапнул на нагрудник." : "Свапнул на элитру.");
      }
   }

   public static enum Inner01 implements SettingVisibility {
      VALUE_1("Дефолт"),
      VALUE_2("Левая рука");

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
