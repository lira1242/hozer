package dev.dexter.module.impl;

import dev.dexter.module.*;

public final class AutoRespawn extends Module {
    public AutoRespawn() { super("AutoRespawn", "Respawns immediately after death.", Category.PLAYER); }
    @Override public void onTick() {
        if (mc.player != null && mc.player.isDead()) mc.player.requestRespawn();
    }
}
