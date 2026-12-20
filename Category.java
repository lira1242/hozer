package dev.dexter.module;

public enum Category { COMBAT("Combat"), RENDER("Render"), MOVEMENT("Movement"), PLAYER("Player"), MISC("Misc");
    public final String label;
    Category(String label) { this.label = label; }
}
