package net.lerariemann.infinity.entity.client;

import net.lerariemann.infinity.entity.client.state.BishopEntityRenderState;
import net.lerariemann.infinity.entity.custom.BishopEntity;
import net.lerariemann.infinity.util.InfinityMethods;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BishopRenderer extends HumanoidMobRenderer<BishopEntity, BishopEntityRenderState, BishopModel> {
    private static final ResourceLocation TEXTURE = InfinityMethods.getId("textures/entity/bishop.png");

    public BishopRenderer(EntityRendererProvider.Context context) {
        super(context, new BishopModel(context.bakeLayer(BishopModel.MODEL_LAYER)), 0.6f);
    }

    @Override
    public BishopEntityRenderState createRenderState() {
        return new BishopEntityRenderState();
    }

    @Override
    public ResourceLocation getTextureLocation(BishopEntityRenderState state) {
        return TEXTURE;
    }

}
