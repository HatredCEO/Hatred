package org.figuramc.figura.model.rendertasks;

import java.util.Locale;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5819;
import net.minecraft.class_811;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.ducks.FiguraItemRendererExtension;
import org.figuramc.figura.lua.LuaNotNil;
import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.lua.api.world.ItemStackAPI;
import org.figuramc.figura.lua.api.world.WorldAPI;
import org.figuramc.figura.lua.docs.LuaMethodDoc;
import org.figuramc.figura.lua.docs.LuaMethodOverload;
import org.figuramc.figura.lua.docs.LuaTypeDoc;
import org.figuramc.figura.model.FiguraModelPart;
import org.figuramc.figura.utils.LuaUtils;
import org.luaj.vm2.LuaError;

@LuaWhitelist
@LuaTypeDoc(
   name = "ItemTask",
   value = "item_task"
)
public class ItemTask extends RenderTask {
   private class_1799 item;
   private class_811 displayMode = class_811.field_4315;
   private boolean left = false;
   private int cachedComplexity;

   public ItemTask(String name, Avatar owner, FiguraModelPart parent) {
      super(name, owner, parent);
   }

   @Override
   public void render(class_4587 poseStack, class_4597 buffer, int light, int overlay) {
      poseStack.method_22905(-16.0F, 16.0F, -16.0F);
      class_1309 entity = this.owner.renderer.entity instanceof class_1309 living ? living : null;
      int newLight = this.customization.light != null ? this.customization.light : light;
      int newOverlay = this.customization.overlay != null ? this.customization.overlay : overlay;
      int seed = entity != null ? entity.method_5628() + this.displayMode.ordinal() : 0;
      class_310.method_1551()
         .method_1480()
         .method_23177(entity, this.item, this.displayMode, this.left, poseStack, buffer, WorldAPI.getCurrentWorld(), newLight, newOverlay, seed);
   }

   @Override
   public int getComplexity() {
      return this.cachedComplexity;
   }

   @Override
   public boolean shouldRender() {
      return super.shouldRender() && this.item != null && !this.item.method_7960();
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"item"}
      ), @LuaMethodOverload(
         argumentTypes = {ItemStackAPI.class},
         argumentNames = {"item"}
      )},
      aliases = {"item"},
      value = "item_task.set_item"
   )
   public ItemTask setItem(Object item) {
      this.item = LuaUtils.parseItemStack("item", item);
      class_310 client = class_310.method_1551();
      class_5819 random = client.field_1687 != null ? client.field_1687.field_9229 : class_5819.method_43047();
      this.cachedComplexity = ((FiguraItemRendererExtension)client.method_1480()).figura$getModelComplexity(this.item, random);
      return this;
   }

   @LuaWhitelist
   public ItemTask item(Object item) {
      return this.setItem(item);
   }

   @LuaWhitelist
   @LuaMethodDoc("item_task.get_display_mode")
   public String getDisplayMode() {
      return this.displayMode.name();
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"displayMode"}
      )},
      aliases = {"displayMode"},
      value = "item_task.set_display_mode"
   )
   public ItemTask setDisplayMode(@LuaNotNil String mode) {
      try {
         this.displayMode = class_811.valueOf(mode.toUpperCase(Locale.US));
         this.left = this.displayMode == class_811.field_4321 || this.displayMode == class_811.field_4323;
         return this;
      } catch (Exception var3) {
         throw new LuaError("Illegal display mode: \"" + mode + "\".");
      }
   }

   @LuaWhitelist
   public ItemTask displayMode(@LuaNotNil String mode) {
      return this.setDisplayMode(mode);
   }

   @Override
   public String toString() {
      return this.name + " (Item Render Task)";
   }
}
