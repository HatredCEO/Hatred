package org.figuramc.figura.mixin.font;

import net.minecraft.class_382;
import net.minecraft.class_4588;
import org.figuramc.figura.compat.ImmediatelyFastCompat;
import org.figuramc.figura.ducks.BakedGlyphAccessor;
import org.figuramc.figura.font.EmojiContainer;
import org.figuramc.figura.font.EmojiMetadata;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_382.class})
public abstract class BakedGlyphMixin implements BakedGlyphAccessor {
   @Shadow
   @Final
   private float field_2279;
   @Shadow
   @Final
   private float field_2278;
   @Shadow
   @Final
   private float field_2276;
   @Shadow
   @Final
   private float field_2274;
   @Shadow
   @Final
   private float field_2273;
   @Shadow
   @Final
   private float field_2272;
   @Shadow
   @Final
   private float field_2280;
   @Shadow
   @Final
   private float field_2275;
   @Unique
   EmojiMetadata figura$metadata;

   @Override
   public void figura$setupEmoji(@Nullable EmojiContainer container, int codepoint) {
      if (container != null) {
         this.figura$metadata = container.getLookup().getMetadata(codepoint);
      }
   }

   @Inject(
      method = {"render(ZFFFLorg/joml/Matrix4f;Lcom/mojang/blaze3d/vertex/VertexConsumer;IZI)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void render(
      boolean italic, float x, float y, float z, Matrix4f matrix, class_4588 vertexConsumer, int color, boolean bold, int light, CallbackInfo ci
   ) {
      if (this.figura$metadata != null) {
         float h = this.field_2279;
         float j = this.field_2278;
         float k = y + h;
         float l = y + j;
         float m = italic ? 1.0F - 0.25F * h : 0.0F;
         float n = italic ? 1.0F - 0.25F * j : 0.0F;
         float q = bold ? 0.1F : 0.0F;
         float singleWidth = 8.0F / ImmediatelyFastCompat.getFontWidthIMF();
         float shift = singleWidth * this.figura$metadata.getCurrentFrame();
         float u = this.field_2276 + shift;
         vertexConsumer.method_22918(matrix, x + m - q, k - q, z).method_39415(color).method_22913(u, this.field_2274).method_60803(light);
         vertexConsumer.method_22918(matrix, x + n - q, l + q, z).method_39415(color).method_22913(u, this.field_2273).method_60803(light);
         vertexConsumer.method_22918(matrix, x + this.figura$metadata.width + n + q, l + q, z)
            .method_39415(color)
            .method_22913(u + singleWidth, this.field_2273)
            .method_60803(light);
         vertexConsumer.method_22918(matrix, x + this.figura$metadata.width + m + q, k - q, z)
            .method_39415(color)
            .method_22913(u + singleWidth, this.field_2274)
            .method_60803(light);
         ci.cancel();
      }
   }
}
