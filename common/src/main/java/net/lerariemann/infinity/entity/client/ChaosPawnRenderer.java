package net.lerariemann.infinity.entity.client;

import net.lerariemann.infinity.entity.client.state.ChaosPawnRenderState;
import net.lerariemann.infinity.entity.custom.ChaosPawn;
import net.lerariemann.infinity.util.InfinityMethods;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ChaosPawnRenderer extends HumanoidMobRenderer<ChaosPawn, ChaosPawnRenderState, HumanoidModel<ChaosPawnRenderState>> {
    private static final ResourceLocation TEXTURE = InfinityMethods.getId("textures/entity/empty.png");
    public ChaosPawnRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.25f);
        this.addLayer(new ChaosPawnTint(this, new HumanoidModel<>(context.getModelSet().bakeLayer(ModelLayers.PLAYER))));
    }

    @Override
    public ChaosPawnRenderState createRenderState() {
        return new ChaosPawnRenderState();
    }

    @Override
    public void extractRenderState(ChaosPawn pawn, ChaosPawnRenderState state, float partialTick) {
        super.extractRenderState(pawn, state, partialTick);
        state.colors = pawn.getColors();
    }

    @Override
    public ResourceLocation getTextureLocation(ChaosPawnRenderState state) {
        return TEXTURE;
    }
}
