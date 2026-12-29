package net.mergemc.utilities.config;

public final class ModConfig {
    public boolean enabled = true;
    public boolean priceNotifications = true;
    public boolean notificationSounds = true;
    public float soundVolume = 0.7F;
    public int notificationDurationSeconds = 6;
    public NotificationPosition notificationPosition = NotificationPosition.TOP_RIGHT;

    public boolean autoRoll = true;
    public int commandDelaySeconds = 2;
    public boolean autoIs = true;
    public boolean spectatorDetection = true;
    public int commandCooldownSeconds = 30;

    public boolean freecamEnabled = true;
    public double freecamSpeed = 0.35D;
    public boolean smoothFreecam = true;

    public enum NotificationPosition {
        TOP_RIGHT,
        TOP_LEFT,
        BOTTOM_RIGHT,
        BOTTOM_LEFT
    }
}
