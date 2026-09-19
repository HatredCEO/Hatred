package evil.hatred.client.modules.impl.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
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
import net.minecraft.util.math.Vec3d;

public final class SantaHatFeatureRenderer
        extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier TEXTURE = Identifier.of("hatred", "textures/hats/santa.png");
    private final ModelPart model;
    private final ModelPart hat;
    private final ModelPart crown;
    private final ModelPart top0;
    private final ModelPart top1;
    private final ModelPart top2;
    private final ModelPart pomPom;
    private final HatPhysics physics = new HatPhysics();

    public SantaHatFeatureRenderer(
            FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context
    ) {
        super(context);
        model = createModel();
        hat = model.getChild("santa_hat");
        crown = hat.getChild("crown");
        top0 = crown.getChild("santa_hat_top0");
        top1 = crown.getChild("sant_hat_top1");
        top2 = crown.getChild("sant_hat_top2");
        pomPom = crown.getChild("sant_hat_top3");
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
        if (!SantaHat.getInstance().isEnabled()) {
            physics.reset();
            return;
        }
        if (client.player == null
                || state.id != client.player.getId()
                || state.invisible) {
            return;
        }

        animate(client.player, state.age, client.getRenderTickCounter().getTickDelta(true));
        matrices.push();
        getContextModel().head.rotate(matrices);
        VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
        model.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }

    private void animate(ClientPlayerEntity player, float age, float tickDelta) {
        model.traverse().forEach(ModelPart::resetTransform);
        physics.update(player, age, tickDelta);

        float forward = physics.forward;
        float sideways = physics.sideways;

        crown.pitch += forward * 0.9f;
        crown.roll += sideways * 0.9f;

        top0.roll += forward * 0.35f;
        top0.yaw += sideways * 0.30f;

        top1.roll += forward * 0.75f;
        top1.yaw += sideways * 0.65f;

        top2.roll += forward * 1.2f;
        top2.yaw += sideways;

        pomPom.roll += forward * 1.6f;
        pomPom.yaw += sideways * 1.35f;
    }

    private static ModelPart createModel() {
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

    private static float radians(float degrees) {
        return degrees * (float) Math.PI / 180.0f;
    }

    private static final class HatPhysics {
        private static final float MAX_ANGLE = 0.38f;
        private static final float SPRING = 48.0f;
        private static final float DAMPING = 6.5f;

        private boolean initialized;
        private long previousTime;
        private float previousHeadYaw;
        private float forward;
        private float sideways;
        private float forwardVelocity;
        private float sidewaysVelocity;

        private void update(ClientPlayerEntity player, float age, float tickDelta) {
            long now = System.nanoTime();
            float headYaw = MathHelper.lerpAngleDegrees(tickDelta, player.prevHeadYaw, player.headYaw);
            if (!initialized) {
                initialized = true;
                previousTime = now;
                previousHeadYaw = headYaw;
                return;
            }

            float delta = (now - previousTime) / 1_000_000_000.0f;
            previousTime = now;
            if (delta <= 0.0f || delta > 0.25f) {
                previousHeadYaw = headYaw;
                return;
            }
            delta = Math.min(delta, 0.05f);

            float yawDelta = MathHelper.wrapDegrees(headYaw - previousHeadYaw);
            previousHeadYaw = headYaw;
            float yawRate = radians(yawDelta) / delta;

            Vec3d velocity = player.getVelocity();
            float yaw = radians(headYaw);
            float sin = MathHelper.sin(yaw);
            float cos = MathHelper.cos(yaw);
            float localForward = (float) (-velocity.x * sin + velocity.z * cos);
            float localSideways = (float) (velocity.x * cos + velocity.z * sin);
            float movement = MathHelper.clamp((float) velocity.horizontalLength() * 4.0f, 0.0f, 1.0f);
            float step = MathHelper.sin(age * 0.9f) * movement * 0.075f;

            float forwardTarget = MathHelper.clamp(
                    -localForward * 2.0f - (float) velocity.y * 0.5f + step,
                    -MAX_ANGLE,
                    MAX_ANGLE
            );
            float sidewaysTarget = MathHelper.clamp(
                    localSideways * 1.7f - yawRate * 0.075f,
                    -MAX_ANGLE,
                    MAX_ANGLE
            );

            forwardVelocity += (forwardTarget - forward) * SPRING * delta;
            sidewaysVelocity += (sidewaysTarget - sideways) * SPRING * delta;
            float damping = (float) Math.exp(-DAMPING * delta);
            forwardVelocity *= damping;
            sidewaysVelocity *= damping;
            forward += forwardVelocity * delta;
            sideways += sidewaysVelocity * delta;
            forward = MathHelper.clamp(forward, -MAX_ANGLE, MAX_ANGLE);
            sideways = MathHelper.clamp(sideways, -MAX_ANGLE, MAX_ANGLE);
        }

        private void reset() {
            initialized = false;
            forward = 0.0f;
            sideways = 0.0f;
            forwardVelocity = 0.0f;
            sidewaysVelocity = 0.0f;
        }
    }
}
