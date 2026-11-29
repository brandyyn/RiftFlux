package addonMasters;

import addonMasters.items.ItemCrystal;
import com.voidsrift.riftflux.pets.PetRosterData;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterService;
import java.util.UUID;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;

/** Server-side Beastmaster taming, crystal storage, and summon lifecycle. */
public final class BeastMasterPetService {
    public static final String TAME_TAG = PetRosterService.BEASTMASTER_TAME_TAG;
    public static final String OWNER_MOST_TAG = PetRosterService.BEASTMASTER_OWNER_MOST_TAG;
    public static final String OWNER_LEAST_TAG = PetRosterService.BEASTMASTER_OWNER_LEAST_TAG;
    public static final String CRYSTAL_PET_TAG = "BeastmasterPet";
    public static final String CRYSTAL_SNAPSHOT_TAG = "PetSnapshot";
    public static final String CRYSTAL_UUID_MOST_TAG = "PetUUIDMost";
    public static final String CRYSTAL_UUID_LEAST_TAG = "PetUUIDLeast";
    public static final String ACTIVE_MOST_TAG = "RiftFluxBeastmasterActiveMost";
    public static final String ACTIVE_LEAST_TAG = "RiftFluxBeastmasterActiveLeast";

    private BeastMasterPetService() {
    }

    public static boolean isBeastmaster(EntityPlayer player) {
        return player != null
                && rpgInventory.RpgInventoryMod.playerHasClass(player, RpgMastersAddon.CLASSBEASTMASTER);
    }

    /** Handles the Beastmaster Axe's entity interaction on the server. */
    public static boolean tameWithAxe(EntityPlayer player, EntityLivingBase target) {
        if (player == null || target == null || target.isDead
                || !isBeastmaster(player) || target == player
                || target instanceof EntityPlayer
                || PetRosterService.isOwnedPet(target)) {
            return false;
        }
        if (player.worldObj.isRemote) {
            return true;
        }

        setOwner(target, player);
        PetRosterEntry entry = PetRosterService.track(target, true);
        ItemStack emptyCrystal = findEmptyCrystal(player);
        // A crystal can only reconstruct an entity that has a registered save id.  The
        // tame itself still succeeds for custom/unregistered creatures; they remain in
        // the world as the player's pet instead of being discarded.
        if (emptyCrystal != null && entry != null && entry.entitySnapshot != null
                && entry.entitySnapshot.hasKey("id")) {
            writeCrystal(emptyCrystal, target, entry);
            target.setDead();
            player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.beastmaster_pet_captured_in_a_crystal"));
        } else {
            player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.creature_tamed_as_your_beastmaster_pet"));
        }
        return true;
    }

    public static boolean isBeastmasterTamed(EntityLivingBase entity) {
        // Runs for every mob that targets a player: read Forge data without creating it.
        net.minecraft.nbt.NBTTagCompound data = entity == null ? null : PetRosterService.peekForgeData(entity);
        return data != null && data.getBoolean(TAME_TAG)
                && data.hasKey(OWNER_MOST_TAG)
                && data.hasKey(OWNER_LEAST_TAG);
    }

    public static UUID getOwnerUuid(EntityLivingBase entity) {
        if (!isBeastmasterTamed(entity)) {
            return null;
        }
        return new UUID(entity.getEntityData().getLong(OWNER_MOST_TAG),
                entity.getEntityData().getLong(OWNER_LEAST_TAG));
    }

    /** Revalidates the equipped crystal only at player lifecycle boundaries. */
    public static void ensureActiveFromInventory(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        rpgInventory.gui.rpginv.PlayerRpgInventory inventory =
                rpgInventory.gui.rpginv.PlayerRpgInventory.get(player);
        if (inventory != null) {
            ensureActive(player, inventory.getCrystal());
        }
    }

    public static void ensureActive(EntityPlayer player, ItemStack crystal) {
        if (player == null || crystal == null || player.worldObj.isRemote
                || !isBeastmaster(player) || !ItemCrystal.isFilled(crystal)
                || !(player instanceof EntityPlayerMP)) {
            return;
        }
        UUID petUuid = getCrystalPetUuid(crystal);
        if (petUuid == null) {
            return;
        }
        UUID active = getActivePetUuid(player);
        PetRosterData data = PetRosterData.get(player.worldObj);
        PetRosterEntry entry = data == null ? null : data.get(petUuid);
        if (entry == null || !player.getUniqueID().equals(entry.ownerUuid)) {
            return;
        }
        EntityLivingBase live = PetRosterService.findEntity(entry, false);
        if (active != null && active.equals(petUuid) && live != null) {
            return;
        }
        if (PetRosterService.summon((EntityPlayerMP) player, entry)
                == PetRosterService.TeleportResult.SUCCESS) {
            setActivePetUuid(player, petUuid);
        }
    }

    /** Called by RPGInventory whenever the canonical gem/charm slot changes. */
    public static void onCrystalSlotChanged(EntityPlayer player, ItemStack previous, ItemStack current) {
        if (player == null || player.worldObj.isRemote || previous == current) {
            return;
        }
        if (ItemCrystal.isFilled(previous)) {
            storeActive(player, previous);
        }
        if (ItemCrystal.isFilled(current)) {
            ensureActive(player, current);
        }
    }

