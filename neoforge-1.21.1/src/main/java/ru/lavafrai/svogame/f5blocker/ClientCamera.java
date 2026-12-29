package ru.lavafrai.svogame.f5blocker;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = F5Blocker.ID, value = Dist.CLIENT)
public final class ClientCamera {
    private static byte mode = F5Blocker.State.FREE;
    private static boolean managed;

    public static boolean isBlocked() {
        return mode == F5Blocker.State.LOCKED;
    }

    /** Use the server's vanilla flag, independent of the local Reduced Debug Info option and F5 exemptions. */
    public static boolean isDebugRestricted() {
        if (!managed) return false;
        var client = Minecraft.getInstance();
        return client.player != null && !client.hasSingleplayerServer() && client.player.isReducedDebugInfo();
    }

    static void accept(byte value) {
        managed = true;
        mode = value;
        enforceCamera();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        managed = false;
        mode = F5Blocker.State.FREE;
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        enforceCamera();
    }

    private static void enforceCamera() {
        if (mode == F5Blocker.State.FREE) return;
        var options = Minecraft.getInstance().options;
        CameraType type = isBlocked() ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK;
        if (options.getCameraType() != type) options.setCameraType(type);
    }
}
