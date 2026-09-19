package moonward.free.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import lombok.Generated;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.util.Identifier;

public final class RenderUtil04 {
   public static void render01(Identifier texture) {
      RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
      RenderSystem.setShaderTexture(0, texture);
      RenderSystem.enableBlend();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.blendFuncSeparate(770, 1, 1, 0);
   }

   public static void render02() {
      RenderSystem.depthMask(true);
      RenderSystem.enableDepthTest();
      RenderSystem.enableCull();
      RenderSystem.disableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShaderTexture(0, 0);
   }

   @Generated
   public RenderUtil04() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
