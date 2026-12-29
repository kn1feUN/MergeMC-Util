package net.mergemc.utilities.feature;

import net.mergemc.utilities.config.ConfigManager;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SpectatorDetector {
    private static final Pattern SPECTATOR_MESSAGE = Pattern.compile(
            "(?i)(?:^|\\b)(?<name>[A-Za-z0-9_]{2,16})\\s+(?:is (?:now )?|started |began )?(?:spectating|watching) you\\b"
                    + "|\\b(?<name2>[A-Za-z0-9_]{2,16})\\s+(?:is now a |became a )?spectator\\b");
    private static final Set<String> SEEN_SPECTATORS = new HashSet<>();
    private static long lastCommandAt;

    private SpectatorDetector() {
    }

    public static void resetSession() {
        SEEN_SPECTATORS.clear();
        lastCommandAt = 0L;
    }

    public static void handleMessage(String message) {
        if (!ConfigManager.config().spectatorDetection) {
            return;
        }
        Matcher matcher = SPECTATOR_MESSAGE.matcher(message);
        if (!matcher.find()) {
            return;
        }
        String name = matcher.group("name") != null ? matcher.group("name") : matcher.group("name2");
        if (name == null || !SEEN_SPECTATORS.add(name.toLowerCase(Locale.ROOT))) {
            return;
        }

        NotificationHud.add(name, "SPECTATOR DETECTED", "Watching your character", null,
                NotificationHud.Type.SPECTATOR);
        NotificationSounds.play(NotificationHud.Type.SPECTATOR);

        long now = System.currentTimeMillis();
        long cooldown = ConfigManager.config().commandCooldownSeconds * 1_000L;
        boolean cooldownElapsed = lastCommandAt == 0L || now - lastCommandAt >= cooldown;
        if (ConfigManager.config().enabled && ConfigManager.config().autoIs && cooldownElapsed) {
            AutomationManager.executeIs();
            lastCommandAt = now;
        }
    }
}
