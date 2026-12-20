package dev.dexter.module.impl;

import dev.dexter.module.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;

public final class ItemEsp extends Module {
    public ItemEsp() { super("Item ESP", "Outlines dropped items.", Category.RENDER); }
    @Override public void onTick() {
        if (mc.world == null) return;
        for (Entity e : mc.world.getEntities()) if (e instanceof ItemEntity) e.setGlowing(true);
    }
    @Override protected void onDisable() {
        if (mc.world == null) return;
        for (Entity e : mc.world.getEntities()) if (e instanceof ItemEntity) e.setGlowing(false);
    }
}
