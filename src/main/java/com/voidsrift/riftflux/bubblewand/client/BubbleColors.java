package com.voidsrift.riftflux.bubblewand.client;

final class BubbleColors {
    private static final float[][] PALETTE = {
            {0xD3 / 255.0F, 0xA4 / 255.0F, 0xF7 / 255.0F},
            {0xF3 / 255.0F, 0xC1 / 255.0F, 0xF0 / 255.0F},
            {0xA2 / 255.0F, 0xC0 / 255.0F, 0xF8 / 255.0F},
            {0xA2 / 255.0F, 0xF8 / 255.0F, 0xDF / 255.0F}
    };

    private BubbleColors() {
    }

    static void sample(float phase, float[] result) {
        float wrapped = phase - (float) Math.floor(phase);
        float scaled = wrapped * PALETTE.length;
        int index = (int) Math.floor(scaled);
        float delta = scaled - index;
        float[] start = PALETTE[index];
        float[] end = PALETTE[(index + 1) % PALETTE.length];
        result[0] = start[0] + (end[0] - start[0]) * delta;
        result[1] = start[1] + (end[1] - start[1]) * delta;
        result[2] = start[2] + (end[2] - start[2]) * delta;
    }
}
