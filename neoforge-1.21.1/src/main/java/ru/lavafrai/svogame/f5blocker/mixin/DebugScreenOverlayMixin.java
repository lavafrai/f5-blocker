package ru.lavafrai.svogame.f5blocker.mixin;

import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lavafrai.svogame.f5blocker.ClientCamera;

@Mixin(value = DebugScreenOverlay.class, remap = false)
abstract class DebugScreenOverlayMixin {
    // Chart toggles can open the overlay without calling toggleOverlay().
    @Inject(method = {"toggleOverlay", "toggleNetworkCharts", "toggleProfilerChart", "toggleFpsCharts"},
            at = @At("HEAD"), cancellable = true, require = 4)
    private void f5blocker$preventDebugToggle(CallbackInfo ci) {
        if (ClientCamera.isDebugRestricted()) ci.cancel();
    }

    // Also cover an overlay opened before the server sent its rules.
    @Inject(method = "showDebugScreen", at = @At("HEAD"), cancellable = true)
    private void f5blocker$hideDebugScreen(CallbackInfoReturnable<Boolean> ci) {
        if (ClientCamera.isDebugRestricted()) ci.setReturnValue(false);
    }
}
