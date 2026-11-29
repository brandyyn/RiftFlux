package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

final class ForgeHammer extends Item {
    private static final int KNOWLEDGE_REQUIRED = 17;
    private static final int STRIKES_REQUIRED = 8;
    private static final String WORK = "SmithingStrikes";
    private final Item plate;

    private ForgeHammer(Item plate) {
        this.plate = plate;
        setUnlocalizedName("riftflux.occultwhispers.forge_hammer");
        setTextureName("riftflux:occultwhispers/forgehammer");
        setCreativeTab(CreativeTabs.tabTools);
        setMaxStackSize(1);
    }

    static Item register() {
        Item plate = new Item().setUnlocalizedName("riftflux.occultwhispers.iron_plate")
                .setTextureName("riftflux:occultwhispers/ironplate").setCreativeTab(CreativeTabs.tabMaterials);
        ForgeHammer hammer = new ForgeHammer(plate);
        GameRegistry.registerItem(plate, "occultwhispers_iron_plate");
        GameRegistry.registerItem(hammer, "occultwhispers_forge_hammer");
        GameRegistry.addRecipe(new ItemStack(hammer), "ISI", " S ", " S ", 'I', Items.iron_ingot, 'S', Items.stick);
        return plate;
    }

    @Override
    public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int face, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return false;
        }
        Block block = world.getBlock(x, y, z);
        if (block != Blocks.anvil && block != Blocks.stone_slab) {
            return false;
        }
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (block == Blocks.anvil) {
            if (!"hephaestus".equals(data.cult)) {
                data.cult = "hephaestus";
                data.faith = 4;
                data.cultShrine = null;
                CultStatue.tell(player, "forge_hammer.joined", data.faith);
            } else if (data.faith < KNOWLEDGE_REQUIRED) {
                CultStatue.tell(player, "forge_hammer.knowledge_required", KNOWLEDGE_REQUIRED);
            } else {
                forgePlate(stack, player, world);
            }
            return true;
        }
        if (!"hephaestus".equals(data.cult)) {
            return false;
        }
        if (player.inventory.consumeInventoryItem(Items.book)) {
            if (world.rand.nextInt(5) == 0) {
                data.faith += Math.min(Integer.MAX_VALUE - data.faith, 5);
                CultStatue.tell(player, "forge_hammer.learned", data.faith);
            } else {
                CultStatue.tell(player, "forge_hammer.read");
            }
        } else {
            CultStatue.tell(player, "forge_hammer.book_required");
        }
        return true;
    }

    private void forgePlate(ItemStack stack, EntityPlayer player, World world) {
        if (!player.inventory.hasItem(Items.iron_ingot)) {
            CultStatue.tell(player, "forge_hammer.iron_required");
            return;
        }
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        NBTTagCompound tag = stack.getTagCompound();
        int strikes = tag.getInteger(WORK) + 1;
        world.playSoundAtEntity(player, "random.anvil_use", 1.0F, 1.0F);
        if (strikes < STRIKES_REQUIRED) {
            tag.setInteger(WORK, strikes);
        } else if (player.inventory.consumeInventoryItem(Items.iron_ingot)) {
            tag.removeTag(WORK);
            ItemStack output = new ItemStack(plate);
            if (!player.inventory.addItemStackToInventory(output)) {
                player.dropPlayerItemWithRandomChoice(output, false);
            }
            CultStatue.tell(player, "forge_hammer.forged");
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.forge_hammer.join"));
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.forge_hammer.study"));
        lines.add(StatCollector.translateToLocalFormatted("tooltip.riftflux.occultwhispers.forge_hammer.plate",
                KNOWLEDGE_REQUIRED, STRIKES_REQUIRED));
    }
}
