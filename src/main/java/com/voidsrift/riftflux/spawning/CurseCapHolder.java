package com.voidsrift.riftflux.spawning;

/**
 * Mirror of "this entity has the Gravestone curse", kept by
 * {@code MixinEntityLivingBase_CurseCapFlag} from potion add/expire/remove callbacks and the NBT load,
 * so the natural spawner reads a field instead of looking the effect up in the potion map.
 */
public interface CurseCapHolder {
    boolean riftflux$isCursed();
}
