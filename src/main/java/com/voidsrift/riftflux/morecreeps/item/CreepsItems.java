package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraftforge.common.util.EnumHelper;

/**
 * Item registry for the More Creeps port. Field names match the 1.12.2 {@code CreepsItemHandler} so ported
 * code maps one to one. Items register as {@code morecreeps:<name>}, the 1.12.2 registry names.
 */
public final class CreepsItems {
    public static ItemArmor.ArmorMaterial ZEBRA_ARMOR;
    public static ItemArmor.ArmorMaterial RAGE_ARMOR;

    public static Item achievementIcon;
    public static Item guineaPigRadio;
    public static Item lifeGem;
    public static Item bandaid;
    public static Item popsicle;
    public static Item blorpCola;
    public static Item money;
    public static Item armSword;
    public static Item zebraBody;
    public static Item zebraBoots;
    public static Item zebraHelmet;
    public static Item zebraLegs;
    public static Item armyGem;
    public static Item atom;
    public static Item babyJarEmpty;
    public static Item babyJarFull;
    public static Item lolly;
    public static Item gooDonut;
    public static Item raygun;
    public static Item evilEgg;
    public static Item earthGem;
    public static Item miningGem;
    public static Item skyGem;
    public static Item healingGem;
    public static Item fireGem;
    public static Item donut;
    public static Item gemSword;
    public static Item frisbee;
    public static Item shrinkRay;
    public static Item horseHeadGem;
    public static Item sundae;
    public static Item gun;
    public static Item extinguisher;
    public static Item rocket;
    public static Item limbs;
    public static Item growRay;
    public static Item zebraHide;
    public static Item cavemanClub;
    public static Item battery;
    public static Item ram16k;
    public static Item mobilePhone;
    public static Item medicine;
    public static Item luckyDress;
    public static Item peeBucket;
    public static Item spawnEgg;

    /**
     * The 1.12.2 revival registered separate hidden copies of these weapons for the creatures to hold. The
     * creatures now hold the normal items; the aliases keep older call sites compiling.
     */
    @Deprecated
    public static Item floobRaygun;
    /** @see #floobRaygun */
    @Deprecated
    public static Item growbotGrowRay;
    /** @see #floobRaygun */
    @Deprecated
    public static Item salGun;

    // 1.2.5 items the 1.12.2 revival never ported.
    public static Item rageHelmet;
    public static Item rageBody;
    public static Item rageLegs;
    public static Item rageBoots;
    public static Item ragingBullHide;
    public static Item bullRoast;
    public static Item babyFood;
    public static Item chickenWing;
    public static Item cupcake;
    public static Item diodes;
    public static Item gum;
    public static Item hardCandy;
    public static Item lovePotion;
    public static Item pasta;
    public static Item petRadio;
    public static Item slotMachine;
    public static Item bomb;
    public static Item boomBox;

    private CreepsItems() {
    }

