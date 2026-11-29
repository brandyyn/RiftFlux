package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

final class OccultFairyContent {
    static Item milkOfDanu;
    static Item jotunnBlood;

    private OccultFairyContent() {}

    static void register() {
        milkOfDanu = new DanuMilk();
        jotunnBlood = new Item().setUnlocalizedName("riftflux.occultwhispers.jotunn_blood")
                .setTextureName("riftflux:occultwhispers/jotunn_blood").setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(milkOfDanu, "occultwhispers_milk_of_danu");
        GameRegistry.registerItem(jotunnBlood, "occultwhispers_jotunn_blood");
        OccultEntityRegistry.registerModEntity(OccultBrownie.class, "occultwhispers.brownie", riftflux.instance, 80, 3, true);
        OccultEntityRegistry.registerModEntity(OccultFomorian.class, "occultwhispers.fomorian", riftflux.instance, 80, 3, true);
        OccultEntityRegistry.registerModEntity(OccultSnare.class, "occultwhispers.snare", riftflux.instance, 64, 3, false);
    }

    private static final class DanuMilk extends ItemFood {
        DanuMilk() {
            super(1, 1.0F, false);
            setAlwaysEdible();
            setUnlocalizedName("riftflux.occultwhispers.milk_of_danu");
            setTextureName("riftflux:occultwhispers/milk_of_danu");
        }

        @Override
        public EnumAction getItemUseAction(ItemStack stack) {
            return EnumAction.drink;
        }

        @Override
        protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
            if (!world.isRemote) {
                player.motionY += 3.0;
                player.velocityChanged = true;
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.milk_of_danu"));
        }
    }
}
