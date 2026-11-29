package com.voidsrift.riftflux.minecart;

import com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Puts a Wooden Minecart in a player's Cart Bauble slot the first time they join. Remembered in the player's
 * persisted data, so it happens once per player, not again after death. Registered on the FML bus.
 */
public final class StarterCart {
    private static final String GIVEN_TAG = "RiftFluxStarterCart";

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        EntityPlayer player = event.player;
        if (player.worldObj.isRemote || MinecartContent.woodenMinecart == null) {
            return;
        }
        NBTTagCompound data = ((EntityCustomDataAccessor) player).riftflux$getCustomEntityDataOrNull();
        if (data != null && data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).getBoolean(GIVEN_TAG)) {
            return;
        }
        // False only while the bauble inventory is not ready; then try again at the next login.
        if (!CartBaubles.equipStarterCart(player, new ItemStack(MinecartContent.woodenMinecart))) {
            return;
        }
        NBTTagCompound entityData = player.getEntityData();
        NBTTagCompound persisted = entityData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        persisted.setBoolean(GIVEN_TAG, true);
        entityData.setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
    }
}
