package com.voidsrift.riftflux.mixinhooks;

/** Added to {@code EntityMinecart} by the Minecart module: the cart's paint and pattern. */
public interface ICartPattern {
    /** Dye colour (0-15) the cart is painted, or -1 when unpainted. */
    int riftflux$getPaint();

    /** Dye colour (0-15) of the pattern. */
    int riftflux$getPatternColor();

    /** Pattern name, or null for none. */
    String riftflux$getPattern();

    void riftflux$setPattern(int base, int patternColor, String pattern);

    boolean riftflux$hasPattern();
}
