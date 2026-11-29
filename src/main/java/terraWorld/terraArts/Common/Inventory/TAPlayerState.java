package terraWorld.terraArts.Common.Inventory;

/**
 * In-memory runtime state for one player's TerraArts accessories.
 *
 * These values change every tick and only matter while the player is loaded,
 * so they live on the cached InventoryArtifacts instead of entity NBT.  Only
 * Sun Stone absorption ownership is persisted (see TAUtils), because vanilla
 * persists the absorption amount itself.
 */
public final class TAPlayerState {
    /** Deadline value meaning no fluid-walking allowance is running. */
    public static final long NO_DEADLINE = Long.MIN_VALUE;
    /** Pool value meaning the pool has never been drawn on and is full. */
    public static final int FULL = -1;

    public boolean doubleJumpUsed;
    public boolean doubleJumpFallProtection;
    public int flightTicks;
    /** Server: jump held for flight, reported by the client on its edges. */
    public boolean flightHeld;
    public int sprintTicks;
    public int lavaTicks = FULL;
    public int divingAir = FULL;
    public long waterWalkEnd = NO_DEADLINE;
    public long lavaWalkEnd = NO_DEADLINE;
    public boolean ankhBlocking;
    public boolean ankhManaDepleted;

    /** Sun Stone absorption mirror; loaded from NBT on first use. */
    public boolean absorptionLoaded;
    public boolean absorptionActive;
    public float absorptionOwned;
}
