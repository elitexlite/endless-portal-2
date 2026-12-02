package net.lerariemann.infinity.entity.client;

import net.lerariemann.infinity.entity.client.state.ChaosSlimeRenderState;
import net.lerariemann.infinity.entity.custom.ChaosSlime;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SlimeRenderer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.world.entity.monster.cubemob.Slime;

public class ChaosSlimeRenderer extends SlimeRenderer {
    public ChaosSlimeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void extractRenderState(Slime slime, SlimeRenderState state, float partialTick) {
        super.extractRenderState(slime, state, partialTick);
        if (slime instanceof ChaosSlime chaosSlime && state instanceof ChaosSlimeRenderState chaosState) {
            chaosState.core = chaosSlime.getCore();
        }
    }
}
