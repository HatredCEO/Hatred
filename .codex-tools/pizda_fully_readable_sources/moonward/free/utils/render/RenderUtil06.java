package moonward.free.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public class RenderUtil06 {
   public static void render01(Framebuffer fbo) {
      if (fbo != null && fbo.useDepthAttachment) {
         int var1 = fbo.getDepthAttachment();
         GL11.glBindTexture(3553, var1);
         int var2 = GL11.glGetTexLevelParameteri(3553, 0, 4099);
         if (var2 != 35056) {
            GL11.glTexImage2D(3553, 0, 35056, fbo.textureWidth, fbo.textureHeight, 0, 34041, 34042, (ByteBuffer)null);
            GL30.glBindFramebuffer(36160, fbo.fbo);
            GL30.glFramebufferTexture2D(36160, 33306, 3553, var1, 0);
            GL30.glBindFramebuffer(36160, 0);
         }
      }

   }

   public static void render02() {
      render01(MinecraftClient.getInstance().getFramebuffer());
      GL11.glEnable(2960);
      GL11.glClearStencil(0);
      GL11.glClear(1024);
      GL11.glStencilFunc(519, 1, 255);
      GL11.glStencilOp(7681, 7681, 7681);
      RenderSystem.colorMask(false, false, false, false);
   }

   public static void render03() {
      RenderSystem.colorMask(true, true, true, true);
      GL11.glStencilFunc(514, 1, 255);
      GL11.glStencilOp(7680, 7680, 7680);
   }

   public static void render04() {
      GL11.glDisable(2960);
      RenderSystem.colorMask(true, true, true, true);
   }
}
