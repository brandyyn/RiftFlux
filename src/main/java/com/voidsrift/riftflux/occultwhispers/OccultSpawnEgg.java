package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

final class OccultSpawnEgg extends Item {
    private final String entityName;
    private final String entityTranslation;
    private final int primaryColor;

    OccultSpawnEgg(String name, Class<? extends Entity> type) {
        entityName = "riftflux." + name;
        entityTranslation = "entity." + entityName + ".name";
        primaryColor = EntityWaterMob.class.isAssignableFrom(type) ? 0x487B9B
                : IMob.class.isAssignableFrom(type) ? 0x5F4569 : 0x727E46;
        setUnlocalizedName("riftflux." + name + "_spawn_egg");
        setCreativeTab(CreativeTabs.tabMisc);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return StatCollector.translateToLocalFormatted("item.riftflux.occultwhispers.spawn_egg.name",
                StatCollector.translateToLocal(entityTranslation));
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int side, float hitX, float hitY, float hitZ) {
        double offset = side == 1 && world.getBlock(x, y, z).getRenderType() == 11 ? 0.5 : 0.0;
        return spawn(stack, player, world, x + Facing.offsetsXForSide[side], y + Facing.offsetsYForSide[side],
                z + Facing.offsetsZForSide[side], side, offset);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return stack;
        MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, true);
        if (hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            Block block = world.getBlock(hit.blockX, hit.blockY, hit.blockZ);
            if (block.getMaterial().isLiquid()) {
                spawn(stack, player, world, hit.blockX, hit.blockY, hit.blockZ, hit.sideHit, 0.0);
            }
        }
        return stack;
    }

    private boolean spawn(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int side, double offset) {
        if (!world.canMineBlock(player, x, y, z) || !player.canPlayerEdit(x, y, z, side, stack)) return false;
        if (world.isRemote) return true;
        Entity entity = EntityList.createEntityByName(entityName, world);
        if (!(entity instanceof EntityLiving)) return false;
        EntityLiving mob = (EntityLiving) entity;
        float yaw = MathHelper.wrapAngleTo180_float(world.rand.nextFloat() * 360.0F);
        mob.setLocationAndAngles(x + 0.5, y + offset, z + 0.5, yaw, 0.0F);
        mob.rotationYawHead = yaw;
        mob.renderYawOffset = yaw;
        mob.onSpawnWithEgg(null);
        if (stack.hasDisplayName()) mob.setCustomNameTag(stack.getDisplayName());
        if (!world.spawnEntityInWorld(mob)) return false;
        mob.playLivingSound();
        if (!player.capabilities.isCreativeMode) --stack.stackSize;
        return true;
    }

    @Override @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister icons) {
        // The vanilla egg registers both layers.
    }

    @Override @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return getIconFromDamageForRenderPass(damage, 0);
    }

    @Override @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        return Items.spawn_egg.getIconFromDamageForRenderPass(0, pass);
    }

    @Override @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return pass == 0 ? primaryColor : 0xC3A36D;
    }
}
