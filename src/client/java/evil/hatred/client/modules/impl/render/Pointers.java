package evil.hatred.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.render.Render2DEvent;
import evil.hatred.api.event.events.render.Render3DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ColorSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.client.modules.impl.other.FakePlayer;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.FishEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

@ModuleRegister(name = "Pointers", category = Category.RENDER, description = "Указывает лучами направление к игрокам")
public final class Pointers extends Module {
    private static final Pointers INSTANCE = new Pointers();
    private static final Identifier POINTER = Identifier.of("hatred", "pictures/pointer.png");
    private static final int POINTER_TEXTURE_WIDTH = 628;
    private static final int POINTER_TEXTURE_HEIGHT = 640;

    private final MultiBooleanSetting visuals = new MultiBooleanSetting("Visuals").value(
            new BooleanSetting("Tracer").value(true),
            new BooleanSetting("Arrow").value(true)
    );
    private final MultiBooleanSetting targets = new MultiBooleanSetting("Targets").value(
            new BooleanSetting("Players").value(true),
            new BooleanSetting("Mobs").value(false),
            new BooleanSetting("Animals").value(false),
            new BooleanSetting("Naked").value(true)
    );
    private final SliderSetting arrowSize = new SliderSetting("Arrow Size").value(7.0f).range(5.0f, 15.0f).step(1.0f);
    private final SliderSetting centerOffset = new SliderSetting("Center Offset").value(30.0f).range(20.0f, 50.0f).step(1.0f);
    private final ColorSetting playersColor = new ColorSetting("Players Color")
            .value(new Color(255, 255, 255, 216))
            .setVisible(() -> targets.isEnabled("Players"));
    private final ColorSetting mobsColor = new ColorSetting("Mobs Color")
            .value(new Color(255, 85, 85, 216))
            .setVisible(() -> targets.isEnabled("Mobs"));
    private final ColorSetting animalsColor = new ColorSetting("Animals Color")
            .value(new Color(255, 165, 0, 216))
            .setVisible(() -> targets.isEnabled("Animals"));
    private final ColorSetting nakedColor = new ColorSetting("Naked Color")
            .value(new Color(85, 215, 255, 216))
            .setVisible(() -> targets.isEnabled("Naked"));

    private float smoothedYaw;

    private Pointers() {
        addSettings(visuals, targets, arrowSize, centerOffset, playersColor, mobsColor, animalsColor, nakedColor);
    }

    @Override
    public void onEvent() {
        EventListener render3D = Render3DEvent.getInstance().subscribe(new Listener<>(this::onRender3D));
        EventListener render2D = Render2DEvent.INSTANCE.subscribe(new Listener<>(this::onRender2D));
        addEvents(render3D, render2D);
    }

