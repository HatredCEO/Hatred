package org.figuramc.figura.utils.ui;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;

public class CustomFramebuffer {
   private int fbo = -1;
   private int colorAttachment = -1;
   private int depthStencilAttachment = -1;
   private int width;
   private int height;

   public void setSize(int nWidth, int nHeight) {
      if (nWidth != 0 && nHeight != 0) {
         if (nWidth != this.width || nHeight != this.height) {
            this.width = nWidth;
            this.height = nHeight;
            if (this.fbo != -1) {
               GlStateManager._glDeleteFramebuffers(this.fbo);
               this.fbo = -1;
            }

            if (this.colorAttachment != -1) {
               TextureUtil.releaseTextureId(this.colorAttachment);
               this.colorAttachment = -1;
            }

            if (this.depthStencilAttachment != -1) {
               TextureUtil.releaseTextureId(this.depthStencilAttachment);
               this.depthStencilAttachment = -1;
            }

            this.fbo = GlStateManager.glGenFramebuffers();
            this.colorAttachment = TextureUtil.generateTextureId();
            this.depthStencilAttachment = TextureUtil.generateTextureId();
            GlStateManager._bindTexture(this.depthStencilAttachment);
            GlStateManager._texImage2D(3553, 0, 35056, this.width, this.height, 0, 34041, 34042, null);
            GlStateManager._bindTexture(this.colorAttachment);
            GlStateManager._texImage2D(3553, 0, 32856, this.width, this.height, 0, 6408, 5121, null);
            GlStateManager._glBindFramebuffer(36160, this.fbo);
            GlStateManager._bindTexture(this.colorAttachment);
            GlStateManager._texParameter(3553, 10241, 9729);
            GlStateManager._texParameter(3553, 10240, 9729);
            GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, this.colorAttachment, 0);
            GlStateManager._bindTexture(this.depthStencilAttachment);
            GlStateManager._texParameter(3553, 10241, 9729);
            GlStateManager._texParameter(3553, 10240, 9729);
            GlStateManager._glFramebufferTexture2D(36160, 33306, 3553, this.depthStencilAttachment, 0);
         }
      }
   }

   public int getFbo() {
      return this.fbo;
   }

   public void drawToScreen(int viewWidth, int viewHeight) {
      RenderSystem.assertOnRenderThread();
      GlStateManager._colorMask(true, true, true, true);
      GlStateManager._disableDepthTest();
      GlStateManager._depthMask(false);
      GlStateManager._viewport(0, 0, viewWidth, viewHeight);
   }
}
