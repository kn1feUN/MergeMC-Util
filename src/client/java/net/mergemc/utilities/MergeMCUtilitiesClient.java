package net.mergemc.utilities;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.mergemc.utilities.config.ConfigManager;
import net.mergemc.utilities.feature.AutomationManager;
import net.mergemc.utilities.feature.Freecam;
import net.mergemc.utilities.feature.Keybinds;
import net.mergemc.utilities.feature.NotificationHud;
import net.mergemc.utilities.feature.NotificationSounds;
import net.mergemc.utilities.feature.PriceNotificationManager;
import net.mergemc.utilities.feature.SpectatorDetector;
import net.mergemc.utilities.gui.SettingsScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MergeMCUtilitiesClient implements ClientModInitializer {
    public static final String MOD_ID = "mergemc_utilities";
    public static final Logger LOGGER = LoggerFactory.getLogger("MergeMC Utilities");

    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        Keybinds.register();
        NotificationHud.register();
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen || screen instanceof PauseScreen) {
                Screens.getButtons(screen).add(Button.builder(
                                Component.translatable("gui.mergemc_utilities.settings"),
                                button -> client.setScreen(new SettingsScreen(screen)))
                        .bounds(scaledWidth / 2 - 100, scaledHeight - 32, 200, 20).build());
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.screen == null && Keybinds.SETTINGS.consumeClick()) {
                client.setScreen(new SettingsScreen(client.screen));
            }
            if (client.screen == null && Keybinds.FREECAM.consumeClick()) {
                Freecam.toggle(client);
            }

            if (!ConfigManager.config().enabled) {
                Freecam.disable(client);
                return;
            }

            AutomationManager.tick(client);
            Freecam.tick(client);
            NotificationHud.tick();
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            AutomationManager.onJoin(client);
            SpectatorDetector.resetSession();
            PriceNotificationManager.resetSession();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            AutomationManager.resetSession();
            SpectatorDetector.resetSession();
            PriceNotificationManager.resetSession();
            Freecam.disable(client);
            NotificationHud.clear();
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> handleMessage(message.getString()));
        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) ->
                handleMessage(message.getString()));
    }

    private static void handleMessage(String message) {
        if (!ConfigManager.config().enabled || message == null || message.isBlank()) {
            return;
        }
        SpectatorDetector.handleMessage(message);
        PriceNotificationManager.handleMessage(message);
    }
}
