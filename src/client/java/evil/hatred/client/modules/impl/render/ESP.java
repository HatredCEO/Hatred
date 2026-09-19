package evil.hatred.client.modules.impl.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.render.Render2DEvent;
import evil.hatred.api.event.events.render.Render3DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ColorSetting;
import evil.hatred.api.module.setting.ModeSetting;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Vector2f;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@ModuleRegister(name = "ESP", category = Category.RENDER, description = "Отображает боксы вокруг сущностей")
public final class ESP extends Module {
    private static final ESP INSTANCE = new ESP();
    private static final String SQUARE = "Square";
    private static final String CORNERS = "Corners";
    private static final String FILL = "Fill";
    private static final String DISABLED = "Disabled";
    private static final String CLIENT = "Client";
    private static final String STATIC = "Static";
    private static final String STANDARD = "Standard";

    private final ModeSetting visualMode = new ModeSetting("Visual Mode")
            .value(SQUARE)
            .values(SQUARE, CORNERS, FILL, DISABLED);
    private final ModeSetting colorSource = new ModeSetting("Color Source")
            .value(CLIENT)
            .values(CLIENT, STATIC);
    private final ModeSetting healthBarMode = new ModeSetting("Health Bar")
            .value(DISABLED)
            .values(DISABLED, STANDARD)
            .setVisible(() -> visualMode.is(SQUARE) || visualMode.is(CORNERS));
    private final ColorSetting color = new ColorSetting("Color")
            .value(new Color(255, 255, 255, 255))
            .setVisible(() -> colorSource.is(STATIC));

    private ESP() {
        addSettings(visualMode, colorSource, healthBarMode, color);
    }

    @Override
    public void onEvent() {
        EventListener render2D = Render2DEvent.INSTANCE.subscribe(new Listener<>(this::onRender2D));
        EventListener render3D = Render3DEvent.getInstance().subscribe(new Listener<>(this::onRender3D));
        addEvents(render2D, render3D);
    }

    private void onRender2D(Render2DEvent.Data event) {
        if (mc.world == null || mc.player == null || !(visualMode.is(SQUARE) || visualMode.is(CORNERS))) {
            return;
        }

        DrawContext context = event.graphics();
        EntityBoxBatch batch = new EntityBoxBatch();
        float tickDelta = event.partialTick();
        for (Entity entity : mc.world.getEntities()) {
            Box box = shouldRender(entity) ? entity.getBoundingBox().offset(interpolatedPos(entity, tickDelta).subtract(entity.getPos())) : null;
            Bounds bounds = box == null ? null : getBounds(box);
            if (bounds == null) {
                continue;
            }

            LivingEntity living = entity instanceof LivingEntity livingEntity ? livingEntity : null;
            boolean healthBar = !healthBarMode.is(DISABLED) && living != null;
            float percent = healthBar ? Math.min(Math.max(0.0f, living.getHealth()) / Math.max(1.0f, living.getMaxHealth()), 1.0f) : 0.0f;
            int healthColor = lerpColor(convertToARGB(255, 0, 0, 255), convertToARGB(0, 255, 0, 255), percent);
            int boxColor = colorSource.is(STATIC) ? color.getValue().getRGB() : combineColorWithAlpha(Themes.getAccentColor(255).getRGB(), 255);
            batch.add2D(context.getMatrices().peek().getPositionMatrix(), bounds.minX(), bounds.minY(), bounds.maxX(), bounds.maxY(), boxColor, visualMode.is(CORNERS), healthBar, percent, healthColor);
        }
        batch.render2D();
    }

    private void onRender3D(Render3DEvent.Data event) {
        if (mc.world == null || mc.player == null || !visualMode.is(FILL)) {
            return;
        }

        EntityBoxBatch batch = new EntityBoxBatch();
        float tickDelta = event.partialTicks();
        int boxColor = colorSource.is(STATIC) ? color.getValue().getRGB() : Themes.getAccentColor(255).getRGB();
        for (Entity entity : mc.world.getEntities()) {
            if (shouldRender(entity)) {
                Box box = entity.getBoundingBox().offset(interpolatedPos(entity, tickDelta).subtract(entity.getPos()));
                batch.add3D(event.matrixStack(), box, boxColor, 0.75f);
            }
        }
        batch.render3D();
    }

