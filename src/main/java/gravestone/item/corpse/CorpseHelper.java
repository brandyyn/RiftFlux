package gravestone.item.corpse;

import com.voidsrift.riftflux.avatar.appa.EntityFamiliar;
import com.voidsrift.riftflux.pets.PetRosterData;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterService;
import com.voidsrift.riftflux.pets.GhostPetState;
import gravestone.ModGraveStone;
import gravestone.core.GSItem;
import gravestone.core.logger.GSLogger;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

/** One exact corpse format for every supported pet and revivable villager. */
public abstract class CorpseHelper {
   public static final String ENTITY_DATA_TAG = "EntityData";
   private static final String CORPSE_CAPTURED_TAG = "RiftFluxCorpseCaptured";
   private static final String PET_NAME_TAG = "PetName";
   private static final String ENTITY_ID_TAG = "EntityId";
   private static final String REVIVAL_LEVEL_TAG = "RevivalLevel";
   private static final String VILLAGER_PROFESSION_TAG = "VillagerProfession";
   private static final String PET_ROSTER_TAG = "PetRoster";
   private static final int PET_REVIVAL_LEVEL = 7;
   private static final int HORSE_REVIVAL_LEVEL = 15;
   private static final int VILLAGER_REVIVAL_LEVEL = 20;

   public static List<ItemStack> createCorpse(EntityLivingBase entity) {
      List<ItemStack> result = new ArrayList<ItemStack>(1);
      if (entity == null) {
         return result;
      }

      String entityId = EntityList.getEntityString(entity);
      if (entityId == null || entityId.length() == 0) {
         GSLogger.logError("Cannot create a revivable corpse for unregistered entity class "
               + entity.getClass().getName());
         return result;
      }

      NBTTagCompound entityData = new NBTTagCompound();
      entity.writeToNBT(entityData);
      entityData.setString("id", entityId);

      NBTTagCompound corpseData = new NBTTagCompound();
      corpseData.setTag(ENTITY_DATA_TAG, entityData);
      corpseData.setString(ENTITY_ID_TAG, entityId);
      corpseData.setInteger(REVIVAL_LEVEL_TAG, getRevivalLevel(entity));

      String petName = getNamedPetName(entity);
      if (petName.length() != 0) {
         corpseData.setString(PET_NAME_TAG, petName);
      }
      if (entity instanceof EntityVillager) {
         corpseData.setInteger(VILLAGER_PROFESSION_TAG, ((EntityVillager)entity).getProfession());
      }
      PetRosterData roster = PetRosterData.get(entity.worldObj);
      PetRosterEntry rosterEntry = roster == null ? null : roster.get(entity.getUniqueID());
      if (rosterEntry != null) {
         corpseData.setTag(PET_ROSTER_TAG, rosterEntry.writeToNBT(true));
      }

      ItemStack corpse = new ItemStack(GSItem.corpse, 1, 0);
      corpse.setTagCompound(corpseData);
      result.add(corpse);
      // Mark after snapshot so revived pet does not inherit death-only state.
      entity.getEntityData().setBoolean(CORPSE_CAPTURED_TAG, true);
      return result;
   }

   public static boolean wasCaptured(EntityLivingBase entity) {
      return entity != null && entity.getEntityData().getBoolean(CORPSE_CAPTURED_TAG);
   }

   public static boolean hasSavedEntity(ItemStack corpse) {
      return corpse != null
            && corpse.getItem() == GSItem.corpse
            && corpse.hasTagCompound()
            && corpse.getTagCompound().hasKey(ENTITY_DATA_TAG)
            && corpse.getTagCompound().getCompoundTag(ENTITY_DATA_TAG).hasKey("id");
   }

   public static NBTTagCompound getSavedEntityData(ItemStack corpse) {
      return hasSavedEntity(corpse) ? corpse.getTagCompound().getCompoundTag(ENTITY_DATA_TAG) : null;
   }

   public static String getPetName(ItemStack corpse) {
      return corpse == null || !corpse.hasTagCompound() ? "" : getPetName(corpse.getTagCompound());
   }

