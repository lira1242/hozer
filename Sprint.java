package dev.dexter.module.impl;

import dev.dexter.module.*;

public final class Sprint extends Module {
    public Sprint() { super("Sprint", "Sprints automatically while walking forward.", Category.MOVEMENT); }
    @Override public void onTick() {
        var p = mc.player;
        if (p == null || p.isSneaking() || p.horizontalCollision) return;
        if (mc.options.forwardKey.isPressed() && p.getHungerManager().getFoodLevel() > 6) p.setSprinting(true);
    }
}
