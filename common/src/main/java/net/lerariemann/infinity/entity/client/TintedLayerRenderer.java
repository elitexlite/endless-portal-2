package net.lerariemann.infinity.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.lerariemann.infinity.entity.client.state.ChaosPawnRenderState;
import net.lerariemann.infinity.entity.client.state.ChaosSlimeRenderState;
import net.lerariemann.infinity.entity.custom.TintableEntity;
import net.lerariemann.infinity.util.InfinityMethods;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;

public class TintedLayerRenderer<T extends LivingEntityRenderState, S extends EntityModel<T>> extends RenderLayer<T, S> {
    private final S model;

    public TintedLayerRenderer(RenderLayerParent<T, S> context, S model) {
        super(context);
        this.model = model;
    }

//    public void render(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, T livingEntity, float f, float g, float h, float j, float k, float l) {
    @Override
    public void render(PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int light, T livingEntity, float limbAngle, float limbDistance) {
        boolean bl = livingEntity.appearsGlowing && livingEntity.isInvisible;
        if (livingEntity.isInvisible && !bl) {
            return;
        }
        // TODO 1.21.3 find a better way of extracting a texture from a render state
        ResourceLocation texture;
        if (livingEntity instanceof ChaosPawnRenderState) {
            texture = InfinityMethods.getId("textures/entity/empty.png");
        } else if (livingEntity instanceof ChaosSlimeRenderState) {
            texture = InfinityMethods.getId("textures/entity/slime.png");
        } else {
            texture = InfinityMethods.getId("textures/entity/empty.png");
        }
        VertexConsumer vertexConsumer = bl ? vertexConsumerProvider.getBuffer(RenderType.outline(texture)) : vertexConsumerProvider.getBuffer(RenderType.entityTranslucent(texture));
        // TODO 1.21.3 these were probably necessary
//        this.getContextModel().copyStateTo(this.model);
//        this.model.animateModel(livingEntity, f, g, h);
        this.model.setupAnim(livingEntity);
        int color = 16777215;
        if (livingEntity instanceof TintableEntity ent) {
            color = ent.getColorForRender();
        }
        this.model.renderToBuffer(matrixStack, vertexConsumer, light, LivingEntityRenderer.getOverlayCoords(livingEntity, 0.0f), color);
    }
}