   public static String getPetName(NBTTagCompound corpseData) {
      if (corpseData == null) {
         return "";
      }
      String name = corpseData.getString(PET_NAME_TAG);
      if (name.length() == 0 && corpseData.hasKey(ENTITY_DATA_TAG)) {
         name = corpseData.getCompoundTag(ENTITY_DATA_TAG).getString("CustomName");
      }
      return name;
   }

   /**
    * Returns the human-readable, localized type name stored by a corpse.
    * EntityList ids are registry ids (for example {@code MoCreatures.Board}),
    * not names intended for display.  Mod language files conventionally expose
    * those names as {@code entity.<id>.name}; keep the registry id only as a
    * final fallback when no translation is available.
    */
   public static String getEntityTypeName(ItemStack corpse) {
      return corpse == null || !corpse.hasTagCompound()
            ? ""
            : getEntityTypeName(corpse.getTagCompound());
   }

   public static String getEntityTypeName(NBTTagCompound corpseData) {
      if (corpseData == null) {
         return "";
      }

      String entityId = corpseData.getString(ENTITY_ID_TAG);
      if (entityId.length() == 0 && corpseData.hasKey(ENTITY_DATA_TAG)) {
         entityId = corpseData.getCompoundTag(ENTITY_DATA_TAG).getString("id");
      }
      return localizeEntityType(entityId);
   }

   /**
    * Gets the name to use before the localized "Corpse" suffix. Named pets
    * retain their nametag; unnamed pets use their localized entity type.
    */
   public static String getDisplaySubject(ItemStack corpse) {
      String petName = getPetName(corpse);
      return petName.length() == 0 ? getEntityTypeName(corpse) : petName;
   }

   private static String localizeEntityType(String entityId) {
      if (entityId == null || entityId.length() == 0) {
         return "";
      }

      String translationKey = entityId.startsWith("entity.")
            ? entityId
            : "entity." + entityId + ".name";
      String localized = ModGraveStone.proxy.getLocalizedEntityName(translationKey);
      if (isTranslated(localized, translationKey)) {
         return localized;
      }

      // A few older mods register the display key itself rather than the
      // vanilla entity.<id>.name form, so honor that form as well.
      localized = ModGraveStone.proxy.getLocalizedEntityName(entityId);
      if (isTranslated(localized, entityId)) {
         return localized;
      }

      int separator = entityId.lastIndexOf('.');
      String fallback = separator >= 0 && separator + 1 < entityId.length()
            ? entityId.substring(separator + 1)
            : entityId;
      return fallback.replace('_', ' ');
   }

   private static boolean isTranslated(String localized, String key) {
      return localized != null && localized.length() != 0 && !localized.equals(key);
   }

   public static void addInfo(List list, NBTTagCompound corpseData) {
      String name = getPetName(corpseData);
      if (name.length() != 0) {
         list.add(ModGraveStone.proxy.getLocalizedString("item.corpse.entity_name") + " " + name);
      }
      String entityTypeName = getEntityTypeName(corpseData);
      if (entityTypeName.length() != 0) {
         list.add(ModGraveStone.proxy.getLocalizedString("item.corpse.entity_type") + " "
               + entityTypeName);
      }
   }

