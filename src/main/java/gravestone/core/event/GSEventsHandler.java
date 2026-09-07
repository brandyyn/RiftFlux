package gravestone.core.event;

import com.voidsrift.riftflux.pets.PetRosterService;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import gravestone.block.BlockGSGraveStone;
import gravestone.block.GraveStoneHelper;
import gravestone.config.GraveStoneConfig;
import gravestone.core.GSMobSpawn;
import gravestone.core.GraveStoneDeathInventory;
import gravestone.core.MobHandler;
import gravestone.core.compatibility.GSCompatibilityWitchery;
import gravestone.core.logger.GravesLogger;
import gravestone.entity.monster.EntitySkullCrawler;
import gravestone.entity.monster.EntityWitherSkullCrawler;
import gravestone.entity.monster.EntityZombieSkullCrawler;
import gravestone.item.corpse.CorpseHelper;
import gravestone.structures.catacombs.CatacombsGenerator;
import gravestone.structures.graves.SingleGraveGenerator;
import gravestone.structures.memorials.MemorialGenerator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Save;
import net.minecraftforge.event.world.WorldEvent.Unload;

public class GSEventsHandler {
   @SubscribeEvent(
      priority = EventPriority.HIGH
   )
   public void onEntityLivingDeath(LivingDeathEvent event) {
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()) {
         if (GraveStoneConfig.enablePlayerDeathGraves && event.entityLiving instanceof EntityPlayer
               && !GSCompatibilityWitchery.isVampire((EntityPlayer)event.entity, event.source)) {
            GraveStoneDeathInventory.captureConfiguredItems((EntityPlayer)event.entityLiving);
         }

         if (!GraveStoneConfig.generateGravesInLava && event.source.damageType.equals("lava")) {
            return;
         }

         if (GraveStoneConfig.enablePlayerDeathGraves && GraveStoneConfig.generatePlayerGraves && event.entityLiving instanceof EntityPlayer && !GSCompatibilityWitchery.isVampire((EntityPlayer)event.entity, event.source)) {
            GraveStoneHelper.createPlayerGrave((EntityPlayer)event.entity, event, MobHandler.getAndRemoveSpawnTime(event.entity));
         } else {
            if (GraveStoneConfig.generateVillagerGraves && event.entity instanceof EntityVillager) {
               GraveStoneHelper.createGrave(event.entity, event, CorpseHelper.createCorpse(event.entityLiving), BlockGSGraveStone.EnumGraveType.PLAYER_GRAVES, true, MobHandler.getAndRemoveSpawnTime(event.entity));
               return;
            }

            if (GraveStoneConfig.generatePetGraves && PetRosterService.isOwnedPetAtDeath(event.entityLiving)) {
               GraveStoneHelper.createPetGrave(event.entityLiving, event, MobHandler.getAndRemoveSpawnTime(event.entity));
               return;
            }
         }

         if (GraveStoneConfig.spawnSkullCrawlersAtMobsDeath) {
            if (event.entity instanceof EntitySkeleton) {
               if (GSMobSpawn.isWitherSkeleton((EntitySkeleton)event.entity)) {
                  GSMobSpawn.spawnCrawler(event.entity, new EntityWitherSkullCrawler(event.entity.worldObj));
               } else {
                  GSMobSpawn.spawnCrawler(event.entity, new EntitySkullCrawler(event.entity.worldObj));
               }

               return;
            }

            if (event.entity instanceof EntityZombie) {
               GSMobSpawn.spawnCrawler(event.entity, new EntityZombieSkullCrawler(event.entity.worldObj));
            }
         }
      }

   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onCapturedPetDrops(LivingDropsEvent event) {
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()
            && CorpseHelper.wasCaptured(event.entityLiving)) {
         event.drops.clear();
      }
   }

   /** Witching Gadgets adds its wolf-pelt subtype to every EntityWolf subclass. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void removeWolfPeltFromFerrets(LivingDropsEvent event) {
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()
            && event.entityLiving instanceof com.voidsrift.riftflux.ferrets.EntityFerret) {
         Item wolfMaterial = (Item)Item.itemRegistry.getObject("witchinggadgets:WG_Material");
         if (wolfMaterial != null) {
            for (int index = event.drops.size() - 1; index >= 0; --index) {
               EntityItem drop = event.drops.get(index);
               ItemStack stack = drop == null ? null : drop.getEntityItem();
               if (stack != null && stack.getItem() == wolfMaterial && stack.getItemDamage() == 6) {
                  event.drops.remove(index);
               }
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onPlayerClone(PlayerEvent.Clone event) {
      if (event.wasDeath && FMLCommonHandler.instance().getEffectiveSide().isServer()) {
         GraveStoneDeathInventory.restoreConfiguredItems(event.original, event.entityPlayer);
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onPlayerDrops(PlayerDropsEvent event) {
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()) {
         for (ItemStack stack : GraveStoneDeathInventory.takeExtractedDeathItems(event.entityPlayer)) {
            event.drops.add(new EntityItem(event.entityPlayer.worldObj, event.entityPlayer.posX,
                  event.entityPlayer.posY, event.entityPlayer.posZ, stack));
         }
      }
   }

   @SubscribeEvent
   public void entityJoinWorldEvent(EntityJoinWorldEvent event) {
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()) {
         Entity entity = event.entity;
         if (entity instanceof EntityVillager
               || entity instanceof EntityLivingBase && PetRosterService.isOwnedPet((EntityLivingBase)entity)) {
            MobHandler.setMobSpawnTime(event.entity);
         }

      }
   }

   @SubscribeEvent
   public void worldLoading(Load event) {
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()) {
         if (event.world.provider.dimensionId == 0) {
            MobHandler.clearCache();
         }
         MobHandler.loadMobsSpawnTime(event.world);
         GravesLogger.setWorldDirectory(event.world.getSaveHandler().getWorldDirectory());
      }
   }

   @SubscribeEvent
   public void worldSaving(Save event) {
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()
            && event.world.provider.dimensionId == 0) {
         MobHandler.saveMobsSpawnTime(event.world);
      }
   }

   @SubscribeEvent
   public void worldUnloading(Unload event) {
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()
            && event.world.provider.dimensionId == 0) {
         MobHandler.saveMobsSpawnTime(event.world);
         MobHandler.clearCache();
         SingleGraveGenerator.clearStructureCache();
         MemorialGenerator.clearStructureCache();
         CatacombsGenerator.clearStructureCache();
      }
   }
}
