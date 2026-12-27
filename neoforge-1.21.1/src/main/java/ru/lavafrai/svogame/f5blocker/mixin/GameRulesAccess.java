package ru.lavafrai.svogame.f5blocker.mixin;

import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = GameRules.class, remap = false)
public interface GameRulesAccess {
    @Invoker("register")
    static GameRules.Key<GameRules.BooleanValue> f5blocker$register(
            String id, GameRules.Category category, GameRules.Type<GameRules.BooleanValue> type) {
        throw new AssertionError();
    }
}