   public static boolean revive(ItemStack corpse, World world, int x, int y, int z) {
      if (world == null || world.isRemote || !hasSavedEntity(corpse)) {
         return false;
      }

      NBTTagCompound entityData = (NBTTagCompound)getSavedEntityData(corpse).copy();
      entityData.removeTag("Pos");
      entityData.removeTag("Motion");
      entityData.removeTag("Rotation");
      entityData.removeTag("Dimension");
      entityData.removeTag("Riding");

      Entity restored = EntityList.createEntityFromNBT(entityData, world);
      if (!(restored instanceof EntityLivingBase)) {
         GSLogger.logError("Corpse entity " + entityData.getString("id") + " is not a living entity.");
         return false;
      }

       EntityLivingBase pet = (EntityLivingBase)restored;
       restoreTameableOwnership(pet, entityData);
       PetRosterService.applyRareCandyHealthBonus(pet);
       pet.isDead = false;
      pet.deathTime = 0;
      pet.hurtTime = 0;
      pet.fallDistance = 0.0F;
      pet.motionX = 0.0D;
      pet.motionY = 0.0D;
      pet.motionZ = 0.0D;
      pet.extinguish();
      pet.setHealth(pet.getMaxHealth());
      pet.setLocationAndAngles(
            (double)x + 0.5D,
            (double)(y + 1),
            (double)z + 0.5D,
            pet.rotationYaw,
            pet.rotationPitch
      );
      GhostPetState.rollForRevival(pet, world);
      if (!world.spawnEntityInWorld(pet)) {
         return false;
      }

      pet.addPotionEffect(new PotionEffect(Potion.regeneration.getId(), 300));
      PetRosterEntry restoredRosterEntry = PetRosterService.track(pet);
      if (restoredRosterEntry != null && corpse.getTagCompound().hasKey(PET_ROSTER_TAG)) {
         PetRosterEntry savedRosterEntry = PetRosterEntry.readFromNBT(
               corpse.getTagCompound().getCompoundTag(PET_ROSTER_TAG)
         );
         if (savedRosterEntry != null) {
            PetRosterService.updateEntryFromEntity(savedRosterEntry, pet);
            PetRosterService.applyMode(pet, savedRosterEntry.mode);
            PetRosterData roster = PetRosterData.get(world);
            if (roster != null) {
               roster.put(savedRosterEntry);
            }
         }
      }
      return true;
   }

   /**
    * EntityTameable normally restores this from OwnerUUID, but altar revival can
    * construct the entity through another registry path before the tameable NBT
    * hook runs. Reapply the saved owner before spawning so death graves and the
    * pet roster still see the revived pet as owned.
    */
   private static void restoreTameableOwnership(EntityLivingBase entity, NBTTagCompound entityData) {
      if (!(entity instanceof EntityTameable) || entityData == null) {
         return;
      }
      String ownerUuid = entityData.getString("OwnerUUID");
      if (ownerUuid != null && ownerUuid.length() != 0) {
         EntityTameable tameable = (EntityTameable)entity;
         tameable.func_152115_b(ownerUuid);
         tameable.setTamed(true);
      }
   }

   public static boolean isVillagerCorpse(ItemStack corpse) {
      return hasSavedEntity(corpse) && corpse.getTagCompound().hasKey(VILLAGER_PROFESSION_TAG);
   }

   public static int getVillagerProfession(ItemStack corpse) {
      return isVillagerCorpse(corpse) ? corpse.getTagCompound().getInteger(VILLAGER_PROFESSION_TAG) : 0;
   }

   public static boolean tryTakeExperience(EntityPlayer player, ItemStack corpse) {
      synchronized(player) {
         if (player.capabilities.isCreativeMode) {
            return true;
         }
         int requiredLevel = getRequiredLevel(corpse);
         if (player.experienceLevel < requiredLevel) {
            return false;
         }
         player.addExperienceLevel(-requiredLevel);
         return true;
      }
   }

   public static void refundExperience(EntityPlayer player, ItemStack corpse) {
      if (!player.capabilities.isCreativeMode) {
         player.addExperienceLevel(getRequiredLevel(corpse));
      }
   }

   public static int getRequiredLevel(ItemStack corpse) {
      return hasSavedEntity(corpse) ? corpse.getTagCompound().getInteger(REVIVAL_LEVEL_TAG) : 0;
   }

   private static int getRevivalLevel(EntityLivingBase entity) {
      if (entity instanceof EntityVillager) {
         return VILLAGER_REVIVAL_LEVEL;
      }
      if (entity instanceof EntityHorse) {
         return HORSE_REVIVAL_LEVEL;
      }
      return PET_REVIVAL_LEVEL;
   }

   private static String getNamedPetName(EntityLivingBase entity) {
      if (entity instanceof EntityFamiliar) {
         String name = ((EntityFamiliar)entity).getName();
         if (name != null && name.length() != 0) {
            return name;
         }
      }
      if (entity instanceof EntityLiving && ((EntityLiving)entity).hasCustomNameTag()) {
         return ((EntityLiving)entity).getCustomNameTag();
      }
      return "";
   }
}
