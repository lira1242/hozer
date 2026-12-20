package dev.dexter.ui;

import dev.dexter.DexterClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Main menu: all buttons in a column on the left, the client name on the right. */
public final class MainMenuScreen extends Screen {
    private static final String[] LABELS = {"Одиночная игра", "Сетевая игра", "Настройки", "Выход"};
    private static final int BX = 48, BW = 210, BH = 28, GAP = 8;
    private boolean prevL = true; // ignore the click that may have opened this screen

    public MainMenuScreen() { super(Text.literal("Dexter")); }

    @Override public void renderBackground(DrawContext c, int mx, int my, float delta) {
        c.fillGradient(0, 0, width, height, 0xFF050A18, 0xFF0E2A5C);
    }
    @Override public boolean shouldCloseOnEsc() { return false; }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c, mx, my, delta);
        boolean L = GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean press = L && !prevL;
        prevL = L;

        int total = LABELS.length * BH + (LABELS.length - 1) * GAP;
        int y0 = (height - total) / 2;
        for (int i = 0; i < LABELS.length; i++) {
            int y = y0 + i * (BH + GAP);
            boolean hover = Glass.inside(mx, my, BX, y, BW, BH);
            Glass.panel(c, BX, y, BW, BH, 8);
            if (hover) Glass.rounded(c, BX + 1, y + 1, BW - 2, BH - 2, 7, Glass.ACCENT_DIM);
            Glass.text(c, LABELS[i], BX + 16, y + (BH - 8) / 2, hover ? Glass.TEXT : Glass.TEXT_DIM);
            if (hover && press) activate(i);
        }

        float scale = 6f;
        int tw = (int) (Glass.width(DexterClient.NAME) * scale);
        int tx = width - tw - 70, ty = height / 2 - (int) (8 * scale / 2) - 8;
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(tx, ty);
        c.getMatrices().scale(scale, scale);
        Glass.text(c, DexterClient.NAME, 0, 0, Glass.ACCENT);
        c.getMatrices().popMatrix();
        String sub = "Client  |  Minecraft 1.21.11";
        Glass.text(c, sub, width - Glass.width(sub) - 70, ty + (int) (8 * scale) + 8, Glass.TEXT_DIM);
    }

    private void activate(int i) {
        switch (i) {
            case 0 -> client.setScreen(new SelectWorldScreen(this));
            case 1 -> client.setScreen(new MultiplayerScreen(this));
            case 2 -> client.setScreen(new OptionsScreen(this, client.options));
            default -> client.scheduleStop();
        }
    }
}
