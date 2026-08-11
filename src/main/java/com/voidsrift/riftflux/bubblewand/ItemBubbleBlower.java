package com.voidsrift.riftflux.bubblewand;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public final class ItemBubbleBlower extends Item {
    private static final int CAPACITY = 250;
    private static final int STASIS_COST = 5;

    @SideOnly(Side.CLIENT)
    private IIcon usingIcon;

    public ItemBubbleBlower() {
        this.setUnlocalizedName("riftflux.bubble_blower");
        this.setTextureName("riftflux:bubble_blower");
        this.setCreativeTab(CreativeTabs.tabTools);
        this.setMaxStackSize(1);
        this.setMaxDamage(CAPACITY);
        this.setNoRepair();
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!hasUsableSoap(stack)) {
            return stack;
        }
        if (hasStasis(stack)) {
            deployBubbleBlock(stack, world, player);
            return stack;
        }
        player.setItemInUse(stack, getMaxItemUseDuration(stack));
        return stack;
    }

    @Override
    public boolean onItemUse(
            ItemStack stack,
            EntityPlayer player,
            World world,
            int x,
            int y,
            int z,
            int side,
            float hitX,
            float hitY,
            float hitZ
    ) {
        if (!hasUsableSoap(stack) || !hasStasis(stack)) {
            return false;
        }
        tryDeployBubbleBlock(stack, world, player, x, y, z, side);
        return true;
    }

    private void deployBubbleBlock(ItemStack stack, World world, EntityPlayer player) {
        double reach = player.capabilities.isCreativeMode ? 5.0D : 2.0D;
        Vec3 start = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 look = player.getLook(1.0F);
        Vec3 end = start.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);
        MovingObjectPosition hit = world.rayTraceBlocks(start, end, true);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return;
        }

        tryDeployBubbleBlock(stack, world, player, hit.blockX, hit.blockY, hit.blockZ, hit.sideHit);
    }

    private boolean tryDeployBubbleBlock(
            ItemStack stack,
            World world,
            EntityPlayer player,
            int x,
            int y,
            int z,
            int side
    ) {
        Block hitBlock = world.getBlock(x, y, z);
        if (!hitBlock.isReplaceable(world, x, y, z)) {
            x += Facing.offsetsXForSide[side];
            y += Facing.offsetsYForSide[side];
            z += Facing.offsetsZForSide[side];
        }

        if (!world.isAirBlock(x, y, z)
                || !world.canMineBlock(player, x, y, z)
                || !player.canPlayerEdit(x, y, z, side, stack)) {
            return false;
        }

        if (world.isRemote) {
            return true;
        }

        if (world.setBlock(x, y, z, BubbleWandContent.bubbleBlock, 0, 3)) {
            world.playSoundEffect(
                    x + 0.5D,
                    y + 0.5D,
                    z + 0.5D,
                    "riftflux:bubble_place",
                    1.0F,
                    0.8F
            );
            if (!player.capabilities.isCreativeMode && !ModConfig.bubbleWandInfiniteUses) {
                stack.setItemDamage(Math.min(stack.getMaxDamage(), stack.getItemDamage() + STASIS_COST));
            }
            return true;
        }
        return false;
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
        if (!player.capabilities.isCreativeMode && !ModConfig.bubbleWandInfiniteUses) {
            int damage = stack.getItemDamage() + 1;
            if (damage > stack.getMaxDamage()) {
                player.clearItemInUse();
                return;
            }
            stack.setItemDamage(damage);
        }

        World world = player.worldObj;
        if (!world.isRemote && count % 4 == 0) {
            float pitch = 0.95F + (world.rand.nextFloat() + world.rand.nextFloat() - 1.0F) * 0.2F;
            world.playSoundAtEntity(player, "riftflux:bubble_blow", 1.0F, pitch);
            if (ModConfig.bubbleWandBlowMobsBack) {
                blowLookedAtMobBack(player);
            }
        }
        if (world.isRemote) {
            Vec3 look = player.getLook(0.0F).normalize();
            double x = player.posX + look.xCoord;
            double y = player.posY + player.getEyeHeight() + look.yCoord - 0.12D;
            double z = player.posZ + look.zCoord;
            double speed = 0.1D + world.rand.nextFloat() * 0.1D;
            riftflux.proxy.spawnBubbleWandSuds(
                    world,
                    x,
                    y,
                    z,
                    look.xCoord * speed + (0.5D - world.rand.nextFloat()) * 0.08D,
                    look.yCoord * speed + (0.5D - world.rand.nextFloat()) * 0.04D,
                    look.zCoord * speed + (0.5D - world.rand.nextFloat()) * 0.08D
            );
        }
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.none;
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        return false;
    }

    @Override
    public boolean isRepairable() {
        return false;
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return !ModConfig.bubbleWandInfiniteUses && super.showDurabilityBar(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.itemIcon = register.registerIcon("riftflux:bubble_blower");
        this.usingIcon = register.registerIcon("riftflux:bubble_blower_using");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass, EntityPlayer player, ItemStack usingItem, int useRemaining) {
        return usingItem == stack && useRemaining > 0 ? this.usingIcon : this.itemIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        if (ModConfig.bubbleWandInfiniteUses) {
            tooltip.add(EnumChatFormatting.GRAY
                    + StatCollector.translateToLocal("message.riftflux.bubble_blower_infinite"));
            return;
        }
        int charges = getCharges(stack);
        if (charges > 0) {
            tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted(
                    "message.riftflux.bubble_blower_tooltip",
                    charges,
                    stack.getMaxDamage()
            ));
        }
    }

    public int getCharges(ItemStack stack) {
        return stack.getMaxDamage() - stack.getItemDamage();
    }

    private boolean hasUsableSoap(ItemStack stack) {
        return ModConfig.bubbleWandInfiniteUses || getCharges(stack) > 0;
    }

    private static boolean hasStasis(ItemStack stack) {
        return BubbleWandContent.stasis != null
                && EnchantmentHelper.getEnchantmentLevel(BubbleWandContent.stasis.effectId, stack) > 0;
    }

    @SuppressWarnings("rawtypes")
    private static void blowLookedAtMobBack(EntityPlayer player) {
        final double reach = 5.0D;
        Vec3 start = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 look = player.getLook(1.0F).normalize();
        Vec3 end = start.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);
        MovingObjectPosition blockHit = player.worldObj.rayTraceBlocks(start, end, false);
        double maxDistance = blockHit == null || blockHit.hitVec == null
                ? reach
                : start.distanceTo(blockHit.hitVec);

        AxisAlignedBB searchBox = player.boundingBox
                .addCoord(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach)
                .expand(1.0D, 1.0D, 1.0D);
        List entities = player.worldObj.getEntitiesWithinAABBExcludingEntity(player, searchBox);
        EntityLivingBase target = null;
        double targetDistance = maxDistance;
        for (Object value : entities) {
            if (!(value instanceof EntityLivingBase) || value instanceof EntityPlayer) {
                continue;
            }
            Entity entity = (Entity)value;
            if (!entity.canBeCollidedWith()) {
                continue;
            }
            float border = entity.getCollisionBorderSize() + 0.35F;
            AxisAlignedBB bounds = entity.boundingBox.expand(border, border, border);
            MovingObjectPosition entityHit = bounds.calculateIntercept(start, end);
            if (entityHit == null || entityHit.hitVec == null) {
                continue;
            }
            double distance = start.distanceTo(entityHit.hitVec);
            if (distance <= targetDistance) {
                target = (EntityLivingBase)entity;
                targetDistance = distance;
            }
        }

        if (target != null) {
            target.addVelocity(look.xCoord * 0.35D, Math.max(0.08D, look.yCoord * 0.2D + 0.08D), look.zCoord * 0.35D);
            target.velocityChanged = true;
        }
    }
}
