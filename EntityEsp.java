package dev.dexter.module.impl;

import dev.dexter.module.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

/** Client-side glow outline on living entities. */
public final class EntityEsp extends Module {
    private final Setting players = add(Setting.bool("Players", true));
    private final Setting mobs = add(Setting.bool("Mobs", true));
    public EntityEsp() { super("ESP", "Outlines entities through walls.", Category.RENDER); }

    @Override public void onTick() {
        if (mc.world == null) return;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity) || e == mc.player) continue;
            boolean isPlayer = e instanceof net.minecraft.entity.player.PlayerEntity;
            e.setGlowing(isPlayer ? players.on() : mobs.on());
        }
    }
    @Override protected void onDisable() {
        if (mc.world == null) return;
        for (Entity e : mc.world.getEntities()) if (e instanceof LivingEntity && e != mc.player) e.setGlowing(false);
    }
}
