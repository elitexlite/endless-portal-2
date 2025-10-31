package net.lerariemann.infinity.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.renderer.v1.render.FabricBlockModelRenderer;
import net.lerariemann.infinity.entity.client.state.ChaosSlimeRenderState;
import net.minecraft.client.model.SlimeModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class DimensionalSlimeCoreRenderer extends RenderLayer<ChaosSlimeRenderState, SlimeModel> {
    private final BlockRenderDispatcher blockRenderManager;

    public DimensionalSlimeCoreRenderer(RenderLayerParent<ChaosSlimeRenderState, SlimeModel> context, BlockRenderDispatcher blockRenderManager) {
        super(context);
        this.blockRenderManager = blockRenderManager;
    }
    @Override
    public void render(PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int light, ChaosSlimeRenderState slime, float limbAngle, float limbDistance) {
        boolean bl = slime.appearsGlowing && slime.isInvisible;
        if (slime.isInvisible && !bl) {
            return;
        }
        BlockState blockState = slime.core;
        int m = LivingEntityRenderer.getOverlayCoords(slime, 0.0f);
        matrixStack.pushPose();
        matrixStack.scale(0.25f, 0.25f, 0.25f);
        matrixStack.translate(-0.5f, 4.5f, -0.5f);
        this.renderCore(matrixStack, vertexConsumerProvider.getBuffer(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)), light, blockState, m);
        matrixStack.popPose();
    }

    private void renderCore(PoseStack matrices, VertexConsumer vertexConsumers, int light, BlockState coreState, int overlay) {
        BlockStateModel coreModel = this.blockRenderManager.getBlockModel(coreState);
        FabricBlockModelRenderer.render(matrices.last(), layer-> vertexConsumers, coreModel, 1.0f, 1.0f, 1.0f, light, overlay, null, BlockPos.ZERO, coreState);
    }
}