    private void onRender3D(Render3DEvent.Data event) {
        if (!visuals.isEnabled("Tracer") || mc.world == null || mc.player == null) {
            return;
        }

        Camera camera = mc.getEntityRenderDispatcher().camera;
        Vec3d cameraPos = camera.getPos();
        Vec3d start = new Vec3d(0.0, 0.0, 27.0)
                .rotateX((float) -Math.toRadians(camera.getPitch()))
                .rotateY((float) -Math.toRadians(camera.getYaw()))
                .add(cameraPos);
        Matrix4f matrix = event.matrixStack().peek().getPositionMatrix();
        BufferBuilder buffer = null;

        float tickDelta = event.partialTicks();
        for (Entity target : mc.world.getEntities()) {
            if (!isValidTarget(target)) {
                continue;
            }

            if (buffer == null) {
                buffer = createLineBuffer();
            }

            Vec3d pos = interpolatedPos(target, tickDelta).add(0.0, target.getHeight() / 2.0f, 0.0);
            int color = color(target);
            buffer.vertex(matrix,
                    (float) (start.x - cameraPos.x),
                    (float) (start.y - cameraPos.y),
                    (float) (start.z - cameraPos.z)
            ).color(color);
            buffer.vertex(matrix,
                    (float) (pos.x - cameraPos.x),
                    (float) (pos.y - cameraPos.y),
                    (float) (pos.z - cameraPos.z)
            ).color(color);
        }

        if (buffer != null) {
            BufferRenderer.drawWithGlobalProgram(buffer.end());
            RenderSystem.enableDepthTest();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }

    private void onRender2D(Render2DEvent.Data event) {
        if (!visuals.isEnabled("Arrow") || mc.world == null || mc.player == null) {
            return;
        }

        float cameraYaw = mc.gameRenderer.getCamera().getYaw();
        smoothedYaw += MathHelper.wrapDegrees(cameraYaw - smoothedYaw) * 0.5f;
        Vec3d eye = interpolatedPos(mc.player, event.partialTick());

        for (Entity target : mc.world.getEntities()) {
            if (!isValidTarget(target)) {
                continue;
            }

            Vec3d pos = interpolatedPos(target, event.partialTick());
            float angle = MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(eye.x - pos.x, pos.z - eye.z)) - smoothedYaw);
            drawArrow(event.graphics(), angle, color(target));
        }
    }

    private boolean isValidTarget(Entity target) {
        if (!(target instanceof LivingEntity living) || target == mc.player || !living.isAlive() || target.isRemoved()) {
            return false;
        }
        if (target instanceof ClientPlayerEntity || FakePlayer.getInstance().isFakePlayer(target)) {
            return false;
        }

        if (target instanceof PlayerEntity player) {
            if (mc.getNetworkHandler() == null || mc.getNetworkHandler().getPlayerListEntry(player.getUuid()) == null) {
                return false;
            }

            boolean naked = player.getArmor() == 0;
            return naked ? targets.isEnabled("Naked") : targets.isEnabled("Players");
        }

        if (target instanceof PassiveEntity || target instanceof FishEntity) {
            return targets.isEnabled("Animals");
        }

        if (target instanceof HostileEntity || target instanceof AmbientEntity || target instanceof MobEntity) {
            return targets.isEnabled("Mobs");
        }

        return false;
    }

    private Vec3d interpolatedPos(Entity entity, float tickDelta) {
        return new Vec3d(
                MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX()),
                MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY()),
                MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ())
        );
    }

    private void drawArrow(DrawContext context, float angle, int color) {
        float radians = (float) Math.toRadians(angle);
        float size = arrowSize.getValue();
        float x = mc.getWindow().getScaledWidth() / 2.0f + MathHelper.sin(radians) * centerOffset.getValue();
        float y = mc.getWindow().getScaledHeight() / 2.0f - MathHelper.cos(radians) * centerOffset.getValue();
        MatrixStack matrices = context.getMatrices();

        matrices.push();
        matrices.translate(x, y, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angle));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(
                ((color >> 16) & 0xFF) / 255.0f,
                ((color >> 8) & 0xFF) / 255.0f,
                (color & 0xFF) / 255.0f,
                ((color >> 24) & 0xFF) / 255.0f
        );
        context.drawTexture(
                RenderLayer::getGuiTextured,
                POINTER,
                Math.round(-size / 2.0f),
                Math.round(-size / 2.0f),
                0.0f,
                0.0f,
                Math.round(size),
                Math.round(size),
                POINTER_TEXTURE_WIDTH,
                POINTER_TEXTURE_HEIGHT,
                POINTER_TEXTURE_WIDTH,
                POINTER_TEXTURE_HEIGHT
        );
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        matrices.pop();
    }

    private BufferBuilder createLineBuffer() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        return Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
    }

    private int color(Entity target) {
        if (target instanceof PlayerEntity player) {
            return pack(player.getArmor() == 0 ? nakedColor.getValue() : playersColor.getValue());
        }
        if (target instanceof PassiveEntity || target instanceof FishEntity) {
            return pack(animalsColor.getValue());
        }
        return pack(mobsColor.getValue());
    }

    private static int pack(Color color) {
        return color.getAlpha() << 24 | color.getRed() << 16 | color.getGreen() << 8 | color.getBlue();
    }

    public static Pointers getInstance() {
        return INSTANCE;
    }
}
