package moonward.free.modules.impl.render;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.WorldRenderEvent;
import moonward.free.managers.theme.Theme;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.impl.combat.Aura;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.animations.Animation;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.render.RenderUtil01;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

public class TargetEsp extends Module {
   public final SettingGroup<Inner01> settingGroup;
   public final BooleanSetting booleanSetting;
   public final BooleanSetting booleanSetting2;
   public final SliderSetting sliderSetting;
   public final SliderSetting sliderSetting2;
   public final SliderSetting sliderSetting3;
   public final Animation animation;
   public final Animation animation2;
   public final Animation animation3;
   public Entity entity;
   public float floatValue;
   public float floatValue2;
   public boolean flag;

   public TargetEsp() {
      super("TargetEsp", ModuleCategory.RENDER);
      this.settingGroup = new SettingGroup<Inner01>("Режим", TargetEsp.Inner01.VALUE_1);
      this.booleanSetting = new BooleanSetting("Покраснение при ударе", true);
      this.booleanSetting2 = new BooleanSetting("Два цвета", true);
      this.sliderSetting = new SliderSetting("Размер кристаллов", 0.12F, 0.01F, 0.5F, 0.01F, () -> this.settingGroup.getObject() == TargetEsp.Inner01.VALUE_4);
      this.sliderSetting2 = new SliderSetting("Скорость вращения", 2.5F, 0.0F, 10.0F, 0.1F, () -> this.settingGroup.getObject() == TargetEsp.Inner01.VALUE_4);
      this.sliderSetting3 = new SliderSetting("Количество кристаллов", 6.0F, 1.0F, 12.0F, 1.0F, () -> this.settingGroup.getObject() == TargetEsp.Inner01.VALUE_4);
      this.animation = new Animation(400L, 1.0, true, Easing.VALUE_30);
      this.animation2 = new Animation(500L, 1.0, true, Easing.VALUE_31);
      this.animation3 = new Animation(500L, 1.0, true, Easing.VALUE_31);
      this.entity = null;
      this.floatValue = 0.0F;
      this.floatValue2 = 0.0F;
      this.flag = false;
   }

   public float getBooleanSetting(Aura aura, Entity entity) {
      if ((Boolean)this.booleanSetting.getObject() && aura != null && aura.isEnabled() && aura.getTarget() == entity && entity instanceof LivingEntity var3) {
         return MathHelper.clamp((float)var3.hurtTime / 10.0F, 0.0F, 1.0F);
      } else {
         return 0.0F;
      }
   }

   public int calculateValue01(int baseColor, float hurt) {
      if (hurt <= 0.0F) {
         return baseColor;
      } else {
         int var3 = -43691;
         return RenderUtil01.calculateValue21(baseColor, var3, hurt);
      }
   }

   public void getFlag() {
      if (!this.flag) {
         this.floatValue2 += 0.01F;
         if (this.floatValue2 > 2.3F) {
            this.floatValue2 = 2.3F;
            this.flag = true;
         }
      } else {
         this.floatValue2 -= 0.01F;
         if (this.floatValue2 < -2.3F) {
            this.floatValue2 = -2.3F;
            this.flag = false;
         }
      }

      this.floatValue += this.floatValue2;
      this.floatValue %= 360.0F;
   }

   public static double calculateValue02(double current, double old, double scale) {
      return old + (current - old) * scale;
   }

