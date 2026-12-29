package net.mergemc.utilities.mixin;

import net.mergemc.utilities.feature.Freecam;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Inject(method = "sendPosition", at = @At("HEAD"), cancellable = true)
    private void mergemc$keepPlayerStationary(CallbackInfo callbackInfo) {
        if (Freecam.isActive()) {
            callbackInfo.cancel();
        }
    }
}
