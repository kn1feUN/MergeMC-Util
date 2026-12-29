package net.mergemc.utilities.feature;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class Keybinds {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("mergemc_utilities", "main"));
    public static KeyMapping FREECAM;
    public static KeyMapping SETTINGS;

    private Keybinds() {
    }

    public static void register() {
        FREECAM = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.mergemc_utilities.freecam", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F6, CATEGORY));
        SETTINGS = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.mergemc_utilities.settings", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_APOSTROPHE, CATEGORY));
    }
}
