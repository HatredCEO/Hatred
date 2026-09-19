package moonward.free.modules.impl.movement;

import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.utils.network.PacketUtil;
import moonward.free.utils.other.ClientUtil08;
import moonward.free.utils.world.WorldUtil02;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.screen.slot.SlotActionType;

public class GuiMove extends Module {
   public final BooleanSetting booleanSetting = new BooleanSetting("Замедление", false);

   public GuiMove() {
      super("GuiMove", ModuleCategory.MOVEMENT);
   }

   @EventHandler
   public void getBooleanSetting(PlayerMotionEvent e) {
      if (!isInputBlocked()) {
         if (WorldUtil02.list.isEmpty()) {
            if (client.currentScreen == null) {
               ClientUtil08.flag = false;
            }

            if (!(client.currentScreen instanceof InventoryScreen) || client.player.currentScreenHandler.getSlot(1).getStack().isEmpty() && client.player.currentScreenHandler.getSlot(2).getStack().isEmpty() && client.player.currentScreenHandler.getSlot(3).getStack().isEmpty() && client.player.currentScreenHandler.getSlot(4).getStack().isEmpty()) {
               if ((client.player.currentScreenHandler.getCursorStack().isEmpty() || !(Boolean)this.booleanSetting.getObject()) && !ClientUtil08.flag) {
                  if (client.currentScreen != null && !(client.currentScreen instanceof ChatScreen)) {
                     for(KeyBinding var5 : new KeyBinding[]{client.options.forwardKey, client.options.backKey, client.options.leftKey, client.options.rightKey, client.options.jumpKey, client.options.sprintKey}) {
                        var5.setPressed(InputUtil.isKeyPressed(client.getWindow().getHandle(), InputUtil.fromTranslationKey(var5.getBoundKeyTranslationKey()).getCode()));
                     }
                  }

               }
            }
         }
      }
   }

   @EventHandler
   public void getBooleanSetting(PacketSendEvent e) {
      if (!isInputBlocked()) {
         if ((Boolean)this.booleanSetting.getObject()) {
            Packet var3 = e.getPacket();
            if (var3 instanceof ClickSlotC2SPacket) {
               ClickSlotC2SPacket var2 = (ClickSlotC2SPacket)var3;
               if (client.currentScreen instanceof InventoryScreen) {
                  if (var2.getActionType() == SlotActionType.PICKUP) {
                     ClientUtil08.flag = true;
                  }

                  WorldUtil02.getList(new WorldUtil02.Inner07(45L, 0L, () -> {
                     PacketUtil.sendPacket(var2);
                     if (var2.getActionType() == SlotActionType.SWAP && var2.getSlot() != 1 && var2.getSlot() != 2 && var2.getSlot() != 3 && var2.getSlot() != 4 || var2.getActionType() == SlotActionType.QUICK_MOVE) {
                        PacketUtil.sendPacket(new CloseHandledScreenC2SPacket(0));
                     }

                  }));
                  e.cancel();
               }
            }

            if (e.getPacket() instanceof CloseHandledScreenC2SPacket) {
               WorldUtil02.getList(new WorldUtil02.Inner07(10L, 0L, () -> {
               }));
            }

         }
      }
   }
}
