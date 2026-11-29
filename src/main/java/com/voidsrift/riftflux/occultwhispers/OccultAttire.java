package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.occultwhispers.client.OccultArmorModels;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

final class OccultAttire extends ItemArmor {
    private static final String NS = "riftflux.occultwhispers.";
    private final String description;
    private final String texture;
    private final boolean hood;

    private OccultAttire(boolean hood) {
        super(ArmorMaterial.IRON, 0, hood ? 0 : 1);
        this.hood = hood;
        String name = hood ? "bull_skull" : "black_robe";
        description = "tooltip." + NS + name;
        texture = "riftflux:textures/models/armor/occultwhispers/" + name + ".png";
        setUnlocalizedName(NS + name);
        setTextureName("riftflux:occultwhispers/" + (hood ? "bullskull" : "black_robe"));
        setCreativeTab(CreativeTabs.tabCombat);
        setMaxDamage(6000);
    }

    static Item registerSkull() {
        Item hood = new OccultAttire(true);
        GameRegistry.registerItem(hood, "occultwhispers_bull_skull");
        return hood;
    }

    static void registerRobe() {
        Item robe = new OccultAttire(false);
        GameRegistry.registerItem(robe, "occultwhispers_black_robe");
        GameRegistry.addRecipe(new ItemStack(robe), "LHL", "FCF", "BFU", 'L', Items.leather, 'H', Items.leather_helmet,
                'F', Items.feather, 'C', Items.leather_chestplate, 'B', Items.bone, 'U', OccultUrns.bloodUrn);
    }

    @Override public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) { return texture; }

    @Override @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase wearer, ItemStack stack, int slot) {
        return OccultArmorModels.get(wearer, hood);
    }

    @Override @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal(description));
    }
}
