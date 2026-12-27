package ru.lavafrai.svogame.f5blocker.mixin;

import net.minecraft.client.CameraType;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lavafrai.svogame.f5blocker.ClientCamera;

@Mixin(value = Options.class, remap = false)
abstract class OptionsMixin {
    @Inject(method = "setCameraType", at = @At("HEAD"), cancellable = true)
    private void f5blocker$restrictPerspective(CameraType type, CallbackInfo callback) {
        if (type != CameraType.FIRST_PERSON && ClientCamera.isBlocked()) {
            callback.cancel();
        }
    }
}
