package org.figuramc.figura.model.rendering.texture;

import java.util.OptionalDouble;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.class_156;
import net.minecraft.class_1921;
import net.minecraft.class_290;
import net.minecraft.class_293;
import net.minecraft.class_2960;
import net.minecraft.class_4668;
import net.minecraft.class_9851;
import net.minecraft.class_1921.class_4688;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_4668.class_4677;
import net.minecraft.class_4668.class_4683;
import net.minecraft.class_4668.class_5940;

public enum RenderTypes {
   NONE(null),
   CUTOUT(class_1921::method_23578),
   CUTOUT_CULL(class_1921::method_23576),
   CUTOUT_EMISSIVE_SOLID(resourceLocation -> RenderTypes.FiguraRenderType.CUTOUT_EMISSIVE_SOLID.apply(resourceLocation, true)),
   TRANSLUCENT(class_1921::method_23580),
   TRANSLUCENT_CULL(class_1921::method_29379),
   EMISSIVE(class_1921::method_23026),
   EMISSIVE_SOLID(resourceLocation -> class_1921.method_23592(resourceLocation, false)),
   EYES(class_1921::method_23026),
   END_PORTAL(t -> class_1921.method_23574(), false),
   END_GATEWAY(t -> class_1921.method_34571(), false),
   TEXTURED_PORTAL(RenderTypes.FiguraRenderType.TEXTURED_PORTAL),
   GLINT(t -> class_1921.method_23591(), false, false),
   GLINT2(t -> class_1921.method_23590(), false, false),
   TEXTURED_GLINT(RenderTypes.FiguraRenderType.TEXTURED_GLINT, true, false),
   LINES(t -> class_1921.method_23594(), false),
   LINES_STRIP(t -> class_1921.method_34572(), false),
   SOLID(t -> RenderTypes.FiguraRenderType.SOLID, false),
   BLURRY(RenderTypes.FiguraRenderType.BLURRY);

   private final Function<class_2960, class_1921> func;
   private final boolean texture;
   private final boolean offset;

   private RenderTypes(Function<class_2960, class_1921> func) {
      this(func, true);
   }

   private RenderTypes(Function<class_2960, class_1921> func, boolean texture) {
      this(func, texture, true);
   }

   private RenderTypes(Function<class_2960, class_1921> func, boolean texture, boolean offset) {
      this.func = func;
      this.texture = texture;
      this.offset = offset;
   }

   public boolean isOffset() {
      return this.offset;
   }

   public class_1921 get(class_2960 id) {
      if (!this.texture) {
         return this.func.apply(id);
      } else {
         return id != null && this.func != null ? this.func.apply(id) : null;
      }
   }

   private static class FiguraRenderType extends class_1921 {
      public static final class_1921 SOLID = method_24048(
         "figura_solid",
         class_290.field_29337,
         class_5596.field_27382,
         256,
         class_4688.method_23598()
            .method_34578(field_29433)
            .method_23609(new class_4677(OptionalDouble.empty()))
            .method_23607(field_22241)
            .method_23615(field_21370)
            .method_23610(field_25643)
            .method_23616(field_21349)
            .method_23603(field_21345)
            .method_23617(false)
      );
      private static final BiFunction<class_2960, Boolean, class_1921> CUTOUT_EMISSIVE_SOLID = class_156.method_34865(
         (texture, affectsOutline) -> method_24049(
            "figura_cutout_emissive_solid",
            class_290.field_1590,
            class_5596.field_27382,
            256,
            true,
            true,
            class_4688.method_23598()
               .method_34578(class_4668.field_29409)
               .method_34577(new class_4683(texture, class_9851.field_52395, false))
               .method_23615(field_21370)
               .method_23603(field_21345)
               .method_23616(field_21349)
               .method_23611(field_21385)
               .method_23617(affectsOutline)
         )
      );
      public static final Function<class_2960, class_1921> TEXTURED_PORTAL = class_156.method_34866(
         texture -> method_24049(
            "figura_textured_portal",
            class_290.field_1592,
            class_5596.field_27382,
            256,
            false,
            false,
            class_4688.method_23598()
               .method_34578(field_29432)
               .method_34577(class_5940.method_34560().method_34563(texture, false, false).method_34563(texture, false, false).method_34562())
               .method_23617(false)
         )
      );
      public static final Function<class_2960, class_1921> BLURRY = class_156.method_34866(
         texture -> method_24049(
            "figura_blurry",
            class_290.field_1580,
            class_5596.field_27382,
            256,
            true,
            true,
            class_4688.method_23598()
               .method_34578(field_29407)
               .method_34577(new class_4683(texture, class_9851.field_52394, false))
               .method_23615(field_21370)
               .method_23603(field_21345)
               .method_23608(field_21383)
               .method_23611(field_21385)
               .method_23617(true)
         )
      );
      public static final Function<class_2960, class_1921> TEXTURED_GLINT = class_156.method_34866(
         texture -> method_24049(
            "figura_textured_glint_direct",
            class_290.field_1585,
            class_5596.field_27382,
            256,
            false,
            false,
            class_4688.method_23598()
               .method_34578(field_29424)
               .method_34577(new class_4683(texture, class_9851.field_52395, false))
               .method_23616(field_21350)
               .method_23603(field_21345)
               .method_23604(field_21347)
               .method_23615(field_21368)
               .method_23614(field_21382)
               .method_23617(false)
         )
      );

      public FiguraRenderType(
         String name,
         class_293 vertexFormat,
         class_5596 drawMode,
         int expectedBufferSize,
         boolean hasCrumbling,
         boolean translucent,
         Runnable startAction,
         Runnable endAction
      ) {
         super(name, vertexFormat, drawMode, expectedBufferSize, hasCrumbling, translucent, startAction, endAction);
      }
   }
}
