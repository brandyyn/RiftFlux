package com.voidsrift.riftflux.vortex.item;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraftforge.common.util.EnumHelper;

public class ModItems {
   public static Item butterflyKnife;
   public static Item highlandSpirit;
   public static Item rucksack;
   public static Item focusBand;
   public static Item toolbelt;
   public static Item runeThanatos;
   public static Item glintRune;
   public static Item gluttonyCharm;
   public static Item poptart;
   public static Item starmetalLumps;
   public static Item ingotMold;
   public static Item starmetalIngot;
   public static Item starmetalSword;
   public static Item starmetalShovel;
   public static Item starmetalPickaxe;
   public static Item starmetalAxe;
   public static Item starmetalHoe;
   public static ToolMaterial BUTTERFLYKNIFE;
   public static ToolMaterial STARMETAL;
   public static ArmorMaterial EFFECTLESS = EnumHelper.addArmorMaterial("effectless", 0, new int[]{0, 0, 0, 0}, 0);
   public static ArmorMaterial RUCKSACK;

   public static final void init() {
      int knifeDurability = com.voidsrift.riftflux.ModConfig.butterflyKnifeDurability;
      if (knifeDurability < 0) {
         knifeDurability = 0;
      }
      float knifeDamage = com.voidsrift.riftflux.ModConfig.butterflyKnifeDamage;
      float materialDamage = knifeDamage - 4.0F;
      BUTTERFLYKNIFE = EnumHelper.addToolMaterial("butterflyknife", 3, knifeDurability, 15.0F, materialDamage, 7);
      butterflyKnife = (new ItemButterflyKnife(BUTTERFLYKNIFE)).setUnlocalizedName("butterflyknife");
      GameRegistry.registerItem(butterflyKnife, "butterflyknife");
      highlandSpirit = (new ItemHighlandSpirit(EFFECTLESS, 2)).setUnlocalizedName("highlandspirit");
      GameRegistry.registerItem(highlandSpirit, "highlandspirit");
      boolean armorMode = !com.voidsrift.riftflux.ModConfig.rucksackBaubleEnabled;
      int armorPoints = armorMode
              ? Math.max(0, Math.min(20, com.voidsrift.riftflux.ModConfig.rucksackArmorPoints))
              : 0;
      int durabilityMult;
      if (armorMode && com.voidsrift.riftflux.ModConfig.rucksackDurability) {
         int target = Math.max(1, com.voidsrift.riftflux.ModConfig.rucksackDurabilityAmount);
         durabilityMult = Math.max(1, (int)Math.ceil(target / 16.0));
      } else {
         durabilityMult = 0;
      }
      RUCKSACK = EnumHelper.addArmorMaterial("rucksack", durabilityMult, new int[]{0, armorPoints, 0, 0}, 15);
      rucksack = (armorMode ? new ItemRucksack(RUCKSACK, 1) : new ItemRucksackBauble())
              .setUnlocalizedName("rucksack");
      GameRegistry.registerItem(rucksack, "rucksack");
      focusBand = (new ItemFocusBand()).setUnlocalizedName("focusband");
      GameRegistry.registerItem(focusBand, "focusband");
      glintRune = (new ItemGlintRune()).setUnlocalizedName("glintrune");
      GameRegistry.registerItem(glintRune, "glintrune");
      gluttonyCharm = (new ItemGluttonyCharm()).setUnlocalizedName("gluttonycharm");
      GameRegistry.registerItem(gluttonyCharm, "gluttonycharm");
      poptart = (new ItemPoptart(
              com.voidsrift.riftflux.ModConfig.poptartFoodValue,
              com.voidsrift.riftflux.ModConfig.poptartSaturation
      )).setUnlocalizedName("poptart");
      GameRegistry.registerItem(poptart, "poptart");
      runeThanatos = (new ItemRuneThanatos()).setUnlocalizedName("runethanatos");
      GameRegistry.registerItem(runeThanatos, "runethanatos");
      toolbelt = (new ItemToolbelt()).setUnlocalizedName("riftflux_toolbelt");
      GameRegistry.registerItem(toolbelt, "toolbelt");

      int starmetalDurability = Math.max(1, com.voidsrift.riftflux.ModConfig.starmetalToolDurability);
      float starmetalSpeed = Math.max(0.0F, com.voidsrift.riftflux.ModConfig.starmetalToolSpeed);
      float starmetalMaterialDamage = Math.max(0.0F,
              com.voidsrift.riftflux.ModConfig.starmetalToolDamage - 4.0F);
      STARMETAL = EnumHelper.addToolMaterial(
              "starmetal",
              3,
              starmetalDurability,
              starmetalSpeed,
              starmetalMaterialDamage,
              15
      );
      starmetalLumps = registerStarmetal(new ItemStarmetal(), "starmetal_lumps");
      ingotMold = registerVortexItem(new ItemIngotMold(), "ingot_mold");
      starmetalIngot = registerStarmetal(new ItemStarmetal(), "starmetal_ingot");
      starmetalSword = registerStarmetal(new ItemStarmetalSword(STARMETAL), "starmetal_sword");
      starmetalShovel = registerStarmetal(new ItemStarmetalSpade(STARMETAL), "starmetal_shovel");
      starmetalPickaxe = registerStarmetal(new ItemStarmetalPickaxe(STARMETAL), "starmetal_pickaxe");
      starmetalAxe = registerStarmetal(new ItemStarmetalAxe(STARMETAL), "starmetal_axe");
      starmetalHoe = registerStarmetal(new ItemStarmetalHoe(STARMETAL), "starmetal_hoe");

   }

   private static Item registerStarmetal(Item item, String name) {
      return registerVortexItem(item, name);
   }

   private static Item registerVortexItem(Item item, String name) {
      item.setUnlocalizedName(name).setTextureName("riftflux:" + name);
      GameRegistry.registerItem(item, name);
      return item;
   }

   public static void postInitCompat() {
      // No-op by default.
   }
}
