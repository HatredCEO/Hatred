package moonward.free.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.HudRenderEvent;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.api.mixins.accessors.IWorldRenderer;
import moonward.free.api.render.builders.RenderBuilder01;
import moonward.free.api.render.builders.states.RenderState01;
import moonward.free.api.render.builders.states.RenderState02;
import moonward.free.api.render.builders.states.RenderState03;
import moonward.free.api.render.renderers.impl.Renderer04;
import moonward.free.api.render.renderers.impl.Renderer05;
import moonward.free.managers.FriendManager;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.impl.client.AuraTargets;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;
import moonward.free.utils.network.EntityNetworkUtil;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil04;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class Arrows extends Module implements MinecraftAccess {
   public final BooleanSetting booleanSetting = new BooleanSetting("Только если не виден", false);
   public final BooleanSetting booleanSetting2 = new BooleanSetting("Незеритовая броня", false);
   public final BooleanSetting booleanSetting3 = new BooleanSetting("Показывать ник", true);
   public final BooleanSetting booleanSetting4 = new BooleanSetting("Показывать хп бар", true);
   public final SliderSetting sliderSetting = new SliderSetting("Радиус", 35.0F, 10.0F, 200.0F, 1.0F);
   public final InfinityAnimation infinityAnimation;
   public float floatValue;

   public Arrows() {
      super("Arrows", ModuleCategory.RENDER);
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_19, 250L);
      this.floatValue = 0.0F;
   }

   @EventHandler
   public void getFloatValue(PlayerMotionEvent e) {
      if (!isInputBlocked()) {
         float var2 = this.getSliderSetting();
         if (Math.abs(var2 - this.floatValue) > 0.1F) {
            this.infinityAnimation.setTimestamp2((double)var2);
            this.floatValue = var2;
         } else {
            this.infinityAnimation.setTimestamp2((double)var2);
         }

      }
   }

   @EventHandler
   public void getInfinityAnimation(HudRenderEvent e) {
      if (!isInputBlocked()) {
         AuraTargets var2 = (AuraTargets)Moonward.instance.moduleManager.getList(AuraTargets.class);
         if (var2 != null) {
            float var3 = (float)client.getWindow().getScaledWidth() / 2.0F;
            float var4 = (float)client.getWindow().getScaledHeight() / 2.0F;
            float var5 = this.infinityAnimation.getDoubleValue3();

            for(LivingEntity var7 : this.getBooleanSetting2(var2)) {
               if ((!(Boolean)this.booleanSetting.getObject() || !((IWorldRenderer)client.worldRenderer).getFrustum().isVisible(var7.getBoundingBox())) && var7 != client.player) {
                  double var8 = var7.prevX + (var7.getX() - var7.prevX) * (double)client.getRenderTickCounter().getTickDelta(false);
                  double var10 = var7.prevZ + (var7.getZ() - var7.prevZ) * (double)client.getRenderTickCounter().getTickDelta(false);
                  double var12 = client.player.prevX + (client.player.getX() - client.player.prevX) * (double)client.getRenderTickCounter().getTickDelta(false);
                  double var14 = client.player.prevZ + (client.player.getZ() - client.player.prevZ) * (double)client.getRenderTickCounter().getTickDelta(false);
                  double var16 = var8 - var12;
                  double var18 = var10 - var14;
                  float var20 = (float)(-(Math.atan2(var16, var18) * 57.29577951308232));
                  float var21 = var20 - client.player.getYaw();
                  int var22 = RenderUtil01.calculateValue08(RenderUtil01.calculateValue15(), 155);
                  if (var7 instanceof PlayerEntity) {
                     PlayerEntity var23 = (PlayerEntity)var7;
                     String var24 = var23.getNameForScoreboard();
                     FriendManager var10000 = Moonward.instance.friendManager;
                     boolean var25 = FriendManager.isList(var24);
                     boolean var26 = false;
                     if (Moonward.instance.partyManager != null && Moonward.instance.partyManager.isText2()) {
                        Map var27 = Moonward.instance.partyManager.getMap();
                        var26 = var27.containsKey(var24);
                     }

                     if (var26) {
                        var22 = RenderUtil01.calculateValue06(0, 200, 0, 155.0);
                     } else if (var25) {
                        var22 = RenderUtil01.calculateValue06(0, 255, 0, 155.0);
                     }
                  }

                  e.getDrawContext().getMatrices().push();
                  e.getDrawContext().getMatrices().translate(var3, var4, 0.0F);
                  e.getDrawContext().getMatrices().push();
                  e.getDrawContext().getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var21));
                  this.render01(e.getDrawContext().getMatrices(), -7.5F, -var5 - 7.5F, 15.0F, 15.0F, var22);
                  e.getDrawContext().getMatrices().pop();
                  float var37 = (float)Math.toRadians((double)var21);
                  float var38 = (float)(Math.sin((double)var37) * (double)var5);
                  float var39 = (float)(-Math.cos((double)var37) * (double)var5);
                  if ((Boolean)this.booleanSetting3.getObject()) {
                     Renderer05 var40 = (Renderer05)RenderBuilder01.getRenderBuilder05().setFloatValue(Font01.fontRenderer2.getFont(7.0F).size()).setMsdf02(Font01.fontRenderer2.getFont(7.0F).font()).setText(var7.getNameForScoreboard()).setFloatValue2(0.05F).setFloatValue3(0.5F).setIndex(-1).createObject01();
                     var40.render03(e.getDrawContext().getMatrices().peek().getPositionMatrix(), var38 - Font01.fontRenderer2.getFont(7.0F).getWidth(var7.getNameForScoreboard()) / 2.0F, var39 - 15.0F);
                  }

                  if ((Boolean)this.booleanSetting4.getObject()) {
                     float var41 = var7.getMaxHealth();
                     float var42 = Math.min(EntityNetworkUtil.getEffectiveHealth(var7, true), var41);
                     float var28 = var42 / var41;
                     float var29 = 3.0F;
                     float var30 = 10.0F;
                     float var31 = var38 + 7.0F;
                     float var32 = var39 - var30 / 2.0F;
                     Renderer04 var33 = (Renderer04)RenderBuilder01.getRenderBuilder04().setRenderState03(new RenderState03(var29 + 1.0F, var30 + 1.0F)).setRenderState02(new RenderState02(0.0F)).setRenderState01(new RenderState01(-16777216)).createObject01();
                     var33.render03(e.getDrawContext().getMatrices().peek().getPositionMatrix(), var31 - 0.5F, var32 - 0.5F);
                     Renderer04 var34 = (Renderer04)RenderBuilder01.getRenderBuilder04().setRenderState03(new RenderState03(var29, var30)).setRenderState02(new RenderState02(0.0F)).setRenderState01(new RenderState01(RenderUtil01.calculateValue06(71, 71, 71, 255.0))).createObject01();
                     var34.render03(e.getDrawContext().getMatrices().peek().getPositionMatrix(), var31, var32);
                     int var35 = RenderUtil01.calculateValue29(-65536, -16711936, var28);
                     Renderer04 var36 = (Renderer04)RenderBuilder01.getRenderBuilder04().setRenderState03(new RenderState03(var29, var30 * var28)).setRenderState02(new RenderState02(0.0F)).setRenderState01(new RenderState01(var35)).createObject01();
                     var36.render03(e.getDrawContext().getMatrices().peek().getPositionMatrix(), var31, var32 + (var30 - var28 * var30));
                  }

                  e.getDrawContext().getMatrices().pop();
               }
            }

         }
      }
   }

   public List<LivingEntity> getBooleanSetting2(AuraTargets targetsModule) {
      ArrayList var2 = new ArrayList();

      for(Entity var4 : client.world.getEntities()) {
         if (var4 instanceof LivingEntity var5) {
            if (var5 instanceof PlayerEntity var6) {
               if (client.getNetworkHandler() != null && client.getNetworkHandler().getPlayerListEntry(var6.getUuid()) != null) {
                  String var7 = var5.getNameForScoreboard();
                  FriendManager var10000 = Moonward.instance.friendManager;
                  boolean var8 = FriendManager.isList(var7);
                  boolean var9 = false;
                  if (Moonward.instance.partyManager != null && Moonward.instance.partyManager.isText2()) {
                     Map var10 = Moonward.instance.partyManager.getMap();
                     var9 = var10.containsKey(var7);
                  }

                  if (!var8 && !var9) {
                     if (targetsModule.isMultiBooleanSetting(var5) && (!(Boolean)this.booleanSetting2.getObject() || this.checkCondition01(var6))) {
                        var2.add(var5);
                     }
                  } else if (!(Boolean)this.booleanSetting2.getObject() || this.checkCondition01(var6)) {
                     var2.add(var5);
                  }
               }
            }
         }
      }

      return var2;
   }

   public float getSliderSetting() {
      return (Float)this.sliderSetting.getObject();
   }

   public void render01(MatrixStack matrices, float x, float y, float width, float height, int color) {
      Matrix4f var7 = matrices.peek().getPositionMatrix();
      RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
      RenderSystem.setShaderTexture(0, Moonward.id("hud/arrow.png"));
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      BufferBuilder var8 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
      var8.vertex(var7, x, y + height, 0.0F).texture(0.0F, 1.0F).color(color);
      var8.vertex(var7, x + width, y + height, 0.0F).texture(1.0F, 1.0F).color(color);
      var8.vertex(var7, x + width, y, 0.0F).texture(1.0F, 0.0F).color(color);
      var8.vertex(var7, x, y, 0.0F).texture(0.0F, 0.0F).color(color);
      BufferRenderer.drawWithGlobalProgram(var8.end());
      float var9 = 1.6F;
      float var10 = width * var9;
      float var11 = height * var9;
      float var12 = x - (var10 - width) / 2.0F;
      float var13 = y - (var11 - height) / 2.0F;
      int var14 = RenderUtil01.calculateValue08(color, 120);
      RenderUtil04.render01(Moonward.id("hud/glow.png"));
      BufferBuilder var15 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
      var15.vertex(var7, var12, var13 + var11, 0.0F).texture(0.0F, 1.0F).color(var14);
      var15.vertex(var7, var12 + var10, var13 + var11, 0.0F).texture(1.0F, 1.0F).color(var14);
      var15.vertex(var7, var12 + var10, var13, 0.0F).texture(1.0F, 0.0F).color(var14);
      var15.vertex(var7, var12, var13, 0.0F).texture(0.0F, 0.0F).color(var14);
      BufferRenderer.drawWithGlobalProgram(var15.end());
      RenderUtil04.render02();
   }

   public boolean checkCondition01(PlayerEntity player) {
      for(EquipmentSlot var5 : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         ItemStack var6 = player.getEquippedStack(var5);
         if (this.checkCondition02(var6)) {
            return true;
         }
      }

      return false;
   }

   public boolean checkCondition02(ItemStack stack) {
      return stack.isOf(Items.NETHERITE_HELMET) || stack.isOf(Items.NETHERITE_CHESTPLATE) || stack.isOf(Items.NETHERITE_LEGGINGS) || stack.isOf(Items.NETHERITE_BOOTS);
   }
}
