package com.voidsrift.riftflux.morecreeps.item;

/**
 * {@code part} values passed to {@code CreepsEffects.spawn} by the item and projectile code. Values below 256 are
 * the 1.2.5 texture indices into the vanilla {@code gui/items.png} sheet exactly as the 1.2.5 {@code CREEPSFx*}
 * constructors received them (for example 7 and 11 for the ray blast, 13, 14 and 24 for the rocket trail). The
 * 1.2.5 mod's own particle sprites were ModLoader overrides with no fixed index; they use the ids below, in the
 * order {@code mod_MoreCreepsAndWeirdos} registered them.
 */
public final class CreepsParticleParts {
    /** 1.2.5 partBubble ({@code textures/items/bubble.png}). */
    public static final int BUBBLE = 256;
    /** 1.2.5 partWhite ({@code textures/items/smoke.png}). */
    public static final int WHITE = 257;
    /** 1.2.5 partRed ({@code textures/items/red.png}). */
    public static final int RED = 258;
    /** 1.2.5 partBlack ({@code textures/items/black.png}). */
    public static final int BLACK = 259;
    /** 1.2.5 partYellow ({@code textures/items/yellow.png}). */
    public static final int YELLOW = 260;
    /** 1.2.5 partBlue ({@code textures/items/partblue.png}). */
    public static final int BLUE = 261;
    /** 1.2.5 partShrink ({@code textures/items/partshrink.png}). */
    public static final int SHRINK = 262;
    /** 1.2.5 partBarf ({@code textures/items/partbarf.png}). */
    public static final int BARF = 263;
    /** 1.2.5 partSkull ({@code textures/items/partskull.png}). */
    public static final int SKULL = 264;

    private CreepsParticleParts() {
    }
}
