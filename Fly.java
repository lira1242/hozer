package dev.dexter.module.impl;

import dev.dexter.module.*;

/** Test flight via the player abilities. Intended for singleplayer / your own server. */
public final class Fly extends Module {
    private final Setting speed = add(Setting.num("Speed", 2.0, 0.5, 10));
    public Fly() { super("Fly", "Creative-style flight (singleplayer test).", Category.MOVEMENT); }

    @Override public void onTick() {
        var p = mc.player;
        if (p == null) return;
        p.getAbilities().allowFlying = true;
        p.getAbilities().setFlySpeed((float) (speed.get() * 0.05));
    }
    @Override protected void onDisable() {
        var p = mc.player;
        if (p == null) return;
        p.getAbilities().setFlySpeed(0.05f);
        if (!p.isCreative() && !p.isSpectator()) { p.getAbilities().allowFlying = false; p.getAbilities().flying = false; }
    }
}
