package dev.dexter.module.impl;

import dev.dexter.module.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Hand;

/** Attacks the nearest hostile mob in range. Players and passive animals are never targeted. */
public final class KillAura extends Module {
    private final Setting range = add(Setting.num("Range", 3.5, 2, 6));
    public KillAura() { super("KillAura", "Attacks nearby hostile mobs (never players).", Category.COMBAT); }

    @Override public void onTick() {
        var p = mc.player; var w = mc.world;
        if (p == null || w == null || mc.interactionManager == null || p.isDead()) return;
        if (p.getAttackCooldownProgress(0.5f) < 1.0f) return;
        Entity best = null; double bestD = range.get() * range.get();
        for (Entity e : w.getEntities()) {
            if (!(e instanceof HostileEntity h) || !h.isAlive()) continue;
            double d = p.squaredDistanceTo(h);
            if (d <= bestD) { bestD = d; best = h; }
        }
        if (best == null) return;
        mc.interactionManager.attackEntity(p, best);
        p.swingHand(Hand.MAIN_HAND);
    }
}
