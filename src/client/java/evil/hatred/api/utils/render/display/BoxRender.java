/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.gl.ShaderProgramKey
 *  net.minecraft.client.gl.ShaderProgramKeys
 *  net.minecraft.client.render.BufferBuilder
 *  net.minecraft.client.render.BufferRenderer
 *  net.minecraft.client.render.BuiltBuffer
 *  net.minecraft.client.render.Camera
 *  net.minecraft.client.render.Frustum
 *  net.minecraft.client.render.Tessellator
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.render.VertexFormat$DrawMode
 *  net.minecraft.client.render.VertexFormats
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.util.math.MatrixStack$Entry
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.util.math.RotationAxis
 *  net.minecraft.util.math.Vec3d
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package evil.hatred.api.utils.render.display;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.system.interfaces.QuickImports;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class BoxRender
implements QuickImports {
    private final List<OutlinedBox> outlinedBoxes = new ArrayList<OutlinedBox>();
    private final List<FilledBox> filledBoxes = new ArrayList<FilledBox>();
    private final List<StripedBox> stripedBoxes = new ArrayList<StripedBox>();

    public void setup3DRender(MatrixStack matrixStack) {
        Camera camera = BoxRender.mc.gameRenderer.getCamera();
        Vec3d cameraPos = camera.getPos();
        Frustum frustum = new Frustum(matrixStack.peek().getPositionMatrix(), RenderSystem.getProjectionMatrix());
        frustum.setPosition(cameraPos.x, cameraPos.y, cameraPos.z);
        this.renderFilledBoxes(this.filledBoxes, frustum);
        this.renderStripedBoxes(this.stripedBoxes, frustum);
        this.renderOutlinedBoxes(this.outlinedBoxes, frustum);
        this.filledBoxes.clear();
        this.stripedBoxes.clear();
        this.outlinedBoxes.clear();
    }

    private void renderFilledBoxes(List<FilledBox> boxes, Frustum frustum) {
        this.renderFilled(boxes, frustum);
    }

    private void renderStripedBoxes(List<StripedBox> boxes, Frustum frustum) {
        if (boxes.isEmpty()) {
            return;
        }
        for (StripedBox action : boxes) {
            Box box = new Box(action.pos, action.pos.add(action.params));
            if (!frustum.isVisible(box)) continue;
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);
            RenderSystem.disableCull();
            RenderSystem.disableDepthTest();
            RenderSystem.setShader((ShaderProgramKey)ShaderProgramKeys.RENDERTYPE_LINES);
            RenderSystem.lineWidth((float)action.lineWidth);
            this.renderDashedOutlinedBox(action.pos, action.params, this.matrixFrom(action.pos.x, action.pos.y, action.pos.z), buffer, action.color, action.gapDistance);
            BufferRenderer.drawWithGlobalProgram((BuiltBuffer)buffer.end());
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        }
    }

    private void renderOutlinedBoxes(List<OutlinedBox> boxes, Frustum frustum) {
        this.renderOutlined(boxes, frustum);
    }

    private void renderFilled(List<FilledBox> boxes, Frustum frustum) {
        if (boxes.isEmpty()) {
            return;
        }
        for (FilledBox action : boxes) {
            Box box = new Box(action.pos, action.pos.add(action.params));
            if (!frustum.isVisible(box)) continue;
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            RenderSystem.disableCull();
            RenderSystem.disableDepthTest();
            RenderSystem.setShader((ShaderProgramKey)ShaderProgramKeys.POSITION_COLOR);
            this.renderFilledBox(action.pos, action.params, this.matrixFrom(action.pos.x, action.pos.y, action.pos.z), buffer, action.color);
            BufferRenderer.drawWithGlobalProgram((BuiltBuffer)buffer.end());
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        }
    }

    private void renderOutlined(List<OutlinedBox> boxes, Frustum frustum) {
        if (boxes.isEmpty()) {
            return;
        }
        for (OutlinedBox action : boxes) {
            Box box = new Box(action.pos, action.pos.add(action.params));
            if (!frustum.isVisible(box)) continue;
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);
            RenderSystem.disableCull();
            RenderSystem.disableDepthTest();
            RenderSystem.setShader((ShaderProgramKey)ShaderProgramKeys.RENDERTYPE_LINES);
            RenderSystem.lineWidth((float)action.lineWidth);
            this.renderOutlinedBox(action.pos, action.params, this.matrixFrom(action.pos.x, action.pos.y, action.pos.z), buffer, action.color);
            BufferRenderer.drawWithGlobalProgram((BuiltBuffer)buffer.end());
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        }
    }

    private void renderDashedOutlinedBox(Vec3d pos, Vec3d params, MatrixStack matrices, BufferBuilder buffer, Color color, float gapDistance) {
        Vec3d camPos = BoxRender.mc.gameRenderer.getCamera().getPos();
        float x = (float)(pos.x - camPos.x);
        float y = (float)(pos.y - camPos.y);
        float z = (float)(pos.z - camPos.z);
        float w = (float)params.x;
        float h = (float)params.y;
        float d = (float)params.z;
        float x1 = x - w;
        float y1 = y - h;
        float z1 = z - d;
        float x2 = x + w;
        float y2 = y + h;
        float z2 = z + d;
        float totalSegment = gapDistance + gapDistance;
        this.renderDashedLine(matrices, buffer, color, x1, y1, z1, x2, y1, z1, gapDistance, gapDistance);
        this.renderDashedLine(matrices, buffer, color, x2, y1, z1, x2, y1, z2, gapDistance, gapDistance);
        this.renderDashedLine(matrices, buffer, color, x2, y1, z2, x1, y1, z2, gapDistance, gapDistance);
        this.renderDashedLine(matrices, buffer, color, x1, y1, z2, x1, y1, z1, gapDistance, gapDistance);
        this.renderDashedLine(matrices, buffer, color, x1, y2, z1, x2, y2, z1, gapDistance, gapDistance);
        this.renderDashedLine(matrices, buffer, color, x2, y2, z1, x2, y2, z2, gapDistance, gapDistance);
        this.renderDashedLine(matrices, buffer, color, x2, y2, z2, x1, y2, z2, gapDistance, gapDistance);
        this.renderDashedLine(matrices, buffer, color, x1, y2, z2, x1, y2, z1, gapDistance, gapDistance);
        this.renderDashedLine(matrices, buffer, color, x1, y1, z1, x1, y2, z1, gapDistance, gapDistance);
        this.renderDashedLine(matrices, buffer, color, x2, y1, z1, x2, y2, z1, gapDistance, gapDistance);
        this.renderDashedLine(matrices, buffer, color, x1, y1, z2, x1, y2, z2, gapDistance, gapDistance);
        this.renderDashedLine(matrices, buffer, color, x2, y1, z2, x2, y2, z2, gapDistance, gapDistance);
    }

    private void renderDashedLine(MatrixStack matrices, BufferBuilder buffer, Color color, float x1, float y1, float z1, float x2, float y2, float z2, float dashLength, float gapDistance) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        float totalLength = MathHelper.sqrt((float)(dx * dx + dy * dy + dz * dz));
        if (MathHelper.approximatelyEquals((float)totalLength, (float)0.0f)) {
            return;
        }
        float t = 0.0f;
        while (t < 1.0f) {
            float tDashStart = t;
            float tDashEnd = Math.min(t + dashLength / totalLength, 1.0f);
            if (tDashEnd > tDashStart) {
                float dashX1 = x1 + dx * tDashStart;
                float dashY1 = y1 + dy * tDashStart;
                float dashZ1 = z1 + dz * tDashStart;
                float dashX2 = x1 + dx * tDashEnd;
                float dashY2 = y1 + dy * tDashEnd;
                float dashZ2 = z1 + dz * tDashEnd;
                this.vertexLine(matrices, (VertexConsumer)buffer, dashX1, dashY1, dashZ1, dashX2, dashY2, dashZ2, color);
            }
            t = tDashEnd;
            t = Math.min(t + gapDistance / totalLength, 1.0f);
        }
    }

    private void renderFilledBox(Vec3d pos, Vec3d params, MatrixStack matrices, BufferBuilder buffer, Color color) {
        Vec3d camPos = BoxRender.mc.gameRenderer.getCamera().getPos();
        float x = (float)(pos.x - camPos.x);
        float y = (float)(pos.y - camPos.y);
        float z = (float)(pos.z - camPos.z);
        float w = (float)params.x;
        float h = (float)params.y;
        float d = (float)params.z;
        float x1 = x - w;
        float y1 = y - h;
        float z1 = z - d;
        float x2 = x + w;
        float y2 = y + h;
        float z2 = z + d;
        this.vertexQuad(matrices, buffer, x1, y1, z1, x2, y1, z1, x2, y2, z1, x1, y2, z1, color);
        this.vertexQuad(matrices, buffer, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, color);
        this.vertexQuad(matrices, buffer, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, color);
        this.vertexQuad(matrices, buffer, x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1, color);
        this.vertexQuad(matrices, buffer, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1, color);
        this.vertexQuad(matrices, buffer, x1, y1, z2, x1, y2, z2, x2, y2, z2, x2, y1, z2, color);
    }

    private void renderOutlinedBox(Vec3d pos, Vec3d params, MatrixStack matrices, BufferBuilder buffer, Color color) {
        Vec3d camPos = BoxRender.mc.gameRenderer.getCamera().getPos();
        float x = (float)(pos.x - camPos.x);
        float y = (float)(pos.y - camPos.y);
        float z = (float)(pos.z - camPos.z);
        float w = (float)params.x;
        float h = (float)params.y;
        float d = (float)params.z;
        float x1 = x - w;
        float y1 = y - h;
        float z1 = z - d;
        float x2 = x + w;
        float y2 = y + h;
        float z2 = z + d;
        this.vertexLine(matrices, (VertexConsumer)buffer, x1, y1, z1, x2, y1, z1, color);
        this.vertexLine(matrices, (VertexConsumer)buffer, x2, y1, z1, x2, y1, z2, color);
        this.vertexLine(matrices, (VertexConsumer)buffer, x2, y1, z2, x1, y1, z2, color);
        this.vertexLine(matrices, (VertexConsumer)buffer, x1, y1, z2, x1, y1, z1, color);
        this.vertexLine(matrices, (VertexConsumer)buffer, x1, y2, z1, x2, y2, z1, color);
        this.vertexLine(matrices, (VertexConsumer)buffer, x2, y2, z1, x2, y2, z2, color);
        this.vertexLine(matrices, (VertexConsumer)buffer, x2, y2, z2, x1, y2, z2, color);
        this.vertexLine(matrices, (VertexConsumer)buffer, x1, y2, z2, x1, y2, z1, color);
        this.vertexLine(matrices, (VertexConsumer)buffer, x1, y1, z1, x1, y2, z1, color);
        this.vertexLine(matrices, (VertexConsumer)buffer, x2, y1, z1, x2, y2, z1, color);
        this.vertexLine(matrices, (VertexConsumer)buffer, x1, y1, z2, x1, y2, z2, color);
        this.vertexLine(matrices, (VertexConsumer)buffer, x2, y1, z2, x2, y2, z2, color);
    }

    private void vertexLine(MatrixStack matrices, VertexConsumer buffer, float x1, float y1, float z1, float x2, float y2, float z2, Color lineColor) {
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f model = entry.getPositionMatrix();
        Vector3f normalVec = this.getNormalVec(x1, y1, z1, x2, y2, z2);
        buffer.vertex(model, x1, y1, z1).color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), lineColor.getAlpha()).normal(entry, normalVec.x, normalVec.y, normalVec.z);
        buffer.vertex(model, x2, y2, z2).color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), lineColor.getAlpha()).normal(entry, normalVec.x, normalVec.y, normalVec.z);
    }

    private Vector3f getNormalVec(float x1, float y1, float z1, float x2, float y2, float z2) {
        float xNormal = x2 - x1;
        float yNormal = y2 - y1;
        float zNormal = z2 - z1;
        float normalSqrt = MathHelper.sqrt((float)(xNormal * xNormal + yNormal * yNormal + zNormal * zNormal));
        return new Vector3f(xNormal / normalSqrt, yNormal / normalSqrt, zNormal / normalSqrt);
    }

    private MatrixStack matrixFrom(double x, double y, double z) {
        MatrixStack matrices = new MatrixStack();
        Camera camera = BoxRender.mc.gameRenderer.getCamera();
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0f));
        matrices.translate(x - camera.getPos().x, y - camera.getPos().y, z - camera.getPos().z);
        return matrices;
    }

    private void vertexQuad(MatrixStack matrices, BufferBuilder buffer, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, Color color) {
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f model = entry.getPositionMatrix();
        Vector3f normal = new Vector3f(0.0f, 0.0f, 1.0f);
        buffer.vertex(model, x1, y1, z1).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).normal(entry, normal.x, normal.y, normal.z);
        buffer.vertex(model, x2, y2, z2).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).normal(entry, normal.x, normal.y, normal.z);
        buffer.vertex(model, x3, y3, z3).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).normal(entry, normal.x, normal.y, normal.z);
        buffer.vertex(model, x4, y4, z4).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).normal(entry, normal.x, normal.y, normal.z);
    }

    public void drawBox(float x1, float y1, float z1, float x2, float y2, float z2, float lineWidth, Color color, Render renderMode, float gapDistance) {
        Vec3d pos = new Vec3d((double)x1, (double)y1, (double)z1);
        Vec3d params = new Vec3d((double)(x2 - x1), (double)(y2 - y1), (double)(z2 - z1));
        switch (renderMode.ordinal()) {
            case 0: {
                this.filledBoxes.add(new FilledBox(pos, params, color));
                break;
            }
            case 1: {
                this.outlinedBoxes.add(new OutlinedBox(pos, params, lineWidth, color));
                break;
            }
            case 2: {
                this.stripedBoxes.add(new StripedBox(pos, params, lineWidth, color, gapDistance));
            }
        }
    }

    public record StripedBox(Vec3d pos, Vec3d params, float lineWidth, Color color, float gapDistance) {
    }

    public record FilledBox(Vec3d pos, Vec3d params, Color color) {
    }

    public record OutlinedBox(Vec3d pos, Vec3d params, float lineWidth, Color color) {
    }

    public static enum Render {
        FILL,
        OUTLINE,
        STRIPED;

    }
}

