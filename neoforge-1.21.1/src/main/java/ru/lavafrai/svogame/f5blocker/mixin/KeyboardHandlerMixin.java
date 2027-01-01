package ru.lavafrai.svogame.f5blocker.mixin;

import com.mojang.blaze3d.platform.InputConstants;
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
        // Minecraft checks permission to change game mode before opening the F3+F4 switcher.
        if (key != InputConstants.KEY_F4 && ClientCamera.isDebugRestricted()) ci.setReturnValue(false);
    }
}
