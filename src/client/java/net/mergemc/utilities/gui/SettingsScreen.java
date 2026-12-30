package net.mergemc.utilities.gui;

import net.mergemc.utilities.config.ConfigManager;
import net.mergemc.utilities.config.ModConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SettingsScreen extends Screen {
    private final Screen parent;
    private Category category = Category.NOTIFICATIONS;
    private int columnWidth = 150;

    public SettingsScreen(Screen parent) {
        super(Component.literal("MergeMC Utilities"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearWidgets();
        int center = width / 2;
        int tabWidth = Math.max(40, Math.min(90, width / Category.values().length));
        int startX = center - (Category.values().length * tabWidth) / 2;
        for (Category value : Category.values()) {
            int x = startX + value.ordinal() * tabWidth;
            String tabLabel = value == category ? "› " + value.label : value.label;
            addRenderableWidget(Button.builder(Component.literal(tabLabel), button -> {
                category = value;
                init();
            }).bounds(x, 36, tabWidth - 4, 20).build());
        }

        int panelWidth = Math.max(40, Math.min(308, width - 12));
        columnWidth = Math.min(150, (panelWidth - 4) / 2);
        int panelLeft = center - (columnWidth * 2 + 4) / 2;
        int left = panelLeft;
        int right = panelLeft + columnWidth + 4;
        int top = 70;
        switch (category) {
            case NOTIFICATIONS -> {
                toggle(left, top, "Price notifications", () -> ConfigManager.config().priceNotifications,
                        value -> ConfigManager.config().priceNotifications = value);
                toggle(right, top, "Notification sounds", () -> ConfigManager.config().notificationSounds,
                        value -> ConfigManager.config().notificationSounds = value);
                adjust(left, top + 27, "Sound volume", () -> percent(ConfigManager.config().soundVolume),
                        () -> ConfigManager.config().soundVolume = cycleFloat(ConfigManager.config().soundVolume,
                                0.0F, 1.0F, 0.1F));
                adjust(right, top + 27, "Duration", () -> ConfigManager.config().notificationDurationSeconds + " sec",
                        () -> ConfigManager.config().notificationDurationSeconds =
                                cycleInt(ConfigManager.config().notificationDurationSeconds, 2, 30, 2));
                adjust(left, top + 54, "Position", () -> positionLabel(ConfigManager.config().notificationPosition),
                        this::cyclePosition);
            }
            case AUTOMATION -> {
                toggle(left, top, "Automatic /roll", () -> ConfigManager.config().autoRoll,
                        value -> ConfigManager.config().autoRoll = value);
                toggle(right, top, "Automatic /is", () -> ConfigManager.config().autoIs,
                        value -> ConfigManager.config().autoIs = value);
                toggle(left, top + 27, "Spectator detection", () -> ConfigManager.config().spectatorDetection,
                        value -> ConfigManager.config().spectatorDetection = value);
                adjust(right, top + 27, "Command cooldown",
                        () -> ConfigManager.config().commandCooldownSeconds + " sec",
                        () -> ConfigManager.config().commandCooldownSeconds =
                                cycleInt(ConfigManager.config().commandCooldownSeconds, 5, 600, 5));
                adjust(left, top + 54, "Join command delay",
                        () -> ConfigManager.config().commandDelaySeconds + " sec",
                        () -> ConfigManager.config().commandDelaySeconds =
                                cycleInt(ConfigManager.config().commandDelaySeconds, 0, 30, 1));
            }
            case FREECAM -> {
                toggle(left, top, "Freecam enabled", () -> ConfigManager.config().freecamEnabled,
                        value -> {
                            ConfigManager.config().freecamEnabled = value;
                            if (!value) {
                                net.mergemc.utilities.feature.Freecam.disable(net.minecraft.client.Minecraft.getInstance());
                            }
                        });
                adjust(left, top + 27, "Movement speed",
                        () -> String.format(java.util.Locale.ROOT, "%.2f", ConfigManager.config().freecamSpeed),
                        () -> ConfigManager.config().freecamSpeed =
                                ConfigManager.config().freecamSpeed >= 2.0D ? 0.05D
                                        : Math.min(2.0D, ConfigManager.config().freecamSpeed + 0.05D));
                toggle(right, top + 27, "Smooth movement", () -> ConfigManager.config().smoothFreecam,
                        value -> ConfigManager.config().smoothFreecam = value);
                addRenderableWidget(Button.builder(Component.literal("Change Freecam key in Options > Controls"),
                        button -> net.minecraft.client.Minecraft.getInstance().setScreen(
                                new net.minecraft.client.gui.screens.options.controls.KeyBindsScreen(this,
                                        net.minecraft.client.Minecraft.getInstance().options)))
                        .bounds(left, top + 58, columnWidth * 2 + 4, 20).build());
            }
            case GENERAL -> {
                toggle(left, top, "All features", () -> ConfigManager.config().enabled,
                        value -> {
                            ConfigManager.config().enabled = value;
                            if (!value) {
                                net.mergemc.utilities.feature.Freecam.disable(net.minecraft.client.Minecraft.getInstance());
                            }
                        });
                addRenderableWidget(Button.builder(Component.literal("Reset settings"), button -> {
                    ConfigManager.reset();
                    init();
                }).bounds(left, top + 30, columnWidth, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Save configuration"), button -> ConfigManager.save())
                        .bounds(right, top + 30, columnWidth, 20).build());
            }
        }

        int footerWidth = Math.max(40, Math.min(100, (width - 28) / 2));
        int footerGap = 8;
        int footerLeft = center - footerWidth - footerGap / 2;
        int footerRight = center + footerGap / 2;
        addRenderableWidget(Button.builder(Component.literal("Save"), button -> ConfigManager.save())
                .bounds(footerLeft, height - 34, footerWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> {
            ConfigManager.save();
            onClose();
        }).bounds(footerRight, height - 34, footerWidth, 20).build());
    }

    private void toggle(int x, int y, String label, BooleanGetter getter, BooleanSetter setter) {
        addRenderableWidget(Button.builder(Component.literal(label + ": " + enabledLabel(getter.get())), button -> {
            setter.set(!getter.get());
            init();
        }).bounds(x, y, columnWidth, 20).build());
    }

    private void adjust(int x, int y, String label, TextGetter value, Runnable cycle) {
        addRenderableWidget(Button.builder(Component.literal(label + ": " + value.get() + "  ›"), button -> {
            cycle.run();
            init();
        }).bounds(x, y, columnWidth, 20).build());
    }

    private void cyclePosition() {
        ModConfig.NotificationPosition[] positions = ModConfig.NotificationPosition.values();
        ConfigManager.config().notificationPosition =
                positions[(ConfigManager.config().notificationPosition.ordinal() + 1) % positions.length];
    }

    private static int cycleInt(int current, int minimum, int maximum, int step) {
        return current + step > maximum ? minimum : current + step;
    }

    private static float cycleFloat(float current, float minimum, float maximum, float step) {
        if (!Float.isFinite(current)) {
            return minimum;
        }
        return current + step > maximum ? minimum : current + step;
    }

    private static String positionLabel(ModConfig.NotificationPosition position) {
        return switch (position) {
            case TOP_RIGHT -> "Top right";
            case TOP_LEFT -> "Top left";
            case BOTTOM_RIGHT -> "Bottom right";
            case BOTTOM_LEFT -> "Bottom left";
        };
    }

    private static String percent(float value) {
        return Math.round(value * 100.0F) + "%";
    }

    private static String enabledLabel(boolean enabled) {
        return enabled ? "ON" : "OFF";
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, 16, 0xFFFFFFFF);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        ConfigManager.save();
        net.minecraft.client.Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private enum Category {
        NOTIFICATIONS("Notifications"),
        AUTOMATION("Automation"),
        FREECAM("Freecam"),
        GENERAL("General");

        private final String label;

        Category(String label) {
            this.label = label;
        }
    }

    @FunctionalInterface
    private interface BooleanGetter {
        boolean get();
    }

    @FunctionalInterface
    private interface BooleanSetter {
        void set(boolean value);
    }

    @FunctionalInterface
    private interface TextGetter {
        String get();
    }
}
