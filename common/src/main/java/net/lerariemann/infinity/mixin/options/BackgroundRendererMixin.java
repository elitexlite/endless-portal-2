package net.lerariemann.infinity.mixin.options;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.lerariemann.infinity.options.InfinityOptions;
import net.lerariemann.infinity.util.InfinityMethods;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.Color;

@Mixin(FogRenderer.class)
public class BackgroundRendererMixin {
    //TODO fix
//    @Shadow
    private static float red;
//    @Shadow
    private static float green;
//    @Shadow
    private static float blue;


    @Inject(method = "getFogColor",
            at= @At(value = "INVOKE", target = "Lnet/minecraft/client/render/fog/FogModifier;getFogColor(Lnet/minecraft/client/world/ClientWorld;Lnet/minecraft/client/render/Camera;IF)I"))
    private static void injected(Camera camera, float tickProgress, ClientWorld world, int viewDistance, float skyDarkness, boolean thick, CallbackInfoReturnable<Vector4f> cir) {
        InfinityOptions options = InfinityOptions.access(world);
        if (options.getSkyType().equals("rainbow") && camera.getSubmersionType() == CameraSubmersionType.NONE) {
            infinity$applyRainbowFog(world, tickProgress);
        }
    }

    /* Disable void fog in custom dimensions. */
    //FIXME
//    @ModifyExpressionValue(method = "getFogColor",
//    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/fog/FogModifier;shouldApply(Lnet/minecraft/block/enums/CameraSubmersionType;Lnet/minecraft/entity/Entity;)Z"))
//    private static boolean inj(boolean original, @Local(argsOnly = true) ClientWorld world) {
//        if (!InfinityMethods.isInfinity(world)) return original;
//        return InfinityOptions.access(world).getHorizonShadingRatio();
//    }

    @Unique
    private static void infinity$applyRainbowFog(ClientWorld world, float tickDelta) {
        float main = world.getSkyAngle(tickDelta) * 2 + 0.5f;
        main -= (int)main;
        int color = Color.getHSBColor(main, 1.0f, 1.0f).getRGB();
        float f = MathHelper.clamp(MathHelper.cos(world.getSkyAngle(tickDelta) * ((float)Math.PI * 2)) * 2.0f + 0.5f, 0.2f, 1.0f);
        red = f * (float)(color >> 16 & 0xFF) / 255.0f;
        green = f * (float)(color >> 8 & 0xFF) / 255.0f;
        blue = f * (float)(color & 0xFF) / 255.0f;
    }
}
