package evil.hatred.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

public final class CompanionModel {
    // Textures - Cartman
    public static final Identifier CARTMAN_BODY_TEXTURE = Identifier.of("hatred", "textures/cartman/cartman_body.png");
    public static final Identifier CARTMAN_CHIN_TEXTURE = Identifier.of("hatred", "textures/cartman/cartman_chin.png");
    public static final Identifier CARTMAN_EYES_OPEN = Identifier.of("hatred", "textures/cartman/cartman_eyes_1.png");
    public static final Identifier CARTMAN_EYES_CLOSED = Identifier.of("hatred", "textures/cartman/cartman_eyes_2.png");
    public static final Identifier CARTMAN_MOUTH_DEFAULT = Identifier.of("hatred", "textures/cartman/cartman_mouth_1.png");

    // Textures - Kyle
    public static final Identifier KYLE_BODY_TEXTURE = Identifier.of("hatred", "textures/kyle/kyle_body.png");
    public static final Identifier KYLE_EYES_OPEN = Identifier.of("hatred", "textures/kyle/kyle_eyes_1.png");
    public static final Identifier KYLE_EYES_CLOSED = Identifier.of("hatred", "textures/kyle/kyle_eyes_2.png");
    public static final Identifier KYLE_MOUTH_DEFAULT = Identifier.of("hatred", "textures/kyle/kyle_mouth_1.png");

    // Textures - Kenny
    public static final Identifier KENNY_BODY_TEXTURE = Identifier.of("hatred", "textures/kenny/kenny_body.png");
    public static final Identifier KENNY_EYES_OPEN = Identifier.of("hatred", "textures/kenny/kenny_eyes_1.png");
    public static final Identifier KENNY_EYES_CLOSED = Identifier.of("hatred", "textures/kenny/kenny_eyes_2.png");

    // Textures - Stan
    public static final Identifier STAN_BODY_TEXTURE = Identifier.of("hatred", "textures/stan/stan_body.png");
    public static final Identifier STAN_EYES_OPEN = Identifier.of("hatred", "textures/stan/stan_eyes_1.png");
    public static final Identifier STAN_EYES_CLOSED = Identifier.of("hatred", "textures/stan/stan_eyes_2.png");
    public static final Identifier STAN_MOUTH_DEFAULT = Identifier.of("hatred", "textures/stan/stan_mouth_1.png");

    // Meshes - Cartman
    public static final float[] CARTMAN_BODY_VERTICES = loadMesh("assets/hatred/models/cartman/body.bin");
    public static final float[] CARTMAN_CHIN_VERTICES = loadMesh("assets/hatred/models/cartman/chin.bin");
    public static final float[] CARTMAN_EYES_VERTICES = loadMesh("assets/hatred/models/cartman/eyes.bin");
    public static final float[] CARTMAN_MOUTH_VERTICES = loadMesh("assets/hatred/models/cartman/mouth.bin");

    // Meshes - Kyle
    public static final float[] KYLE_BODY_VERTICES = loadMesh("assets/hatred/models/kyle/body.bin");
    public static final float[] KYLE_EYES_VERTICES = loadMesh("assets/hatred/models/kyle/eyes.bin");
    public static final float[] KYLE_MOUTH_VERTICES = loadMesh("assets/hatred/models/kyle/mouth.bin");

    // Meshes - Kenny
    public static final float[] KENNY_BODY_VERTICES = loadMesh("assets/hatred/models/kenny/body.bin");
    public static final float[] KENNY_EYES_VERTICES = loadMesh("assets/hatred/models/kenny/eyes.bin");

    // Meshes - Stan
    public static final float[] STAN_BODY_VERTICES = loadMesh("assets/hatred/models/stan/body.bin");
    public static final float[] STAN_EYES_VERTICES = loadMesh("assets/hatred/models/stan/eyes.bin");
    public static final float[] STAN_MOUTH_VERTICES = loadMesh("assets/hatred/models/stan/mouth.bin");

