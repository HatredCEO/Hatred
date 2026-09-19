package org.figuramc.figura.lua.api.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.class_1058;
import net.minecraft.class_1087;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_2248;
import net.minecraft.class_2259;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2378;
import net.minecraft.class_238;
import net.minecraft.class_2464;
import net.minecraft.class_2487;
import net.minecraft.class_2498;
import net.minecraft.class_2512;
import net.minecraft.class_2586;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3611;
import net.minecraft.class_5321;
import net.minecraft.class_5819;
import net.minecraft.class_6862;
import net.minecraft.class_776;
import net.minecraft.class_777;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.lua.NbtToLua;
import org.figuramc.figura.lua.ReadOnlyLuaTable;
import org.figuramc.figura.lua.docs.LuaFieldDoc;
import org.figuramc.figura.lua.docs.LuaMethodDoc;
import org.figuramc.figura.lua.docs.LuaMethodOverload;
import org.figuramc.figura.lua.docs.LuaTypeDoc;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.figuramc.figura.mixin.BlockBehaviourAccessor;
import org.figuramc.figura.utils.ColorUtils;
import org.figuramc.figura.utils.LuaUtils;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;

@LuaWhitelist
@LuaTypeDoc(
   name = "BlockState",
   value = "blockstate"
)
public class BlockStateAPI {
   public final class_2680 blockState;
   private class_2338 pos;
   @LuaWhitelist
   @LuaFieldDoc("blockstate.id")
   public final String id;
   @LuaWhitelist
   @LuaFieldDoc("blockstate.properties")
   public final LuaTable properties;

   public BlockStateAPI(class_2680 blockstate, class_2338 pos) {
      this.blockState = blockstate;
      this.pos = pos;
      this.id = class_7923.field_41175.method_10221(blockstate.method_26204()).toString();
      class_2487 tag = class_2512.method_10686(blockstate);
      this.properties = new ReadOnlyLuaTable((LuaValue)(tag.method_10545("Properties") ? NbtToLua.convert(tag.method_10580("Properties")) : new LuaTable()));
   }

   protected class_2338 getBlockPos() {
      return this.pos == null ? class_2338.field_10980 : this.pos;
   }

