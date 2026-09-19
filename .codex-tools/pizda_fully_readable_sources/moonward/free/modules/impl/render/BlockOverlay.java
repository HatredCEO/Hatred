package moonward.free.modules.impl.render;

import java.awt.Color;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.WorldRenderEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.MultiBooleanSetting;
import moonward.free.utils.render.RenderUtil03;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.shape.VoxelShape;

public class BlockOverlay extends Module {
   public final MultiBooleanSetting multiBooleanSetting = new MultiBooleanSetting("Подсвечивать", new BooleanSetting[]{new BooleanSetting("Энтити", true), new BooleanSetting("Блоки", true)});

   public BlockOverlay() {
      super("BlockOverlay", ModuleCategory.RENDER);
   }

   @EventHandler
   public void getMultiBooleanSetting(WorldRenderEvent.Inner02 e) {
      if (!isInputBlocked() && client.crosshairTarget != null) {
         if (client.crosshairTarget.getType() == Type.BLOCK && (Boolean)this.multiBooleanSetting.createBooleanSetting01("Блоки").getObject()) {
            HitResult var3 = client.crosshairTarget;
            if (var3 instanceof BlockHitResult) {
               BlockHitResult var2 = (BlockHitResult)var3;
               BlockPos var12 = var2.getBlockPos();
               BlockState var4 = client.world.getBlockState(var12);
               VoxelShape var5 = var4.getOutlineShape(client.world, var12);
               if (!var5.isEmpty()) {
                  Box var6 = var5.getBoundingBox().offset(var12);
                  RenderUtil03.getFlag(e.getMatrixStack(), var6, new Color(255, 255, 255, 200));
               }
            }
         }

         if (client.crosshairTarget.getType() == Type.ENTITY && (Boolean)this.multiBooleanSetting.createBooleanSetting01("Энтити").getObject()) {
            HitResult var13 = client.crosshairTarget;
            if (var13 instanceof EntityHitResult) {
               EntityHitResult var11 = (EntityHitResult)var13;
               if (!(var11.getEntity() instanceof LivingEntity) || var11.getEntity() instanceof ArmorStandEntity) {
                  return;
               }

               float var14 = e.getRenderTickCounter().getTickDelta(true);
               double var15 = MathHelper.lerp((double)var14, var11.getEntity().lastRenderX, var11.getEntity().getX());
               double var16 = MathHelper.lerp((double)var14, var11.getEntity().lastRenderY, var11.getEntity().getY());
               double var8 = MathHelper.lerp((double)var14, var11.getEntity().lastRenderZ, var11.getEntity().getZ());
               Box var10 = new Box(var15 - (double)(var11.getEntity().getWidth() / 2.0F), var16, var8 - (double)(var11.getEntity().getWidth() / 2.0F), var15 + (double)(var11.getEntity().getWidth() / 2.0F), var16 + (double)var11.getEntity().getHeight(), var8 + (double)(var11.getEntity().getWidth() / 2.0F));
               RenderUtil03.getFlag(e.getMatrixStack(), var10, new Color(255, 255, 255, 200));
            }
         }

      }
   }
}
