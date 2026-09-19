package org.figuramc.figura.model;

import java.util.Optional;
import net.minecraft.class_1011;
import net.minecraft.class_1059;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.mixin.render.MissingTextureAtlasSpriteAccessor;
import org.figuramc.figura.mixin.render.TextureAtlasAccessor;
import org.figuramc.figura.model.rendering.texture.FiguraTexture;
import org.figuramc.figura.model.rendering.texture.FiguraTextureSet;
import org.luaj.vm2.LuaError;

public class TextureCustomization {
   private final FiguraTextureSet.OverrideType first;
   private final Object second;

   public TextureCustomization(FiguraTextureSet.OverrideType first, Object second) {
      this.first = first;
      this.second = second;
   }

   public FiguraTextureSet.OverrideType getOverrideType() {
      return this.first;
   }

   public Object getValue() {
      return this.second;
   }

   public FiguraTexture getTexture(Avatar avatar, FiguraTextureSet textureSet) {
      if (avatar.render == null) {
         return null;
      } else {
         class_2960 resourceLocation = textureSet.getOverrideTexture(avatar.owner, this);
         String name = resourceLocation.toString();
         if (avatar.renderer.customTextures.containsKey(name)) {
            return avatar.renderer.customTextures.get(name);
         } else {
            try {
               class_1059 atlas = class_310.method_1551().method_1554().method_24153(resourceLocation);
               atlas.method_23207();
               TextureAtlasAccessor atlasAccessor = (TextureAtlasAccessor)atlas;
               class_1011 nativeImage = new class_1011(atlasAccessor.getWidth(), atlasAccessor.getHeight(), false);
               nativeImage.method_4327(0, false);
               return avatar.registerTexture(name, nativeImage, false);
            } catch (Exception var9) {
               try {
                  Optional<class_3298> resource = class_310.method_1551().method_1478().method_14486(resourceLocation);
                  class_1011 image = resource.isPresent()
                     ? class_1011.method_4309(resource.get().method_14482())
                     : MissingTextureAtlasSpriteAccessor.generateImage(16, 16);
                  return avatar.registerTexture(name, image, false);
               } catch (Exception var8) {
                  throw new LuaError(var8.getMessage());
               }
            }
         }
      }
   }
}
