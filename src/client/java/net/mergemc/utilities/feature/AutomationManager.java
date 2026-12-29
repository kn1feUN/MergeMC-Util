package net.mergemc.utilities.feature;

import net.mergemc.utilities.config.ConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

public final class AutomationManager {
    private static boolean joinPending;
    private static boolean rollSent;
    private static long joinedAt;

    private AutomationManager() {
    }

    public static void onJoin(Minecraft client) {
        joinPending = true;
        rollSent = false;
        joinedAt = System.currentTimeMillis();
    }

    public static void tick(Minecraft client) {
        if (!joinPending || rollSent || !ConfigManager.config().autoRoll
                || client.player == null || client.level == null || !isMergeMc(client)) {
            return;
        }
        long delay = ConfigManager.config().commandDelaySeconds * 1_000L;
        if (System.currentTimeMillis() - joinedAt < delay) {
            return;
        }
        client.player.connection.sendCommand("roll");
        rollSent = true;
        joinPending = false;
    }

    public static void executeIs() {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && isMergeMc(client)) {
            client.player.connection.sendCommand("is");
        }
    }

    public static void resetSession() {
        joinPending = false;
        rollSent = false;
        joinedAt = 0L;
    }

    private static boolean isMergeMc(Minecraft client) {
        ServerData server = client.getCurrentServer();
        if (server == null) {
            return false;
        }
        String address = server.ip == null ? "" : server.ip.toLowerCase(java.util.Locale.ROOT);
        String name = server.name == null ? "" : server.name.toLowerCase(java.util.Locale.ROOT);
        return address.contains("mergemc") || name.contains("mergemc");
    }
}
