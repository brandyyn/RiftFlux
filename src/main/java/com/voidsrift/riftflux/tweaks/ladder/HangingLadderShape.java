package com.voidsrift.riftflux.tweaks.ladder;

import net.minecraft.util.AxisAlignedBB;

/** Immutable local bounds shared by collision, selection and climb contact. */
public final class HangingLadderShape {
    // Entity.moveEntity shrinks its block-callback search by 0.001 on each side.
    // Inset the solid slab slightly farther so contact from either side still
    // enters this block's callback cell instead of stopping outside it.
    private static final double EDGE_INSET = 0.002D;
    private static final double THICKNESS = 0.125D;
    private static final double CONTACT_EPSILON = 0.001D;
    private static final HangingLadderShape[] SHAPES = {
            new HangingLadderShape(EDGE_INSET, 1.0D - THICKNESS, 1.0D - EDGE_INSET, 1.0D - EDGE_INSET, false),
            new HangingLadderShape(EDGE_INSET, EDGE_INSET, 1.0D - EDGE_INSET, THICKNESS, false),
            new HangingLadderShape(1.0D - THICKNESS, EDGE_INSET, 1.0D - EDGE_INSET, 1.0D - EDGE_INSET, true),
            new HangingLadderShape(EDGE_INSET, EDGE_INSET, THICKNESS, 1.0D - EDGE_INSET, true)
    };

    /** Whole-block trunk face for log climbing with full-size logs. */
    public static final HangingLadderShape FULL_TRUNK = new HangingLadderShape(0.0D, 0.0D, 1.0D, 1.0D, false);
    /** Trunk face for ThinTrunks logs, inset 1/32 on each side to match their player collision box. */
    public static final HangingLadderShape THIN_TRUNK =
            new HangingLadderShape(0.03125D, 0.03125D, 0.96875D, 0.96875D, false);

    public final double minX;
    public final double minZ;
    public final double maxX;
    public final double maxZ;
    private final boolean normalAlongX;

    private HangingLadderShape(double minX, double minZ, double maxX, double maxZ, boolean normalAlongX) {
        this.minX = minX;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxZ = maxZ;
        this.normalAlongX = normalAlongX;
    }

    public static HangingLadderShape forMetadata(int metadata) {
        return metadata >= 2 && metadata <= 5 ? SHAPES[metadata - 2] : null;
    }

    public boolean touches(AxisAlignedBB entity, int x, int y, int z) {
        return entity.maxY > y && entity.minY < y + 1.0D
                && entity.maxX >= x + minX - CONTACT_EPSILON
                && entity.minX <= x + maxX + CONTACT_EPSILON
                && entity.maxZ >= z + minZ - CONTACT_EPSILON
                && entity.minZ <= z + maxZ + CONTACT_EPSILON;
    }

    public boolean inputIntoFace(AxisAlignedBB entity, int x, int z, double inputX, double inputZ) {
        // Use the contacted boundary, including the two narrow lateral edges.
        // Input parallel to a broad face must not turn a walk past it into ascent.
        boolean outsideX = entity.maxX <= x + minX + CONTACT_EPSILON
                || entity.minX >= x + maxX - CONTACT_EPSILON;
        boolean outsideZ = entity.maxZ <= z + minZ + CONTACT_EPSILON
                || entity.minZ >= z + maxZ - CONTACT_EPSILON;
        if (outsideX || outsideZ) {
            return (entity.maxX <= x + minX + CONTACT_EPSILON && inputX > 1.0E-4D)
                    || (entity.minX >= x + maxX - CONTACT_EPSILON && inputX < -1.0E-4D)
                    || (entity.maxZ <= z + minZ + CONTACT_EPSILON && inputZ > 1.0E-4D)
                    || (entity.minZ >= z + maxZ - CONTACT_EPSILON && inputZ < -1.0E-4D);
        }
        double normalInput = normalAlongX ? inputX : inputZ;
        double offset = normalAlongX
                ? x + (minX + maxX) * 0.5D - (entity.minX + entity.maxX) * 0.5D
                : z + (minZ + maxZ) * 0.5D - (entity.minZ + entity.maxZ) * 0.5D;
        return Math.abs(normalInput) > 1.0E-4D
                && (Math.abs(offset) <= CONTACT_EPSILON || normalInput * offset > 0.0D);
    }
}
