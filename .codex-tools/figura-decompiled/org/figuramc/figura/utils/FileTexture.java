package org.figuramc.figura.utils;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import org.lwjgl.BufferUtils;

public class FileTexture extends class_1043 {
   private final class_2960 id;

   private FileTexture(class_1011 image, class_2960 id) {
      super(image);
      this.id = id;
      class_310.method_1551().method_1531().method_4616(id, this);
   }

   public static FileTexture of(Path path) throws IOException {
      String s = path.toString();
      class_2960 resourceLocation = new FiguraIdentifier("file/" + FiguraIdentifier.formatPath(s));
      return new FileTexture(readImage(path), resourceLocation);
   }

   public static class_1011 readImage(Path path) throws IOException {
      byte[] bytes = IOUtils.readFileBytes(path);
      ByteBuffer wrapper = BufferUtils.createByteBuffer(bytes.length);
      wrapper.put(bytes);
      wrapper.rewind();
      return class_1011.method_4324(wrapper);
   }

   public class_2960 getLocation() {
      return this.id;
   }
}