    private boolean shouldRender(Entity entity) {
        if (entity == null || entity.isRemoved()) {
            return false;
        }
        if (entity instanceof PlayerEntity player) {
            if (!player.isAlive()) {
                return false;
            }
            return player != mc.player || mc.options.getPerspective() != Perspective.FIRST_PERSON;
        }
        return entity instanceof ItemEntity;
    }

    private Vec3d interpolatedPos(Entity entity, float tickDelta) {
        return new Vec3d(
                entity.prevX + (entity.getX() - entity.prevX) * tickDelta,
                entity.prevY + (entity.getY() - entity.prevY) * tickDelta,
                entity.prevZ + (entity.getZ() - entity.prevZ) * tickDelta
        );
    }

    private Bounds getBounds(Box box) {
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;

        for (int corner = 0; corner < 8; corner++) {
            double x = (corner & 1) == 0 ? box.minX : box.maxX;
            double y = (corner & 2) == 0 ? box.minY : box.maxY;
            double z = (corner & 4) == 0 ? box.minZ : box.maxZ;
            Vector2f screen = project(x, y, z);
            if (screen.getX() == Float.MAX_VALUE) {
                continue;
            }
            minX = Math.min(minX, screen.getX());
            minY = Math.min(minY, screen.getY());
            maxX = Math.max(maxX, screen.getX());
            maxY = Math.max(maxY, screen.getY());
        }

        if (maxX <= minX || maxY <= minY) {
            return null;
        }
        return new Bounds(minX, minY, maxX, maxY);
    }

    private Vector2f project(double x, double y, double z) {
        Camera camera = mc.getEntityRenderDispatcher().camera;
        Vector3f result = new Vector3f(
                (float) (x - camera.getPos().x),
                (float) (y - camera.getPos().y),
                (float) (z - camera.getPos().z)
        );
        Quaternionf rotation = new Quaternionf(camera.getRotation()).conjugate();
        result.rotate(rotation);
        return project(result, mc.gameRenderer.getFov(camera, mc.getRenderTickCounter().getTickDelta(false), true));
    }

    private Vector2f project(Vector3f result, double fov) {
        if (result.z >= 0.0f) {
            return new Vector2f(Float.MAX_VALUE, Float.MAX_VALUE);
        }

        Window window = mc.getWindow();
        float realAspect = (float) window.getFramebufferWidth() / (float) window.getFramebufferHeight();
        AspectRatio aspectRatio = AspectRatio.getInstance();
        float aspect = aspectRatio.isEnabled() ? aspectRatio.getRatio() : realAspect;
        double halfHeightAtDepth = -result.z * Math.tan(Math.toRadians(fov / 2.0d));
        double halfWidthAtDepth = halfHeightAtDepth * aspect;
        double ndcX = result.x / halfWidthAtDepth;
        double ndcY = result.y / halfHeightAtDepth;
        float screenX = (float) (window.getScaledWidth() / 2.0f + ndcX * (window.getScaledWidth() / 2.0f));
        float screenY = (float) (window.getScaledHeight() / 2.0f - ndcY * (window.getScaledHeight() / 2.0f));
        return new Vector2f(screenX, screenY);
    }

    public boolean shouldHideVanillaLabels() {
        return false;
    }

    public boolean isHoldBindMode() {
        return false;
    }

    public static ESP getInstance() {
        return INSTANCE;
    }

    private record Bounds(float minX, float minY, float maxX, float maxY) {
    }

    private static final class EntityBoxBatch {
        private final List<Box3DTask> boxes3D = new ArrayList<>();
        private final List<Box2DTask> boxes2D = new ArrayList<>();

        private void add3D(MatrixStack matrices, Box box, int color, float width) {
            boxes3D.add(Box3DTask.of(matrices, box, color, width));
        }

        private void add2D(Matrix4f matrix, float minX, float minY, float maxX, float maxY, int color, boolean corners, boolean healthBar, float healthPercent, int healthColor) {
            boxes2D.add(new Box2DTask(matrix, minX, minY, maxX, maxY, color, corners, healthBar, healthPercent, healthColor));
        }

