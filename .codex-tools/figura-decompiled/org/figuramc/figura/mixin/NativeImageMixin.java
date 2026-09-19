package org.figuramc.figura.mixin;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import net.minecraft.class_1011;
import org.figuramc.figura.ducks.NativeImageExtension;
import org.lwjgl.stb.STBImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({class_1011.class})
public abstract class NativeImageMixin implements NativeImageExtension {
   @Shadow
   protected abstract boolean method_24032(WritableByteChannel var1) throws IOException;

   @Shadow
   protected abstract int method_4315(int var1, int var2);

   @Shadow
   protected abstract void method_4305(int var1, int var2, int var3);

   @Unique
   @Override
   public byte[] figura$asByteArray() throws IOException {
      byte[] var3;
      try (
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         WritableByteChannel writableByteChannel = Channels.newChannel(byteArrayOutputStream);
      ) {
         if (!this.method_24032(writableByteChannel)) {
            throw new IOException("Could not write image to byte array: " + STBImage.stbi_failure_reason());
         }

         var3 = byteArrayOutputStream.toByteArray();
      }

      return var3;
   }

   @Override
   public int figura$getPixelABGR(int i, int j) {
      return this.method_4315(i, j);
   }

   @Override
   public void figura$setPixelABGR(int i, int j, int color) {
      this.method_4305(i, j, color);
   }
}
