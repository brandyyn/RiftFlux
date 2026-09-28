package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityAtom;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** 1.2.5 Atom Packet: throws a live Atom in the direction the player looks. */
public class ItemAtom extends CreepsItem {
    public ItemAtom() {
        super("atom", "atomitem");
        setMaxStackSize(16);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.swingItem();
        if (!player.capabilities.isCreativeMode) {
            stack.stackSize--;
        }
        world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));

        if (!world.isRemote) {
            float yaw = player.rotationYaw * (float) Math.PI / 180.0F;
            float pitch = player.rotationPitch * (float) Math.PI / 180.0F;
            double xHeading = -MathHelper.sin(yaw);
            double zHeading = MathHelper.cos(yaw);

            EntityAtom atom = new EntityAtom(world);
            // 1.2.5 launched from the single-player posY, which was eye height.
            atom.setLocationAndAngles(player.posX + xHeading * 0.8D, player.posY + player.getEyeHeight(), player.posZ + zHeading * 0.8D,
                    player.rotationYaw, 0.0F);
            atom.motionX = 1.7D * xHeading * MathHelper.cos(pitch);
            atom.motionY = -1.8D * MathHelper.sin(pitch);
            atom.motionZ = 1.7D * zHeading * MathHelper.cos(pitch);
            atom.determineBaseTexture();
            atom.setInitialHealth();
            world.spawnEntityInWorld(atom);
        }
        return stack;
    }
}
