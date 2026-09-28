package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSItemLimbs}: eating Army Guy limbs makes the player throw up and costs half a heart. */
public class ItemLimbs extends CreepsItem {
    private static final int USE_DURATION = 45;

    public ItemLimbs() {
        super("limbs", "limbs");
        setMaxStackSize(24);
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return USE_DURATION;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.eat;
    }

    /** 1.2.5 applied everything at once on right click and only played the eating animation afterwards. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.playSound("random.burp", 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);
        player.playSound(CreepsSounds.barfSound, 1.0F, 1.0F);
        stack.stackSize--;
        if (!world.isRemote) {
            player.attackEntityFrom(DamageSource.starve, ItemsConfig.LIMBS_DAMAGE);
            barf(world, player);
        }
        if (stack.stackSize > 0) {
            player.setItemInUse(stack, USE_DURATION);
        }
        return stack;
    }

    /** 1.2.5 barf: 250 partBarf blood particles thrown forward from the mouth. Server side, one packet. */
    static void barf(World world, EntityPlayer player) {
        double dx = -MathHelper.sin(player.rotationYaw * (float) Math.PI / 180.0F);
        double dz = MathHelper.cos(player.rotationYaw * (float) Math.PI / 180.0F);
        double mouthY = player.boundingBox.minY + 1.62D - 0.2D;
        CreepsEffects.spawn(world, CreepsEffects.Effect.BLOOD, player.posX, mouthY, player.posZ,
                dx * 0.25D, 0.0D, dz * 0.25D, CreepsParticleParts.BARF, 0.85F, 250, 0.0F, 0.1F);
    }
}
