package net.mergemc.utilities.feature;

import net.mergemc.utilities.config.ConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class NotificationSounds {
    private NotificationSounds() {
    }

    public static void play(NotificationHud.Type type) {
        if (!ConfigManager.config().enabled || !ConfigManager.config().notificationSounds
                || ConfigManager.config().soundVolume <= 0.0F) {
            return;
        }
        float pitch = switch (type) {
            case PURCHASE -> 1.15F;
            case SALE -> 0.9F;
            case PRICE_CHANGE -> 1.4F;
            case SPECTATOR -> 0.75F;
        };
        String soundId = switch (type) {
            case PURCHASE -> "ui.toast.in";
            case SALE -> "entity.experience_orb.pickup";
            case PRICE_CHANGE -> "block.note_block.pling";
            case SPECTATOR -> "block.anvil.land";
        };
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.withDefaultNamespace(soundId));
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(sound, ConfigManager.config().soundVolume, pitch));
    }
}
