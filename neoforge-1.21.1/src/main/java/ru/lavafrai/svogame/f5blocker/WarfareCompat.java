package ru.lavafrai.svogame.f5blocker;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.item.misc.MonitorItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.component.CustomData;

// Loaded only if SuperbWarfare is present.
final class WarfareCompat {
    static boolean isDriver(ServerPlayer player) {
        var vehicle = player.getVehicle();
        // SBW overrides this to return the occupant of ordered seat 0, even when other seats are occupied.
        return vehicle instanceof VehicleEntity && vehicle.getFirstPassenger() == player;
    }

    static boolean usingDrone(ServerPlayer player) {
        var held = player.getMainHandItem();
        return held.getItem() instanceof MonitorItem
                && held.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean("Using");
    }
}