    public static void storeActive(EntityPlayer player, ItemStack crystal) {
        if (player == null || crystal == null || player.worldObj.isRemote
                || !ItemCrystal.isFilled(crystal)) {
            return;
        }
        UUID petUuid = getCrystalPetUuid(crystal);
        UUID active = getActivePetUuid(player);
        if (petUuid == null || !petUuid.equals(active)) {
            return;
        }
        PetRosterData data = PetRosterData.get(player.worldObj);
        PetRosterEntry entry = data == null ? null : data.get(petUuid);
        EntityLivingBase live = entry == null ? null : PetRosterService.findEntity(entry, false);
        if (entry != null && live != null) {
            PetRosterService.captureEntitySnapshot(entry, live);
            data.put(entry);
            live.setDead();
            writeCrystal(crystal, live, entry);
        }
        clearActivePetUuid(player);
    }

    /** Crystal breaks when its summoned pet dies; the corpse remains revivable. */
    public static void breakCrystalForDeadPet(EntityLivingBase pet) {
        if (!isBeastmasterTamed(pet)) {
            return;
        }
        UUID ownerUuid = getOwnerUuid(pet);
        EntityPlayer owner = findOnlinePlayer(ownerUuid);
        if (owner == null) {
            return;
        }
        rpgInventory.gui.rpginv.PlayerRpgInventory inventory =
                rpgInventory.gui.rpginv.PlayerRpgInventory.get(owner);
        if (inventory == null) {
            return;
        }
        ItemStack crystal = inventory.getCrystal();
        if (ItemCrystal.isFilled(crystal) && pet.getUniqueID().equals(getCrystalPetUuid(crystal))) {
            inventory.setInventorySlotContents(6, null);
        }
        if (pet.getUniqueID().equals(getActivePetUuid(owner))) {
            clearActivePetUuid(owner);
        }
    }

    public static UUID getCrystalPetUuid(ItemStack crystal) {
        if (!ItemCrystal.isFilled(crystal)) {
            return null;
        }
        NBTTagCompound tag = crystal.getTagCompound();
        return new UUID(tag.getLong(CRYSTAL_UUID_MOST_TAG), tag.getLong(CRYSTAL_UUID_LEAST_TAG));
    }

    private static ItemStack findEmptyCrystal(EntityPlayer player) {
        rpgInventory.gui.rpginv.PlayerRpgInventory inventory =
                rpgInventory.gui.rpginv.PlayerRpgInventory.get(player);
        ItemStack equipped = inventory == null ? null : inventory.getCrystal();
        if (equipped != null && equipped.getItem() == RpgMastersAddon.crystal
                && isEmptyCrystal(equipped)) {
            return equipped;
        }
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack != null && stack.getItem() == RpgMastersAddon.crystal && isEmptyCrystal(stack)) {
                return stack;
            }
        }
        return null;
    }

    private static boolean isEmptyCrystal(ItemStack stack) {
        return stack != null && stack.getItemDamage() == 0 && !ItemCrystal.isFilled(stack)
                && (!stack.hasTagCompound() || !stack.getTagCompound().hasKey("RPGPetInfo", 10));
    }

    private static void setOwner(EntityLivingBase entity, EntityPlayer player) {
        UUID owner = player.getUniqueID();
        NBTTagCompound data = entity.getEntityData();
        data.setBoolean(TAME_TAG, true);
        data.setLong(OWNER_MOST_TAG, owner.getMostSignificantBits());
        data.setLong(OWNER_LEAST_TAG, owner.getLeastSignificantBits());
        if (entity instanceof EntityTameable) {
            EntityTameable tameable = (EntityTameable) entity;
            tameable.func_152115_b(owner.toString());
            tameable.setTamed(true);
            tameable.setSitting(false);
        } else if (entity instanceof EntityHorse) {
            EntityHorse horse = (EntityHorse) entity;
            horse.setHorseTamed(true);
        }
    }

    private static void writeCrystal(ItemStack crystal, EntityLivingBase pet, PetRosterEntry entry) {
        NBTTagCompound tag = crystal.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
        }
        tag.setBoolean(CRYSTAL_PET_TAG, true);
        tag.setLong(CRYSTAL_UUID_MOST_TAG, entry.petUuid.getMostSignificantBits());
        tag.setLong(CRYSTAL_UUID_LEAST_TAG, entry.petUuid.getLeastSignificantBits());
        tag.setTag(CRYSTAL_SNAPSHOT_TAG, entry.entitySnapshot.copy());
        tag.setString("PetType", entry.entityType == null ? "" : entry.entityType);
        tag.setString("PetName", entry.name == null ? pet.getCommandSenderName() : entry.name);
        crystal.setItemDamage(0);
        crystal.setTagCompound(tag);
    }

    private static UUID getActivePetUuid(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        return data.hasKey(ACTIVE_MOST_TAG) && data.hasKey(ACTIVE_LEAST_TAG)
                ? new UUID(data.getLong(ACTIVE_MOST_TAG), data.getLong(ACTIVE_LEAST_TAG)) : null;
    }

    private static void setActivePetUuid(EntityPlayer player, UUID uuid) {
        player.getEntityData().setLong(ACTIVE_MOST_TAG, uuid.getMostSignificantBits());
        player.getEntityData().setLong(ACTIVE_LEAST_TAG, uuid.getLeastSignificantBits());
    }

    private static void clearActivePetUuid(EntityPlayer player) {
        player.getEntityData().removeTag(ACTIVE_MOST_TAG);
        player.getEntityData().removeTag(ACTIVE_LEAST_TAG);
    }

    private static EntityPlayer findOnlinePlayer(UUID uuid) {
        if (uuid == null || MinecraftServer.getServer() == null
                || MinecraftServer.getServer().getConfigurationManager() == null) {
            return null;
        }
        for (Object object : MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
            if (object instanceof EntityPlayer && uuid.equals(((EntityPlayer) object).getUniqueID())) {
                return (EntityPlayer) object;
            }
        }
        return null;
    }
}
