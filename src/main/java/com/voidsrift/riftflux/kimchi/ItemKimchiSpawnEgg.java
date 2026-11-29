package com.voidsrift.riftflux.kimchi;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

final class ItemKimchiSpawnEgg extends Item {
    ItemKimchiSpawnEgg() {
        setCreativeTab(CreativeTabs.tabMisc);
        setTextureName("minecraft:spawn_egg");
        setUnlocalizedName("kimchi_spawn_egg");
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }

        ForgeDirection direction = ForgeDirection.getOrientation(side);
        EntityKimchi kimchi = new EntityKimchi(world);
        kimchi.setLocationAndAngles(x + direction.offsetX + 0.5D, y + direction.offsetY + 0.12D,
                z + direction.offsetZ + 0.5D, world.rand.nextFloat() * 360.0F, 0.0F);
        kimchi.func_152115_b(player.getUniqueID().toString());
        kimchi.setTamed(true);
        kimchi.onSpawnWithEgg(null);
        kimchi.setHealth(kimchi.getMaxHealth());
        if (stack.hasDisplayName()) {
            kimchi.setCustomNameTag(stack.getDisplayName());
        }
        if (!world.spawnEntityInWorld(kimchi)) {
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
        return pass == 0 ? 0xBE921F : 0xFFF3CF;
    }
}
