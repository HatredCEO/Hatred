package moonward.free.modules.impl.combat;

import java.util.LinkedList;
import java.util.Queue;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.BlockCollisionEvent;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.utils.math.MathUtil03;
import moonward.free.utils.rotations.Rotation;
import moonward.free.utils.rotations.RotationController;
import moonward.free.utils.world.WorldUtil02;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class AutoExplosion extends Module {
   public BooleanSetting booleanSetting = new BooleanSetting("Не взрывать себя", true);
   public final MathUtil03 mathUtil03 = new MathUtil03();
   public BlockPos blockPos;
   public boolean flag;
   public boolean flag2;
   public BlockHitResult blockHitResult;
   public BlockPos blockPos2;
   public final Queue<BlockPos> queue = new LinkedList();

   public AutoExplosion() {
      super("AutoExplosion", ModuleCategory.COMBAT);
   }

   @EventHandler
   public void getMathUtil03(BlockCollisionEvent e) {
      if (!isInputBlocked()) {
         if (!client.player.isGliding() && !client.player.isUsingItem() && this.mathUtil03.isTimestamp()) {
            this.blockPos2 = e.getBlockPos();
            BlockPos var2 = this.blockPos2.up();
            this.blockPos = var2;
            if (!((double)var2.getY() <= client.player.getY()) || !(Boolean)this.booleanSetting.getObject()) {
               Direction var3 = this.createDirection01(this.blockPos2);
               if (client.world.getBlockState(var2).isAir() && WorldUtil02.calculateValue13(Items.END_CRYSTAL, 0, 9) != -1) {
                  Vec3d var4 = new Vec3d((double)var2.getX(), (double)var2.getY(), (double)var2.getZ());
                  this.blockHitResult = new BlockHitResult(var4, var3, this.blockPos2, false);
                  if (client.player.getEyePos().distanceTo(var4) <= 5.0) {
                     this.flag2 = true;
                  }
               }

            }
         }
      }
   }

   @EventHandler
   public void getFlag2(ClientStopEvent e) {
      if (!isInputBlocked()) {
         if (this.flag2) {
            int var2 = client.player.getInventory().selectedSlot;
            RotationController.perform03(new Rotation(this.getValues01(new Box(this.blockPos2))[0], this.getValues01(new Box(this.blockPos2))[1]), 360.0F, 360.0F, 0, 5);
            client.player.getInventory().selectedSlot = WorldUtil02.calculateValue13(Items.END_CRYSTAL, 0, 8);
            client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, this.blockHitResult);
            this.queue.add(this.blockPos);
            client.player.getInventory().selectedSlot = var2;
            this.mathUtil03.setTimestamp(System.currentTimeMillis() + 200L);
            this.flag2 = false;
         }

         if (this.flag) {
            if (!(Boolean)this.booleanSetting.getObject() || (double)this.blockPos.getY() > client.player.getY()) {
               Box var4 = new Box(this.blockPos);
               RotationController.perform03(new Rotation(this.getValues01(var4)[0], this.getValues01(var4)[1]), 360.0F, 360.0F, 0, 4);
               EndCrystalEntity var3 = (EndCrystalEntity)client.world.getEntitiesByClass(EndCrystalEntity.class, (new Box(this.blockPos)).expand(1.0), (c) -> true).stream().findFirst().orElse((Object)null);
               if (var3 != null && client.player.distanceTo(var3) <= 4.0F) {
                  client.interactionManager.attackEntity(client.player, var3);
                  client.player.swingHand(Hand.MAIN_HAND);
               }
            }

            this.flag = false;
         }

      }
   }

   public float[] getValues01(Box box) {
      Vec3d var2 = client.player.getCameraPosVec(1.0F);
      Vec3d var3 = null;
      double var4 = 1.7976931348623157E308;

      for(double var6 = box.minX; var6 <= box.maxX; var6 += 0.1) {
         for(double var8 = box.minY; var8 <= box.maxY; var8 += 0.1) {
            for(double var10 = box.minZ; var10 <= box.maxZ; var10 += 0.1) {
               Vec3d var12 = new Vec3d(var6, var8, var10);
               double var13 = var2.squaredDistanceTo(var12);
               if (var13 < var4) {
                  var4 = var13;
                  var3 = var12;
               }
            }
         }
      }

      if (var3 == null) {
         var3 = box.getCenter();
      }

      double var16 = var3.x - var2.x;
      double var17 = var3.y - var2.y;
      double var18 = var3.z - var2.z;
      double var19 = Math.sqrt(var16 * var16 + var18 * var18);
      float var14 = (float)Math.toDegrees(Math.atan2(var18, var16)) - 90.0F;
      float var15 = (float)(-Math.toDegrees(Math.atan2(var17, var19)));
      return new float[]{var14, var15};
   }

   public Direction createDirection01(BlockPos obsidianPos) {
      Vec3d var2 = new Vec3d(client.player.getX(), client.player.getEyeY(), client.player.getZ());
      Vec3d var3 = new Vec3d((double)obsidianPos.getX() + 0.5, (double)obsidianPos.getY(), (double)obsidianPos.getZ() + 0.5);
      double var4 = var3.x - var2.x;
      double var6 = var3.y - var2.y;
      double var8 = var3.z - var2.z;
      if (Math.abs(var6) > Math.abs(var4) && Math.abs(var6) > Math.abs(var8)) {
         return var6 > 0.0 ? Direction.DOWN : Direction.UP;
      } else if (Math.abs(var4) > Math.abs(var8)) {
         return var4 > 0.0 ? Direction.WEST : Direction.EAST;
      } else {
         return var8 > 0.0 ? Direction.NORTH : Direction.SOUTH;
      }
   }

   @EventHandler
   public void getQueue(PacketSendEvent e) {
      if (!isInputBlocked()) {
         Packet var3 = e.getPacket();
         if (var3 instanceof EntitySpawnS2CPacket) {
            EntitySpawnS2CPacket var2 = (EntitySpawnS2CPacket)var3;
            EntityType var11 = var2.getEntityType();
            if (var11 == EntityType.END_CRYSTAL) {
               double var4 = var2.getX();
               double var6 = var2.getY();
               double var8 = var2.getZ();
               BlockPos var10 = BlockPos.ofFloored(var4, var6, var8);
               if (this.queue.contains(var10) && client.player.squaredDistanceTo(var4, var6, var8) < 16.0 && !client.player.isGliding() && !client.player.isUsingItem()) {
                  this.blockPos = var10;
                  this.flag = true;
                  this.queue.remove(var10);
               }
            }
         }

      }
   }
}
