package com.voidsrift.riftflux.dualhotbar;

import net.minecraft.client.settings.KeyBinding;

public final class DualHotbarInput {
    public static KeyBinding selectKey;
    private static int lastKey = -1;
    private static long doubleTapDeadline;

    private DualHotbarInput() {
    }

    public static void reset() {
        lastKey = -1;
        doubleTapDeadline = 0;
    }

    public static int select(int currentSlot, int requestedSlot, boolean modifierDown, long now) {
        int size = DualHotbarState.getClientHotbarSize();
        if (size <= 9) {
            return requestedSlot;
        }
        int selected = requestedSlot;
        if (DualHotbarConfig.keyCombo && modifierDown) {
            selected += 9;
        } else if (DualHotbarConfig.doubleTap && lastKey == requestedSlot
                && now - doubleTapDeadline < 0 && currentSlot >= 0 && currentSlot < size
                && currentSlot % 9 == requestedSlot) {
            selected = (currentSlot + 9) % size;
        }
        lastKey = requestedSlot;
        doubleTapDeadline = now + DualHotbarConfig.doubleTapTime * 1_000_000L;
        return selected;
    }
}
