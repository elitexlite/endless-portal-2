package net.lerariemann.infinity.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.lerariemann.infinity.entity.client.state.ChaosSlimeRenderState;
import net.lerariemann.infinity.entity.custom.ChaosSlime;
import net.lerariemann.infinity.util.InfinityMethods;
import net.minecraft.client.model.SlimeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ChaosSlimeRenderer extends MobRenderer<ChaosSlime, ChaosSlimeRenderState, SlimeModel> {
    private static final ResourceLocation TEXTURE = InfinityMethods.getId("textures/entity/slime.png");

    public ChaosSlimeRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimeModel(context.bakeLayer(ModelLayers.SLIME)), 0.25f);
        this.addLayer(new DimensionalSlimeCoreRenderer(this, context.getBlockRenderDispatcher()));
        this.addLayer(new TintedLayerRenderer(this, new SlimeModel(context.getModelSet().bakeLayer(ModelLayers.SLIME_OUTER))));
    }

    @Override
    public ChaosSlimeRenderState createRenderState() {
        return new ChaosSlimeRenderState();
    }

    @Override
    public ResourceLocation getTextureLocation(ChaosSlimeRenderState state) {
        return TEXTURE;
    }

    @Override
    public void extractRenderState(ChaosSlime slime, ChaosSlimeRenderState state, float f) {
        super.extractRenderState(slime, state, f);
        state.core = slime.getCore();
    }

    public void render(ChaosSlimeRenderState slimeEntity, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i) {
        this.shadowRadius = 0.25F * slimeEntity.size;
        super.render(slimeEntity, matrixStack, vertexConsumerProvider, i);
    }

    protected void scale(ChaosSlimeRenderState slimeEntity, PoseStack matrixStack, float f) {
        float g = 0.999f;
        matrixStack.scale(g, g, g);
        matrixStack.translate(0.0f, 0.001f, 0.0f);
        float h = slimeEntity.size;
        float i = slimeEntity.squish / (g * 0.5F + 1.0F);
        float j = 1.0f / (i + 1.0f);
        matrixStack.scale(j * h, 1.0f / j * h, j * h);
    }
}
