package org.figuramc.figura.utils.ui;

import com.mojang.blaze3d.platform.GlStateManager;

public class StencilHelper {
   public int stencilLayerID = 1;

   public void setupStencilWrite() {
      GlStateManager._stencilMask(255);
      GlStateManager._stencilOp(7680, 7680, 7681);
      GlStateManager._stencilFunc(519, this.stencilLayerID, 255);
   }

   public void setupStencilTest() {
      GlStateManager._stencilOp(7680, 7680, 7680);
      GlStateManager._stencilMask(0);
      GlStateManager._stencilFunc(514, this.stencilLayerID, 255);
   }

   public void resetStencilState() {
      GlStateManager._stencilOp(7680, 7680, 7680);
      GlStateManager._stencilMask(0);
      GlStateManager._stencilFunc(519, 0, 255);
   }
}
