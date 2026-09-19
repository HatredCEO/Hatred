package evil.hatred.client.cosmetics;

import evil.hatred.client.modules.impl.render.FiguraModels;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

public final class HeadCosmeticFeatureRenderer
        extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    public HeadCosmeticFeatureRenderer(
            FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context
    ) {
        super(context);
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
        if (!FiguraModels.getInstance().isEnabled()
                || client.player == null
                || state.id != client.player.getId()
                || state.invisible) {
            return;
        }

        HeadCosmetics.HeadModel model = HeadCosmetics.selectedModel();
        if (model == null) {
            return;
        }

        matrices.push();
        getContextModel().head.rotate(matrices);
        model.render(matrices, vertexConsumers, light);
        matrices.pop();
    }
}
