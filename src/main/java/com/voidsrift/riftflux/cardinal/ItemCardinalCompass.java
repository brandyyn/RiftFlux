package com.voidsrift.riftflux.cardinal;

import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

/** Opens the Cardinal Compass screen: which biome group lies in each direction and which biomes spawn there. */
public final class ItemCardinalCompass extends Item {
    public ItemCardinalCompass() {
        setUnlocalizedName("riftflux.cardinal_compass");
        setTextureName("riftflux:cardinal_compass");
        setMaxStackSize(1);
        setCreativeTab(CreativeTabs.tabTools);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote && player instanceof EntityPlayerMP) {
            open((EntityPlayerMP) player);
        }
        return stack;
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.cardinal_compass"));
    }

    static void open(EntityPlayerMP player) {
        CardinalBiomeLayout layout = CardinalBiomes.activeLayout();
        if (layout == null) {
            player.addChatMessage(new ChatComponentTranslation("text.riftflux.cardinal.inactive",
                    player.mcServer.worldServerForDimension(0).getWorldInfo().getTerrainType().getWorldTypeName()));
            return;
        }
        int sector = CardinalCompassPacket.SECTOR_ELSEWHERE;
        if (player.dimension == 0) {
            sector = layout.sectorAt(MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posZ));
        }
        CardinalNetwork.send(new CardinalCompassPacket(layout, sector), player);
    }
}
