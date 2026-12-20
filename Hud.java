package dev.dexter.ui;

import dev.dexter.DexterClient;
import dev.dexter.module.Module;
import dev.dexter.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Hud {
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean prevLmb;

    /** Counts left-clicks by polling GLFW once per tick. */
    public static void tickCps(long window) {
        boolean down = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (down && !prevLmb) clicks.addLast(System.currentTimeMillis());
        prevLmb = down;
    }
    private static int cps() {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.pollFirst();
        return clicks.size();
    }

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        String mark = DexterClient.NAME + "  |  " + mc.getSession().getUsername() + "  |  " + mc.getCurrentFps() + " FPS";
        int w = Glass.width(mark) + 16;
        Glass.panel(c, 8, 8, w, 20, 6);
        Glass.text(c, DexterClient.NAME, 16, 14, Glass.ACCENT);
        Glass.text(c, mark.substring(DexterClient.NAME.length()), 16 + Glass.width(DexterClient.NAME), 14, Glass.TEXT);

        String info = String.format("XYZ %.0f %.0f %.0f  |  CPS %d", mc.player.getX(), mc.player.getY(), mc.player.getZ(), cps());
        int iw = Glass.width(info) + 16;
        Glass.panel(c, 8, mc.getWindow().getScaledHeight() - 30, iw, 20, 6);
        Glass.text(c, info, 16, mc.getWindow().getScaledHeight() - 24, Glass.TEXT);

        List<Module> on = new ArrayList<>();
        for (Module m : ModuleManager.all()) if (m.enabled) on.add(m);
        on.sort(Comparator.comparingInt((Module m) -> Glass.width(m.name)).reversed());
        int y = 8, sw = mc.getWindow().getScaledWidth();
        for (Module m : on) {
            int mw = Glass.width(m.name) + 14;
            Glass.panel(c, sw - mw - 8, y, mw, 16, 5);
            c.fill(sw - 10, y + 4, sw - 8, y + 12, Glass.ACCENT);
            Glass.text(c, m.name, sw - mw - 1, y + 4, Glass.TEXT);
            y += 19;
        }
    }
}
