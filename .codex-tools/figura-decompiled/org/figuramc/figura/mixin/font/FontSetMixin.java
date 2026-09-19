package org.figuramc.figura.mixin.font;

import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.class_2960;
import net.minecraft.class_377;
import net.minecraft.class_379;
import net.minecraft.class_380;
import net.minecraft.class_382;
import net.minecraft.class_383;
import net.minecraft.class_390;
import net.minecraft.class_386.class_388;
import org.figuramc.figura.ducks.BakedGlyphAccessor;
import org.figuramc.figura.ducks.BitmapProviderGlyphAccessor;
import org.figuramc.figura.font.Emojis;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin({class_377.class})
public abstract class FontSetMixin {
   @Shadow
   @Final
   private class_2960 field_2246;
   @Unique
   int figura$codePoint = -1;

   @Inject(
      method = {"method_57035", "lambda$selectProviders$5"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/font/GlyphInfo;getAdvance(Z)F",
         shift = Shift.BEFORE,
         remap = true
      )},
      locals = LocalCapture.CAPTURE_FAILEXCEPTION,
      remap = false
   )
   public void thing(List<?> list, Set<?> set, int i, CallbackInfo ci, Iterator<?> var4, class_390 glyphProvider, class_379 glyphInfo) {
      if (this.figura$isEmojiFont() && glyphInfo instanceof class_388) {
         ((BitmapProviderGlyphAccessor)glyphInfo).figura$setAdvance(8);
      }
   }

   @Inject(
      method = {"computeBakedGlyph"},
      at = {@At("HEAD")}
   )
   public void computeBakedGlyphMixin(int codePoint, CallbackInfoReturnable<class_382> cir) {
      this.figura$codePoint = codePoint;
   }

   @Redirect(
      method = {"stitch"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/font/FontTexture;add(Lcom/mojang/blaze3d/font/SheetGlyphInfo;)Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;"
      )
   )
   public class_382 insertDataIntoBakedGlyph(class_380 instance, class_383 glyphInfo) {
      class_382 glyph = instance.method_2022(glyphInfo);
      if (this.figura$isEmojiFont() && glyph != null) {
         ((BakedGlyphAccessor)glyph).figura$setupEmoji(Emojis.getCategoryByFont(this.field_2246), this.figura$codePoint);
      }

      return glyph;
   }

   @Inject(
      method = {"reload(Ljava/util/Set;)V"},
      at = {@At("HEAD")}
   )
   public void reload(CallbackInfo ci) {
      this.figura$codePoint = -1;
   }

   @Unique
   private boolean figura$isEmojiFont() {
      return this.field_2246.method_12836().equals("figura");
   }
}
