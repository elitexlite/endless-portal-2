package net.lerariemann.infinity.entity.client;

import net.lerariemann.infinity.entity.client.state.ChaosPawnRenderState;
import net.lerariemann.infinity.entity.client.state.ChaosSlimeRenderState;
import net.lerariemann.infinity.entity.custom.ChaosPawn;
import net.lerariemann.infinity.entity.custom.TintableEntity;
import net.lerariemann.infinity.util.InfinityMethods;
import net.lerariemann.infinity.util.core.NbtUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.awt.Color;

public class ChaosPawnTint extends RenderLayer<ChaosPawnRenderState, HumanoidModel<ChaosPawnRenderState>> {
    private final HumanoidModel<ChaosPawnRenderState> model;
    public ChaosPawnTint(RenderLayerParent<ChaosPawnRenderState, HumanoidModel<ChaosPawnRenderState>> context, HumanoidModel<ChaosPawnRenderState> model) {
        super(context);
        this.model = model;
    }

    public void renderOneLayer(PoseStack matrixStack, VertexConsumer vertexConsumer, int light, int overlay, ChaosPawnRenderState livingEntity, ModelPart part, String name) {
        int color;
        color = NbtUtils.getInt(livingEntity.colors, name);
        if (livingEntity.customName != null) {
            String s = livingEntity.customName.toString();
             if ("jeb_".equals(s)) {
                 color = TintableEntity.getColorJeb((int) (livingEntity.ageInTicks + (name.equals("hat") ? 200 : 0)), livingEntity.id);
            }
            if ("hue".equals(s)) {
                int n = (int) (livingEntity.ageInTicks + (name.equals("hat") ? 200 : 0) + livingEntity.id);
                float hue = n/400.f;
                hue = hue - (int)hue;
                color = Color.getHSBColor(hue, 1.0f, 1.0f).getRGB();
            }
        }
        else {
            color = ARGB.opaque(color);
        }
        part.render(matrixStack, vertexConsumer, light, overlay, color);
    }


    @Override
    public void render(PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int light, ChaosPawnRenderState state, float limbAngle, float limbDistance) {
//        public void render(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, ChaosPawn e, float f, float g) {
//    public void render(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, ChaosPawn e, float f, float g, float h, float j, float k, float l) {
        boolean bl = state.appearsGlowing && state.isInvisible;
        if (state.isInvisible && !bl) {
            return;
        }
        ResourceLocation texture = InfinityMethods.getId("textures/entity/empty.png");
        VertexConsumer vertexConsumer = bl ? vertexConsumerProvider.getBuffer(RenderType.outline(texture)) : vertexConsumerProvider.getBuffer(RenderType.entityTranslucent(texture));
        // TODO 1.21.3 these were probably necessary
        //        (this.getContextModel()).copyStateTo(this.model);
        //        this.model.animateModel(e, f, g, h);
        this.model.setupAnim(state);
        int o = LivingEntityRenderer.getOverlayCoords(state, 0.0f);
        renderOneLayer(matrixStack, vertexConsumer, light, o, state, model.body, "body");
        renderOneLayer(matrixStack, vertexConsumer, light, o, state, model.head, "head");
        renderOneLayer(matrixStack, vertexConsumer, light, o, state, model.hat, "hat");
        renderOneLayer(matrixStack, vertexConsumer, light, o, state, model.leftArm, "left_arm");
        renderOneLayer(matrixStack, vertexConsumer, light, o, state, model.rightArm, "right_arm");
        renderOneLayer(matrixStack, vertexConsumer, light, o, state, model.leftLeg, "left_leg");
        renderOneLayer(matrixStack, vertexConsumer, light, o, state, model.rightLeg, "right_leg");
    }
}
