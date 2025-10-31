package net.lerariemann.infinity.entity.client;

import net.fabricmc.fabric.api.renderer.v1.render.FabricBlockModelRenderer;
import net.lerariemann.infinity.entity.client.state.ChaosSlimeRenderState;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.SlimeEntityModel;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;

public class DimensionalSlimeCoreRenderer extends FeatureRenderer<ChaosSlimeRenderState, SlimeEntityModel> {
    private final BlockRenderManager blockRenderManager;

    public DimensionalSlimeCoreRenderer(FeatureRendererContext<ChaosSlimeRenderState, SlimeEntityModel> context, BlockRenderManager blockRenderManager) {
        super(context);
        this.blockRenderManager = blockRenderManager;
    }
    @Override
    public void render(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int light, ChaosSlimeRenderState slime, float limbAngle, float limbDistance) {
        boolean bl = slime.hasOutline && slime.invisible;
        if (slime.invisible && !bl) {
            return;
        }
        BlockState blockState = slime.core;
        int m = LivingEntityRenderer.getOverlay(slime, 0.0f);
        matrixStack.push();
        matrixStack.scale(0.25f, 0.25f, 0.25f);
        matrixStack.translate(-0.5f, 4.5f, -0.5f);
        this.renderCore(matrixStack, vertexConsumerProvider.getBuffer(RenderLayer.getEntityTranslucent(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE)), light, blockState, m);
        matrixStack.pop();
    }

    private void renderCore(MatrixStack matrices, VertexConsumer vertexConsumers, int light, BlockState coreState, int overlay) {
        BlockStateModel coreModel = this.blockRenderManager.getModel(coreState);
        FabricBlockModelRenderer.render(matrices.peek(), layer-> vertexConsumers, coreModel, 1.0f, 1.0f, 1.0f, light, overlay, null, BlockPos.ORIGIN, coreState);
    }
}