   @EventHandler
   public void getSettingGroup(WorldRenderEvent.Inner02 e) {
      if (this.isEnabled() && this.settingGroup.getObject() == TargetEsp.Inner01.VALUE_2) {
         Vec3d var2 = client.gameRenderer.getCamera().getPos();
         Aura var3 = (Aura)Moonward.instance.moduleManager.getList(Aura.class);
         LivingEntity var4 = var3.getTarget();
         if (var4 != null) {
            this.entity = var4;
            this.animation.getFlag(true);
         } else {
            this.animation.getFlag(false);
            if (this.animation.getTimestamp() == 0.0F) {
               this.entity = null;
            }
         }

         if (this.entity != null) {
            double var5 = (double)e.getRenderTickCounter().getTickDelta(true);
            MatrixStack var7 = e.getMatrixStack();
            double var8 = MathHelper.lerp(var5, this.entity.lastRenderX, this.entity.getX());
            double var10 = MathHelper.lerp(var5, this.entity.lastRenderY, this.entity.getY()) + (double)this.entity.getHeight() / 2.0;
            double var12 = MathHelper.lerp(var5, this.entity.lastRenderZ, this.entity.getZ());
            var7.push();
            var7.translate(var8 - var2.x, var10 - var2.y, var12 - var2.z);
            var7.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-client.gameRenderer.getCamera().getYaw()));
            var7.multiply(RotationAxis.POSITIVE_X.rotationDegrees(client.gameRenderer.getCamera().getPitch()));
            float var14 = this.getBooleanSetting(var3, this.entity);
            float var15 = 0.15F * this.animation.getTimestamp();
            float var16 = var15 * (1.0F + 0.25F * var14);
            var7.scale(-var16, -var16, var16);
            this.getFlag();
            var7.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(this.floatValue));
            RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
            RenderSystem.setShaderTexture(0, Moonward.id("hud/marker.png"));
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(770, 1, 0, 1);
            RenderSystem.disableCull();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            float var17 = this.animation.getTimestamp();
            float var18 = 6.5F;
            Theme var20 = ((HUD)Moonward.instance.moduleManager.getList(HUD.class)).modeSetting.getTheme();
            int var21 = var20.getInfinityAnimation();
            var21 = this.calculateValue01(var21, var14);
            var21 = RenderUtil01.calculateValue08(var21, (int)(var17 * 255.0F));
            Matrix4f var22 = var7.peek().getPositionMatrix();
            BufferBuilder var23 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            var23.vertex(var22, -var18, var18, 0.0F).texture(0.0F, 1.0F).color(var21);
            var23.vertex(var22, var18, var18, 0.0F).texture(1.0F, 1.0F).color(var21);
            var23.vertex(var22, var18, -var18, 0.0F).texture(1.0F, 0.0F).color(var21);
            var23.vertex(var22, -var18, -var18, 0.0F).texture(0.0F, 0.0F).color(var21);
            BufferRenderer.drawWithGlobalProgram(var23.end());
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableCull();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            var7.pop();
         }
      }
   }

   @EventHandler
   public void getSettingGroup2(WorldRenderEvent.Inner02 e) {
      if (this.isEnabled()) {
         if (this.settingGroup.getObject() == TargetEsp.Inner01.VALUE_1) {
            this.setEntity2(e);
         } else if (this.settingGroup.getObject() == TargetEsp.Inner01.VALUE_3) {
            this.render02(e);
         } else if (this.settingGroup.getObject() == TargetEsp.Inner01.VALUE_4) {
            this.setEntity(e);
         }

      }
   }

   public void setEntity(WorldRenderEvent.Inner02 event3D) {
      Aura var2 = (Aura)Moonward.instance.moduleManager.getList(Aura.class);
      LivingEntity var3 = var2.getTarget();
      if (var3 != null && var3 != client.player && !(var3 instanceof ArmorStandEntity) && var2.isEnabled()) {
         this.entity = var3;
         this.animation3.getFlag(true);
      } else {
         this.animation3.getFlag(false);
         if ((double)this.animation3.getTimestamp() == 0.0) {
            if (this.settingGroup.getObject() == TargetEsp.Inner01.VALUE_4) {
               this.entity = null;
            }

            return;
         }
      }

      if (this.entity != null) {
         float var4 = this.animation3.getTimestamp();
         if (!(var4 <= 0.01F)) {
            double var5 = (double)event3D.getRenderTickCounter().getTickDelta(true);
            double var7 = calculateValue02(this.entity.getX(), this.entity.lastRenderX, var5);
            double var9 = calculateValue02(this.entity.getY(), this.entity.lastRenderY, var5);
            double var11 = calculateValue02(this.entity.getZ(), this.entity.lastRenderZ, var5);
            Vec3d var13 = client.gameRenderer.getCamera().getPos();
            Theme var14 = ((HUD)Moonward.instance.moduleManager.getList(HUD.class)).modeSetting.getTheme();
            float var15 = this.getBooleanSetting(var2, this.entity);
            int var16 = this.calculateValue01(var14.getInfinityAnimation(), var15);
            float var17 = this.entity.getWidth() * 1.6F;
            float var18 = (float)(System.currentTimeMillis() % 4000L) / 4000.0F * 360.0F;
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(SrcFactor.SRC_ALPHA, DstFactor.ONE);
            RenderSystem.disableCull();
            RenderSystem.depthMask(false);
            if (client.player.canSee(this.entity)) {
               RenderSystem.enableDepthTest();
            } else {
               RenderSystem.disableDepthTest();
            }

            byte var19 = 4;
            Float var20 = (Float)this.sliderSetting3.getObject();
            float var21 = (Float)this.sliderSetting2.getObject();
            RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
            BufferBuilder var22 = Tessellator.getInstance().begin(DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
            int var23 = 0;

            for(int var24 = 0; var24 < var19; ++var24) {
               float var25 = this.entity.getHeight() * (((float)var24 + 0.5F) / (float)var19);

               for(int var26 = 0; var26 < 360; var26 = (int)((float)var26 + 360.0F / var20)) {
                  float var27 = 1.2F - 0.5F * var4;
                  float var28 = (float)var24 * 25.0F;
                  float var29 = (float)var26 + var28 + var18 * var21;
                  float var30 = var17 * var27;
                  float var31 = (float)(Math.sin(Math.toRadians((double)var29)) * (double)var30);
                  float var32 = (float)(Math.cos(Math.toRadians((double)var29)) * (double)var30);
                  float var33 = (float)var23 * 0.03F;
                  float var34 = Math.max(0.0F, Math.min(1.0F, (var4 - var33) / (1.0F - var33)));
                  if (var34 < 0.01F) {
                     ++var23;
                  } else {
                     float var35 = (Float)this.sliderSetting.getObject() * var34;
                     float var36 = var25 + (1.0F - var34) * -0.5F;
                     MatrixStack var37 = event3D.getMatrixStack();
                     var37.push();
                     var37.translate(var7 - var13.x + (double)var31, var9 - var13.y + (double)var36, var11 - var13.z + (double)var32);
                     Vec3d var38 = new Vec3d(var7 + (double)var31, var9 + (double)var36, var11 + (double)var32);
                     Vec3d var39 = new Vec3d(var7, var9 + (double)this.entity.getHeight() / 2.0, var11);
                     Vector3f var40 = (new Vector3f((float)(var39.x - var38.x), (float)(var39.y - var38.y), (float)(var39.z - var38.z))).normalize();
                     Vector3f var41 = new Vector3f(0.0F, 1.0F, 0.0F);
                     Quaternionf var42 = (new Quaternionf()).rotationTo(var41, var40);
                     var37.multiply(var42);
                     int var43 = var16;
                     if ((Boolean)this.booleanSetting2.getObject()) {
                        float var44 = (float)(Math.sin(Math.toRadians((double)var29) + (double)var23) * 0.5 + 0.5);
                        var43 = this.calculateValue01(RenderUtil01.calculateValue21(var14.getInfinityAnimation(), var14.getInfinityAnimation2(), var44), var15);
                     }

                     int var67 = RenderUtil01.calculateValue08(var43, (int)(255.0F * var4 * var34));
                     this.render01(var22, var37, var35, var67);
                     var37.pop();
                     ++var23;
                  }
               }
            }

            BufferRenderer.drawWithGlobalProgram(var22.end());
            RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
            RenderSystem.setShaderTexture(0, Moonward.id("hud/glow.png"));
            BufferBuilder var46 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            var23 = 0;

            for(int var47 = 0; var47 < var19; ++var47) {
               float var48 = this.entity.getHeight() * (((float)var47 + 0.5F) / (float)var19);

               for(int var49 = 0; var49 < 360; var49 = (int)((float)var49 + 360.0F / var20)) {
                  float var50 = 1.2F - 0.5F * var4;
                  float var51 = (float)var47 * 25.0F;
                  float var52 = (float)var49 + var51 + var18 * var21;
                  float var53 = var17 * var50;
                  float var54 = (float)(Math.sin(Math.toRadians((double)var52)) * (double)var53);
                  float var55 = (float)(Math.cos(Math.toRadians((double)var52)) * (double)var53);
                  float var56 = (float)var23 * 0.03F;
                  float var57 = Math.max(0.0F, Math.min(1.0F, (var4 - var56) / (1.0F - var56)));
                  if (var57 < 0.01F) {
                     ++var23;
                  } else {
                     float var58 = (Float)this.sliderSetting.getObject() * 6.5F * var57;
                     float var59 = var48 + (1.0F - var57) * -0.5F;
                     MatrixStack var60 = event3D.getMatrixStack();
                     var60.push();
                     var60.translate(var7 - var13.x + (double)var54, var9 - var13.y + (double)var59, var11 - var13.z + (double)var55);
                     var60.multiply(client.gameRenderer.getCamera().getRotation());
                     float var61 = (float)Math.sin((double)System.currentTimeMillis() / 300.0 + (double)var23 * 0.5);
                     float var62 = var4 * var57 * (0.35F + 0.1F * var61);
                     int var63 = var16;
                     if ((Boolean)this.booleanSetting2.getObject()) {
                        float var64 = (float)(Math.sin(Math.toRadians((double)var52) + (double)var23) * 0.5 + 0.5);
                        var63 = this.calculateValue01(RenderUtil01.calculateValue21(var14.getInfinityAnimation(), var14.getInfinityAnimation2(), var64), var15);
                     }

                     int var65 = RenderUtil01.calculateValue08(var63, (int)(255.0F * var62));
                     Matrix4f var66 = var60.peek().getPositionMatrix();
                     float var68 = var58 / 2.0F;
                     var46.vertex(var66, -var68, -var68, 0.0F).texture(0.0F, 0.0F).color(var65);
                     var46.vertex(var66, -var68, var68, 0.0F).texture(0.0F, 1.0F).color(var65);
                     var46.vertex(var66, var68, var68, 0.0F).texture(1.0F, 1.0F).color(var65);
                     var46.vertex(var66, var68, -var68, 0.0F).texture(1.0F, 0.0F).color(var65);
                     var60.pop();
                     ++var23;
                  }
               }
            }

            BufferRenderer.drawWithGlobalProgram(var46.end());
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
         }
      }
   }

   public void render01(BufferBuilder b, MatrixStack ms, float size, int color) {
      Matrix4f var5 = ms.peek().getPositionMatrix();
      float var6 = size / 2.0F;
      int var8 = color >> 16 & 255;
      int var9 = color >> 8 & 255;
      int var10 = color & 255;
      int var11 = color >> 24 & 255;
      int var12 = (int)((float)var8 * 0.6F) << 16 | (int)((float)var9 * 0.6F) << 8 | (int)((float)var10 * 0.6F) | var11 << 24;
      b.vertex(var5, 0.0F, size, 0.0F).color(color);
      b.vertex(var5, -var6, 0.0F, -var6).color(color);
      b.vertex(var5, var6, 0.0F, -var6).color(color);
      b.vertex(var5, 0.0F, size, 0.0F).color(var12);
      b.vertex(var5, var6, 0.0F, -var6).color(var12);
      b.vertex(var5, var6, 0.0F, var6).color(var12);
      b.vertex(var5, 0.0F, size, 0.0F).color(color);
      b.vertex(var5, var6, 0.0F, var6).color(color);
      b.vertex(var5, -var6, 0.0F, var6).color(color);
      b.vertex(var5, 0.0F, size, 0.0F).color(var12);
      b.vertex(var5, -var6, 0.0F, var6).color(var12);
      b.vertex(var5, -var6, 0.0F, -var6).color(var12);
      b.vertex(var5, 0.0F, -size, 0.0F).color(var12);
      b.vertex(var5, var6, 0.0F, -var6).color(var12);
      b.vertex(var5, -var6, 0.0F, -var6).color(var12);
      b.vertex(var5, 0.0F, -size, 0.0F).color(color);
      b.vertex(var5, var6, 0.0F, var6).color(color);
      b.vertex(var5, var6, 0.0F, -var6).color(color);
      b.vertex(var5, 0.0F, -size, 0.0F).color(var12);
      b.vertex(var5, -var6, 0.0F, var6).color(var12);
      b.vertex(var5, var6, 0.0F, var6).color(var12);
      b.vertex(var5, 0.0F, -size, 0.0F).color(color);
      b.vertex(var5, -var6, 0.0F, -var6).color(color);
      b.vertex(var5, -var6, 0.0F, var6).color(color);
   }

   public void render02(WorldRenderEvent.Inner02 event3D) {
      Aura var2 = (Aura)Moonward.instance.moduleManager.getList(Aura.class);
      LivingEntity var3 = var2.getTarget();
      if (var3 != null && var3 != client.player && !(var3 instanceof ArmorStandEntity)) {
         Camera var4 = client.gameRenderer.getCamera();
         double var5 = (double)event3D.getRenderTickCounter().getTickDelta(true);
         double var7 = MathHelper.lerp(var5, var3.lastRenderX, ((Entity)var3).getX()) - var4.getPos().x;
         double var9 = MathHelper.lerp(var5, var3.lastRenderY, ((Entity)var3).getY()) - var4.getPos().y;
         double var11 = MathHelper.lerp(var5, var3.lastRenderZ, ((Entity)var3).getZ()) - var4.getPos().z;
         float var13 = ((Entity)var3).getHeight() + 0.3F;
         double var14 = 2500.0;
         double var16 = (double)System.currentTimeMillis() % var14;
         boolean var18 = var16 > var14 / 2.0;
         double var19 = var16 / (var14 / 2.0);
         if (var18) {
            --var19;
         } else {
            var19 = 1.0 - var19;
         }

         var19 = var19 < 0.5 ? 2.0 * var19 * var19 : 1.0 - Math.pow(-2.0 * var19 + 2.0, 2.0) / 2.0;
         double var21 = (double)(var13 / 1.5F) * (var19 > 0.5 ? 1.0 - var19 : var19) * (double)(var18 ? -1 : 1);
         MatrixStack var23 = event3D.getMatrixStack();
         var23.push();
         var23.translate(var7, var9, var11);
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(SrcFactor.SRC_ALPHA, DstFactor.ONE);
         RenderSystem.disableCull();
         if (client.player.canSee(var3)) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
         } else {
            RenderSystem.disableDepthTest();
         }

         GL11.glEnable(2848);
         GL11.glHint(3154, 4354);
         Theme var24 = ((HUD)Moonward.instance.moduleManager.getList(HUD.class)).modeSetting.getTheme();
         int var25 = var24.getInfinityAnimation();
         RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
         BufferBuilder var26 = Tessellator.getInstance().begin(DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
         Matrix4f var27 = var23.peek().getPositionMatrix();
         short var28 = 360;

         for(int var29 = 0; var29 <= var28; ++var29) {
            double var30 = Math.toRadians((double)var29);
            float var32 = (float)(Math.cos(var30) * (double)((Entity)var3).getWidth());
            float var33 = (float)(Math.sin(var30) * (double)((Entity)var3).getWidth());
            int var34 = RenderUtil01.calculateValue08(var25, 1);
            var26.vertex(var27, var32, (float)((double)var13 * var19 + var21), var33).color(var34);
            var26.vertex(var27, var32, (float)((double)var13 * var19), var33).color(var25);
         }

         BufferRenderer.drawWithGlobalProgram(var26.end());
         var26 = Tessellator.getInstance().begin(DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);

         for(int var38 = 0; var38 <= var28; ++var38) {
            double var39 = Math.toRadians((double)var38);
            float var40 = (float)(Math.cos(var39) * (double)((Entity)var3).getWidth());
            float var41 = (float)(Math.sin(var39) * (double)((Entity)var3).getWidth());
            var26.vertex(var27, var40, (float)((double)var13 * var19), var41).color(var25);
         }

         BufferRenderer.drawWithGlobalProgram(var26.end());
         GL11.glDisable(2848);
         RenderSystem.enableCull();
         if (client.player.canSee(var3)) {
            RenderSystem.depthMask(true);
         }

         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         var23.pop();
      }
   }

   public void setEntity2(WorldRenderEvent.Inner02 event3D) {
      Aura var2 = (Aura)Moonward.instance.moduleManager.getList(Aura.class);
      LivingEntity var3 = var2.getTarget();
      if (var3 != null && var3 != client.player && !(var3 instanceof ArmorStandEntity) && var2.isEnabled()) {
         this.entity = var3;
         this.animation2.getFlag(true);
      } else {
         this.animation2.getFlag(false);
         if ((double)this.animation2.getTimestamp() == 0.0) {
            if (this.settingGroup.getObject() == TargetEsp.Inner01.VALUE_1) {
               this.entity = null;
            }

            return;
         }
      }

      if (this.entity != null) {
         float var4 = this.animation2.getTimestamp();
         if (!(var4 <= 0.0F)) {
            double var5 = (double)event3D.getRenderTickCounter().getTickDelta(true);
            double var7 = calculateValue02(this.entity.getX(), this.entity.lastRenderX, var5) - client.gameRenderer.getCamera().getPos().getX();
            double var9 = calculateValue02(this.entity.getY(), this.entity.lastRenderY, var5) - client.gameRenderer.getCamera().getPos().getY() + (double)this.entity.getHeight() / 2.0;
            double var11 = calculateValue02(this.entity.getZ(), this.entity.lastRenderZ, var5) - client.gameRenderer.getCamera().getPos().getZ();
            RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
            RenderSystem.setShaderTexture(0, Moonward.id("hud/glow.png"));
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(770, 1, 0, 1);
            RenderSystem.disableCull();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            Theme var13 = ((HUD)Moonward.instance.moduleManager.getList(HUD.class)).modeSetting.getTheme();
            float var14 = this.getBooleanSetting(var2, this.entity);
            int var15 = this.calculateValue01(var13.getInfinityAnimation(), var14);
            int var16 = this.calculateValue01(var13.getInfinityAnimation2(), var14);
            MatrixStack var17 = event3D.getMatrixStack();
            var17.push();
            var17.translate(var7, var9, var11);
            BufferBuilder var18 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            float var19 = (float)(System.currentTimeMillis() % 3000L) / 3000.0F * 3.1415927F * 2.0F;
            float var20 = this.entity.getWidth() * 1.65F;
            byte var21 = 36;
            float var22 = 1.5F;
            float var23 = 0.2F * var4;

            for(int var24 = 0; var24 < 3; ++var24) {
               float var25 = (float)var24 * 2.0943952F;
               float var26 = 3.0F;
               float var27 = var19 * var26 + var25;

               for(int var28 = 1; var28 <= var21; ++var28) {
                  float var29 = (float)var28 / (float)var21 * var22;
                  float var30 = var27 - var29;
                  float var31 = 1.0F - (float)var28 / (float)(var21 + 1);
                  float var32 = (float)((double)var20 * Math.cos((double)var30) * Math.cos((double)var25) - (double)var20 * Math.sin((double)var30) * Math.sin((double)var25) * 0.5);
                  float var33 = (float)((double)var20 * Math.sin((double)var30) * 0.800000011920929);
                  float var34 = (float)((double)var20 * Math.cos((double)var30) * Math.sin((double)var25) + (double)var20 * Math.sin((double)var30) * Math.cos((double)var25) * 0.5);
                  float var35 = var23 * (0.4F + 0.6F * var31);
                  int var36 = (int)(var4 * 180.0F * var31 * var31);
                  int var37 = var15;
                  if ((Boolean)this.booleanSetting2.getObject()) {
                     float var38 = (float)(Math.sin((double)(var30 * 1.5F + (float)var24)) * 0.5 + 0.5);
                     var37 = RenderUtil01.calculateValue21(var15, var16, var38);
                  }

                  int var45 = RenderUtil01.calculateValue08(var37, var36);
                  this.render03(var18, var17, var32, var33, var34, var35, var45);
               }

               float var39 = (float)((double)var20 * Math.cos((double)var27) * Math.cos((double)var25) - (double)var20 * Math.sin((double)var27) * Math.sin((double)var25) * 0.5);
               float var40 = (float)((double)var20 * Math.sin((double)var27) * 0.800000011920929);
               float var41 = (float)((double)var20 * Math.cos((double)var27) * Math.sin((double)var25) + (double)var20 * Math.sin((double)var27) * Math.cos((double)var25) * 0.5);
               int var42 = var15;
               if ((Boolean)this.booleanSetting2.getObject()) {
                  float var43 = (float)(Math.sin((double)(var27 * 1.5F + (float)var24)) * 0.5 + 0.5);
                  var42 = RenderUtil01.calculateValue21(var15, var16, var43);
               }

               int var44 = RenderUtil01.calculateValue08(var42, (int)(var4 * 255.0F));
               this.render03(var18, var17, var39, var40, var41, var23, var44);
            }

            BufferRenderer.drawWithGlobalProgram(var18.end());
            var17.pop();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableCull();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   public void render03(BufferBuilder buffer, MatrixStack ms, float x, float y, float z, float scale, int color) {
      ms.push();
      ms.translate(x, y, z);
      ms.scale(scale, scale, scale);
      ms.multiply(client.gameRenderer.getCamera().getRotation());
      Matrix4f var8 = ms.peek().getPositionMatrix();
      float var9 = 1.0F;
      buffer.vertex(var8, -var9, var9, 0.0F).texture(0.0F, 1.0F).color(color);
      buffer.vertex(var8, var9, var9, 0.0F).texture(1.0F, 1.0F).color(color);
      buffer.vertex(var8, var9, -var9, 0.0F).texture(1.0F, 0.0F).color(color);
      buffer.vertex(var8, -var9, -var9, 0.0F).texture(0.0F, 0.0F).color(color);
      ms.pop();
   }

   public static enum Inner01 implements SettingVisibility {
      VALUE_1("Призраки"),
      VALUE_2("Маркер"),
      VALUE_3("Круг"),
      VALUE_4("Кристаллы");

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
