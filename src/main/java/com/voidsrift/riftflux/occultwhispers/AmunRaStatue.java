package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

final class AmunRaStatue extends CultStatue {
    static Item smokeBomb;
    private final Item capsule;
    private final Item gypsum;

    Item gypsum() { return gypsum; }

    private AmunRaStatue(Item capsule, Item gypsum) {
        super("amun_ra", "sandstone_normal", 1, Items.glowstone_dust);
        this.capsule = capsule;
        this.gypsum = gypsum;
    }

    static AmunRaStatue create(Item capsule) {
        Item gypsum = new Item().setUnlocalizedName("riftflux.occultwhispers.gypsum")
                .setTextureName("riftflux:occultwhispers/gypsum").setCreativeTab(CreativeTabs.tabMaterials);
        smokeBomb = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote && world.spawnEntityInWorld(new OccultSmokeBomb(world, player))
                        && !player.capabilities.isCreativeMode) {
                    --stack.stackSize;
                }
                return stack;
            }

            @Override
            @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
                lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.smoke_bomb"));
            }
        }.setUnlocalizedName("riftflux.occultwhispers.smoke_bomb")
                .setTextureName("riftflux:occultwhispers/smokebomb").setCreativeTab(CreativeTabs.tabCombat)
                .setMaxStackSize(16);
        GameRegistry.registerItem(gypsum, "occultwhispers_gypsum");
        GameRegistry.registerItem(smokeBomb, "occultwhispers_smoke_bomb");
        GameRegistry.addShapelessRecipe(new ItemStack(gypsum), Items.clay_ball, Items.clay_ball, Items.clay_ball);
        OccultEntityRegistry.registerModEntity(OccultSmokeBomb.class, "occultwhispers.smoke_bomb",
                riftflux.instance, 64, 5, true);
        return new AmunRaStatue(capsule, gypsum);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
            int side, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItem();
        if (held == null || held.getItem() != capsule) {
            return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
        }
        if (world.isRemote) {
            return true;
        }
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (!id.equals(data.cult) || data.faith < 40) {
            tell(player, "amun_ra.smoke_faith");
            return true;
        }
        if (!hasCauldron(world, x, y, z) || !player.inventory.hasItem(gypsum)
                || !player.inventory.hasItem(Items.gunpowder) || !player.inventory.hasItem(Items.coal)) {
            tell(player, "amun_ra.smoke_ingredients");
            return true;
        }
        int size = Math.min(held.stackSize, capsule.getItemStackLimit());
        consume(player, held, size);
        if (!player.capabilities.isCreativeMode) {
            player.inventory.consumeInventoryItem(gypsum);
            player.inventory.consumeInventoryItem(Items.gunpowder);
            player.inventory.consumeInventoryItem(Items.coal);
        }
        ItemStack output = new ItemStack(smokeBomb, size);
        if (!player.inventory.addItemStackToInventory(output)) {
            player.dropPlayerItemWithRandomChoice(output, false);
        }
        data.faith -= 2 * size;
        tell(player, "faith", data.faith);
        return true;
    }

    private static boolean hasCauldron(World world, int x, int y, int z) {
        return BaphometStatue.isLoadedBlock(world, x + 1, y, z, Blocks.cauldron)
                || BaphometStatue.isLoadedBlock(world, x - 1, y, z, Blocks.cauldron)
                || BaphometStatue.isLoadedBlock(world, x, y, z + 1, Blocks.cauldron)
                || BaphometStatue.isLoadedBlock(world, x, y, z - 1, Blocks.cauldron);
    }
}
