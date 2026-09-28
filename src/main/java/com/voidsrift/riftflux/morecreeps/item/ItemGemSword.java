package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * 1.2.5 {@code CREEPSItemGemSword}: 256 uses, 25 damage, digs everything at speed 55, hums when swung and
 * trails bubbles while held.
 *
 * <p>1.12.2 also had a commented-out right-click that called {@code JailManager.buildJail} (and a castle
 * generator). It was a leftover debug hook for testing structures, not gameplay, so it is not ported.</p>
 */
public class ItemGemSword extends CreepsItemSword {
    public ItemGemSword() {
        super("gem_sword", "gemsword", ToolMaterial.EMERALD, ItemsConfig.GEM_SWORD_DURABILITY, ItemsConfig.GEM_SWORD_DAMAGE);
    }

    @Override
    public float func_150893_a(ItemStack stack, Block block) {
        return 55.0F;
    }

    @Override
    public boolean func_150897_b(Block block) {
        return true;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isSelected) {
        super.onUpdate(stack, world, entity, slot, isSelected);

        if (!isSelected || !(entity instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) entity;
        if (player.isSwingInProgress) {
            player.playSound(CreepsSounds.gemSwordSound, 0.6F, getSoundPitch());
        }

        // The held-item update only runs for the local player on the client, so the bubbles are drawn locally.
        if (world.isRemote) {
            double dx = -MathHelper.sin(player.rotationYaw * (float) Math.PI / 180.0F);
            double dz = MathHelper.cos(player.rotationYaw * (float) Math.PI / 180.0F);
            // 1.2.5 used the eye position minus 0.5.
            double eyeY = player.boundingBox.minY + 1.62D;
            CreepsEffects.spawn(world, CreepsEffects.Effect.SMOKE,
                    player.posX + itemRand.nextGaussian() * 0.25D - itemRand.nextGaussian() * 0.25D + dx,
                    eyeY - 0.5D + itemRand.nextGaussian() * 0.5D - itemRand.nextGaussian() * 0.5D,
                    player.posZ + itemRand.nextGaussian() * 0.25D - itemRand.nextGaussian() * 0.25D + dz,
                    0.0D, 0.0D, 0.0D, CreepsParticleParts.BUBBLE, 0.05F);
        }
    }
}
