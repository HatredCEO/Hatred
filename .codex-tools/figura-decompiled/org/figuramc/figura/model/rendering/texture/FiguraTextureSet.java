package org.figuramc.figura.model.rendering.texture;

import java.lang.reflect.Type;
import java.util.UUID;
import net.minecraft.class_1047;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_640;
import org.figuramc.figura.model.TextureCustomization;
import org.jetbrains.annotations.Nullable;

public class FiguraTextureSet {
   public final String name;
   public final FiguraTexture[] textures = new FiguraTexture[4];

   public FiguraTextureSet(String name, FiguraTexture mainData, FiguraTexture emissiveData, FiguraTexture specularData, FiguraTexture normalData) {
      this.name = name;
      this.textures[0] = mainData;
      this.textures[1] = emissiveData;
      this.textures[2] = specularData;
      this.textures[3] = normalData;
   }

   public void clean() {
      for (FiguraTexture texture : this.textures) {
         if (texture != null) {
            texture.close();
         }
      }
   }

   public void uploadIfNeeded() {
      for (FiguraTexture texture : this.textures) {
         if (texture != null) {
            texture.uploadIfDirty();
         }
      }
   }

   public int getWidth() {
      for (FiguraTexture texture : this.textures) {
         if (texture != null) {
            return texture.getWidth();
         }
      }

      return -1;
   }

   public int getHeight() {
      for (FiguraTexture texture : this.textures) {
         if (texture != null) {
            return texture.getHeight();
         }
      }

      return -1;
   }

   public class_2960 getOverrideTexture(UUID owner, TextureCustomization pair) {
      FiguraTextureSet.OverrideType type;
      if (pair != null && (type = pair.getOverrideType()) != null) {
         return switch (type) {
            case SKIN, CAPE, ELYTRA -> {
               class_634 connection = class_310.method_1551().method_1562();
               if (connection == null) {
                  Object var16 = null;
                  yield var16;
               } else {
                  class_640 info = connection.method_2871(owner);
                  if (info == null) {
                     Object var17 = null;
                     yield var17;
                  } else {
                     class_2960 var18 = switch (type) {
                        case CAPE -> info.method_52810().comp_1627();
                        case ELYTRA -> info.method_52810().comp_1628() == null ? class_2960.method_60656("elytra") : info.method_52810().comp_1628();
                        default -> info.method_52810().comp_1626();
                     };
                     yield var18;
                  }
               }
            }
            case RESOURCE -> {
               class_2960 var15;
               try {
                  var15 = class_2960.method_60654(String.valueOf(pair.getValue()));
               } catch (Exception var8) {
                  var15 = class_1047.method_4539();
                  yield var15;
               }

               yield var15;
            }
            case PRIMARY -> {
               class_2960 var13 = this.textures[0] == null ? null : this.textures[0].getLocation();
               yield var13;
            }
            case SECONDARY -> {
               class_2960 var12 = this.textures[1] == null ? null : this.textures[1].getLocation();
               yield var12;
            }
            case SPECULAR -> {
               class_2960 var11 = this.textures[2] == null ? null : this.textures[2].getLocation();
               yield var11;
            }
            case NORMAL -> {
               class_2960 var10 = this.textures[3] == null ? null : this.textures[3].getLocation();
               yield var10;
            }
            case CUSTOM -> {
               class_2960 var9;
               try {
                  var9 = ((FiguraTexture)pair.getValue()).getLocation();
               } catch (Exception var7) {
                  var9 = class_1047.method_4539();
                  yield var9;
               }

               yield var9;
            }
         };
      } else {
         return null;
      }
   }

   public static enum OverrideType {
      SKIN,
      CAPE,
      ELYTRA,
      RESOURCE(String.class, "String"),
      PRIMARY,
      SECONDARY,
      SPECULAR,
      NORMAL,
      CUSTOM(FiguraTexture.class, "Texture");

      @Nullable
      public final Type argumentType;
      @Nullable
      public final String typeName;

      private OverrideType() {
         this.argumentType = null;
         this.typeName = null;
      }

      private OverrideType(@Nullable Type argumentType, String typeName) {
         this.argumentType = argumentType;
         this.typeName = typeName;
      }
   }
}
