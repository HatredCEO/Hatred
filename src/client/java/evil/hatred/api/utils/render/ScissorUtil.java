/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.PoseStack
 *  lombok.Generated
 */
package evil.hatred.api.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.system.interfaces.QuickImports;
import net.minecraft.client.util.math.MatrixStack;

public final class ScissorUtil
implements QuickImports {
    public static void start(MatrixStack matrixStack, float x, float y, float width, float height) {
        float scale = (float)mc.getWindow().getScaleFactor();
        float adjustedY = (float)mc.getWindow().getScaledHeight() - y;
        float scaledX = x * scale;
        float scaledY = adjustedY * scale;
        float scaledWidth = width * scale;
        float scaledHeight = height * scale;
        matrixStack.push();
        RenderSystem.enableScissor((int)((int)scaledX), (int)((int)(scaledY - scaledHeight)), (int)((int)scaledWidth), (int)((int)scaledHeight));
    }

    public static void stop(MatrixStack matrixStack) {
        RenderSystem.disableScissor();
        matrixStack.pop();
    }
    private ScissorUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}

