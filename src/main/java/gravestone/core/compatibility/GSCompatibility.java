package gravestone.core.compatibility;

import cpw.mods.fml.common.Loader;
import gravestone.core.compatibility.forestry.GSCompatibilityForestry;
import com.voidsrift.riftflux.ModConfig;

public class GSCompatibility {
   private static GSCompatibility instance;

   private GSCompatibility() {
      instance = this;
   }

   public static GSCompatibility getInstance() {
      return instance == null ? new GSCompatibility() : instance;
   }

   public void checkMods() {
      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("MoCreatures")) {
         GSCompatibilityMoCreatures.isInstalled = true;
         GSCompatibilityMoCreatures.addMobs();
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("battlegear2")) {
         GSCompatibilityBattlegear.isInstalled = true;
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("camping")) {
         GSCompatibilityTheCampingMod.isInstalled = true;
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("arsmagica2")) {
         GSCompatibilityisArsMagica.isInstalled = true;
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("Backpack")) {
         GSCompatibilityBackpacksMod.isInstalled = true;
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("Thaumcraft")) {
         GSCompatibilityThaumcraft.addReciepes();
         GSCompatibilityThaumcraft.addAspects();
         GSCompatibilityThaumcraft.addSwords();
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("Baubles")) {
         GSCompatibilityBaubles.isInstalled = true;
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("TravellersGear")) {
         GSCompatibilityTravellersGear.isInstalled = true;
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("Mariculture")) {
         GSCompatibilityMariculture.isInstalled = true;
      }

      if (ModConfig.enableRpgInventoryModule) {
         GSCompatibilityRpgInventory.isInstalled = true;
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("TConstruct")) {
         GSCompatibilityTinkerConstruct.isInstalled = true;
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("GalacticraftCore")) {
         GSCompatibilityGalacticraft.isInstalled = true;
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("Forestry")) {
         GSCompatibilityForestry.isInstalled = true;
         GSCompatibilityForestry.addBackpack();
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("SophisticatedWolves")) {
         GSCompatibilitySophisticatedWolves.isInstalled = true;
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("EnderIO")) {
         GSCompatibilityEnderIO.isInstalled = true;
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("TwilightForest")) {
         GSCompatibilityTwilightForest.isInstalled = true;
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("antiqueatlas")) {
         GSCompatibilityAntiqueAtlas.isInstalled = true;
      }

      if (com.voidsrift.riftflux.util.ModPresence.isLoaded("witchery")) {
         GSCompatibilityWitchery.isInstalled = true;
      }

   }
}
