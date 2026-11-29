package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Locale;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

final class WarpSeer extends Item {
    private WarpSeer() {
        setUnlocalizedName("riftflux.occultwhispers.warp_seer");
        setTextureName("riftflux:occultwhispers/tfspellpagebase");
        setCreativeTab(CreativeTabs.tabTools);
        setMaxStackSize(1);
    }

    static void register() {
        WarpSeer seer = new WarpSeer();
        GameRegistry.registerItem(seer, "occultwhispers_warp_seer");
        GameRegistry.addRecipe(new ItemStack(seer), "W", "P", "W", 'W', Items.nether_wart, 'P', Items.paper);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.warp_seer"));
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            CultStatue.tell(player, "warp_seer.mana", String.format(Locale.ROOT, "%.2f", data.mana(player)),
                    data.maximumMana(player));
            CultStatue.tell(player, "warp_seer.knowledge", data.knowledge, data.soulTaint());
            if (!data.hasSoul()) {
                CultStatue.tell(player, "soul.lost");
            }
            if (data.isGifted()) {
                CultStatue.tell(player, "warp_seer.gift");
            }
            long rest = data.meditationRestUntil - world.getTotalWorldTime();
            if (rest > 0) {
                CultStatue.tell(player, "meditation.rest", (rest + 19) / 20);
            }
        }
        return stack;
    }
}
