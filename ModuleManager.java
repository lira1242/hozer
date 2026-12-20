package dev.dexter.module;

import dev.dexter.module.impl.*;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private static final Set<Integer> held = new HashSet<>();

    public static void init() {
        Collections.addAll(MODULES,
            new KillAura(), new AutoTotem(),
            new EntityEsp(), new ItemEsp(), new Fullbright(),
            new Fly(), new Sprint(),
            new AutoRespawn());
    }
    public static List<Module> all() { return MODULES; }
    public static List<Module> in(Category c) {
        List<Module> r = new ArrayList<>();
        for (Module m : MODULES) if (m.category == c) r.add(m);
        return r;
    }

    public static void tick(long window, boolean noScreen) {
        if (noScreen) {
            for (Module m : MODULES) {
                if (m.key < 0) continue;
                boolean down = GLFW.glfwGetKey(window, m.key) == GLFW.GLFW_PRESS;
                if (down && held.add(m.key)) m.toggle();
                else if (!down) held.remove(m.key);
            }
        }
        for (Module m : MODULES) if (m.enabled) m.onTick();
    }
}