    public static void init() {
        // 1.12.2: EnumHelper.addArmorMaterial("zebra_armor", ..., 25, {2, 4, 6, 2}, 5, ...). 1.7.10 orders the
        // reduction array helmet, chest, legs, boots, so the 1.12.2 feet-first {2, 4, 6, 2} becomes {2, 6, 4, 2}.
        ZEBRA_ARMOR = EnumHelper.addArmorMaterial("MORECREEPS_ZEBRA", 25, new int[]{2, 6, 4, 2}, 5);
        // 1.2.5 rageARMOR used the same values as zebraARMOR.
        RAGE_ARMOR = EnumHelper.addArmorMaterial("MORECREEPS_RAGE", 25, new int[]{2, 6, 4, 2}, 5);

        achievementIcon = register(new ItemAchievementIcon());
        guineaPigRadio = register(new ItemGuineaPigRadio());
        lifeGem = register(new ItemLifeGem());
        bandaid = register(new ItemBandaid());
        popsicle = register(new ItemPopsicle());
        blorpCola = register(new ItemBlorpCola());
        money = register(new ItemMoney());
        armSword = register(new ItemArmSword());
        zebraBody = register(new ItemArmorZebraBody());
        zebraBoots = register(new ItemArmorZebraBoots());
        zebraHelmet = register(new ItemArmorZebraHelmet());
        zebraLegs = register(new ItemArmorZebraLegs());
        armyGem = register(new ItemArmyGem());
        atom = register(new ItemAtom());
        babyJarEmpty = register(new ItemBabyJarEmpty());
        babyJarFull = register(new ItemBabyJarFull());
        lolly = register(new ItemLolly());
        gooDonut = register(new ItemGooDonut());
        raygun = register(new ItemRaygun());
        evilEgg = register(new ItemEvilEgg());
        earthGem = register(new ItemEarthGem());
        miningGem = register(new ItemMiningGem());
        skyGem = register(new ItemSkyGem());
        healingGem = register(new ItemHealingGem());
        fireGem = register(new ItemFireGem());
        donut = register(new ItemDonut());
        gemSword = register(new ItemGemSword());
        frisbee = register(new ItemFrisbee());
        shrinkRay = register(new ItemShrinkRay());
        horseHeadGem = register(new ItemHorseHeadGem());
        sundae = register(new ItemSundae());
        gun = register(new ItemGun());
        extinguisher = register(new ItemExtinguisher());
        rocket = register(new ItemRocket());
        limbs = register(new ItemLimbs());
        growRay = register(new ItemGrowRay());
        zebraHide = register(new ItemZebraHide());
        cavemanClub = register(new ItemCavemanClub());
        battery = register(new ItemBattery());
        ram16k = register(new ItemRam16K());
        mobilePhone = register(new ItemMobilePhone());
        medicine = register(new ItemMedicine());
        luckyDress = register(new ItemLuckyDress());
        peeBucket = register(new ItemPeeBuck());
        spawnEgg = register(new ItemCreepsSpawnEgg());
        floobRaygun = raygun;
        growbotGrowRay = growRay;
        salGun = gun;

        rageHelmet = register(new ItemArmorRage(0));
        rageBody = register(new ItemArmorRage(1));
        rageLegs = register(new ItemArmorRage(2));
        rageBoots = register(new ItemArmorRage(3));
        ragingBullHide = register(new ItemRagingBullHide());
        bullRoast = register(new ItemBullRoast());
        babyFood = register(new ItemBabyFood());
        chickenWing = register(new ItemChickenWing());
        cupcake = register(new ItemCupcake());
        diodes = register(new ItemDiodes());
        gum = register(new ItemGum());
        hardCandy = register(new ItemHardCandy());
        lovePotion = register(new ItemLovePotion());
        pasta = register(new ItemPasta());
        petRadio = register(new ItemPetRadio());
        slotMachine = register(new ItemSlotMachine());
        bomb = register(new ItemBomb());
        boomBox = register(new ItemBoomBox());
    }

    private static Item register(Item item) {
        GameRegistry.registerItem(item, registryName(item), MoreCreeps.MODID);
        return item;
    }

    private static String registryName(Item item) {
        if (item instanceof CreepsItem) {
            return ((CreepsItem) item).getItemName();
        }
        if (item instanceof CreepsItemFood) {
            return ((CreepsItemFood) item).getItemName();
        }
        if (item instanceof CreepsItemSword) {
            return ((CreepsItemSword) item).getItemName();
        }
        if (item instanceof CreepsItemArmor) {
            return ((CreepsItemArmor) item).getItemName();
        }
        if (item instanceof ItemCreepsSpawnEgg) {
            return "spawn_egg";
        }
        if (item instanceof ItemAchievementIcon) {
            return "achievement_icon";
        }
        throw new IllegalArgumentException("Unnamed More Creeps item " + item.getClass().getName());
    }
}
