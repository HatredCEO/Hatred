package evil.hatred.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;

import java.nio.ByteBuffer;

public final class ChamsDepthCapture {
    private static int depthTexture = -1;
    private static int width = -1;
    private static int height = -1;
    private static int internalFormat = -1;
    private static boolean available;

    private ChamsDepthCapture() {}

    public static boolean capture() {
        available = false;
        if (!RenderSystem.isOnRenderThread()) return false;
        Framebuffer target = MinecraftClient.getInstance().getFramebuffer();
        if (target == null || target.fbo <= 0 || target.getDepthAttachment() <= 0) return false;

        int previousActive = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        GlStateManager._activeTexture(GL13.GL_TEXTURE0);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousRead = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        try {
            GlStateManager._bindTexture(target.getDepthAttachment());
            int format = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_INTERNAL_FORMAT);
            if (!ensureTarget(target.textureWidth, target.textureHeight, format)) return false;
            while (GL11.glGetError() != GL11.GL_NO_ERROR) {}
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, target.fbo);
            GlStateManager._bindTexture(depthTexture);
            GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, target.textureWidth, target.textureHeight);
            available = GL11.glGetError() == GL11.GL_NO_ERROR;
            return available;
        } finally {
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, previousRead);
            GlStateManager._bindTexture(previousTexture);
            GlStateManager._activeTexture(previousActive);
        }
    }

    public static boolean available() { return available; }
    public static void invalidate() { available = false; }
    public static int textureId() { return depthTexture; }

    private static boolean ensureTarget(int targetWidth, int targetHeight, int format) {
        if (depthTexture != -1 && width == targetWidth && height == targetHeight && internalFormat == format) return true;
        if (depthTexture != -1) GL11.glDeleteTextures(depthTexture);
        int previous = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            depthTexture = GL11.glGenTextures();
            GlStateManager._bindTexture(depthTexture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL13.GL_CLAMP_TO_BORDER);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL13.GL_CLAMP_TO_BORDER);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, format, targetWidth, targetHeight, 0,
                    GL11.GL_DEPTH_COMPONENT, GL11.GL_FLOAT, (ByteBuffer) null);
            width = targetWidth;
            height = targetHeight;
            internalFormat = format;
            return true;
        } finally {
            GlStateManager._bindTexture(previous);
        }
    }
}
