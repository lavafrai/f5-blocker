package ru.lavafrai.svogame.f5blocker.mixin;

import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lavafrai.svogame.f5blocker.ClientCamera;

@Mixin(value = KeyboardHandler.class, remap = false)
abstract class KeyboardHandlerMixin {
    @Inject(method = "handleDebugKeys", at = @At("HEAD"), cancellable = true)
    private void f5blocker$preventDebugShortcuts(int key, CallbackInfoReturnable<Boolean> ci) {
        if (ClientCamera.isDebugRestricted()) ci.setReturnValue(false);
    }
}
