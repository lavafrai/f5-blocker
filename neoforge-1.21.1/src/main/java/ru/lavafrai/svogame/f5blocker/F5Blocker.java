package ru.lavafrai.svogame.f5blocker;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import ru.lavafrai.svogame.f5blocker.mixin.BooleanValueAccess;
import ru.lavafrai.svogame.f5blocker.mixin.GameRulesAccess;

@Mod(F5Blocker.ID)
public final class F5Blocker {
    public static final String ID = "f5blocker";
    private final Map<UUID, Byte> sent = new HashMap<>();
    private final boolean withSbw = ModList.get().isLoaded("superbwarfare");
    private GameRules.Key<GameRules.BooleanValue> disabled;
    private GameRules.Key<GameRules.BooleanValue> exemptOps;
    private GameRules.Key<GameRules.BooleanValue> exemptDrivers;

    public F5Blocker(IEventBus modBus, Dist dist) {
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            disabled = register("disableF5View", dist == Dist.DEDICATED_SERVER);
            exemptOps = register("ignoreF5LimitationForOps", false);
            if (withSbw) exemptDrivers = register("ignoreF5LimitationForSBWDriver", false);
        }));
        modBus.addListener(this::registerNetwork);
        NeoForge.EVENT_BUS.addListener(this::login);
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(this::logout);
    }

    private static GameRules.Key<GameRules.BooleanValue> register(String name, boolean initial) {
        return GameRulesAccess.f5blocker$register(name, GameRules.Category.PLAYER,
                BooleanValueAccess.f5blocker$create(initial));
    }

    private void registerNetwork(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(State.TYPE, State.CODEC,
                (packet, context) -> ClientCamera.accept(packet.mode()));
    }

    private void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sent.remove(player.getUUID());
            sync(player);
        }
    }

    private void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }

    private void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sent.remove(player.getUUID());
    }

    private void sync(ServerPlayer player) {
        byte mode = cameraMode(player);
        Byte previous = sent.get(player.getUUID());
        if (previous != null && previous == mode) return;
        PacketDistributor.sendToPlayer(player, new State(mode));
        sent.put(player.getUUID(), mode);
    }

    private byte cameraMode(ServerPlayer player) {
        var server = player.serverLevel().getServer();
        var rules = server.getGameRules();
        if (!rules.getBoolean(disabled)) return State.FREE;
        if (withSbw && WarfareCompat.usingDrone(player)) return State.DRONE;
        if (rules.getBoolean(exemptOps) && server.getPlayerList().isOp(player.getGameProfile())) return State.FREE;
        if (withSbw && rules.getBoolean(exemptDrivers) && WarfareCompat.isDriver(player)) return State.FREE;
        return State.LOCKED;
    }

    record State(byte mode) implements CustomPacketPayload {
        static final byte FREE = 0, LOCKED = 1, DRONE = 2;
        static final Type<State> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID, "camera"));
        static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC =
                StreamCodec.composite(ByteBufCodecs.BYTE, State::mode, State::new);
        @Override public Type<State> type() { return TYPE; }
    }
}
