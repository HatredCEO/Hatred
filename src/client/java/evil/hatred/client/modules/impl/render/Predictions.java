package evil.hatred.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.render.Render2DEvent;
import evil.hatred.api.event.events.render.Render3DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.utils.clickgui.render.math.ProjectionUtil;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import evil.hatred.api.utils.color.ColorUtil;
import evil.hatred.api.utils.color.UIColors;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Vector2f;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@ModuleRegister(name = "Predictions", category = Category.RENDER, description = "Прогнозирует и отображает траекторию полёта трезубца, стрел и зелий")
public final class Predictions extends Module {
    private static final Predictions INSTANCE = new Predictions();
    private static final int MAX_STEPS = 300;
    private final List<Point> points = new ArrayList<>();

    private Predictions() {
    }

    @Override
    public void onEvent() {
        EventListener render3D = Render3DEvent.getInstance().subscribe(new Listener<Render3DEvent.Data>(this::onWorldRender));
        EventListener render2D = Render2DEvent.INSTANCE.subscribe(new Listener<Render2DEvent.Data>(this::onDraw));
        this.addEvents(render3D, render2D);
    }

    private void onDraw(Render2DEvent.Data event) {
        for (Point point : this.points) {
            this.drawPoint(event.graphics(), point);
        }
    }

    private void onWorldRender(Render3DEvent.Data event) {
        if (mc.world == null || mc.player == null) {
            return;
        }

        this.points.clear();
        for (Entity entity : this.getProjectiles()) {
            Vec3d motion = entity.getVelocity();
            Vec3d pos = entity.getPos();

            for (int ticks = 0; ticks < MAX_STEPS; ticks++) {
                Vec3d previous = pos;
                pos = pos.add(motion);
                motion = this.calculateMotion(entity, previous, motion);

                HitResult result = mc.world.raycast(new RaycastContext(
                        previous,
                        pos,
                        RaycastContext.ShapeType.COLLIDER,
                        RaycastContext.FluidHandling.NONE,
                        entity
                ));
                if (result.getType() != HitResult.Type.MISS) {
                    pos = result.getPos();
                }

                this.drawPathSegment(event.matrixStack(), previous, pos, ticks);

                if (this.shouldStop(entity, previous, pos, result)) {
                    this.addPoint(entity, pos, ticks);
                    break;
                }
            }
        }
    }

    private List<Entity> getProjectiles() {
        List<Entity> entities = new ArrayList<>();
        for (Entity entity : mc.world.getEntities()) {
            if ((entity instanceof PersistentProjectileEntity || entity instanceof ThrownItemEntity || entity instanceof ItemEntity)
                    && !this.isStationary(entity)) {
                entities.add(entity);
            }
        }
        return entities;
    }

    private Vec3d calculateMotion(Entity entity, Vec3d previous, Vec3d motion) {
        boolean inWater = mc.world.getBlockState(BlockPos.ofFloored(previous)).getFluidState().isIn(FluidTags.WATER);
        float multiplier;
        if (entity instanceof TridentEntity) {
            multiplier = 0.99f;
        } else if (entity instanceof PersistentProjectileEntity) {
            multiplier = inWater ? 0.6f : 0.99f;
        } else {
            multiplier = inWater ? 0.8f : 0.99f;
        }
        return motion.multiply(multiplier).add(0.0, -entity.getFinalGravity(), 0.0);
    }

    private boolean shouldStop(Entity entity, Vec3d previous, Vec3d pos, HitResult result) {
        if (result.getType() == HitResult.Type.BLOCK || result.getType() == HitResult.Type.ENTITY) {
            return true;
        }
        if (pos.y < mc.world.getBottomY()) {
            return true;
        }

        for (Entity other : mc.world.getEntities()) {
            if (other == entity || other == mc.player || !(other instanceof LivingEntity living) || !living.isAlive()) {
                continue;
            }
            if (other.getBoundingBox().expand(0.25).intersects(previous, pos)) {
                return true;
            }
        }
        return false;
    }

    private void addPoint(Entity entity, Vec3d pos, int ticks) {
        if (entity instanceof ItemEntity item) {
            this.points.add(new Point(item.getStack(), pos, ticks));
        } else if (entity instanceof ThrownItemEntity thrown) {
            this.points.add(new Point(thrown.getStack(), pos, ticks));
        } else if (entity instanceof PersistentProjectileEntity projectile) {
            this.points.add(new Point(projectile.getItemStack(), pos, ticks));
        }
    }

    private boolean isStationary(Entity entity) {
        boolean positionUnchanged = entity.getX() == entity.prevX && entity.getY() == entity.prevY && entity.getZ() == entity.prevZ;
        boolean stoppedItem = entity instanceof ItemEntity
                && (entity.isOnGround() || this.isBoxInWater(entity));
        return positionUnchanged || stoppedItem;
    }

