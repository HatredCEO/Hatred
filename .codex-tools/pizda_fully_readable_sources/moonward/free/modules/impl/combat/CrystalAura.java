package moonward.free.modules.impl.combat;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.api.events.impl.WorldRenderEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.MultiBooleanSetting;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.math.MathUtil03;
import moonward.free.utils.render.RenderUtil03;
import moonward.free.utils.rotations.Rotation;
import moonward.free.utils.rotations.RotationController;
import moonward.free.utils.rotations.RotationUtil;
import moonward.free.utils.world.WorldUtil02;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class CrystalAura extends Module {
   public final MultiBooleanSetting multiBooleanSetting = new MultiBooleanSetting("Настройки", new BooleanSetting[]{new BooleanSetting("Не взрывать себя", true), new BooleanSetting("Коррекция движения", true), new BooleanSetting("Игрок в падении", true), new BooleanSetting("Подсветка блока", true)});
   public final SettingGroup<Inner01> settingGroup;
   public final SliderSetting sliderSetting;
   public final SliderSetting sliderSetting2;
   public final BooleanSetting booleanSetting;
   public final BooleanSetting booleanSetting2;
   public final BooleanSetting booleanSetting3;
   public final MathUtil03 mathUtil03;
   public final MathUtil03 mathUtil032;
   public final MathUtil03 mathUtil033;
   public final List<BlockPos> list;
   public EndCrystalEntity endCrystalEntity;
   public BlockPos blockPos;
   public Vec3d vec3d;
   public boolean flag;
   public Vec3d vec3d2;
   public static final double doubleValue = 12.0;
   public static final double doubleValue2 = 2.5;

   public CrystalAura() {
      super("CrystalAura", ModuleCategory.COMBAT);
      this.settingGroup = new SettingGroup<Inner01>("Тип радиуса", CrystalAura.Inner01.VALUE_1);
      this.sliderSetting = new SliderSetting("Радиус", 5.0F, 2.5F, 6.0F, 0.05F, () -> this.settingGroup.getObject() == CrystalAura.Inner01.VALUE_1);
      this.sliderSetting2 = new SliderSetting("Задержка", 100.0F, 0.0F, 500.0F, 1.0F);
      this.booleanSetting = new BooleanSetting("Брать кристалл в левую руку", true);
      this.booleanSetting2 = new BooleanSetting("Проверка региона", true);
      this.booleanSetting3 = new BooleanSetting("Ставить в несколько мест", true);
      this.mathUtil03 = new MathUtil03();
      this.mathUtil032 = new MathUtil03();
      this.mathUtil033 = new MathUtil03();
      this.list = new ArrayList();
   }

   @EventHandler
   public void getBooleanSetting2(PacketSendEvent event) {
      if ((Boolean)this.booleanSetting2.getObject()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof GameMessageS2CPacket) {
            GameMessageS2CPacket var2 = (GameMessageS2CPacket)var3;
            String var4 = var2.content().getString();
            if (var4.contains("can't place that block here")) {
               this.flag = true;
               this.vec3d2 = client.player.getPos();
            }

         }
      }
   }

   @EventHandler
   public void getFlag(ClientStopEvent event) {
      if (!isInputBlocked()) {
         if (this.flag && this.vec3d2 != null) {
            if (client.player.getPos().distanceTo(this.vec3d2) < 12.0) {
               return;
            }

            this.flag = false;
            this.vec3d2 = null;
         }

         if (!(Boolean)this.multiBooleanSetting.createBooleanSetting01("Игрок в падении").getObject() || !(client.player.fallDistance > 2.5F)) {
            this.getBooleanSetting();
            double var2 = this.getSettingGroup();
            this.endCrystalEntity = this.createEndCrystalEntity01(var2);
            if (this.endCrystalEntity != null && this.mathUtil03.isTimestamp((long)(Float)this.sliderSetting2.getObject())) {
               this.perform01(this.endCrystalEntity);
               this.mathUtil03.setTimestamp();
            }

            this.blockPos = null;
            double var4 = 0.0;

            for(Entity var7 : client.world.getEntities()) {
               if (var7 instanceof LivingEntity) {
                  LivingEntity var8 = (LivingEntity)var7;
                  if (var7 != client.player && var7.isAlive()) {
                     BlockPos var9 = this.getMultiBooleanSetting(var8, var2);
                     if (var9 != null) {
                        double var10 = this.calculateValue01(var9, var7);
                        if ((!(Boolean)this.multiBooleanSetting.createBooleanSetting01("Не взрывать себя").getObject() || !(this.calculateValue01(var9, client.player) > 6.0)) && var10 > var4) {
                           var4 = var10;
                           this.blockPos = var9;
                        }
                     }
                  }
               }
            }

            this.list.clear();
            if (this.blockPos != null) {
               this.vec3d = Vec3d.ofCenter(this.blockPos);
               this.perform02(this.vec3d, 4);
               this.list.add(this.blockPos);
               if ((Boolean)this.booleanSetting3.getObject()) {
                  ArrayList var15 = new ArrayList();
                  BlockPos[] var17 = new BlockPos[]{this.blockPos.north(), this.blockPos.south(), this.blockPos.east(), this.blockPos.west(), this.blockPos.north().east(), this.blockPos.north().west(), this.blockPos.south().east(), this.blockPos.south().west()};

                  for(BlockPos var11 : var17) {
                     if (this.checkCondition02(var11, var2)) {
                        boolean var12 = false;

                        for(BlockPos var14 : this.list) {
                           if (var14.getSquaredDistance(var11) < 6.25) {
                              var12 = true;
                              break;
                           }
                        }

                        if (!var12) {
                           var15.add(var11);
                        }
                     }
                  }

                  Collections.shuffle(var15);

                  for(BlockPos var22 : var15) {
                     if (this.list.size() >= 3) {
                        break;
                     }

                     this.list.add(var22);
                  }
               }
            }

            if (!this.list.isEmpty() && this.mathUtil032.isTimestamp(50L)) {
               for(BlockPos var18 : this.list) {
                  this.getBooleanSetting(var18);
               }

               this.list.clear();
               this.mathUtil032.setTimestamp();
            }

         }
      }
   }

   @EventHandler
   public void getMultiBooleanSetting(WorldRenderEvent.Inner02 event) {
      if ((Boolean)this.multiBooleanSetting.createBooleanSetting01("Подсветка блока").getObject() && this.vec3d != null) {
         RenderUtil03.getFlag(event.getMatrixStack(), new Box(BlockPos.ofFloored(this.vec3d)), new Color(200, 80, 255, 200));

         for(BlockPos var3 : this.list) {
            RenderUtil03.getFlag(event.getMatrixStack(), new Box(var3), new Color(80, 180, 255, 170));
         }

      }
   }

   public void onDisable() {
      this.setBlockPos();
      super.onDisable();
   }

   public void getBooleanSetting() {
      if ((Boolean)this.booleanSetting.getObject() && this.mathUtil033.isTimestamp(200L)) {
         if (!client.player.getOffHandStack().isOf(Items.END_CRYSTAL)) {
            if (!client.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
               int var1 = WorldUtil02.calculateValue07(Items.END_CRYSTAL);
               if (var1 != -1) {
                  if (var1 >= 0 && var1 <= 8) {
                     WorldUtil02.perform06(45, var1);
                  } else {
                     WorldUtil02.perform06(var1, 40);
                  }
               }

               this.mathUtil033.setTimestamp();
            }
         }
      }
   }

   public double getSettingGroup() {
      return this.settingGroup.getObject() == CrystalAura.Inner01.VALUE_2 ? 3.6 : (double)(Float)this.sliderSetting.getObject();
   }

   public void perform01(Entity crystal) {
      if (crystal != null) {
         if (this.checkCondition01(crystal)) {
            this.perform02(crystal.getPos().add(0.0, 0.5, 0.0), 4);
            client.interactionManager.attackEntity(client.player, crystal);
            client.player.swingHand(Hand.MAIN_HAND);
         }
      }
   }

   public boolean checkCondition01(Entity crystal) {
      if (crystal != null && client.player != null && client.world != null) {
         Vec3d var2 = client.player.getEyePos();
         Vec3d var3 = crystal.getPos().add(0.0, 0.5, 0.0);
         BlockHitResult var4 = client.world.raycast(new RaycastContext(var2, var3, ShapeType.COLLIDER, FluidHandling.NONE, client.player));
         return var4.getType() == Type.MISS || var4.getPos().distanceTo(var3) < 0.5;
      } else {
         return false;
      }
   }

   public BlockPos getMultiBooleanSetting(LivingEntity target, double maxDist) {
      BlockPos var4 = target.getBlockPos();
      BlockPos[] var5 = new BlockPos[]{var4.north(), var4.south(), var4.east(), var4.west(), var4.north().east(), var4.north().west(), var4.south().east(), var4.south().west(), var4.up(), var4.up().north(), var4.up().south(), var4.up().east(), var4.up().west(), var4.up().north().east(), var4.up().north().west(), var4.up().south().east(), var4.up().south().west()};
      BlockPos var6 = null;
      double var7 = 0.0;

      for(BlockPos var12 : var5) {
         BlockPos var13 = var12.down();
         if (!var13.equals(client.player.getBlockPos().down()) && this.checkCondition02(var13, maxDist)) {
            double var14 = (double)var13.getY() + 1.0;
            double var16 = target.getY();
            double var18 = target.getEyeY();
            boolean var20 = var16 >= var14 - 0.5 || !target.isOnGround() && var16 <= var14 && var18 >= var14;
            if (var20) {
               double var21 = this.calculateValue01(var13, target);
               double var23 = this.calculateValue01(var13, client.player);
               if ((!(Boolean)this.multiBooleanSetting.createBooleanSetting01("Не взрывать себя").getObject() || !(var23 > 6.0)) && var21 > var7) {
                  var7 = var21;
                  var6 = var13;
               }
            }
         }
      }

      return var6;
   }

   public boolean checkCondition02(BlockPos baseBlock, double maxDist) {
      if (client.world != null && client.player != null) {
         Block var4 = client.world.getBlockState(baseBlock).getBlock();
         if (var4 != Blocks.OBSIDIAN && var4 != Blocks.BEDROCK) {
            return false;
         } else {
            BlockPos var5 = baseBlock.up();
            BlockPos var6 = baseBlock.up(2);
            if (client.world.getBlockState(var5).isAir() && client.world.getBlockState(var6).isAir()) {
               if (client.player.getPos().distanceTo(Vec3d.ofCenter(baseBlock)) > maxDist) {
                  return false;
               } else {
                  Box var7 = new Box((double)var5.getX(), (double)var5.getY(), (double)var5.getZ(), (double)(var5.getX() + 1), (double)(var5.getY() + 1), (double)(var5.getZ() + 1));

                  for(Entity var9 : client.world.getOtherEntities((Entity)null, var7)) {
                     if (var9 instanceof EndCrystalEntity) {
                        return false;
                     }
                  }

                  return true;
               }
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public void getBooleanSetting(BlockPos pos) {
      if (pos != null && client.player != null && client.interactionManager != null) {
         if (this.checkCondition03(pos)) {
            this.perform02(Vec3d.ofCenter(pos).add(0.0, 0.5, 0.0), 5);
            int var2 = WorldUtil02.calculateValue08(Items.END_CRYSTAL);
            if ((Boolean)this.booleanSetting.getObject() || var2 != -1) {
               int var3 = client.player.getInventory().selectedSlot;
               Hand var4 = Hand.MAIN_HAND;
               if ((Boolean)this.booleanSetting.getObject() && client.player.getOffHandStack().isOf(Items.END_CRYSTAL)) {
                  var4 = Hand.OFF_HAND;
               } else {
                  if (var2 == -1) {
                     return;
                  }

                  client.player.getInventory().selectedSlot = var2;
               }

               BlockHitResult var5 = new BlockHitResult(Vec3d.of(pos).add(0.5, 1.0, 0.5), Direction.UP, pos, false);
               client.interactionManager.interactBlock(client.player, var4, var5);
               client.player.swingHand(var4);
               if (var4 == Hand.MAIN_HAND) {
                  client.player.getInventory().selectedSlot = var3;
               }

            }
         }
      }
   }

   public boolean checkCondition03(BlockPos pos) {
      if (pos != null && client.player != null && client.world != null) {
         Vec3d var2 = client.player.getEyePos();
         Vec3d var3 = Vec3d.ofCenter(pos).add(0.0, 0.5, 0.0);
         BlockHitResult var4 = client.world.raycast(new RaycastContext(var2, var3, ShapeType.COLLIDER, FluidHandling.NONE, client.player));
         return var4.getType() == Type.MISS || var4.getBlockPos().equals(pos);
      } else {
         return false;
      }
   }

   public EndCrystalEntity createEndCrystalEntity01(double maxDist) {
      EndCrystalEntity var3 = null;
      double var4 = 1.7976931348623157E308;

      for(Entity var7 : client.world.getEntities()) {
         if (var7 instanceof EndCrystalEntity var8) {
            if (var8.isAlive()) {
               double var9 = client.player.squaredDistanceTo(var8);
               if (var9 <= maxDist * maxDist && var9 < var4) {
                  var3 = var8;
                  var4 = var9;
               }
            }
         }
      }

      return var3;
   }

   public double calculateValue01(BlockPos pos, Entity target) {
      if (target != null && client.world != null) {
         double var3 = target.squaredDistanceTo(Vec3d.ofCenter(pos));
         if (var3 > 12.0) {
            return 0.0;
         } else {
            double var5 = 1.0 - var3 / 12.0;
            return Math.max(0.0, var5 * 12.0);
         }
      } else {
         return 0.0;
      }
   }

   public void perform02(Vec3d vec, int priority) {
      Vec2f var3 = RotationUtil.createVec2f02(vec);
      RotationController.perform03(new Rotation(var3.x, var3.y), 360.0F, 360.0F, 0, priority);
   }

   public void setBlockPos() {
      this.blockPos = null;
      this.endCrystalEntity = null;
      this.vec3d = null;
      this.list.clear();
      this.mathUtil03.setTimestamp();
      this.mathUtil032.setTimestamp();
      this.flag = false;
      this.vec3d2 = null;
   }

   public static enum Inner01 implements SettingVisibility {
      VALUE_1("Свой"),
      VALUE_2("Grim");

      public final String text;

      public Inner01(String name) {
         this.text = name;
      }

      public String getName() {
         return this.text;
      }
   }
}