    private static float[] loadMesh(String resourcePath) {
        try (InputStream is = CompanionModel.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is != null) {
                byte[] bytes = is.readAllBytes();
                ByteBuffer bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
                FloatBuffer fb = bb.asFloatBuffer();
                float[] floats = new float[fb.remaining()];
                fb.get(floats);
                return floats;
            }
        } catch (Exception ignored) {}

        try (InputStream is = CompanionModel.class.getResourceAsStream("/" + resourcePath)) {
            if (is != null) {
                byte[] bytes = is.readAllBytes();
                ByteBuffer bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
                FloatBuffer fb = bb.asFloatBuffer();
                float[] floats = new float[fb.remaining()];
                fb.get(floats);
                return floats;
            }
        } catch (Exception ignored) {}

        return new float[0];
    }

    public static void render(String character, Matrix4f mat, Identifier eyesTexture, Identifier mouthTexture,
                              float walkPhase, float walkAmount) {
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableCull();

        switch (character) {
            case "Kyle" -> {
                renderMesh(mat, KYLE_BODY_TEXTURE, KYLE_BODY_VERTICES, true,
                        10.8F, 11.2F, 24.0F, 0.0F, 13.0F, 26.5F, 5.5F, 1.5F,
                        -0.785F, 0.10F,
                        13.0F, 12.0F, 4.6F, walkPhase, walkAmount);
                renderMesh(mat, eyesTexture != null ? eyesTexture : KYLE_EYES_OPEN, KYLE_EYES_VERTICES, false,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, walkPhase, walkAmount);
                renderMesh(mat, mouthTexture != null ? mouthTexture : KYLE_MOUTH_DEFAULT, KYLE_MOUTH_VERTICES, false,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, walkPhase, walkAmount);
            }
            case "Kenny" -> {
                renderMesh(mat, KENNY_BODY_TEXTURE, KENNY_BODY_VERTICES, true,
                        10.8F, 11.2F, 24.0F, 0.0F, 13.0F, 26.5F, 5.5F, 1.5F,
                        -0.785F, 0.10F,
                        13.0F, 12.0F, 4.6F, walkPhase, walkAmount);
                renderMesh(mat, eyesTexture != null ? eyesTexture : KENNY_EYES_OPEN, KENNY_EYES_VERTICES, false,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, walkPhase, walkAmount);
            }
            case "Stan" -> {
                renderMesh(mat, STAN_BODY_TEXTURE, STAN_BODY_VERTICES, true,
                        10.8F, 11.2F, 24.0F, 0.0F, 13.0F, 26.5F, 5.5F, 1.5F,
                        -0.785F, 0.10F,
                        13.0F, 12.0F, 4.6F, walkPhase, walkAmount);
                renderMesh(mat, eyesTexture != null ? eyesTexture : STAN_EYES_OPEN, STAN_EYES_VERTICES, false,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, walkPhase, walkAmount);
                renderMesh(mat, mouthTexture != null ? mouthTexture : STAN_MOUTH_DEFAULT, STAN_MOUTH_VERTICES, false,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, walkPhase, walkAmount);
            }
            default -> { // Cartman
                renderMesh(mat, CARTMAN_BODY_TEXTURE, CARTMAN_BODY_VERTICES, true,
                        17.5F, 18.0F, 26.5F, -0.5F, 18.0F, 34.0F, 99.0F, 7.5F,
                        -0.9425F, 0.279F,
                        10.5F, 9.5F, 4.4F, walkPhase, walkAmount);
                renderMesh(mat, CARTMAN_CHIN_TEXTURE, CARTMAN_CHIN_VERTICES, false,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, walkPhase, walkAmount);
                renderMesh(mat, eyesTexture != null ? eyesTexture : CARTMAN_EYES_OPEN, CARTMAN_EYES_VERTICES, false,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, walkPhase, walkAmount);
                renderMesh(mat, mouthTexture != null ? mouthTexture : CARTMAN_MOUTH_DEFAULT, CARTMAN_MOUTH_VERTICES, false,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, walkPhase, walkAmount);
            }
        }
    }

    private static void renderMesh(Matrix4f mat, Identifier texture, float[] data, boolean animateBody,
                                   float armThresholdX, float armPivotX, float armPivotY, float armPivotZ,
                                   float armYMin, float armYMax, float armMaxAbsZ, float blendWidth,
                                   float baseDroop, float baseFwd,
                                   float footMaxY, float hipY, float footStride,
                                   float walkPhase, float walkAmount) {
        if (data == null || data.length == 0) return;
        RenderSystem.setShaderTexture(0, texture);
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_TEXTURE_COLOR);
        for (int i = 0; i < data.length; i += 5) {
            float x = data[i];
            float y = data[i + 1];
            float z = data[i + 2];
            float u = data[i + 3];
            float v = data[i + 4];

            if (animateBody) {
                float sourceX = x;
                float sourceY = y;
                float sourceZ = z;
                float side = Math.signum(sourceX);

                // 1. Arms: Rotate down naturally along torso + dynamic walk swing
                if (side != 0.0F && Math.abs(sourceX) >= armThresholdX && sourceY >= armYMin && sourceY <= armYMax
                        && Math.abs(sourceZ) <= armMaxAbsZ) {
                    float weight = Math.min(1.0F, Math.max(0.0F, (Math.abs(sourceX) - armThresholdX) / blendWidth));
                    float pX = side * armPivotX;
                    float pY = armPivotY;
                    float pZ = armPivotZ;

                    float rx = (sourceX - pX) * side;
                    float ry = sourceY - pY;
                    float rz = sourceZ - pZ;

                    // Droop down by resting angle + walk bobbing
                    float droop = baseDroop + (float) Math.cos(walkPhase * 2.0F) * 0.045F * walkAmount;
                    // Angle forward onto hips
                    float fwd = baseFwd;
                    // Dynamic walk swing forward/backward (+/- 25 degrees)
                    float swing = (float) Math.sin(walkPhase) * side * 0.44F * walkAmount;

                    // 1) Droop around Z
                    float cosD = (float) Math.cos(droop);
                    float sinD = (float) Math.sin(droop);
                    float x1 = rx * cosD - ry * sinD;
                    float y1 = rx * sinD + ry * cosD;
                    float z1 = rz;

                    // 2) Forward angle around Y
                    float cosF = (float) Math.cos(fwd);
                    float sinF = (float) Math.sin(fwd);
                    float x2 = x1 * cosF + z1 * sinF;
                    float y2 = y1;
                    float z2 = -x1 * sinF + z1 * cosF;

                    // 3) Walk swing around X
                    float cosS = (float) Math.cos(swing);
                    float sinS = (float) Math.sin(swing);
                    float x3 = x2;
                    float y3 = y2 * cosS - z2 * sinS;
                    float z3 = y2 * sinS + z2 * cosS;

                    x = pX + (rx * (1.0F - weight) + x3 * weight) * side;
                    y = pY + (ry * (1.0F - weight) + y3 * weight);
                    z = pZ + (rz * (1.0F - weight) + z3 * weight);
                }

                // 2. Feet: Dynamic stepping forward/back, lifting, and pitching
                if (side != 0.0F && Math.abs(sourceX) >= 1.0F && sourceY < footMaxY) {
                    float footWeight = Math.min(1.0F, Math.max(0.0F, (footMaxY - sourceY) / (footMaxY - 1.0F)));
                    float step = (float) Math.sin(walkPhase) * side * walkAmount;

                    float strideZ = step * footStride * footWeight;
                    float liftY = Math.max(0.0F, step) * 2.2F * footWeight;
                    float tiltPitch = step * 0.22F * footWeight;

                    float relY = sourceY - hipY;
                    float relZ = sourceZ;

                    float cosP = (float) Math.cos(tiltPitch);
                    float sinP = (float) Math.sin(tiltPitch);
                    float newRelY = relY * cosP - relZ * sinP + liftY;
                    float newRelZ = relY * sinP + relZ * cosP + strideZ;

                    y = hipY + newRelY;
                    z = newRelZ;
                    x += side * Math.abs(step) * 0.3F * footWeight;
                }
            }
            buffer.vertex(mat, x, y, z).texture(u, v).color(255, 255, 255, 255);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }
}
