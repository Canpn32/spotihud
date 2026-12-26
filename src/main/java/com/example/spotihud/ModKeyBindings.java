package com.example.spotihud;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class ModKeyBindings {
    public static final String CATEGORY = "key.categories.spotihud";

    public static final KeyMapping TOGGLE_PLAY_PAUSE = new KeyMapping(
            "key.spotihud.toggle_play_pause",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            CATEGORY
    );

    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_PLAY_PAUSE);
    }

    public static void onKeyInput(InputEvent.Key event) {
        if (event.getAction() == GLFW.GLFW_PRESS && TOGGLE_PLAY_PAUSE.consumeClick()) {
            SpotiHudForgeMod.CONTROLLER.togglePlayPause();
        }
    }
}
