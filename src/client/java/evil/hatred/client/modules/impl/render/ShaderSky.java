package evil.hatred.client.modules.impl.render;

import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.render.Render3DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.awt.Color;

@ModuleRegister(name = "Shader Sky", category = Category.RENDER,
        description = "Renders a procedural sky whose color follows the selected theme")
public final class ShaderSky extends Module {
    private static final ShaderSky INSTANCE = new ShaderSky();
    private static final ShaderProgramKey SHADER = new ShaderProgramKey(
            Identifier.of("hatred", "core/aurora_sky"), VertexFormats.POSITION_COLOR, Defines.EMPTY);
    private static final Matrix4f IDENTITY = new Matrix4f();

    private final ModeSetting style = new ModeSetting("Style").value("Aurora").values(
            "Aurora", "Nebula", "Galaxy", "Vortex", "Smoke Bubbles",
            "Chill Smoke Orb", "Smoke Noise", "Water Caustics", "Worley Water", "Perlin Water");
    private final SliderSetting intensity = new SliderSetting("Intensity").value(0.85F).range(0.1F, 1.5F).step(0.05F);
    private final SliderSetting speed = new SliderSetting("Speed").value(0.55F).range(0.0F, 2.0F).step(0.05F);
    private final SliderSetting scale = new SliderSetting("Scale").value(1.0F).range(0.5F, 2.0F).step(0.05F);
    private final SliderSetting height = new SliderSetting("Height").value(0.34F).range(0.15F, 0.65F).step(0.01F);
    private final SliderSetting curtainWidth = new SliderSetting("Curtain Width").value(1.0F).range(0.5F, 2.0F).step(0.05F);
    private final SliderSetting curtainCount = new SliderSetting("Curtain Count").value(4.0F).range(1.0F, 6.0F).step(1.0F);
    private final BooleanSetting stars = new BooleanSetting("Stars").value(true);
    private final SliderSetting skyTint = new SliderSetting("Sky Tint").value(0.62F).range(0.0F, 1.0F).step(0.05F);
    private final SliderSetting opacity = new SliderSetting("Opacity").value(0.88F).range(0.2F, 1.0F).step(0.05F);
    private long animationStart;

    private ShaderSky() {
        addSettings(style, intensity, speed, scale, height, curtainWidth, curtainCount, stars, skyTint, opacity);
    }

    @Override
    public void onEvent() {
        EventListener listener = Render3DEvent.getInstance().subscribe(new Listener<>(event -> render()));
        addEvents(listener);
    }

    @Override
    public void onEnable() {
        animationStart = System.nanoTime();
    }

    private void render() {
        if (!isEnabled() || mc.world == null || mc.player == null) return;

        ShaderProgram shader = RenderSystem.setShader(SHADER);
        if (shader == null) return;

        Camera camera = mc.gameRenderer.getCamera();
        Matrix4f projection = RenderSystem.getProjectionMatrix();
        Vector3f forward = new Vector3f(camera.getHorizontalPlane()).normalize();
        Vector3f up = new Vector3f(camera.getVerticalPlane()).normalize();
        Vector3f right = new Vector3f(camera.getDiagonalPlane()).negate().normalize();
        Color accent = Themes.getAccentColor(255);
        Ambience ambience = Ambience.getInstance();
        float[] ambienceColor = ambience.fogColorComponents();

        set(shader, "Time", (float) (((System.nanoTime() - animationStart) / 1_000_000_000.0) % 4096.0));
        set2(shader, "ProjectionScale", projection.m00(), projection.m11());
        set3(shader, "CameraForward", forward.x, forward.y, forward.z);
        set3(shader, "CameraRight", right.x, right.y, right.z);
        set3(shader, "CameraUp", up.x, up.y, up.z);
        set(shader, "FarDepth", 1.0F);
        set(shader, "Intensity", intensity.getValue());
        set(shader, "Speed", speed.getValue());
        set(shader, "Scale", scale.getValue());
        set(shader, "AuroraHeight", height.getValue());
        set(shader, "CurtainWidth", curtainWidth.getValue());
        set(shader, "CurtainCount", curtainCount.getValue());
        set(shader, "StarStrength", stars.getValue() ? 1.0F : 0.0F);
        set(shader, "SkyTint", skyTint.getValue());
        set(shader, "Opacity", opacity.getValue());
        set(shader, "Style", (float) styleIndex());
        set3(shader, "ThemeColor", accent.getRed() / 255.0F, accent.getGreen() / 255.0F, accent.getBlue() / 255.0F);
        set3(shader, "AmbienceColor", ambienceColor[0], ambienceColor[1], ambienceColor[2]);
        set(shader, "AmbienceStrength", ambience.shaderSkyFogMix());

        RenderSystem.backupProjectionMatrix();
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix().identity();
        try {
            RenderSystem.setProjectionMatrix(IDENTITY, ProjectionType.ORTHOGRAPHIC);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_EQUAL);
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();

            BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            builder.vertex(-1.0F, -1.0F, 1.0F).color(0xFFFFFFFF);
            builder.vertex(1.0F, -1.0F, 1.0F).color(0xFFFFFFFF);
            builder.vertex(1.0F, 1.0F, 1.0F).color(0xFFFFFFFF);
            builder.vertex(-1.0F, 1.0F, 1.0F).color(0xFFFFFFFF);
            BufferRenderer.drawWithGlobalProgram(builder.end());
        } finally {
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            modelView.popMatrix();
            RenderSystem.restoreProjectionMatrix();
            RenderSystem.setShaderColor(1, 1, 1, 1);
        }
    }

    private int styleIndex() {
        String[] values = {"Aurora", "Nebula", "Galaxy", "Vortex", "Smoke Bubbles", "Chill Smoke Orb", "Smoke Noise", "Water Caustics", "Worley Water", "Perlin Water"};
        for (int i = 0; i < values.length; i++) if (style.is(values[i])) return i;
        return 0;
    }

    private static void set(ShaderProgram shader, String name, float value) {
        if (shader.getUniform(name) != null) shader.getUniform(name).set(value);
    }

    private static void set2(ShaderProgram shader, String name, float x, float y) {
        if (shader.getUniform(name) != null) shader.getUniform(name).set(x, y);
    }

    private static void set3(ShaderProgram shader, String name, float x, float y, float z) {
        if (shader.getUniform(name) != null) shader.getUniform(name).set(x, y, z);
    }

    public static ShaderSky getInstance() {
        return INSTANCE;
    }
}
