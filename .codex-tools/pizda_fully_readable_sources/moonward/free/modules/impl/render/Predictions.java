package moonward.free.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.HudRenderEvent;
import moonward.free.api.events.impl.WorldRenderEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.RenderUtil08;
import moonward.free.utils.render.fonts.Font01;
import moonward.free.utils.world.WorldUtil04;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.lwjgl.opengl.GL11;

public class Predictions extends Module {
   public final SliderSetting sliderSetting = new SliderSetting("Толщина линии", 1.5F, 0.5F, 5.0F, 0.1F);
   public final BooleanSetting booleanSetting = new BooleanSetting("Эндер-жемчуг", true);
   public final BooleanSetting booleanSetting2 = new BooleanSetting("Выброшенные предметы", true);
   public final List<Inner01> list = new ArrayList();

   public Predictions() {
      super("Predictions", ModuleCategory.RENDER);
   }

   @EventHandler
   public void getList(HudRenderEvent e) {
      for(Inner01 var3 : this.list) {
         Vec3d var4 = var3.vec3d;
         Vec3d var5 = WorldUtil04.getMatrix4f(var4);
         if (var5.z > 0.0 && var5.z < 1.0) {
            int var6 = var3.index;
            if (var6 > 0) {
               double var7 = (double)(var6 * 50) / 1000.0;
               String var9 = String.format("%.1f сек.", var7);
               float var10 = Font01.fontRenderer2.getWidth(var9, 6.5F);
               float var11 = (float)(var5.getX() - (double)(var10 / 2.0F));
               float var12 = (float)var5.getY();
               RenderUtil02.render01(var11 - 3.0F, var12 - 0.5F, var10 + 6.0F, 11.0F, 0.0F, RenderUtil01.calculateValue06(0, 0, 0, 123.0));
               RenderUtil02.render33(Font01.fontRenderer2.getFont(6.5F), var9, var11, var12 + 1.0F, -1);
            }
         }
      }

   }

   @EventHandler
   public void getSliderSetting(WorldRenderEvent.Inner02 event) {
      MatrixStack var2 = event.getMatrixStack();
      Vec3d var3 = client.getEntityRenderDispatcher().camera.getPos();
      var2.push();
      var2.translate(-var3.x, -var3.y, -var3.z);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableDepthTest();
      RenderSystem.disableCull();
      GL11.glEnable(2848);
      RenderSystem.setShader(ShaderProgramKeys.RENDERTYPE_LINES);
      RenderSystem.lineWidth((Float)this.sliderSetting.getObject());
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      BufferBuilder var4 = Tessellator.getInstance().begin(DrawMode.LINES, VertexFormats.LINES);
      this.list.clear();
      boolean var5 = false;

      for(Entity var7 : client.world.getEntities()) {
         if (var7 instanceof ThrownEntity var8) {
            if (var8 instanceof EnderPearlEntity && (Boolean)this.booleanSetting.getObject()) {
               this.getList(var4, var2, var8.getPos(), var8.getVelocity(), var8, false);
               var5 = true;
            }
         } else if (var7 instanceof ItemEntity var9) {
            if ((Boolean)this.booleanSetting2.getObject() && (var7.getX() != var7.prevX || var7.getY() != var7.prevY || var7.getZ() != var7.prevZ) && !var7.isOnGround() && var7.isAlive()) {
               Vec3d var10 = var9.getPos().subtract(var9.prevX, var9.prevY, var9.prevZ);
               this.getList(var4, var2, var9.getPos(), var10, var9, true);
               var5 = true;
            }
         }
      }

      if (var5) {
         BufferRenderer.drawWithGlobalProgram(var4.end());
      }

      GL11.glDisable(2848);
      RenderSystem.enableCull();
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
      var2.pop();
   }

   public void getList(BufferBuilder buffer, MatrixStack matrixStack, Vec3d startPos, Vec3d startMotion, Entity entity, boolean isItem) {
      Vec3d var7 = startMotion;
      Vec3d var8 = startPos;
      int var10 = 0;

      for(int var11 = 0; var11 < 150; ++var11) {
         Vec3d var9 = var8;
         var8 = var8.add(var7);
         var7 = isItem ? this.createVec3d02(var7) : this.createVec3d01((ThrownEntity)entity, var7);
         BlockHitResult var12 = client.world.raycast(new RaycastContext(var9, var8, ShapeType.COLLIDER, FluidHandling.NONE, entity));
         boolean var13 = var12.getType() == Type.BLOCK;
         if (var13) {
            var8 = var12.getPos();
            if (var7.y < 0.0) {
               var7 = new Vec3d(var7.x, var7.y * -0.5, var7.z);
            }

            float var14 = 0.98F;

            try {
               BlockPos.Mutable var15 = new BlockPos.Mutable(var8.x, var8.y, var8.z);
               var14 = client.world.getBlockState(var15).getBlock().getSlipperiness() * 0.98F;
            } catch (Throwable var16) {
            }

            var7 = new Vec3d(var7.x * (double)var14, var7.y * 0.98, var7.z * (double)var14);
         }

         int var17;
         if (var11 < 10) {
            var17 = (int)((double)((float)var11 / 9.0F) * 255.0);
         } else {
            var17 = 255;
         }

         Color var18 = new Color(RenderUtil01.calculateValue02(RenderUtil01.calculateValue15()), RenderUtil01.calculateValue03(RenderUtil01.calculateValue15()), RenderUtil01.calculateValue04(RenderUtil01.calculateValue15()), var17);
         RenderUtil08.render01(matrixStack, buffer, (float)var9.x, (float)var9.y, (float)var9.z, (float)var8.x, (float)var8.y, (float)var8.z, var18);
         if (var13 || var8.y < -128.0) {
            this.list.add(new Inner01(var8, var10));
            break;
         }

         ++var10;
      }

   }

   public Vec3d createVec3d01(ThrownEntity throwable, Vec3d motion) {
      motion = throwable.isTouchingWater() ? motion.multiply(0.8) : motion.multiply(0.99);
      if (!throwable.hasNoGravity()) {
         motion = motion.add(0.0, -0.029999999329447746, 0.0);
      }

      return motion;
   }

   public Vec3d createVec3d02(Vec3d motion) {
      return motion.multiply(0.98).add(0.0, -0.04, 0.0);
   }

   public static record Inner01(Vec3d position, int ticks) {
      public final Vec3d vec3d;
      public final int index;

      public Inner01(Vec3d position, int ticks) {
         this.vec3d = position;
         this.index = ticks;
      }

      public Vec3d position() {
         return this.vec3d;
      }

      public int ticks() {
         return this.index;
      }
   }
}
