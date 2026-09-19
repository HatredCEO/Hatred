package org.figuramc.figura.model.rendertasks;

import net.minecraft.class_1087;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5819;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.lua.api.world.BlockStateAPI;
import org.figuramc.figura.lua.docs.LuaMethodDoc;
import org.figuramc.figura.lua.docs.LuaMethodOverload;
import org.figuramc.figura.lua.docs.LuaTypeDoc;
import org.figuramc.figura.model.FiguraModelPart;
import org.figuramc.figura.utils.LuaUtils;

@LuaWhitelist
@LuaTypeDoc(
   name = "BlockTask",
   value = "block_task"
)
public class BlockTask extends RenderTask {
   private class_2680 block;
   private int cachedComplexity;

   public BlockTask(String name, Avatar owner, FiguraModelPart parent) {
      super(name, owner, parent);
   }

   @Override
   public void render(class_4587 poseStack, class_4597 buffer, int light, int overlay) {
      poseStack.method_22905(16.0F, 16.0F, 16.0F);
      int newLight = this.customization.light != null ? this.customization.light : light;
      int newOverlay = this.customization.overlay != null ? this.customization.overlay : overlay;
      class_310.method_1551().method_1541().method_3353(this.block, poseStack, buffer, newLight, newOverlay);
   }

   @Override
   public int getComplexity() {
      return this.cachedComplexity;
   }

   @Override
   public boolean shouldRender() {
      return super.shouldRender() && this.block != null && !this.block.method_26215();
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"block"}
      ), @LuaMethodOverload(
         argumentTypes = {BlockStateAPI.class},
         argumentNames = {"block"}
      )},
      aliases = {"block"},
      value = "block_task.set_block"
   )
   public BlockTask setBlock(Object block) {
      this.block = LuaUtils.parseBlockState("block", block);
      class_310 client = class_310.method_1551();
      class_5819 random = client.field_1687 != null ? client.field_1687.field_9229 : class_5819.method_43047();
      class_1087 blockModel = client.method_1541().method_3349(this.block);
      this.cachedComplexity = blockModel.method_4707(this.block, null, random).size();

      for (class_2350 dir : class_2350.values()) {
         this.cachedComplexity = this.cachedComplexity + blockModel.method_4707(this.block, dir, random).size();
      }

      return this;
   }

   @LuaWhitelist
   public BlockTask block(Object block) {
      return this.setBlock(block);
   }

   @Override
   public String toString() {
      return this.name + " (Block Render Task)";
   }
}
