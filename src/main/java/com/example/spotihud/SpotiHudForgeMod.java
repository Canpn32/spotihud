package com.example.spotihud;

import com.example.spotihud.render.SpotifyHudOverlay;
import com.example.spotihud.render.SpotifyWidgetScreen;
import com.example.spotihud.render.WidgetEditorScreen;
import com.example.spotihud.spotify.SpotifyController;
import com.example.spotihud.widget.HudEditScreen;
import com.example.spotihud.widget.MusicHudWidget;
import com.example.spotihud.widget.WidgetManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

@Mod(SpotiHudForgeMod.MODID)
public class SpotiHudForgeMod {
    public static final String MODID = "spotihud";
    public static final SpotifyController CONTROLLER = new SpotifyController();
    public static final WidgetManager WIDGET_MANAGER = new WidgetManager();
    public static final SpotifyHudOverlay HUD_OVERLAY = new SpotifyHudOverlay(CONTROLLER, WIDGET_MANAGER);
    public static final MusicHudWidget MUSIC_HUD_WIDGET = new MusicHudWidget(10, 10);

    public static final KeyMapping OPEN_WIDGET_KEY = new KeyMapping(
            "key.spotihud.open_widget",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_M,
            "key.categories.spotihud"
    );

    public static final KeyMapping OPEN_EDITOR_KEY = new KeyMapping(
            "key.spotihud.open_editor",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            "key.categories.spotihud"
    );

    public static final KeyMapping OPEN_HUD_EDIT_KEY = new KeyMapping(
            "key.spotihud.open_hud_edit",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "key.categories.spotihud"
    );

    public SpotiHudForgeMod() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onClientSetup);
        MinecraftForge.EVENT_BUS.addListener(this::onClientTick);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        CONTROLLER.startPolling();
    }

    private void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // İsteğe bağlı: CONTROLLER içindeki alan/metot adlarına göre parça ve ses çubuklarını besle
        // MUSIC_HUD_WIDGET.setTrack(CONTROLLER.getTrackTitle(), CONTROLLER.getArtistName(), CONTROLLER.getCoverLocation());
        // MUSIC_HUD_WIDGET.tick(CONTROLLER.getAudioBars(), 0.05f);

        while (OPEN_WIDGET_KEY.consumeClick()) {
            mc.setScreen(new SpotifyWidgetScreen(CONTROLLER));
        }
        while (OPEN_EDITOR_KEY.consumeClick()) {
            mc.setScreen(new WidgetEditorScreen(CONTROLLER, WIDGET_MANAGER));
        }
        while (OPEN_HUD_EDIT_KEY.consumeClick()) {
            mc.setScreen(new HudEditScreen(MUSIC_HUD_WIDGET));
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("spotihud_overlay", HUD_OVERLAY);
        }

        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(OPEN_WIDGET_KEY);
            event.register(OPEN_EDITOR_KEY);
            event.register(OPEN_HUD_EDIT_KEY);
        }
    }
}
