package com.example.spotihud;

import com.example.spotihud.widget.HudEditScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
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

    public static final KeyMapping OPEN_HUD_EDITOR = new KeyMapping(
            "key.spotihud.open_hud_editor",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            CATEGORY
    );

    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_PLAY_PAUSE);
        event.register(OPEN_HUD_EDITOR);
    }

    public static void onKeyInput(InputEvent.Key event) {
        if (event.getAction() != GLFW.GLFW_PRESS) return;

        if (TOGGLE_PLAY_PAUSE.consumeClick()) {
            SpotiHudForgeMod.CONTROLLER.togglePlayPause();
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && OPEN_HUD_EDITOR.consumeClick()) {
            mc.setScreen(new HudEditScreen(SpotiHudForgeMod.MUSIC_HUD_WIDGET));
        }
    }
}