        private void render2D() {
            if (boxes2D.isEmpty()) {
                return;
            }

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
            BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            for (Box2DTask task : boxes2D) {
                task.render(buffer);
            }
            BufferRenderer.drawWithGlobalProgram(buffer.end());
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            boxes2D.clear();
        }

        private void render3D() {
            if (boxes3D.isEmpty()) {
                return;
            }

            RenderSystem.enableBlend();
            RenderSystem.disableCull();
            RenderSystem.disableDepthTest();
            RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);
            try {
                RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
                BufferBuilder faces = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
                for (Box3DTask task : boxes3D) {
                    task.renderFilledBox(faces);
                }
                BufferRenderer.drawWithGlobalProgram(faces.end());

                Map<Float, List<Box3DTask>> byWidth = new TreeMap<>(Float::compareTo);
                for (Box3DTask task : boxes3D) {
                    byWidth.computeIfAbsent(task.width, ignored -> new ArrayList<>()).add(task);
                }

                GL11.glEnable(GL11.GL_LINE_SMOOTH);
                RenderSystem.setShader(ShaderProgramKeys.RENDERTYPE_LINES);
                for (Map.Entry<Float, List<Box3DTask>> entry : byWidth.entrySet()) {
                    RenderSystem.lineWidth(entry.getKey());
                    BufferBuilder lines = Tessellator.getInstance().begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);
                    for (Box3DTask task : entry.getValue()) {
                        task.renderLineBox(lines);
                    }
                    BufferRenderer.drawWithGlobalProgram(lines.end());
                }
                GL11.glDisable(GL11.GL_LINE_SMOOTH);
            } finally {
                RenderSystem.enableDepthTest();
                RenderSystem.enableCull();
                RenderSystem.disableBlend();
                boxes3D.clear();
            }
        }
    }

    private static final class Box3DTask {
        private final MatrixStack.Entry entry;
        private final Box box;
        private final int color;
        private final float width;

        private Box3DTask(MatrixStack.Entry entry, Box box, int color, float width) {
            this.entry = entry;
            this.box = box;
            this.color = color;
            this.width = width;
        }

        private static Box3DTask of(MatrixStack matrices, Box box, int color, float width) {
            return new Box3DTask(matrices.peek(), box.expand(9.999995420800828E-4d), color, width);
        }

        private void renderFilledBox(VertexConsumer buffer) {
            float[] rgba = normalize(applyAlphaToColor(color, ((color >> 24 & 255) / 255.0f) * 0.12f));
            double[][][] faces = {
                    {{box.minX, box.minY, box.minZ}, {box.maxX, box.minY, box.minZ}, {box.maxX, box.minY, box.maxZ}, {box.minX, box.minY, box.maxZ}},
                    {{box.minX, box.maxY, box.minZ}, {box.maxX, box.maxY, box.minZ}, {box.maxX, box.maxY, box.maxZ}, {box.minX, box.maxY, box.maxZ}},
                    {{box.minX, box.minY, box.minZ}, {box.minX, box.maxY, box.minZ}, {box.maxX, box.maxY, box.minZ}, {box.maxX, box.minY, box.minZ}},
                    {{box.maxX, box.minY, box.minZ}, {box.maxX, box.maxY, box.minZ}, {box.maxX, box.maxY, box.maxZ}, {box.maxX, box.minY, box.maxZ}},
                    {{box.maxX, box.minY, box.maxZ}, {box.maxX, box.maxY, box.maxZ}, {box.minX, box.maxY, box.maxZ}, {box.minX, box.minY, box.maxZ}},
                    {{box.minX, box.minY, box.maxZ}, {box.minX, box.maxY, box.maxZ}, {box.minX, box.maxY, box.minZ}, {box.minX, box.minY, box.minZ}}
            };
            Matrix4f matrix = entry.getPositionMatrix();
            for (double[][] face : faces) {
                vertexQuad(buffer, matrix, face[0], face[1], face[2], face[3], rgba);
            }
        }

        private void renderLineBox(VertexConsumer buffer) {
            float[] rgba = normalize(applyAlphaToColor(color, (color >> 24 & 255) / 255.0f));
            Matrix4f matrix = entry.getPositionMatrix();
            double[][] edges = {
                    {box.minX, box.minY, box.minZ, box.maxX, box.minY, box.minZ},
                    {box.maxX, box.minY, box.minZ, box.maxX, box.minY, box.maxZ},
                    {box.maxX, box.minY, box.maxZ, box.minX, box.minY, box.maxZ},
                    {box.minX, box.minY, box.maxZ, box.minX, box.minY, box.minZ},
                    {box.minX, box.maxY, box.minZ, box.maxX, box.maxY, box.minZ},
                    {box.maxX, box.maxY, box.minZ, box.maxX, box.maxY, box.maxZ},
                    {box.maxX, box.maxY, box.maxZ, box.minX, box.maxY, box.maxZ},
                    {box.minX, box.maxY, box.maxZ, box.minX, box.maxY, box.minZ},
                    {box.minX, box.minY, box.minZ, box.minX, box.maxY, box.minZ},
                    {box.maxX, box.minY, box.minZ, box.maxX, box.maxY, box.minZ},
                    {box.maxX, box.minY, box.maxZ, box.maxX, box.maxY, box.maxZ},
                    {box.minX, box.minY, box.maxZ, box.minX, box.maxY, box.maxZ}
            };
            for (double[] edge : edges) {
                vertexLine(matrix, buffer, edge[0], edge[1], edge[2], edge[3], edge[4], edge[5], rgba);
            }
        }

        private void vertexQuad(VertexConsumer buffer, Matrix4f matrix, double[] p1, double[] p2, double[] p3, double[] p4, float[] rgba) {
            Vec3d cam = mc.getEntityRenderDispatcher().camera.getPos();
            buffer.vertex(matrix, (float) (p1[0] - cam.x), (float) (p1[1] - cam.y), (float) (p1[2] - cam.z)).color(rgba[0], rgba[1], rgba[2], rgba[3]);
            buffer.vertex(matrix, (float) (p2[0] - cam.x), (float) (p2[1] - cam.y), (float) (p2[2] - cam.z)).color(rgba[0], rgba[1], rgba[2], rgba[3]);
            buffer.vertex(matrix, (float) (p3[0] - cam.x), (float) (p3[1] - cam.y), (float) (p3[2] - cam.z)).color(rgba[0], rgba[1], rgba[2], rgba[3]);
            buffer.vertex(matrix, (float) (p4[0] - cam.x), (float) (p4[1] - cam.y), (float) (p4[2] - cam.z)).color(rgba[0], rgba[1], rgba[2], rgba[3]);
        }

        private void vertexLine(Matrix4f matrix, VertexConsumer buffer, double x1, double y1, double z1, double x2, double y2, double z2, float[] rgba) {
            Vec3d cam = mc.getEntityRenderDispatcher().camera.getPos();
            float lenSq = (float) ((x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1) + (z2 - z1) * (z2 - z1));
            float len = MathHelper.sqrt(lenSq);
            float nx = len > 1.0E-6f ? (float) (x2 - x1) / len : 0.0f;
            float ny = len > 1.0E-6f ? (float) (y2 - y1) / len : 0.0f;
            float nz = len > 1.0E-6f ? (float) (z2 - z1) / len : 0.0f;
            buffer.vertex(matrix, (float) (x1 - cam.x), (float) (y1 - cam.y), (float) (z1 - cam.z)).color(rgba[0], rgba[1], rgba[2], rgba[3]).normal(entry, nx, ny, nz);
            buffer.vertex(matrix, (float) (x2 - cam.x), (float) (y2 - cam.y), (float) (z2 - cam.z)).color(rgba[0], rgba[1], rgba[2], rgba[3]).normal(entry, nx, ny, nz);
        }
    }

    private static final class Box2DTask {
        private static final int OUTLINE_COLOR = convertToARGB(0, 0, 0, 255);
        private static final float LINE = 0.5f;
        private final Matrix4f matrix;
        private final float minX;
        private final float minY;
        private final float maxX;
        private final float maxY;
        private final int color;
        private final boolean corners;
        private final boolean healthBar;
        private final float healthPercent;
        private final int healthColor;

        private Box2DTask(Matrix4f matrix, float minX, float minY, float maxX, float maxY, int color, boolean corners, boolean healthBar, float healthPercent, int healthColor) {
            this.matrix = matrix;
            this.minX = minX;
            this.minY = minY;
            this.maxX = maxX;
            this.maxY = maxY;
            this.color = color;
            this.corners = corners;
            this.healthBar = healthBar;
            this.healthPercent = healthPercent;
            this.healthColor = healthColor;
        }

        private void render(VertexConsumer buffer) {
            float length = Math.min(maxX - minX, maxY - minY) * (corners ? 0.25f : LINE);
            for (int pass = 0; pass < 2; pass++) {
                for (int corner = 0; corner < 4; corner++) {
                    float cornerX = (corner & 1) == 0 ? minX : maxX;
                    float cornerY = (corner & 2) == 0 ? minY : maxY;
                    float directionX = (corner & 1) == 0 ? 1.0f : -1.0f;
                    float directionY = (corner & 2) == 0 ? 1.0f : -1.0f;
                    renderCorner(buffer, cornerX, cornerY, directionX * length, 0.0f, pass == 0);
                    renderCorner(buffer, cornerX, cornerY, 0.0f, directionY * length, pass == 0);
                }
            }
            if (healthBar) {
                float height = maxY - minY;
                float x = minX - 2.0f - LINE;
                renderRect(buffer, x - LINE, minY - LINE, 1.5f, height + 1.5f, OUTLINE_COLOR);
                renderRect(buffer, x, minY + height * (1.0f - healthPercent), LINE, height * healthPercent + LINE, healthColor);
            }
        }

        private void renderCorner(VertexConsumer buffer, float x, float y, float lengthX, float lengthY, boolean outline) {
            float left = Math.min(x, x + lengthX) - (lengthX == 0.0f ? 0.25f : 0.0f);
            float top = Math.min(y, y + lengthY) - (lengthY == 0.0f ? 0.25f : 0.0f);
            float width = lengthX == 0.0f ? LINE : Math.abs(lengthX);
            float height = lengthY == 0.0f ? LINE : Math.abs(lengthY);
            if (outline) {
                renderRect(buffer, left - LINE, top - LINE, width + 1.0f, height + 1.0f, OUTLINE_COLOR);
            } else {
                renderRect(buffer, left, top, width, height, color);
            }
        }

        private void renderRect(VertexConsumer buffer, float x, float y, float width, float height, int color) {
            buffer.vertex(matrix, x, y, 0.0f).color(color);
            buffer.vertex(matrix, x, y + height, 0.0f).color(color);
            buffer.vertex(matrix, x + width, y + height, 0.0f).color(color);
            buffer.vertex(matrix, x + width, y, 0.0f).color(color);
        }
    }

    private static float[] normalize(int color) {
        int[] components = unpack(color);
        return new float[]{components[0] / 255.0f, components[1] / 255.0f, components[2] / 255.0f, components[3] / 255.0f};
    }

    private static int[] unpack(int color) {
        return new int[]{color >> 16 & 255, color >> 8 & 255, color & 255, color >> 24 & 255};
    }

    private static int applyAlphaToColor(int color, float alpha) {
        return color & 16777215 | Math.round(alpha * 255.0f) << 24;
    }

    private static int combineColorWithAlpha(int color, int alpha) {
        return color & 16777215 | alpha << 24;
    }

    private static int convertToARGB(int r, int g, int b, int a) {
        return a << 24 | r << 16 | g << 8 | b;
    }

    private static int lerpColor(int from, int to, float t) {
        int[] f = unpack(from);
        int[] target = unpack(to);
        return convertToARGB(
                (int) (f[0] + (target[0] - f[0]) * t),
                (int) (f[1] + (target[1] - f[1]) * t),
                (int) (f[2] + (target[2] - f[2]) * t),
                (int) (f[3] + (target[3] - f[3]) * t)
        );
    }
}
