package moonward.free.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.CameraTransformEvent;
import moonward.free.api.mixins.accessors.IWorldRenderer;
import moonward.free.managers.FriendManager;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.impl.client.AuraTargets;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil08;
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
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

public class Tracers extends Module {
   public final BooleanSetting booleanSetting = new BooleanSetting("Только если не виден", false);
   public final BooleanSetting booleanSetting2 = new BooleanSetting("Незеритовая броня", false);

   public Tracers() {
      super("Tracers", ModuleCategory.RENDER);
   }

   @EventHandler
   public void getBooleanSetting(CameraTransformEvent event) {
      AuraTargets var2 = (AuraTargets)Moonward.instance.moduleManager.getList(AuraTargets.class);
      if (var2 != null) {
         MatrixStack var3 = event.getMatrixStack();
         float var4 = client.getRenderTickCounter().getTickDelta(true);
         Vec3d var5 = client.gameRenderer.getCamera().getPos();
         Vector3f var6 = client.gameRenderer.getCamera().getHorizontalPlane();
         Vec3d var7 = var5.add((new Vec3d(var6)).multiply(3.0));
         var3.push();
         var3.multiply(RotationAxis.POSITIVE_X.rotationDegrees(client.getEntityRenderDispatcher().camera.getPitch()));
         var3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(client.getEntityRenderDispatcher().camera.getYaw() - 180.0F));
         RenderSystem.enableBlend();
         GL11.glEnable(2848);
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         RenderSystem.disableCull();
         RenderSystem.setShader(ShaderProgramKeys.RENDERTYPE_LINES);
         RenderSystem.lineWidth(1.0F);
         BufferBuilder var8 = Tessellator.getInstance().begin(DrawMode.LINES, VertexFormats.LINES);
         boolean var9 = false;

         for(LivingEntity var11 : this.getBooleanSetting2(var2)) {
            if ((!(Boolean)this.booleanSetting.getObject() || !((IWorldRenderer)client.worldRenderer).getFrustum().isVisible(var11.getBoundingBox())) && var11 != client.player) {
               double var12 = var11.prevX + (var11.getX() - var11.prevX) * (double)var4;
               double var14 = var11.prevY + (var11.getY() - var11.prevY) * (double)var4;
               double var16 = var11.prevZ + (var11.getZ() - var11.prevZ) * (double)var4;
               Vec3d var18 = new Vec3d(var12, var14, var16);
               String var19 = var11.getNameForScoreboard();
               boolean var20 = FriendManager.isList(var19);
               boolean var21 = false;
               if (Moonward.instance.partyManager != null && Moonward.instance.partyManager.isText2()) {
                  Map var22 = Moonward.instance.partyManager.getMap();
                  var21 = var22.containsKey(var19);
               }

               boolean var34 = false;
               if (var11 instanceof PlayerEntity) {
                  PlayerEntity var23 = (PlayerEntity)var11;
                  ItemStack var24 = var23.getEquippedStack(EquipmentSlot.CHEST);
                  var34 = var24.isOf(Items.ELYTRA);
               }

               int var36;
               if (var21) {
                  var36 = RenderUtil01.calculateValue06(0, 200, 0, 255.0);
               } else if (var20) {
                  var36 = RenderUtil01.calculateValue06(0, 255, 0, 255.0);
               } else if (var34) {
                  var36 = RenderUtil01.calculateValue06(255, 20, 147, 255.0);
               } else {
                  var36 = -1;
               }

               RenderUtil08.render01(var3, var8, (float)(var7.x - var5.x), (float)(var7.y - var5.y), (float)(var7.z - var5.z), (float)(var18.x - var5.x), (float)(var18.y - var5.y), (float)(var18.z - var5.z), new Color(var36));
               var9 = true;
            }
         }

         if (Moonward.instance.partyManager != null && Moonward.instance.partyManager.isText2()) {
            Map var25 = Moonward.instance.partyManager.getMap();

            for(Map.Entry var27 : var25.entrySet()) {
               String var13 = (String)var27.getKey();
               boolean var28 = false;

               for(Entity var30 : client.world.getEntities()) {
                  if (var30 instanceof PlayerEntity && var30.getNameForScoreboard().equals(var13)) {
                     var28 = true;
                     break;
                  }
               }

               if (!var28) {
                  double[] var29 = (double[])var27.getValue();
                  double var31 = var29[0];
                  double var32 = var29[1] + 1.0;
                  double var33 = var29[2];
                  Vec3d var35 = new Vec3d(var31, var32, var33);
                  int var37 = RenderUtil01.calculateValue06(0, 200, 0, 255.0);
                  RenderUtil08.render01(var3, var8, (float)(var7.x - var5.x), (float)(var7.y - var5.y), (float)(var7.z - var5.z), (float)(var35.x - var5.x), (float)(var35.y - var5.y), (float)(var35.z - var5.z), new Color(var37));
                  var9 = true;
               }
            }
         }

         if (var9) {
            BufferRenderer.drawWithGlobalProgram(var8.end());
         }

         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         GL11.glDisable(2848);
         RenderSystem.disableBlend();
         var3.pop();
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

   public float calculateValue01() {
      return 1000.0F;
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
