package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.world.BlockEvent;

final class OccultGaiaChalk extends Item {
    private final Block line;

    private OccultGaiaChalk(Block line) {
        this.line = line;
        setUnlocalizedName("riftflux.occultwhispers.gaia_chalk");
        setTextureName("riftflux:occultwhispers/gaiachalk");
        setCreativeTab(CreativeTabs.tabTools);
        setMaxDamage(68);
        setMaxStackSize(1);
        setContainerItem(this);
    }

    static Item register(Item gypsum, Block line) {
        Item chalk = new OccultGaiaChalk(line);
        GameRegistry.registerItem(chalk, "occultwhispers_gaia_chalk");
        GameRegistry.addRecipe(new ItemStack(chalk), "G", "G", 'G', gypsum);
        return chalk;
    }

    @Override public boolean doesContainerItemLeaveCraftingGrid(ItemStack stack) { return false; }

    @Override public ItemStack getContainerItem(ItemStack stack) {
        ItemStack result = stack.copy();
        result.stackSize = 1;
        return result;
    }

    @Override
    public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote || side != 1 || y >= world.getActualHeight() - 1 || !world.isAirBlock(x, y + 1, z)
                || !supported(world, x, y, z) || !world.canMineBlock(player, x, y + 1, z)
                || !player.canPlayerEdit(x, y + 1, z, side, stack)) return false;
        BlockSnapshot before = BlockSnapshot.getBlockSnapshot(world, x, y + 1, z, 2);
        if (!world.setBlock(x, y + 1, z, line, world.rand.nextInt(7), 2)) return false;
        if (MinecraftForge.EVENT_BUS.post(new BlockEvent.PlaceEvent(before, world.getBlock(x, y, z), player))) {
            before.restore(true, false);
            return false;
        }
        world.notifyBlocksOfNeighborChange(x, y + 1, z, Blocks.air);
        stack.damageItem(1, player);
        world.playSoundEffect(x + 0.5, y + 1.1, z + 0.5, "dig.stone", 0.45F, 1.65F);
        return true;
    }

    private static boolean supported(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        return block == Blocks.glass || block == Blocks.cauldron || World.doesBlockHaveSolidTopSurface(world, x, y, z);
    }

    @Override @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.gaia_chalk"));
    }
}
