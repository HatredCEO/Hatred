package evil.hatred.client.modules.impl.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

public final class HatsFeatureRenderer
        extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {

    private static final Identifier SANTA_TEXTURE = Identifier.of("hatred", "textures/hats/santa.png");
    private static final Identifier CROWN_TEXTURE = Identifier.of("hatred", "textures/hats/crown.png");
    private static final Identifier HALO_TEXTURE = Identifier.of("hatred", "textures/hats/halo.png");
    private static final Identifier HORNS_TEXTURE = Identifier.of("hatred", "textures/hats/devil_horns.png");
    private static final Identifier EARS_TEXTURE = Identifier.of("hatred", "textures/hats/cat_ears.png");
    private static final Identifier CHINA_TEXTURE = Identifier.of("hatred", "textures/hats/china_hat.png");
    private static final Identifier CIRCLE_TEXTURE = Identifier.of("hatred", "images/targetesps/circle.png");

    // Santa models & parts
    private final ModelPart santaModel;
    private final ModelPart santaHat;
    private final ModelPart santaCrown;
    private final ModelPart santaTop0;
    private final ModelPart santaTop1;
    private final ModelPart santaTop2;
    private final ModelPart santaPomPom;
    private final SantaPhysics santaPhysics = new SantaPhysics();

    // Crown model
    private final ModelPart crownModel;
    private final LagPhysics crownPhysics = new LagPhysics();

    // Halo model
    private final ModelPart haloModel;
    private final LagPhysics haloPhysics = new LagPhysics();

    // Devil Horns model
    private final ModelPart hornsModel;

    // Cat Ears model
    private final ModelPart earsModel;
    private final ModelPart leftEar;
    private final ModelPart rightEar;

    // China Hat model
    private final ModelPart chinaHatModel;
    private final LagPhysics chinaPhysics = new LagPhysics();

    public HatsFeatureRenderer(
            FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context
    ) {
        super(context);

        // 1. Santa model
        santaModel = createSantaModel();
        santaHat = santaModel.getChild("santa_hat");
        santaCrown = santaHat.getChild("crown");
        santaTop0 = santaCrown.getChild("santa_hat_top0");
        santaTop1 = santaCrown.getChild("sant_hat_top1");
        santaTop2 = santaCrown.getChild("sant_hat_top2");
        santaPomPom = santaCrown.getChild("sant_hat_top3");

        // 2. Crown model
        crownModel = createCrownModel();

        // 3. Halo model
        haloModel = createHaloModel();

        // 4. Devil Horns model
        hornsModel = createHornsModel();

        // 5. Cat Ears model
        earsModel = createEarsModel();
        leftEar = earsModel.getChild("left_ear");
        rightEar = earsModel.getChild("right_ear");

        // 6. China Hat model
        chinaHatModel = createChinaHatModel();
    }

    @Override
    public void render(
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            PlayerEntityRenderState state,
            float limbAngle,
            float limbDistance
    ) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!Hats.getInstance().isEnabled()) {
            santaPhysics.reset();
            crownPhysics.reset();
            haloPhysics.reset();
            chinaPhysics.reset();
            return;
        }

        if (client.player == null
                || state.id != client.player.getId()
                || state.invisible) {
            return;
        }

        float tickDelta = client.getRenderTickCounter().getTickDelta(true);
        String currentHat = Hats.getInstance().getMode().getValue();

        switch (currentHat) {
            case "Santa" -> renderSanta(matrices, vertexConsumers, light, client.player, state.age, tickDelta);
            case "Crown" -> renderCrown(matrices, vertexConsumers, light, client.player, state.age, tickDelta);
            case "Halo" -> renderHalo(matrices, vertexConsumers, light, client.player, state.age, tickDelta);
            case "Devil Horns" -> renderDevilHorns(matrices, vertexConsumers, light, state.age);
            case "Cat Ears" -> renderCatEars(matrices, vertexConsumers, light, client.player, state.age);
            case "China Hat" -> renderChinaHat(matrices, vertexConsumers, light, client.player, tickDelta);
        }
    }

    // --- Santa Hat Rendering ---
    private void renderSanta(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                             int light, ClientPlayerEntity player, float age, float tickDelta) {
        animateSanta(player, age, tickDelta);
        matrices.push();
        getContextModel().head.rotate(matrices);
        VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SANTA_TEXTURE));
        santaModel.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV, 0xFFFFFFFF);
        matrices.pop();
    }

    private void animateSanta(ClientPlayerEntity player, float age, float tickDelta) {
        santaModel.traverse().forEach(ModelPart::resetTransform);
        santaPhysics.update(player, age, tickDelta);

        float roll = santaPhysics.roll;
        float pitch = santaPhysics.pitch;
        float tipRoll = santaPhysics.tipRoll;
        float tipPitch = santaPhysics.tipPitch;
        float bounce = santaPhysics.bounce;

        santaCrown.roll += roll * 0.18F;
        santaCrown.pitch += pitch * 0.18F;

        santaTop0.roll += roll * 0.32F;
        santaTop0.pitch += pitch * 0.30F;

        santaTop1.roll += (roll * 0.28F + tipRoll * 0.35F);
        santaTop1.pitch += (pitch * 0.28F + tipPitch * 0.35F);

        santaTop2.roll += (roll * 0.15F + tipRoll * 0.65F);
        santaTop2.pitch += (pitch * 0.15F + tipPitch * 0.65F);

        santaPomPom.roll += tipRoll * 1.10F + bounce * 0.40F;
        santaPomPom.pitch += tipPitch * 1.10F;
        santaPomPom.yaw += tipPitch * 0.25F;
    }

    // --- Crown Rendering ---
    private void renderCrown(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                            int light, ClientPlayerEntity player, float age, float tickDelta) {
        crownPhysics.update(player, tickDelta);
        matrices.push();
        getContextModel().head.rotate(matrices);

        boolean floating = Hats.getInstance().getCrownFloat().getValue();
        if (floating) {
            float bob = (float) Math.sin(age * 0.08f) * 0.25f;
            matrices.translate(0.0f, -1.8f + bob, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation(crownPhysics.roll * 0.30f));
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(crownPhysics.pitch * 0.30f));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(crownPhysics.yawLag * 0.20f));
        }

        int tint = getCrownTint();
        VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(CROWN_TEXTURE));
        crownModel.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV, tint);

        // Orbiting glowing jewels around the crown
        renderCrownGems(matrices, vertexConsumers, age, light, tint);

        matrices.pop();
    }

    private void renderCrownGems(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                 float age, int light, int tint) {
        VertexConsumer circleBuf = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(CIRCLE_TEXTURE));
        float orbit = age * 0.05f;
        float radius = 5.6f;

        for (int i = 0; i < 3; i++) {
            float angle = orbit + i * ((float) Math.PI * 2.0f / 3.0f);
            float gx = (float) Math.cos(angle) * radius;
            float gz = (float) Math.sin(angle) * radius;
            float gy = -10.5f + (float) Math.sin(age * 0.12f + i * 2.0f) * 0.35f;

            matrices.push();
            matrices.translate(gx, gy, gz);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(-angle));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation(age * 0.1f));

            float s = 0.45f;
            Matrix4f m = matrices.peek().getPositionMatrix();
            int alpha = (int) (180 + Math.sin(age * 0.2f + i) * 60);
            int gemColor = (alpha << 24) | (tint & 0x00FFFFFF);

            circleBuf.vertex(m, -s, -s, 0.0f).color(gemColor).texture(0.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrices.peek(), 0, 0, 1);
            circleBuf.vertex(m, s, -s, 0.0f).color(gemColor).texture(1.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrices.peek(), 0, 0, 1);
            circleBuf.vertex(m, s, s, 0.0f).color(gemColor).texture(1.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrices.peek(), 0, 0, 1);
            circleBuf.vertex(m, -s, s, 0.0f).color(gemColor).texture(0.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrices.peek(), 0, 0, 1);

            matrices.pop();
        }
    }

    private int getCrownTint() {
        String style = Hats.getInstance().getCrownStyle().getValue();
        return switch (style) {
            case "Amethyst" -> 0xFFDA70D6;
            case "Ruby" -> 0xFFFF3355;
            case "Dark" -> 0xFF656575;
            case "Theme" -> Themes.getAccentColor(255).getRGB();
            default -> 0xFFFFFFFF; // Gold
        };
    }

    // --- Halo Rendering ---
    private void renderHalo(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                            int light, ClientPlayerEntity player, float age, float tickDelta) {
        haloPhysics.update(player, tickDelta);
        matrices.push();
        getContextModel().head.rotate(matrices);

        // Angelic hover tilt and bob
        float bob = (float) Math.sin(age * 0.07f) * 0.22f;
        matrices.translate(0.0f, bob, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(radians(12.0f) + haloPhysics.pitch * 0.25f));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(haloPhysics.roll * 0.25f));

        int tint = getHaloTint();
        VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(HALO_TEXTURE));
        haloModel.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV, tint);

        // Sacred glowing inner rune disc
        VertexConsumer circleBuf = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(CIRCLE_TEXTURE));
        Matrix4f m = matrices.peek().getPositionMatrix();
        float r = 5.0f;
        float y = -12.5f;
        int alpha = (int) (140 + Math.sin(age * 0.1f) * 45);
        int discColor = (alpha << 24) | (tint & 0x00FFFFFF);

        circleBuf.vertex(m, -r, y, -r).color(discColor).texture(0.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrices.peek(), 0, 1, 0);
        circleBuf.vertex(m, r, y, -r).color(discColor).texture(1.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrices.peek(), 0, 1, 0);
        circleBuf.vertex(m, r, y, r).color(discColor).texture(1.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrices.peek(), 0, 1, 0);
        circleBuf.vertex(m, -r, y, r).color(discColor).texture(0.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrices.peek(), 0, 1, 0);

        matrices.pop();
    }

    private int getHaloTint() {
        String style = Hats.getInstance().getHaloStyle().getValue();
        return switch (style) {
            case "Celestial" -> 0xFF99E6FF;
            case "Theme" -> Themes.getAccentColor(255).getRGB();
            default -> 0xFFFFE066; // Gold
        };
    }

    // --- Devil Horns Rendering ---
    private void renderDevilHorns(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                 int light, float age) {
        matrices.push();
        getContextModel().head.rotate(matrices);

        int tint = getHornsTint();
        VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(HORNS_TEXTURE));
        hornsModel.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV, tint);

        matrices.pop();
    }

    private int getHornsTint() {
        String style = Hats.getInstance().getHornsStyle().getValue();
        return switch (style) {
            case "Obsidian" -> 0xFF888899;
            case "Theme" -> Themes.getAccentColor(255).getRGB();
            default -> 0xFFFF2E2E; // Crimson
        };
    }

    // --- Cat Ears Rendering ---
    private void renderCatEars(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                               int light, ClientPlayerEntity player, float age) {
        animateEars(player, age);
        matrices.push();
        getContextModel().head.rotate(matrices);

        int tint = getEarsTint();
        VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(EARS_TEXTURE));
        earsModel.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV, tint);

        matrices.pop();
    }

    private void animateEars(ClientPlayerEntity player, float age) {
        leftEar.resetTransform();
        rightEar.resetTransform();

        // Aerodynamic fold-back when running or falling
        Vec3d vel = player.getVelocity();
        float speedH = (float) vel.horizontalLength();
        float fold = MathHelper.clamp(speedH * 1.3f, 0.0f, 0.35f);
        leftEar.pitch += fold;
        rightEar.pitch += fold;

        // Idle ear twitch
        if (Hats.getInstance().getEarTwitch().getValue()) {
            float cycle = (age * 0.06f) % (float) (Math.PI * 2.0);
            float d1 = Math.abs(cycle - 1.2f);
            if (d1 < 0.22f) {
                float twitch = (float) Math.sin(d1 / 0.22f * Math.PI * 4.0) * 0.22f;
                leftEar.roll += twitch;
            }
            float d2 = Math.abs(cycle - 4.3f);
            if (d2 < 0.22f) {
                float twitch = (float) Math.sin(d2 / 0.22f * Math.PI * 4.0) * 0.22f;
                rightEar.roll -= twitch;
            }
        }
    }

    private int getEarsTint() {
        String color = Hats.getInstance().getEarsColor().getValue();
        return switch (color) {
            case "Black" -> 0xFF353535;
            case "Theme" -> Themes.getAccentColor(255).getRGB();
            default -> 0xFFFFFFFF; // White
        };
    }

    // --- China Hat Rendering ---
    private void renderChinaHat(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                int light, ClientPlayerEntity player, float tickDelta) {
        chinaPhysics.update(player, tickDelta);
        matrices.push();
        getContextModel().head.rotate(matrices);

        // Inertial dynamic tilt
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(chinaPhysics.roll * 0.25f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(chinaPhysics.pitch * 0.25f));

        int tint = getChinaTint();
        VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(CHINA_TEXTURE));
        chinaHatModel.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV, tint);

        matrices.pop();
    }

    private int getChinaTint() {
        String style = Hats.getInstance().getChinaStyle().getValue();
        return switch (style) {
            case "Dark" -> 0xFF4A4A4A;
            case "Theme" -> Themes.getAccentColor(255).getRGB();
            default -> 0xFFFFFFFF; // Bamboo
        };
    }

    // --- Model Creation Methods ---
    private static ModelPart createSantaModel() {
        ModelData modelData = new ModelData();
        ModelPartData hat = modelData.getRoot().addChild(
                "santa_hat",
                ModelPartBuilder.create(),
                ModelTransform.of(0.0f, 0.0f, 0.0f, 0.0f, radians(90.0f), 0.0f)
        );
        ModelPartData crown = hat.addChild(
                "crown",
                ModelPartBuilder.create(),
                ModelTransform.pivot(-0.2892f, -8.72718f, 0.0f)
        );

        crown.addChild(
                "sant_hat_top2",
                ModelPartBuilder.create()
                        .uv(0, 0)
                        .cuboid(-2.5f, -5.0f, -1.5f, 3.0f, 3.0f, 3.0f),
                ModelTransform.of(-0.24104f, -1.88924f, 0.0f, 0.0f, 0.0f, radians(-60.0f))
        );
        crown.addChild(
                "sant_hat_top1",
                ModelPartBuilder.create()
                        .uv(0, 0)
                        .cuboid(-3.0f, -3.0f, -3.0f, 6.0f, 4.0f, 6.0f),
                ModelTransform.of(-0.74104f, -1.02321f, 0.0f, 0.0f, 0.0f, radians(-50.0f))
        );
        crown.addChild(
                "santa_hat_top0",
                ModelPartBuilder.create()
                        .uv(0, 0)
                        .cuboid(-5.0f, -2.0f, -4.0f, 9.0f, 3.0f, 8.0f),
                ModelTransform.of(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, radians(-20.0f))
        );
        crown.addChild(
                "sant_hat_top3",
                ModelPartBuilder.create()
                        .uv(0, 16)
                        .cuboid(-3.09808f, -2.16987f, -2.0f, 4.0f, 4.0f, 4.0f),
                ModelTransform.of(-5.49104f, -3.38924f, 0.0f, 0.0f, 0.0f, radians(15.0f))
        );
        hat.addChild(
                "santa_hat_base",
                ModelPartBuilder.create()
                        .uv(0, 16)
                        .cuboid(-5.5f, -1.0f, -4.5f, 10.0f, 4.0f, 9.0f, new Dilation(0.1f)),
                ModelTransform.of(-0.2892f, -8.72718f, 0.0f, 0.0f, 0.0f, radians(-15.0f))
        );

        return TexturedModelData.of(modelData, 64, 32).createModel();
    }

    private static ModelPart createCrownModel() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot().addChild(
                "crown_root",
                ModelPartBuilder.create(),
                ModelTransform.pivot(0.0f, -8.5f, 0.0f)
        );

        // Gold base circlet
        root.addChild("rim_f", ModelPartBuilder.create().uv(0, 0).cuboid(-4.5f, -1.5f, -4.5f, 9.0f, 1.5f, 1.0f), ModelTransform.NONE);
        root.addChild("rim_b", ModelPartBuilder.create().uv(0, 0).cuboid(-4.5f, -1.5f, 3.5f, 9.0f, 1.5f, 1.0f), ModelTransform.NONE);
        root.addChild("rim_l", ModelPartBuilder.create().uv(0, 0).cuboid(3.5f, -1.5f, -3.5f, 1.0f, 1.5f, 7.0f), ModelTransform.NONE);
        root.addChild("rim_r", ModelPartBuilder.create().uv(0, 0).cuboid(-4.5f, -1.5f, -3.5f, 1.0f, 1.5f, 7.0f), ModelTransform.NONE);

        // 4 Corner peaks
        root.addChild("peak_fl", ModelPartBuilder.create().uv(0, 0).cuboid(3.3f, -3.0f, -4.5f, 1.2f, 1.5f, 1.2f), ModelTransform.NONE);
        root.addChild("peak_fr", ModelPartBuilder.create().uv(0, 0).cuboid(-4.5f, -3.0f, -4.5f, 1.2f, 1.5f, 1.2f), ModelTransform.NONE);
        root.addChild("peak_bl", ModelPartBuilder.create().uv(0, 0).cuboid(3.3f, -3.0f, 3.3f, 1.2f, 1.5f, 1.2f), ModelTransform.NONE);
        root.addChild("peak_br", ModelPartBuilder.create().uv(0, 0).cuboid(-4.5f, -3.0f, 3.3f, 1.2f, 1.5f, 1.2f), ModelTransform.NONE);

        // 4 Center Cardinal peaks + finials
        root.addChild("peak_f", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.0f, -4.0f, -4.5f, 2.0f, 2.5f, 1.0f)
                .cuboid(-0.5f, -5.0f, -4.5f, 1.0f, 1.0f, 1.0f), ModelTransform.NONE);
        root.addChild("peak_b", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.0f, -4.0f, 3.5f, 2.0f, 2.5f, 1.0f)
                .cuboid(-0.5f, -5.0f, 3.5f, 1.0f, 1.0f, 1.0f), ModelTransform.NONE);
        root.addChild("peak_l", ModelPartBuilder.create().uv(0, 0)
                .cuboid(3.5f, -4.0f, -1.0f, 1.0f, 2.5f, 2.0f)
                .cuboid(3.5f, -5.0f, -0.5f, 1.0f, 1.0f, 1.0f), ModelTransform.NONE);
        root.addChild("peak_r", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-4.5f, -4.0f, -1.0f, 1.0f, 2.5f, 2.0f)
                .cuboid(-4.5f, -5.0f, -0.5f, 1.0f, 1.0f, 1.0f), ModelTransform.NONE);

        // Velvet dome inside
        root.addChild("velvet", ModelPartBuilder.create().uv(32, 0).cuboid(-3.5f, -2.5f, -3.5f, 7.0f, 2.0f, 7.0f), ModelTransform.NONE);

        // 4 Inlaid gemstones (Ruby UV 0, 16; Emerald UV 16, 16)
        root.addChild("gem_f", ModelPartBuilder.create().uv(0, 16).cuboid(-0.75f, -2.5f, -4.8f, 1.5f, 1.5f, 0.4f), ModelTransform.NONE);
        root.addChild("gem_b", ModelPartBuilder.create().uv(0, 16).cuboid(-0.75f, -2.5f, 4.4f, 1.5f, 1.5f, 0.4f), ModelTransform.NONE);
        root.addChild("gem_l", ModelPartBuilder.create().uv(16, 16).cuboid(4.4f, -2.5f, -0.75f, 0.4f, 1.5f, 1.5f), ModelTransform.NONE);
        root.addChild("gem_r", ModelPartBuilder.create().uv(16, 16).cuboid(-4.8f, -2.5f, -0.75f, 0.4f, 1.5f, 1.5f), ModelTransform.NONE);

        return TexturedModelData.of(modelData, 64, 32).createModel();
    }

    private static ModelPart createHaloModel() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot().addChild(
                "halo_root",
                ModelPartBuilder.create(),
                ModelTransform.pivot(0.0f, -12.5f, 0.0f)
        );

        int segments = 12;
        float radius = 5.0f;
        for (int i = 0; i < segments; i++) {
            float angle = (float) (i * 2.0 * Math.PI / segments);
            float x = radius * (float) Math.cos(angle);
            float z = radius * (float) Math.sin(angle);
            float yaw = (float) (-angle + Math.PI / 2.0);
            root.addChild(
                    "seg_" + i,
                    ModelPartBuilder.create().uv(0, 0)
                            .cuboid(-1.4f, -0.4f, -0.4f, 2.8f, 0.8f, 0.8f),
                    ModelTransform.of(x, 0.0f, z, 0.0f, yaw, 0.0f)
            );
        }

        return TexturedModelData.of(modelData, 64, 32).createModel();
    }

    private static ModelPart createHornsModel() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        root.addChild(
                "left_horn",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-0.2f, -1.8f, -0.9f, 2.0f, 2.0f, 2.0f)
                        .uv(0, 0).cuboid(0.4f, -3.6f, 0.2f, 1.6f, 2.0f, 1.6f)
                        .uv(0, 16).cuboid(0.8f, -5.4f, 0.8f, 1.1f, 2.0f, 1.1f),
                ModelTransform.of(3.4f, -7.0f, -2.0f, radians(-15.0f), radians(15.0f), radians(-30.0f))
        );

        root.addChild(
                "right_horn",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-1.8f, -1.8f, -0.9f, 2.0f, 2.0f, 2.0f)
                        .uv(0, 0).cuboid(-2.0f, -3.6f, 0.2f, 1.6f, 2.0f, 1.6f)
                        .uv(0, 16).cuboid(-1.9f, -5.4f, 0.8f, 1.1f, 2.0f, 1.1f),
                ModelTransform.of(-3.4f, -7.0f, -2.0f, radians(-15.0f), radians(-15.0f), radians(30.0f))
        );

        return TexturedModelData.of(modelData, 64, 32).createModel();
    }

    private static ModelPart createEarsModel() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        root.addChild(
                "left_ear",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-0.5f, -3.0f, -0.8f, 2.8f, 3.2f, 1.6f)
                        .uv(0, 16).cuboid(-0.2f, -2.6f, -0.9f, 2.2f, 2.5f, 0.4f)
                        .uv(0, 0).cuboid(0.0f, -4.5f, -0.5f, 1.8f, 1.8f, 1.0f),
                ModelTransform.of(3.0f, -8.0f, -0.5f, radians(-8.0f), 0.0f, radians(-20.0f))
        );

        root.addChild(
                "right_ear",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-2.3f, -3.0f, -0.8f, 2.8f, 3.2f, 1.6f)
                        .uv(0, 16).cuboid(-2.0f, -2.6f, -0.9f, 2.2f, 2.5f, 0.4f)
                        .uv(0, 0).cuboid(-1.8f, -4.5f, -0.5f, 1.8f, 1.8f, 1.0f),
                ModelTransform.of(-3.0f, -8.0f, -0.5f, radians(-8.0f), 0.0f, radians(20.0f))
        );

        return TexturedModelData.of(modelData, 64, 32).createModel();
    }

    private static ModelPart createChinaHatModel() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot().addChild(
                "china_hat_root",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-7.0f, -0.5f, -7.0f, 14.0f, 0.5f, 14.0f)
                        .uv(0, 0).cuboid(-5.0f, -1.3f, -5.0f, 10.0f, 0.8f, 10.0f)
                        .uv(0, 0).cuboid(-3.0f, -2.2f, -3.0f, 6.0f, 0.9f, 6.0f)
                        .uv(0, 0).cuboid(-1.5f, -3.2f, -1.5f, 3.0f, 1.0f, 3.0f)
                        .uv(0, 24).cuboid(-0.5f, -4.1f, -0.5f, 1.0f, 0.9f, 1.0f),
                ModelTransform.pivot(0.0f, -8.3f, 0.0f)
        );

        return TexturedModelData.of(modelData, 64, 32).createModel();
    }

    private static float radians(float degrees) {
        return degrees * (float) Math.PI / 180.0f;
    }

    // --- Santa Physics ---
    private static final class SantaPhysics {
        private boolean initialized;
        private long previousTime;
        private float previousHeadYaw;
        private float previousHeadPitch;
        private double previousVelocityX;
        private double previousVelocityY;
        private double previousVelocityZ;

        private float roll;
        private float pitch;
        private float rollVelocity;
        private float pitchVelocity;

        private float tipRoll;
        private float tipPitch;
        private float tipRollVelocity;
        private float tipPitchVelocity;

        private float bounce;
        private float bounceVelocity;

        private void update(ClientPlayerEntity player, float age, float tickDelta) {
            long now = System.nanoTime();
            float headYaw = MathHelper.lerpAngleDegrees(tickDelta, player.prevHeadYaw, player.headYaw);
            float headPitch = MathHelper.lerp(tickDelta, player.prevPitch, player.getPitch());

            if (!initialized) {
                initialized = true;
                previousTime = now;
                previousHeadYaw = headYaw;
                previousHeadPitch = headPitch;
                Vec3d v = player.getVelocity();
                previousVelocityX = v.x;
                previousVelocityY = v.y;
                previousVelocityZ = v.z;
                return;
            }

            float dt = (now - previousTime) / 1_000_000_000.0f;
            previousTime = now;
            if (dt <= 0.0f || dt > 0.25f) {
                previousHeadYaw = headYaw;
                previousHeadPitch = headPitch;
                return;
            }
            dt = Math.min(dt, 0.05f);

            float yawDelta = MathHelper.wrapDegrees(headYaw - previousHeadYaw);
            previousHeadYaw = headYaw;
            float yawRate = radians(yawDelta) / dt;

            float pitchDelta = MathHelper.wrapDegrees(headPitch - previousHeadPitch);
            previousHeadPitch = headPitch;
            float pitchRate = radians(pitchDelta) / dt;

            Vec3d velocity = player.getVelocity();
            float yaw = radians(headYaw);
            float sinYaw = MathHelper.sin(yaw);
            float cosYaw = MathHelper.cos(yaw);

            float localForward = (float) (-velocity.x * sinYaw + velocity.z * cosYaw);
            float localSideways = (float) (velocity.x * cosYaw + velocity.z * sinYaw);

            float accelForward = (float) ((localForward - (-previousVelocityX * sinYaw + previousVelocityZ * cosYaw)) / dt);
            float accelSideways = (float) ((localSideways - (previousVelocityX * cosYaw + previousVelocityZ * sinYaw)) / dt);
            float accelY = (float) ((velocity.y - previousVelocityY) / dt);

            previousVelocityX = velocity.x;
            previousVelocityY = velocity.y;
            previousVelocityZ = velocity.z;

            float speedH = (float) velocity.horizontalLength();
            float walkProgress = MathHelper.clamp(speedH * 3.5f, 0.0f, 1.0f);
            float stepBob = (float) Math.sin(age * 1.2f) * walkProgress * 0.06f;
            float idleRoll = (float) Math.sin(age * 0.06f) * 0.025f;
            float idlePitch = (float) Math.cos(age * 0.045f) * 0.018f;

            float spring = 38.0f;
            float damping = 7.2f;
            float maxAngle = 0.58f;
            float tipLagSpring = 28.0f;
            float tipLagDamping = 5.8f;

            String mode = Hats.getInstance().getSantaPhysics().getValue();
            if ("Bouncy".equals(mode)) {
                spring = 46.0f;
                damping = 4.8f;
                maxAngle = 0.78f;
                tipLagSpring = 34.0f;
                tipLagDamping = 3.8f;
            } else if ("Smooth".equals(mode)) {
                spring = 26.0f;
                damping = 9.0f;
                maxAngle = 0.45f;
                tipLagSpring = 20.0f;
                tipLagDamping = 7.5f;
            }

            float rollTarget = MathHelper.clamp(
                    -localForward * 1.8f - accelForward * 0.05f - (float) velocity.y * 0.35f
                            + pitchRate * 0.035f + stepBob + idleRoll,
                    -maxAngle, maxAngle
            );

            float pitchTarget = MathHelper.clamp(
                    localSideways * 1.5f + accelSideways * 0.04f - yawRate * 0.06f + idlePitch,
                    -maxAngle, maxAngle
            );

            float bounceTarget = MathHelper.clamp(
                    -accelY * 0.03f - (float) velocity.y * 0.15f,
                    -0.3f, 0.3f
            );

            int subSteps = 2;
            float subDt = dt / subSteps;
            for (int step = 0; step < subSteps; step++) {
                rollVelocity += (rollTarget - roll) * spring * subDt;
                pitchVelocity += (pitchTarget - pitch) * spring * subDt;

                float dampingFactor = (float) Math.exp(-damping * subDt);
                rollVelocity *= dampingFactor;
                pitchVelocity *= dampingFactor;

                roll += rollVelocity * subDt;
                pitch += pitchVelocity * subDt;

                tipRollVelocity += (roll - tipRoll) * tipLagSpring * subDt;
                tipPitchVelocity += (pitch - tipPitch) * tipLagSpring * subDt;

                float tipDampingFactor = (float) Math.exp(-tipLagDamping * subDt);
                tipRollVelocity *= tipDampingFactor;
                tipPitchVelocity *= tipDampingFactor;

                tipRoll += tipRollVelocity * subDt;
                tipPitch += tipPitchVelocity * subDt;

                bounceVelocity += (bounceTarget - bounce) * (spring * 1.2f) * subDt;
                bounceVelocity *= (float) Math.exp(-damping * 1.1f * subDt);
                bounce += bounceVelocity * subDt;
            }

            roll = MathHelper.clamp(roll, -maxAngle, maxAngle);
            pitch = MathHelper.clamp(pitch, -maxAngle, maxAngle);
            tipRoll = MathHelper.clamp(tipRoll, -maxAngle * 1.25f, maxAngle * 1.25f);
            tipPitch = MathHelper.clamp(tipPitch, -maxAngle * 1.25f, maxAngle * 1.25f);
            bounce = MathHelper.clamp(bounce, -0.3f, 0.3f);
        }

        private void reset() {
            initialized = false;
            roll = 0.0f;
            pitch = 0.0f;
            rollVelocity = 0.0f;
            pitchVelocity = 0.0f;
            tipRoll = 0.0f;
            tipPitch = 0.0f;
            tipRollVelocity = 0.0f;
            tipPitchVelocity = 0.0f;
            bounce = 0.0f;
            bounceVelocity = 0.0f;
        }
    }

    // --- General Inertial Lag Physics for Crown, Halo, China Hat ---
    private static final class LagPhysics {
        private boolean initialized;
        private long previousTime;
        private float previousHeadYaw;
        private float previousHeadPitch;
        private double previousVelocityX;
        private double previousVelocityZ;

        private float roll;
        private float pitch;
        private float yawLag;
        private float rollVelocity;
        private float pitchVelocity;
        private float yawLagVelocity;

        private void update(ClientPlayerEntity player, float tickDelta) {
            long now = System.nanoTime();
            float headYaw = MathHelper.lerpAngleDegrees(tickDelta, player.prevHeadYaw, player.headYaw);
            float headPitch = MathHelper.lerp(tickDelta, player.prevPitch, player.getPitch());

            if (!initialized) {
                initialized = true;
                previousTime = now;
                previousHeadYaw = headYaw;
                previousHeadPitch = headPitch;
                Vec3d v = player.getVelocity();
                previousVelocityX = v.x;
                previousVelocityZ = v.z;
                return;
            }

            float dt = (now - previousTime) / 1_000_000_000.0f;
            previousTime = now;
            if (dt <= 0.0f || dt > 0.25f) return;
            dt = Math.min(dt, 0.05f);

            float yawDelta = MathHelper.wrapDegrees(headYaw - previousHeadYaw);
            previousHeadYaw = headYaw;
            float yawRate = radians(yawDelta) / dt;

            float pitchDelta = MathHelper.wrapDegrees(headPitch - previousHeadPitch);
            previousHeadPitch = headPitch;
            float pitchRate = radians(pitchDelta) / dt;

            Vec3d velocity = player.getVelocity();
            float yaw = radians(headYaw);
            float sinYaw = MathHelper.sin(yaw);
            float cosYaw = MathHelper.cos(yaw);

            float localForward = (float) (-velocity.x * sinYaw + velocity.z * cosYaw);
            float localSideways = (float) (velocity.x * cosYaw + velocity.z * sinYaw);

            float targetPitch = MathHelper.clamp(localForward * 0.35f + pitchRate * 0.015f, -0.3f, 0.3f);
            float targetRoll = MathHelper.clamp(-localSideways * 0.35f, -0.3f, 0.3f);
            float targetYawLag = MathHelper.clamp(-yawRate * 0.025f, -0.35f, 0.35f);

            float spring = 28.0f;
            float damping = 6.8f;
            float subDt = dt / 2.0f;
            for (int i = 0; i < 2; i++) {
                pitchVelocity += (targetPitch - pitch) * spring * subDt;
                rollVelocity += (targetRoll - roll) * spring * subDt;
                yawLagVelocity += (targetYawLag - yawLag) * spring * subDt;

                float dFactor = (float) Math.exp(-damping * subDt);
                pitchVelocity *= dFactor;
                rollVelocity *= dFactor;
                yawLagVelocity *= dFactor;

                pitch += pitchVelocity * subDt;
                roll += rollVelocity * subDt;
                yawLag += yawLagVelocity * subDt;
            }
        }

        private void reset() {
            initialized = false;
            roll = 0.0f;
            pitch = 0.0f;
            yawLag = 0.0f;
            rollVelocity = 0.0f;
            pitchVelocity = 0.0f;
            yawLagVelocity = 0.0f;
        }
    }
}
