package net.nmccoy.legendgear.legacy.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.CommonProxy;
import net.nmccoy.legendgear.legacy.LegendGear;

import java.util.UUID;

public class ItemWindBoots extends ItemArmor {
    private static final String DASH_SOUND = "legendgear:windboost";
    private static final UUID SPEED_BOOST_UUID = UUID.fromString("f7eb7ba2-6f70-4d77-9633-283b4f2afbee");
    private static final AttributeModifier SPEED_BOOST =
            new AttributeModifier(SPEED_BOOST_UUID, "Legacy whirlwind boots speed boost", 1.0D, 1).setSaved(false);

    public ItemWindBoots() {
        super(LegendGear.armorHeadband, 0, 3);
        this.setUnlocalizedName("itemWindBoots");
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setNoRepair();
        this.setMaxDamage(6000);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = iconRegister.registerIcon("legendgear:" + this.getUnlocalizedName().substring(5));
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }

    @Override
    public void onArmorTick(World world, EntityPlayer player, ItemStack itemStack) {
        super.onArmorTick(world, player, itemStack);
        if (!player.isSprinting() || player.isInWater()) {
            removeSpeedBoost(player);
            player.getEntityData().setInteger("dashTicks", 0);
            return;
        }

        applySpeedBoost(player);
        player.jumpMovementFactor *= 2.0F;

        int blockX = (int) Math.floor(player.posX);
        int blockY = (int) Math.floor(player.posY - 0.0625D - player.yOffset);
        int blockZ = (int) Math.floor(player.posZ);
        int dashTicks = player.getEntityData().getInteger("dashTicks");

        if (!player.onGround
                && world.getBlock(blockX, blockY, blockZ).getMaterial().blocksMovement()
                && player.motionY <= 0.0D
                && player.motionY >= -0.2D) {
            player.motionY = 0.0D;
            player.onGround = true;
            player.posY = (float) blockY + player.yOffset + 1.03D;
            player.fallDistance = 0.0F;
        }

        if (LegendGear.whirlwindBootsUseDurability) {
            itemStack.damageItem(1, (EntityLivingBase) player);
            if (itemStack.stackSize <= 0) {
                player.inventory.armorInventory[0] = null;
                removeSpeedBoost(player);
            }
        }

        if (world.isRemote) {
            this.spawnDashParticle(world, player);
        } else if (player.onGround && LegendGear.whirlwindBootsDashSound && dashTicks % 3 == 0) {
            world.playSoundAtEntity(player, DASH_SOUND, 0.2F, 0.9F + itemRand.nextFloat() * 0.2F);
        }

        player.getEntityData().setInteger("dashTicks", dashTicks + 1);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
        super.onUpdate(stack, world, entity, slot, held);
        if (!(entity instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) entity;
        ItemStack boots = player.getCurrentArmor(0);
        if (boots == null || boots.getItem() != this) {
            removeSpeedBoost(player);
        }
    }

    @Override
    public String getArmorTexture(ItemStack itemstack, Entity entity, int slot, String type) {
        return CommonProxy.WINDBOOTS_PNG;
    }

    private static void applySpeedBoost(EntityPlayer player) {
        IAttributeInstance movement = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (movement.getModifier(SPEED_BOOST_UUID) == null) {
            movement.applyModifier(SPEED_BOOST);
        }
    }

    private static void removeSpeedBoost(EntityPlayer player) {
        IAttributeInstance movement = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (movement.getModifier(SPEED_BOOST_UUID) != null) {
            movement.removeModifier(SPEED_BOOST);
        }
    }

    private void spawnDashParticle(World world, EntityPlayer player) {
        double trailX = player.posX - player.motionX * 1.5D;
        double trailY = player.posY - player.yOffset + (player.onGround ? 0.0D : 0.1D);
        double trailZ = player.posZ - player.motionZ * 1.5D;
        world.spawnParticle("explode", trailX, trailY, trailZ, 0.0D, 0.0D, 0.0D);
    }
}