   protected static List<List<FiguraVec3>> voxelShapeToTable(class_265 shape) {
      List<List<FiguraVec3>> shapes = new ArrayList<>();

      for (class_238 aabb : shape.method_1090()) {
         shapes.add(List.of(FiguraVec3.of(aabb.field_1323, aabb.field_1322, aabb.field_1321), FiguraVec3.of(aabb.field_1320, aabb.field_1325, aabb.field_1324)));
      }

      return shapes;
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_id")
   public String getID() {
      return this.id;
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_properties")
   public LuaTable getProperties() {
      return this.properties;
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_pos")
   public FiguraVec3 getPos() {
      return FiguraVec3.fromBlockPos(this.getBlockPos());
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {FiguraVec3.class},
         argumentNames = {"pos"}
      ), @LuaMethodOverload(
         argumentTypes = {Double.class, Double.class, Double.class},
         argumentNames = {"x", "y", "z"}
      )},
      aliases = {"pos"},
      value = "blockstate.set_pos"
   )
   public BlockStateAPI setPos(Object x, Double y, Double z) {
      FiguraVec3 newPos = LuaUtils.parseVec3("setPos", x, y, z);
      this.pos = newPos.asBlockPos();
      return this;
   }

   @LuaWhitelist
   public BlockStateAPI pos(Object x, Double y, Double z) {
      return this.setPos(x, y, z);
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.is_translucent")
   public boolean isTranslucent() {
      return this.blockState.method_26167();
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_opacity")
   public int getOpacity() {
      return this.blockState.method_26193();
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_map_color")
   public FiguraVec3 getMapColor() {
      return ColorUtils.intToRGB(this.blockState.method_26205(WorldAPI.getCurrentWorld(), this.getBlockPos()).field_16011);
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.is_solid_block")
   public boolean isSolidBlock() {
      return this.blockState.method_26212(WorldAPI.getCurrentWorld(), this.getBlockPos());
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.is_full_cube")
   public boolean isFullCube() {
      return this.blockState.method_26234(WorldAPI.getCurrentWorld(), this.getBlockPos());
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.has_emissive_lighting")
   public boolean hasEmissiveLighting() {
      return this.blockState.method_26208(WorldAPI.getCurrentWorld(), this.getBlockPos());
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_hardness")
   public float getHardness() {
      return this.blockState.method_26214(WorldAPI.getCurrentWorld(), this.getBlockPos());
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_comparator_output")
   public int getComparatorOutput() {
      return this.blockState.method_26176(WorldAPI.getCurrentWorld(), this.getBlockPos());
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.has_block_entity")
   public boolean hasBlockEntity() {
      return this.blockState.method_31709();
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.is_opaque")
   public boolean isOpaque() {
      return this.blockState.method_26225();
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.emits_redstone_power")
   public boolean emitsRedstonePower() {
      return this.blockState.method_26219();
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_luminance")
   public int getLuminance() {
      return this.blockState.method_26213();
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_friction")
   public float getFriction() {
      return this.blockState.method_26204().method_9499();
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_velocity_multiplier")
   public float getVelocityMultiplier() {
      return this.blockState.method_26204().method_23349();
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_jump_velocity_multiplier")
   public float getJumpVelocityMultiplier() {
      return this.blockState.method_26204().method_23350();
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_blast_resistance")
   public float getBlastResistance() {
      return this.blockState.method_26204().method_9520();
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.as_item")
   public ItemStackAPI asItem() {
      return ItemStackAPI.verify(this.blockState.method_26204().method_8389().method_7854());
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_tags")
   public List<String> getTags() {
      List<String> list = new ArrayList<>();
      class_2378<class_2248> registry = WorldAPI.getCurrentWorld().method_30349().method_30530(class_7924.field_41254);
      Optional<class_5321<class_2248>> key = registry.method_29113(this.blockState.method_26204());
      if (key.isEmpty()) {
         return list;
      } else {
         for (class_6862<class_2248> blockTagKey : registry.method_46747(key.get()).method_40228().toList()) {
            list.add(blockTagKey.comp_327().toString());
         }

         return list;
      }
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.has_collision")
   public boolean hasCollision() {
      return ((BlockBehaviourAccessor)this.blockState.method_26204()).hasCollision();
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_collision_shape")
   public List<List<FiguraVec3>> getCollisionShape() {
      return voxelShapeToTable(this.blockState.method_26220(WorldAPI.getCurrentWorld(), this.getBlockPos()));
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_outline_shape")
   public List<List<FiguraVec3>> getOutlineShape() {
      return voxelShapeToTable(this.blockState.method_26218(WorldAPI.getCurrentWorld(), this.getBlockPos()));
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_sounds")
   public Map<String, Object> getSounds() {
      Map<String, Object> sounds = new HashMap<>();
      class_2498 snd = this.blockState.method_26231();
      sounds.put("pitch", snd.method_10599());
      sounds.put("volume", snd.method_10597());
      sounds.put("break", snd.method_10595().comp_3319().toString());
      sounds.put("fall", snd.method_10593().comp_3319().toString());
      sounds.put("hit", snd.method_10596().comp_3319().toString());
      sounds.put("place", snd.method_10598().comp_3319().toString());
      sounds.put("step", snd.method_10594().comp_3319().toString());
      return sounds;
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_fluid_tags")
   public List<String> getFluidTags() {
      List<String> list = new ArrayList<>();

      for (class_6862<class_3611> fluidTagKey : this.blockState.method_26227().method_40181().toList()) {
         list.add(fluidTagKey.comp_327().toString());
      }

      return list;
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_entity_data")
   public LuaTable getEntityData() {
      class_2586 entity = WorldAPI.getCurrentWorld().method_8321(this.getBlockPos());
      if (entity != null) {
         class_1799 stack = new class_1799(entity.method_11010().method_26204().method_8389());
         class_2487 compoundTag = entity.method_58692(WorldAPI.getCurrentWorld().method_30349());
         entity.method_57569(compoundTag);
         class_1747.method_57338(stack, entity.method_11017(), compoundTag);
         stack.method_57365(entity.method_57590());
         LuaTable componentTable = (LuaTable)NbtToLua.convert(NbtToLua.convertToNbt(stack.method_57353()));
         LuaTable entityTable = (LuaTable)NbtToLua.convert(entity.method_38244(WorldAPI.getCurrentWorld().method_30349()));
         LuaUtils.addLegacyNbtNames(componentTable, entityTable);
         return entityTable;
      } else {
         return null;
      }
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.to_state_string")
   public String toStateString() {
      class_2586 entity = WorldAPI.getCurrentWorld().method_8321(this.getBlockPos());
      class_2487 tag = entity != null ? entity.method_38244(WorldAPI.getCurrentWorld().method_30349()) : new class_2487();
      return class_2259.method_9685(this.blockState) + tag;
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.get_textures")
   public HashMap<String, Set<String>> getTextures() {
      HashMap<String, Set<String>> map = new HashMap<>();
      class_2464 renderShape = this.blockState.method_26217();
      if (renderShape == class_2464.field_11458) {
         class_776 blockRenderer = class_310.method_1551().method_1541();
         class_1087 bakedModel = blockRenderer.method_3349(this.blockState);
         class_5819 randomSource = class_5819.method_43047();
         long seed = 42L;

         for (class_2350 direction : class_2350.values()) {
            map.put(direction.name(), getTexturesForFace(this.blockState, direction, randomSource, bakedModel, seed));
         }

         map.put("NONE", getTexturesForFace(this.blockState, null, randomSource, bakedModel, seed));
         class_1058 particle = blockRenderer.method_3351().method_3339(this.blockState);
         map.put("PARTICLE", Set.of(getTextureName(particle)));
      }

      return map;
   }

   @LuaWhitelist
   @LuaMethodDoc("blockstate.is_air")
   public boolean isAir() {
      return this.blockState.method_26215();
   }

   private static Set<String> getTexturesForFace(class_2680 blockState, class_2350 direction, class_5819 randomSource, class_1087 bakedModel, long seed) {
      randomSource.method_43052(seed);
      List<class_777> quads = bakedModel.method_4707(blockState, direction, randomSource);
      Set<String> textures = new HashSet<>();

      for (class_777 quad : quads) {
         textures.add(getTextureName(quad.method_35788()));
      }

      return textures;
   }

   private static String getTextureName(class_1058 sprite) {
      class_2960 location = sprite.method_45851().method_45816();
      return location.method_12836() + ":textures/" + location.method_12832();
   }

   @LuaWhitelist
   public boolean __eq(BlockStateAPI other) {
      return this.blockState.equals(other.blockState);
   }

   @LuaWhitelist
   public Object __index(String arg) {
      if (arg == null) {
         return null;
      } else {
         return switch (arg) {
            case "id" -> this.id;
            case "properties" -> this.properties;
            default -> null;
         };
      }
   }

   @Override
   public String toString() {
      return this.id + " (BlockState)";
   }
}
