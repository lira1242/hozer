package dev.dexter.ui;

import dev.dexter.Config;
import dev.dexter.module.Category;
import dev.dexter.module.Module;
import dev.dexter.module.ModuleManager;
import dev.dexter.module.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Glass ClickGUI. Input is polled from GLFW in render() instead of overriding mouse callbacks,
 * so it does not depend on the per-version Screen mouse event signatures.
 * Left click: toggle module / bool setting. Right click: expand settings. Drag header: move window.
 * Drag a slider: change a number setting. Search box filters modules by name.
 */
public final class ClickGuiScreen extends Screen {
    private static final int W = 124, HEAD = 22, ROW = 18, SROW = 16;
    private final Set<Module> expanded = new HashSet<>();
    private TextFieldWidget search;
    private boolean prevL, prevR;
    private Category dragCat; private int dragDx, dragDy;
    private Setting slider; private int sliderX, sliderW;

    public ClickGuiScreen() { super(Text.literal("Dexter")); }

    @Override protected void init() {
        search = new TextFieldWidget(textRenderer, width / 2 - 80, height - 30, 160, 18, Text.literal("Поиск"));
        search.setPlaceholder(Text.literal("Поиск модулей..."));
        addDrawableChild(search);
        setInitialFocus(search);
    }

    @Override public void renderBackground(DrawContext c, int mx, int my, float delta) {
        c.fillGradient(0, 0, width, height, 0x88050A18, 0xCC0B1A3A);
    }
    @Override public boolean shouldPause() { return false; }
    @Override public void removed() { Config.save(); }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c, mx, my, delta);
        long win = client.getWindow().getHandle();
        boolean L = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean R = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean pressL = L && !prevL, pressR = R && !prevR;
        prevL = L; prevR = R;
        if (!L) { dragCat = null; slider = null; }
        String q = search.getText().trim().toLowerCase();

        int idx = 0;
        for (Category cat : Category.values()) {
            int[] pos = Config.data.windows.computeIfAbsent(cat.name(), k -> new int[]{20 + (idx0(cat)) * (W + 10), 20});
            if (dragCat == cat) { pos[0] = mx - dragDx; pos[1] = my - dragDy; }
            int x = pos[0], y = pos[1];

            List<Module> mods = ModuleManager.in(cat).stream().filter(m -> q.isEmpty() || m.name.toLowerCase().contains(q)).toList();
            int h = HEAD + 4;
            for (Module m : mods) { h += ROW; if (expanded.contains(m)) h += SROW * m.settings.size(); }

            Glass.panel(c, x, y, W, h, 8);
            Glass.text(c, cat.label, x + 10, y + 7, Glass.TEXT);
            c.fill(x + 8, y + HEAD - 2, x + W - 8, y + HEAD - 1, Glass.ACCENT_DIM);
            if (pressL && Glass.inside(mx, my, x, y, W, HEAD)) { dragCat = cat; dragDx = mx - x; dragDy = my - y; }

            int ry = y + HEAD + 2;
            for (Module m : mods) {
                boolean hover = Glass.inside(mx, my, x + 4, ry, W - 8, ROW);
                if (m.enabled) Glass.rounded(c, x + 4, ry, W - 8, ROW - 2, 4, 0x883D8BFF);
                else if (hover) Glass.rounded(c, x + 4, ry, W - 8, ROW - 2, 4, 0x33FFFFFF);
                Glass.text(c, m.name, x + 10, ry + 5, m.enabled ? Glass.TEXT : Glass.TEXT_DIM);
                if (!m.settings.isEmpty()) Glass.text(c, expanded.contains(m) ? "-" : "+", x + W - 16, ry + 5, Glass.TEXT_DIM);
                if (hover && dragCat == null) {
                    if (pressL) m.toggle();
                    if (pressR && !m.settings.isEmpty()) { if (!expanded.remove(m)) expanded.add(m); }
                }
                ry += ROW;
                if (expanded.contains(m)) {
                    for (Setting s : m.settings) {
                        int sx = x + 8, sw = W - 16;
                        boolean sh = Glass.inside(mx, my, sx, ry, sw, SROW);
                        if (s.isBool) {
                            Glass.text(c, s.name, sx + 4, ry + 4, Glass.TEXT_DIM);
                            Glass.rounded(c, x + W - 26, ry + 3, 14, 9, 4, s.on() ? Glass.ACCENT : 0x55FFFFFF);
                            if (sh && pressL && dragCat == null) s.toggle();
                        } else {
                            double f = (s.get() - s.min) / (s.max - s.min);
                            Glass.rounded(c, sx, ry + SROW - 5, sw, 3, 1, 0x44FFFFFF);
                            Glass.rounded(c, sx, ry + SROW - 5, Math.max(2, (int) (sw * f)), 3, 1, Glass.ACCENT);
                            Glass.text(c, s.name + ": " + String.format("%.1f", s.get()), sx + 2, ry + 1, Glass.TEXT_DIM);
                            if (sh && pressL && dragCat == null) { slider = s; sliderX = sx; sliderW = sw; }
                        }
                        if (slider == s) s.set(s.min + (s.max - s.min) * Math.max(0, Math.min(1, (mx - sliderX) / (double) sliderW)));
                        ry += SROW;
                    }
                }
            }
            idx++;
        }
        super.render(c, mx, my, delta);
    }

    private static int idx0(Category c) { return c.ordinal(); }
}
