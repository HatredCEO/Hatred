package moonward.free.modules.impl.render;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.AttackEntityEvent;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.api.events.impl.WorldRenderEvent;
import moonward.free.managers.theme.Theme;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil04;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class Particles extends Module {
   public final BooleanSetting booleanSetting = new BooleanSetting("Радужные", false);
   public final BooleanSetting booleanSetting2 = new BooleanSetting("Несколько цветов", true, () -> !(Boolean)this.booleanSetting.getObject());
   public long timestamp = System.currentTimeMillis();
   public float floatValue = 0.0F;
   public final List<Inner01> list = new ArrayList();

   public Particles() {
      super("Particles", ModuleCategory.RENDER);
   }

   @EventHandler
   public void getTimestamp(AttackEntityEvent e) {
      if (!isInputBlocked()) {
         Entity var2 = e.getEntity();
         if (var2 != null) {
            long var3 = System.currentTimeMillis();
            float var5 = (float)(var3 - this.timestamp) / 1000.0F;
            this.timestamp = var3;
            this.floatValue += 0.15F * var5;
            if (this.floatValue > 1.0F) {
               --this.floatValue;
            }

            double var6 = var2.getX();
            double var8 = var2.getY() + (double)var2.getHeight() / 2.0;
            double var10 = var2.getZ();
            Random var12 = new Random();
            byte var13 = 40;

            for(int var14 = 0; var14 < var13; ++var14) {
               double var16 = var12.nextDouble();
               byte var15;
               if (var16 < 0.3) {
                  var15 = 1;
               } else if (var16 < 0.7) {
                  var15 = 2;
               } else {
                  var15 = 0;
               }

               double var18 = var12.nextDouble() * 3.141592653589793 * 2.0;
               double var20 = var12.nextDouble() * 0.4 + 0.1;
               double var24;
               double var26;
               double var28;
               if (var15 == 1) {
                  double var22 = 0.1 + var12.nextDouble() * 0.2;
                  var24 = Math.cos(var18) * var20 * var22;
                  var26 = 0.1 + var12.nextDouble() * 0.2;
                  var28 = Math.sin(var18) * var20 * var22;
               } else if (var15 == 2) {
                  double var40 = 1.2 + var12.nextDouble() * 0.8;
                  var24 = Math.cos(var18) * var20 * var40;
                  var26 = (var12.nextDouble() - 0.3) * var40;
                  var28 = Math.sin(var18) * var20 * var40;
               } else {
                  double var41 = 0.8 + var12.nextDouble() * 0.6;
                  double var30 = 0.3 + var12.nextDouble() * 0.4;
                  var24 = Math.cos(var18) * var20 * var41;
                  var26 = var30 * var41;
                  var28 = Math.sin(var18) * var20 * var41;
               }

               float var42 = 0.015F + var12.nextFloat() * 0.35F;
               double var31 = var6 + (var12.nextDouble() - 0.5) * 0.5;
               double var33 = var8 + (var12.nextDouble() - 0.5) * 0.5;
               double var35 = var10 + (var12.nextDouble() - 0.5) * 0.5;
               int var37;
               if ((Boolean)this.booleanSetting.getObject()) {
                  float var38 = (float)var14 / (float)var13 - this.floatValue;
                  if (var38 < 0.0F) {
                     ++var38;
                  }

                  Color var39 = Color.getHSBColor(var38, 0.59F, 1.0F);
                  var37 = RenderUtil01.calculateValue06(var39.getRed(), var39.getGreen(), var39.getBlue(), 255.0);
               } else if ((Boolean)this.booleanSetting2.getObject()) {
                  Theme var43 = ((HUD)Moonward.instance.moduleManager.getList(HUD.class)).modeSetting.getTheme();
                  int[] var44 = new int[]{var43.getInfinityAnimation(), var43.getInfinityAnimation2(), var43.calculateValue01(), var43.calculateValue02()};
                  var37 = var44[var12.nextInt(var44.length)];
               } else {
                  var37 = RenderUtil01.calculateValue15();
               }

               this.list.add(new Inner01(var31, var33, var35, var24, var26, var28, var42, var37, var15));
            }

         }
      }
   }

   @EventHandler
   public void getList(PlayerMotionEvent e) {
      if (!isInputBlocked()) {
         this.list.forEach(Inner01::getIndex);
         this.list.removeIf(Inner01::isIndex);
      }
   }

   @EventHandler
   public void getList(WorldRenderEvent.Inner02 e) {
      if (!isInputBlocked()) {
         if (!this.list.isEmpty()) {
            MatrixStack var2 = e.getMatrixStack();
            Vec3d var3 = client.getEntityRenderDispatcher().camera.getPos();
            float var4 = e.getRenderTickCounter().getTickDelta(true);
            Camera var5 = client.gameRenderer.getCamera();
            RenderUtil04.render01(Moonward.id("hud/glow.png"));
            BufferBuilder var6 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

            for(Inner01 var8 : this.list) {
               int var9 = var8.index3;
               float var10 = var8.getFloatValue3(var4);
               float var11 = var8.getFloatValue4(var4);
               int var12 = RenderUtil01.calculateValue02(var9);
               int var13 = RenderUtil01.calculateValue03(var9);
               int var14 = RenderUtil01.calculateValue04(var9);
               int var15 = (int)(255.0F * var10);
               int var16 = RenderUtil01.calculateValue06(var12, var13, var14, (double)var15);
               double var17 = var8.getDoubleValue4(var4) - var3.x;
               double var19 = var8.getDoubleValue5(var4) - var3.y;
               double var21 = var8.getDoubleValue6(var4) - var3.z;
               float var23 = var8.floatValue * 0.5F;
               var2.push();
               var2.translate(var17, var19, var21);
               var2.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-var5.getYaw()));
               var2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var5.getPitch()));
               var2.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var11));
               Matrix4f var24 = var2.peek().getPositionMatrix();
               var6.vertex(var24, var23, -var23, 0.0F).texture(0.0F, 1.0F).color(var16);
               var6.vertex(var24, -var23, -var23, 0.0F).texture(1.0F, 1.0F).color(var16);
               var6.vertex(var24, -var23, var23, 0.0F).texture(1.0F, 0.0F).color(var16);
               var6.vertex(var24, var23, var23, 0.0F).texture(0.0F, 0.0F).color(var16);
               var2.pop();
            }

            BufferRenderer.drawWithGlobalProgram(var6.end());
            BufferBuilder var27 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

            for(Inner01 var29 : this.list) {
               int var30 = var29.index3;
               float var31 = var29.getFloatValue3(var4);
               int var32 = RenderUtil01.calculateValue02(var30);
               int var33 = RenderUtil01.calculateValue03(var30);
               int var34 = RenderUtil01.calculateValue04(var30);
               int var35 = (int)(180.0F * var31);
               int var36 = RenderUtil01.calculateValue06(var32, var33, var34, (double)var35);
               double var37 = var29.getDoubleValue4(var4) - var3.x;
               double var38 = var29.getDoubleValue5(var4) - var3.y;
               double var39 = var29.getDoubleValue6(var4) - var3.z;
               float var40 = var29.floatValue * 0.5F;
               float var41 = var40 * 2.5F;
               var2.push();
               var2.translate(var37, var38, var39);
               var2.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-var5.getYaw()));
               var2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var5.getPitch()));
               float var25 = var29.getFloatValue4(var4);
               var2.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var25));
               Matrix4f var26 = var2.peek().getPositionMatrix();
               var27.vertex(var26, var41, -var41, 0.0F).texture(0.0F, 1.0F).color(var36);
               var27.vertex(var26, -var41, -var41, 0.0F).texture(1.0F, 1.0F).color(var36);
               var27.vertex(var26, -var41, var41, 0.0F).texture(1.0F, 0.0F).color(var36);
               var27.vertex(var26, var41, var41, 0.0F).texture(0.0F, 0.0F).color(var36);
               var2.pop();
            }

            BufferRenderer.drawWithGlobalProgram(var27.end());
            RenderUtil04.render02();
         }
      }
   }

   public static class Inner01 implements MinecraftAccess {
      public double doubleValue;
      public double doubleValue2;
      public double doubleValue3;
      public double doubleValue4;
      public double doubleValue5;
      public double doubleValue6;
      public double doubleValue7;
      public double doubleValue8;
      public double doubleValue9;
      public float floatValue;
      public int index;
      public int index2;
      public float floatValue2;
      public float floatValue3;
      public float floatValue4;
      public float floatValue5;
      public float floatValue6;
      public int index3;
      public int index4;
      public double doubleValue10;
      public double doubleValue11;
      public double doubleValue12;
      public double doubleValue13;
      public double doubleValue14;
      public double doubleValue15;
      public double doubleValue16;

      public Inner01(double x, double y, double z, double vx, double vy, double vz, float size, int baseColor, int movementType) {
         this.doubleValue = x;
         this.doubleValue2 = y;
         this.doubleValue3 = z;
         this.doubleValue4 = x;
         this.doubleValue5 = y;
         this.doubleValue6 = z;
         this.doubleValue7 = vx;
         this.doubleValue8 = vy;
         this.doubleValue9 = vz;
         this.floatValue = size;
         this.index = 0;
         this.index2 = 50 + (new Random()).nextInt(30);
         this.floatValue2 = 1.0F;
         this.floatValue3 = 1.0F;
         this.floatValue4 = (new Random()).nextFloat() * 360.0F;
         this.floatValue5 = this.floatValue4;
         this.floatValue6 = ((new Random()).nextFloat() - 0.5F) * 15.0F;
         this.index3 = baseColor;
         this.index4 = movementType;
         this.doubleValue10 = x;
         this.doubleValue11 = y;
         this.doubleValue12 = z;
         Random var16 = new Random();
         if (movementType == 1) {
            this.doubleValue13 = 0.5 + var16.nextDouble() * 1.5;
            this.doubleValue14 = var16.nextDouble() * 3.141592653589793 * 2.0;
            this.doubleValue15 = 0.05 + var16.nextDouble() * 0.1;
            this.doubleValue16 = var16.nextDouble() * 0.3;
         }

      }

      public void getIndex() {
         ++this.index;
         this.doubleValue4 = this.doubleValue;
         this.doubleValue5 = this.doubleValue2;
         this.doubleValue6 = this.doubleValue3;
         this.floatValue3 = this.floatValue2;
         this.floatValue5 = this.floatValue4;
         this.floatValue4 += this.floatValue6;
         if (this.index4 == 0) {
            this.doubleValue8 -= 0.08;
            this.doubleValue += this.doubleValue7;
            this.doubleValue2 += this.doubleValue8;
            this.doubleValue3 += this.doubleValue9;
            this.doubleValue7 *= 0.98;
            this.doubleValue8 *= 0.98;
            this.doubleValue9 *= 0.98;
         } else if (this.index4 == 1) {
            this.doubleValue14 += this.doubleValue15;
            this.doubleValue = this.doubleValue10 + Math.cos(this.doubleValue14) * this.doubleValue13;
            this.doubleValue3 = this.doubleValue12 + Math.sin(this.doubleValue14) * this.doubleValue13;
            this.doubleValue11 += this.doubleValue16 * 0.01;
            this.doubleValue2 = this.doubleValue11 + Math.sin(this.doubleValue14 * 2.0) * 0.2;
            this.doubleValue13 *= 0.995;
         } else if (this.index4 == 2) {
            this.doubleValue += this.doubleValue7;
            this.doubleValue2 += this.doubleValue8;
            this.doubleValue3 += this.doubleValue9;
            this.doubleValue7 *= 0.96;
            this.doubleValue8 *= 0.96;
            this.doubleValue9 *= 0.96;
            this.doubleValue8 -= 0.02;
         }

         if (client.world != null && this.index4 != 1) {
            float var1 = this.floatValue * 0.5F;
            BlockPos var2 = new BlockPos((int)Math.floor(this.doubleValue), (int)Math.floor(this.doubleValue2), (int)Math.floor(this.doubleValue3));
            if (this.doubleValue8 < 0.0) {
               BlockPos var3 = var2.down();
               if (!client.world.isAir(var3) && client.world.getBlockState(var3).isSolid()) {
                  double var4 = (double)var3.getY() + 1.0;
                  if (this.doubleValue2 - (double)var1 <= var4) {
                     this.doubleValue8 = -this.doubleValue8 * 0.9;
                     this.doubleValue7 *= 0.9;
                     this.doubleValue9 *= 0.9;
                     this.doubleValue2 = Math.max(this.doubleValue2, var4 + (double)var1);
                  }
               }
            }

            if (this.doubleValue8 > 0.0) {
               BlockPos var8 = var2.up();
               if (!client.world.isAir(var8) && client.world.getBlockState(var8).isSolid()) {
                  double var11 = (double)var8.getY();
                  if (this.doubleValue2 + (double)var1 >= var11) {
                     this.doubleValue8 = -this.doubleValue8 * 0.9;
                     this.doubleValue7 *= 0.9;
                     this.doubleValue9 *= 0.9;
                     this.doubleValue2 = Math.min(this.doubleValue2, var11 - (double)var1);
                  }
               }
            }

            if (Math.abs(this.doubleValue7) > 0.001) {
               BlockPos var9 = this.doubleValue7 > 0.0 ? var2.east() : var2.west();
               if (!client.world.isAir(var9) && client.world.getBlockState(var9).isSolid()) {
                  double var12 = this.doubleValue7 > 0.0 ? (double)var9.getX() : (double)var9.getX() + 1.0;
                  if (this.doubleValue7 > 0.0 && this.doubleValue + (double)var1 >= var12) {
                     this.doubleValue7 = -this.doubleValue7 * 0.9;
                     this.doubleValue8 *= 0.9;
                     this.doubleValue9 *= 0.9;
                     this.doubleValue = Math.max(this.doubleValue, var12 - (double)var1);
                  } else if (this.doubleValue7 < 0.0 && this.doubleValue - (double)var1 <= var12) {
                     this.doubleValue7 = -this.doubleValue7 * 0.9;
                     this.doubleValue8 *= 0.9;
                     this.doubleValue9 *= 0.9;
                     this.doubleValue = Math.min(this.doubleValue, var12 + (double)var1);
                  }
               }
            }

            if (Math.abs(this.doubleValue9) > 0.001) {
               BlockPos var10 = this.doubleValue9 > 0.0 ? var2.south() : var2.north();
               if (!client.world.isAir(var10) && client.world.getBlockState(var10).isSolid()) {
                  double var13 = this.doubleValue9 > 0.0 ? (double)var10.getZ() : (double)var10.getZ() + 1.0;
                  if (this.doubleValue9 > 0.0 && this.doubleValue3 + (double)var1 >= var13) {
                     this.doubleValue9 = -this.doubleValue9 * 0.9;
                     this.doubleValue7 *= 0.9;
                     this.doubleValue8 *= 0.9;
                     this.doubleValue3 = Math.max(this.doubleValue3, var13 - (double)var1);
                  } else if (this.doubleValue9 < 0.0 && this.doubleValue3 - (double)var1 <= var13) {
                     this.doubleValue9 = -this.doubleValue9 * 0.9;
                     this.doubleValue7 *= 0.9;
                     this.doubleValue8 *= 0.9;
                     this.doubleValue3 = Math.min(this.doubleValue3, var13 + (double)var1);
                  }
               }
            }
         }

         float var6 = (float)this.index / (float)this.index2;
         this.floatValue2 = 1.0F - var6;
         if (var6 > 0.8F) {
            float var7 = (var6 - 0.8F) / 0.2F;
            this.floatValue2 *= 1.0F - var7 * var7;
         }

      }

      public boolean isIndex() {
         return this.index >= this.index2 || this.floatValue2 <= 0.0F;
      }

      public double getDoubleValue4(float tickDelta) {
         return MathHelper.lerp((double)tickDelta, this.doubleValue4, this.doubleValue);
      }

      public double getDoubleValue5(float tickDelta) {
         return MathHelper.lerp((double)tickDelta, this.doubleValue5, this.doubleValue2);
      }

      public double getDoubleValue6(float tickDelta) {
         return MathHelper.lerp((double)tickDelta, this.doubleValue6, this.doubleValue3);
      }

      public float getFloatValue3(float tickDelta) {
         return MathHelper.lerp(tickDelta, this.floatValue3, this.floatValue2);
      }

      public float getFloatValue4(float tickDelta) {
         float var2 = this.floatValue4 - this.floatValue5;
         if (var2 > 180.0F) {
            var2 -= 360.0F;
         }

         if (var2 < -180.0F) {
            var2 += 360.0F;
         }

         return this.floatValue5 + var2 * tickDelta;
      }
   }
}
