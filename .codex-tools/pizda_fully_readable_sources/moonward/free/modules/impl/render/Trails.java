package moonward.free.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.WorldRenderEvent;
import moonward.free.managers.FriendManager;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.utils.render.RenderUtil01;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

public class Trails extends Module {
   public final BooleanSetting booleanSetting = new BooleanSetting("Радужные", false);
   public final Map<String, List<Inner01>> map = new HashMap();
   public final int index = 100;
   public long timestamp = System.currentTimeMillis();
   public float floatValue = 0.0F;

   public Trails() {
      super("Trails", ModuleCategory.RENDER);
   }

   @EventHandler
   public void getTimestamp(WorldRenderEvent.Inner02 event) {
      if (!isInputBlocked()) {
         MatrixStack var2 = event.getMatrixStack();
         float var3 = event.getRenderTickCounter().getTickDelta(true);
         long var4 = System.currentTimeMillis();
         float var6 = (float)(var4 - this.timestamp) / 1000.0F;
         this.timestamp = var4;
         this.floatValue += 0.15F * var6;
         if (this.floatValue > 1.0F) {
            --this.floatValue;
         }

         ArrayList var7 = new ArrayList();
         String var8 = client.player.getGameProfile().getName();
         var7.add(var8);
         this.getMap(var8, client.player, var3);
         if (client.world != null) {
            for(Entity var10 : client.world.getEntities()) {
               if (var10 instanceof PlayerEntity) {
                  PlayerEntity var11 = (PlayerEntity)var10;
                  if (var10 != client.player) {
                     String var12 = var11.getNameForScoreboard();
                     FriendManager var10000 = Moonward.instance.friendManager;
                     if (FriendManager.isList(var12)) {
                        var7.add(var12);
                        this.getMap(var12, var11, var3);
                     }
                  }
               }
            }
         }

         this.map.keySet().removeIf((name) -> !var7.contains(name));
         Vec3d var14 = client.gameRenderer.getCamera().getPos();
         var2.push();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         RenderSystem.disableCull();
         GL11.glEnable(2848);
         GL11.glHint(3154, 4354);
         Matrix4f var15 = var2.peek().getPositionMatrix();

         for(Map.Entry var17 : this.map.entrySet()) {
            List var13 = (List)var17.getValue();
            if (var13.size() >= 2) {
               this.getBooleanSetting(var13, var15, var14);
            }
         }

         GL11.glDisable(2848);
         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
         var2.pop();
      }
   }

   public void getMap(String playerName, PlayerEntity player, float tickDelta) {
      List var4 = (List)this.map.computeIfAbsent(playerName, (k) -> new ArrayList());
      double var5 = player.prevX + (player.getX() - player.prevX) * (double)tickDelta;
      double var7 = player.prevY + (player.getY() - player.prevY) * (double)tickDelta;
      double var9 = player.prevZ + (player.getZ() - player.prevZ) * (double)tickDelta;
      var4.add(new Inner01(new Vec3d(var5, var7, var9), player.getHeight()));
      var4.removeIf((point) -> point.timestamp >= 100L);
      var4.forEach((point) -> ++point.timestamp);
   }

   public void getBooleanSetting(List<Inner01> points, Matrix4f matrix, Vec3d cameraPos) {
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      BufferBuilder var4 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);

      for(int var5 = 0; var5 < points.size() - 1; ++var5) {
         Inner01 var6 = (Inner01)points.get(var5);
         Inner01 var7 = (Inner01)points.get(var5 + 1);
         float var8 = 180.0F * ((float)var5 / (float)points.size());
         int var9;
         if ((Boolean)this.booleanSetting.getObject()) {
            float var10 = (float)var5 / (float)points.size() - this.floatValue;
            if (var10 < 0.0F) {
               ++var10;
            }

            Color var11 = Color.getHSBColor(var10, 0.7F, 0.9F);
            var9 = RenderUtil01.calculateValue06(var11.getRed(), var11.getGreen(), var11.getBlue(), (double)((int)var8));
         } else {
            var9 = RenderUtil01.calculateValue36(RenderUtil01.calculateValue15(), (int)var8);
         }

         float var40 = (float)RenderUtil01.calculateValue02(var9) / 255.0F;
         float var44 = (float)RenderUtil01.calculateValue03(var9) / 255.0F;
         float var12 = (float)RenderUtil01.calculateValue04(var9) / 255.0F;
         float var13 = (float)RenderUtil01.calculateValue05(var9) / 255.0F;
         double var14 = var7.vec3d.x - cameraPos.x;
         double var16 = var7.vec3d.y - cameraPos.y;
         double var18 = var7.vec3d.z - cameraPos.z;
         double var20 = var16 + (double)var7.floatValue - 0.1;
         var4.vertex(matrix, (float)var14, (float)var16, (float)var18).color(var40, var44, var12, var13);
         var4.vertex(matrix, (float)var14, (float)var20, (float)var18).color(var40, var44, var12, var13);
         if (var5 < points.size() - 2) {
            Inner01 var22 = (Inner01)points.get(var5 + 2);
            double var23 = var22.vec3d.x - cameraPos.x;
            double var25 = var22.vec3d.y - cameraPos.y;
            double var27 = var22.vec3d.z - cameraPos.z;
            double var29 = var25 + (double)var22.floatValue - 0.1;
            var4.vertex(matrix, (float)var23, (float)var29, (float)var27).color(var40, var44, var12, var13);
            var4.vertex(matrix, (float)var23, (float)var25, (float)var27).color(var40, var44, var12, var13);
         }
      }

