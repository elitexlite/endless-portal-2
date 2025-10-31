package net.lerariemann.infinity.mixin;

import net.lerariemann.infinity.util.config.SoundScanner;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(targets = "net.minecraft.client.sound.SoundManager$SoundList")
public class SoundListMixin {
    @Shadow private Map<ResourceLocation, Resource> foundSounds;

    @Inject(method = "findSounds(Lnet/minecraft/resource/ResourceManager;)V",
    at = @At("RETURN"))
    void inj(ResourceManager resourceManager, CallbackInfo ci) {
        SoundScanner.instance = new SoundScanner(foundSounds);
    }
}
