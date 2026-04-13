package org.exmple.mobhealthindicator.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class KeyBindingRegistry {
    private static final Category KEY_CATEGORY = Category.register(Identifier.parse("mobhealthindicator:custom_category"));

    private static KeyMapping toggleHealthNameTagsKey;
    private static boolean overrideHealthNameTags;

    private KeyBindingRegistry() {
    }

    @SuppressWarnings("unused")
    public static Category getKeyCategory() {
        return KEY_CATEGORY;
    }

    public static void register() {
        overrideHealthNameTags = false;
        toggleHealthNameTagsKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.mobhealthindicator.toggle_health_name_tags",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_BACKSLASH,
            KEY_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (toggleHealthNameTagsKey != null && toggleHealthNameTagsKey.consumeClick()) {
                overrideHealthNameTags = !overrideHealthNameTags;
            }
        });
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isHealthNameTagOverrideEnabled() {
        return overrideHealthNameTags;
    }
}



