package dev.dexter;

import dev.dexter.module.ModuleManager;
import dev.dexter.ui.ClickGuiScreen;
import dev.dexter.ui.Hud;
import dev.dexter.ui.MainMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import org.lwjgl.glfw.GLFW;

public final class DexterClient implements ClientModInitializer {
    public static final String NAME = "DEXTER";
    private static boolean prevGuiKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        ModuleManager.init();
        Config.applyToModules();
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> Hud.render(ctx));
        ClientTickEvents.END_CLIENT_TICK.register(DexterClient::tick);
        Runtime.getRuntime().addShutdownHook(new Thread(Config::save));
    }

    private static void tick(MinecraftClient mc) {
        if (mc.currentScreen instanceof TitleScreen) {
            mc.setScreen(new MainMenuScreen());
        }
        long handle = mc.getWindow().getHandle();
        boolean gui = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (gui && !prevGuiKey && mc.currentScreen == null) mc.setScreen(new ClickGuiScreen());
        prevGuiKey = gui;
        Hud.tickCps(handle);
        if (mc.player == null || mc.world == null) return;
        ModuleManager.tick(handle, mc.currentScreen == null);
    }
}
