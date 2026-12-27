package ru.lavafrai.svogame.f5blocker.mixin;

import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = GameRules.BooleanValue.class, remap = false)
public interface BooleanValueAccess {
    @Invoker("create")
    static GameRules.Type<GameRules.BooleanValue> f5blocker$create(boolean initial) {
        throw new AssertionError();
    }
}
