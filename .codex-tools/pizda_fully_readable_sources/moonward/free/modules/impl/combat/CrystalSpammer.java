package moonward.free.modules.impl.combat;

import java.util.Comparator;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.api.events.impl.KeyboardEvent;
import moonward.free.api.events.impl.MouseButtonEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.api.Bind;
import moonward.free.modules.settings.impl.BindSetting;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.EndCrystalItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult.SwingSource;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class CrystalSpammer extends Module {
   public final BindSetting bindSetting = new BindSetting("Клавиша спама", new Bind(-1, false));
   public boolean flag;
   public int index = 0;
   public boolean flag2;

   public CrystalSpammer() {
      super("CrystalSpammer", ModuleCategory.COMBAT);
   }

   @EventHandler
   public void getFlag(ClientStopEvent e) {
      if (this.flag && client.player != null && client.world != null) {
         ClientPlayerEntity var2 = client.player;
         if (this.checkCondition01(var2)) {
            this.setFlag2();
            if (client.crosshairTarget.getType() == Type.ENTITY) {
               HitResult var4 = client.crosshairTarget;
               if (var4 instanceof EntityHitResult) {
                  EntityHitResult var3 = (EntityHitResult)var4;
                  client.interactionManager.attackEntity(client.player, var3.getEntity());
                  var2.swingHand(Hand.MAIN_HAND);
               }
            }

         }
      }
   }

   @EventHandler
   public void getBindSetting(KeyboardEvent e) {
      if (client.currentScreen == null) {
         if (e.getIndex() == ((Bind)this.bindSetting.getObject()).getIndex() && !((Bind)this.bindSetting.getObject()).isFlag() && !((Bind)this.bindSetting.getObject()).isIndex()) {
            this.flag = e.getIndex2() == 1 || e.getIndex2() == 2;
         }

      }
   }

   @EventHandler
   public void getBindSetting(MouseButtonEvent e) {
      if (client.currentScreen == null) {
         if (e.getIndex() == ((Bind)this.bindSetting.getObject()).getIndex() && ((Bind)this.bindSetting.getObject()).isFlag() && !((Bind)this.bindSetting.getObject()).isIndex()) {
            this.flag = e.getIndex2() == 1 || e.getIndex2() == 2;
         }

      }
   }

   public boolean checkCondition01(ClientPlayerEntity player) {
      ItemStack var2 = player.getMainHandStack();
      if (var2.getItem() instanceof EndCrystalItem) {
         return true;
      } else {
         for(int var3 = 0; var3 < 9; ++var3) {
            if (player.getInventory().getStack(var3).getItem() instanceof EndCrystalItem) {
               player.getInventory().selectedSlot = var3;
               return true;
            }
         }

         return false;
      }
   }

   public BlockPos createBlockPos01(ClientPlayerEntity player) {
      BlockHitResult var2 = client.world.raycast(new RaycastContext(player.getCameraPosVec(1.0F), player.getCameraPosVec(1.0F).add(player.getRotationVec(1.0F).multiply(20.0)), ShapeType.COLLIDER, FluidHandling.NONE, player));
      if (((HitResult)var2).getType() == Type.BLOCK) {
         BlockHitResult var3 = var2;
         BlockPos var4 = var3.getBlockPos();
         if (client.world.getBlockState(var4).isOf(Blocks.OBSIDIAN)) {
            return var4;
         }
      }

      return null;
   }

   public boolean setFlag2() {
      if (client.interactionManager != null && client.player != null) {
         if (client.crosshairTarget != null && client.crosshairTarget.getType() == Type.BLOCK) {
            BlockHitResult var1 = (BlockHitResult)client.crosshairTarget;
            ItemStack var2 = client.player.getStackInHand(Hand.MAIN_HAND);
            int var3 = var2.getCount();
            ActionResult var4 = client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, var1);
            if (var4 instanceof ActionResult.Success) {
               ActionResult.Success var5 = (ActionResult.Success)var4;
               if (var5.swingSource() == SwingSource.CLIENT) {
                  client.player.swingHand(Hand.MAIN_HAND);
                  if (!var2.isEmpty() && (var2.getCount() != var3 || client.interactionManager.hasCreativeInventory())) {
                     client.gameRenderer.firstPersonRenderer.resetEquipProgress(Hand.MAIN_HAND);
                  }
               }
            }

            this.flag2 = true;
         }

         return true;
      } else {
         return false;
      }
   }

   public void perform01(ClientPlayerEntity player) {
      EndCrystalEntity var2 = (EndCrystalEntity)client.world.getEntitiesByClass(EndCrystalEntity.class, player.getBoundingBox().expand(6.0), (e) -> true).stream().min(Comparator.comparingDouble((c) -> c.squaredDistanceTo(player))).orElse((Object)null);
      if (var2 != null && client.interactionManager != null) {
         client.interactionManager.attackEntity(player, var2);
         player.swingHand(Hand.MAIN_HAND);
      }

   }
}