      BufferRenderer.drawWithGlobalProgram(var4.end());
      GL11.glLineWidth(2.0F);
      BufferBuilder var31 = Tessellator.getInstance().begin(DrawMode.LINE_STRIP, VertexFormats.POSITION_COLOR);

      for(int var32 = 0; var32 < points.size() - 1; ++var32) {
         Inner01 var34 = (Inner01)points.get(var32);
         Inner01 var36 = (Inner01)points.get(var32 + 1);
         float var38 = 180.0F * ((float)var32 / (float)points.size());
         int var41;
         if ((Boolean)this.booleanSetting.getObject()) {
            float var45 = (float)var32 / (float)points.size() - this.floatValue;
            if (var45 < 0.0F) {
               ++var45;
            }

            Color var48 = Color.getHSBColor(var45, 0.7F, 1.0F);
            var41 = RenderUtil01.calculateValue06(var48.getRed(), var48.getGreen(), var48.getBlue(), (double)((int)var38));
         } else {
            var41 = RenderUtil01.calculateValue09(RenderUtil01.calculateValue15(), 1.5F);
            var41 = RenderUtil01.calculateValue36(var41, (int)var38);
         }

         float var46 = (float)RenderUtil01.calculateValue02(var41) / 255.0F;
         float var49 = (float)RenderUtil01.calculateValue03(var41) / 255.0F;
         float var52 = (float)RenderUtil01.calculateValue04(var41) / 255.0F;
         float var55 = (float)RenderUtil01.calculateValue05(var41) / 255.0F;
         double var15 = var36.vec3d.x - cameraPos.x;
         double var17 = var36.vec3d.y - cameraPos.y;
         double var19 = var36.vec3d.z - cameraPos.z;
         var31.vertex(matrix, (float)var15, (float)var17, (float)var19).color(var46, var49, var52, var55);
      }

      BufferRenderer.drawWithGlobalProgram(var31.end());
      BufferBuilder var33 = Tessellator.getInstance().begin(DrawMode.LINE_STRIP, VertexFormats.POSITION_COLOR);

      for(int var35 = 0; var35 < points.size() - 1; ++var35) {
         Inner01 var37 = (Inner01)points.get(var35);
         Inner01 var39 = (Inner01)points.get(var35 + 1);
         float var43 = 180.0F * ((float)var35 / (float)points.size());
         int var47;
         if ((Boolean)this.booleanSetting.getObject()) {
            float var50 = (float)var35 / (float)points.size() - this.floatValue;
            if (var50 < 0.0F) {
               ++var50;
            }

            Color var53 = Color.getHSBColor(var50, 0.7F, 0.9F);
            var47 = RenderUtil01.calculateValue06(var53.getRed(), var53.getGreen(), var53.getBlue(), (double)((int)var43));
         } else {
            var47 = RenderUtil01.calculateValue36(RenderUtil01.calculateValue15(), (int)var43);
         }

         float var51 = (float)RenderUtil01.calculateValue02(var47) / 255.0F;
         float var54 = (float)RenderUtil01.calculateValue03(var47) / 255.0F;
         float var56 = (float)RenderUtil01.calculateValue04(var47) / 255.0F;
         float var57 = (float)RenderUtil01.calculateValue05(var47) / 255.0F;
         double var58 = var39.vec3d.x - cameraPos.x;
         double var59 = var39.vec3d.y - cameraPos.y + (double)var39.floatValue - 0.1;
         double var60 = var39.vec3d.z - cameraPos.z;
         var33.vertex(matrix, (float)var58, (float)var59, (float)var60).color(var51, var54, var56, var57);
      }

      BufferRenderer.drawWithGlobalProgram(var33.end());
   }

   public void onDisable() {
      super.onDisable();
      this.map.clear();
   }

   public static class Inner01 {
      public Vec3d vec3d;
      public long timestamp;
      public float floatValue;

      public Inner01(Vec3d pos, float height) {
         this.vec3d = pos;
         this.timestamp = 0L;
         this.floatValue = height;
      }
   }
}
