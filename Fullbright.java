package dev.dexter.module.impl;

import dev.dexter.module.*;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Client-side Night Vision effect (not sent to the server). */
public final class Fullbright extends Module {
    public Fullbright() { super("Fullbright", "Full brightness via client-side night vision.", Category.RENDER); }
    @Override public void onTick() {
        var p = mc.player;
        if (p == null) return;
        StatusEffectInstance cur = p.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (cur == null || cur.getDuration() < 400)
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1000, 0, false, false, false));
    }
    @Override protected void onDisable() {
        if (mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
    }
}
