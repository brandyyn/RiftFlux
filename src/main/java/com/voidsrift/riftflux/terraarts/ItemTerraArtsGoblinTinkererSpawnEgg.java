package com.voidsrift.riftflux.terraarts;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Spawn egg for TerraArts' Goblin Tinkerer villager profession. */
public final class ItemTerraArtsGoblinTinkererSpawnEgg extends Item {
    private static final int PRIMARY_COLOR = 0x4E8A3A;
    private static final int SECONDARY_COLOR = 0xB9A064;

    public ItemTerraArtsGoblinTinkererSpawnEgg() {
        setHasSubtypes(false);
        setMaxStackSize(64);
        setCreativeTab(CreativeTabs.tabMisc);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world,
            int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        ForgeDirection direction = ForgeDirection.getOrientation(side);
        EntityVillager villager = new EntityVillager(world, TerraArtsGoblinTinkererContent.PROFESSION_ID);
        villager.getEntityData().setBoolean(TerraArtsGoblinTinkererContent.eggMarker(), true);
        villager.setLocationAndAngles(
                x + direction.offsetX + 0.5D,
                y + direction.offsetY + 0.2D,
                z + direction.offsetZ + 0.5D,
                world.rand.nextFloat() * 360.0F,
                0.0F
        );
        if (stack.hasDisplayName()) {
            villager.setCustomNameTag(stack.getDisplayName());
        }
        if (!world.spawnEntityInWorld(villager)) {
            return false;
        }
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        return Items.spawn_egg.getIconFromDamageForRenderPass(0, pass);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return pass == 0 ? PRIMARY_COLOR : SECONDARY_COLOR;
    }
}