    private boolean isBoxInWater(Entity entity) {
        var box = entity.getBoundingBox().expand(2.0);
        int minX = MathHelper.floor(box.minX);
        int minY = MathHelper.floor(box.minY);
        int minZ = MathHelper.floor(box.minZ);
        int maxX = MathHelper.floor(box.maxX);
        int maxY = MathHelper.floor(box.maxY);
        int maxZ = MathHelper.floor(box.maxZ);

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (mc.world.getBlockState(new BlockPos(x, y, z)).isOf(Blocks.WATER)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void drawPathSegment(MatrixStack matrices, Vec3d from, Vec3d to, int index) {
        Color base = UIColors.primary();
        Color line = ColorUtil.setAlpha(base, (int)(MathHelper.clamp(index / 25.0f, 0.0f, 1.0f) * 255.0f));
        Color glow = ColorUtil.setAlpha(base, (int)(MathHelper.clamp(index / 50.0f, 0.0f, 0.3f) * 255.0f));
        this.drawLine(matrices, from, to, line, 2.0f);
        this.drawLine(matrices, from, to, glow, 4.5f);
        this.drawLine(matrices, from, to, glow, 7.0f);
    }

    private void drawPoint(DrawContext context, Point point) {
        Vector2f screen = ProjectionUtil.project(point.pos());
        if (screen.getX() == Float.MAX_VALUE || screen.getY() == Float.MAX_VALUE) {
            return;
        }

        String text = String.format(java.util.Locale.US, "%.1fs", point.ticks() * 0.05f);
        float textWidth = Fonts.SFREGULAR.get().getWidth(text, 7.0f);
        float iconScale = 0.54f;
        float iconSize = 16.0f * iconScale;
        float width = textWidth + iconSize + 18.0f;
        float height = 15.0f;
        float x = screen.getX() - width / 2.0f;
        float y = screen.getY() - height / 2.0f;
        float iconX = x + 4.0f;
        float iconY = y + (height - iconSize) / 2.0f;
        float textX = iconX + iconSize + 4.5f;

        Color accent = UIColors.primary();
        int glow = ColorUtil.setAlpha(accent, 70).getRGB();
        int left = ColorUtil.setAlpha(accent, 42).getRGB();
        int right = 0xB016171C;
        DrawUtil.drawRoundBlur(x - 1.5f, y - 1.5f, width + 3.0f, height + 3.0f, 4.5f, glow, 14.0f);
        DrawUtil.drawRound(x, y, width, height, 4.0f, left, right);
        context.getMatrices().push();
        context.getMatrices().translate(iconX, iconY, 0.0f);
        context.getMatrices().scale(iconScale, iconScale, 1.0f);
        context.drawItem(point.stack(), 0, 0);
        context.getMatrices().pop();
        DrawUtil.drawText(Fonts.SFREGULAR.get(), text, textX, y + 3.3f, 0xFFFFFFFF, 7.0f);
    }

    private void drawLine(MatrixStack matrices, Vec3d from, Vec3d to, Color color, float width) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d cameraPos = camera.getPos();
        float x1 = (float)(from.x - cameraPos.x);
        float y1 = (float)(from.y - cameraPos.y);
        float z1 = (float)(from.z - cameraPos.z);
        float x2 = (float)(to.x - cameraPos.x);
        float y2 = (float)(to.y - cameraPos.y);
        float z2 = (float)(to.z - cameraPos.z);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader((ShaderProgramKey)ShaderProgramKeys.RENDERTYPE_LINES);
        RenderSystem.lineWidth(width);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);
        this.vertexLine(matrices, buffer, x1, y1, z1, x2, y2, z2, color);
        BuiltBuffer builtBuffer = buffer.end();
        BufferRenderer.drawWithGlobalProgram(builtBuffer);

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private void vertexLine(MatrixStack matrices, VertexConsumer buffer, float x1, float y1, float z1, float x2, float y2, float z2, Color color) {
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f model = entry.getPositionMatrix();
        Vector3f normal = this.getNormal(x1, y1, z1, x2, y2, z2);
        buffer.vertex(model, x1, y1, z1).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).normal(entry, normal.x, normal.y, normal.z);
        buffer.vertex(model, x2, y2, z2).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).normal(entry, normal.x, normal.y, normal.z);
    }

    private Vector3f getNormal(float x1, float y1, float z1, float x2, float y2, float z2) {
        float x = x2 - x1;
        float y = y2 - y1;
        float z = z2 - z1;
        float length = MathHelper.sqrt(x * x + y * y + z * z);
        return length <= 1.0E-4f ? new Vector3f(0.0f, 1.0f, 0.0f) : new Vector3f(x / length, y / length, z / length);
    }

    public static Predictions getInstance() {
        return INSTANCE;
    }

    private record Point(ItemStack stack, Vec3d pos, int ticks) {
    }
}
