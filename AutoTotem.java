package dev.dexter.module.impl;

import dev.dexter.module.*;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public final class AutoTotem extends Module {
    private final Setting delay = add(Setting.num("Delay (ticks)", 2, 0, 20));
    private int cooldown;
    public AutoTotem() { super("AutoTotem", "Keeps a Totem of Undying in the off-hand.", Category.COMBAT); }

    @Override public void onTick() {
        var p = mc.player;
        if (p == null || mc.interactionManager == null) return;
        if (cooldown > 0) { cooldown--; return; }
        if (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        var inv = p.getInventory();
        for (int i = 0; i < 36; i++) {
            if (!inv.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) continue;
            int handlerSlot = i < 9 ? 36 + i : i; // hotbar 0-8 -> 36-44, main 9-35 -> 9-35
            mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, handlerSlot, 40, SlotActionType.SWAP, p);
            cooldown = (int) delay.get();
            return;
        }
    }
}
