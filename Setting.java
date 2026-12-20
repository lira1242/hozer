package dev.dexter.module;

public final class Setting {
    public final String name;
    public final boolean isBool;
    public final double min, max;
    private double value;

    private Setting(String name, boolean isBool, double def, double min, double max) {
        this.name = name; this.isBool = isBool; this.value = def; this.min = min; this.max = max;
    }
    public static Setting bool(String name, boolean def) { return new Setting(name, true, def ? 1 : 0, 0, 1); }
    public static Setting num(String name, double def, double min, double max) { return new Setting(name, false, def, min, max); }

    public double get() { return value; }
    public boolean on() { return value >= 0.5; }
    public void set(double v) { value = isBool ? (v >= 0.5 ? 1 : 0) : Math.max(min, Math.min(max, v)); }
    public void toggle() { value = on() ? 0 : 1; }
}
