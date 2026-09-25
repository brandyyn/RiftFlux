package com.voidsrift.riftflux.dimensiontransition;

final class DimensionTransitionRoute {
    enum Direction {
        DOWN,
        UP
    }

    enum CoordinateMode {
        EQUIVALENT,
        EXACT,
        BED_THEN_WORLD_SPAWN,
        WORLD_SPAWN
    }

    final int id;
    final int sourceDimension;
    final Direction direction;
    final int triggerY;
    final int destinationDimension;
    final int arrivalY;
    final CoordinateMode coordinateMode;
    final boolean allowMidairArrival;
    final DimensionTransitionAccessRule requiredItemRule;

    DimensionTransitionRoute(
            int id,
            int sourceDimension,
            Direction direction,
            int triggerY,
            int destinationDimension,
            int arrivalY,
            CoordinateMode coordinateMode,
            boolean allowMidairArrival,
            DimensionTransitionAccessRule requiredItemRule
    ) {
        this.id = id;
        this.sourceDimension = sourceDimension;
        this.direction = direction;
        this.triggerY = triggerY;
        this.destinationDimension = destinationDimension;
        this.arrivalY = arrivalY;
        this.coordinateMode = coordinateMode;
        this.allowMidairArrival = allowMidairArrival;
        this.requiredItemRule = requiredItemRule;
    }

    boolean isTriggered(double y, double motionY, double previousY, boolean hasPreviousY) {
        boolean movingTowardTrigger = direction == Direction.DOWN
                ? motionY < 0.0D && y <= triggerY
                : motionY > 0.0D && y >= triggerY;
        if (movingTowardTrigger || !hasPreviousY) {
            return movingTowardTrigger;
        }

        return direction == Direction.DOWN
                ? previousY > triggerY && y <= triggerY
                : previousY < triggerY && y >= triggerY;
    }
}
