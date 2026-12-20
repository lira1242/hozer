package dev.dexter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.dexter.module.Module;
import dev.dexter.module.ModuleManager;
import dev.dexter.module.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class Config {
    public static final class ModData { public boolean enabled; public int key = -1; public Map<String, Double> values = new HashMap<>(); }
    public static final class Data { public Map<String, ModData> modules = new HashMap<>(); public Map<String, int[]> windows = new HashMap<>(); }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("dexter.json");
    public static Data data = new Data();

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data d = GSON.fromJson(Files.readString(FILE), Data.class);
                if (d != null) data = d;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[Dexter] config unreadable, using defaults: " + e);
        }
    }

    public static void applyToModules() {
        for (Module m : ModuleManager.all()) {
            ModData md = data.modules.get(m.name);
            if (md == null) continue;
            m.key = md.key;
            for (Setting s : m.settings) {
                Double v = md.values.get(s.name);
                if (v != null) s.set(v);
            }
            if (md.enabled) m.setEnabled(true);
        }
    }

    public static void save() {
        try {
            for (Module m : ModuleManager.all()) {
                ModData md = new ModData();
                md.enabled = m.enabled;
                md.key = m.key;
                for (Setting s : m.settings) md.values.put(s.name, s.get());
                data.modules.put(m.name, md);
            }
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[Dexter] config save failed: " + e);
        }
    }
}
