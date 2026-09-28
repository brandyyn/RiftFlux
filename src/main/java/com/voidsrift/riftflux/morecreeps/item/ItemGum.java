package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * 1.2.5 Bubblegum: each use blows a bubble (1.2.5 CREEPSFxBubblegum) in front of the player's face with a chewing
 * animation; every seventh bubble uses up one piece and heals half a heart.
 *
 * <p>1.2.5 kept the blow cooldown and bubble count in fields of the single Item instance, shared by every player,
 * and ticked the cooldown from every inventory stack. They now live in the player's server-side entity data
 * ({@code MoreCreepsGumLastBlow} through {@link CreepsItem#tryUse}, 1.2.5 waited 11 ticks; the server-only
 * {@code MoreCreepsGumBubbles}), not the stack, because changing the stack's NBT would resync the slot and cut the chewing animation short.</p>
 */
public class ItemGum extends CreepsItem {
    private static final String SOUND_BLOW = "morecreeps:gumblow";
    private static final String TAG_LAST_BLOW = "MoreCreepsGumLastBlow";
    private static final String TAG_BUBBLES = "MoreCreepsGumBubbles";
    private static final int BLOW_COOLDOWN = 11;
    /** Sprite index handed to the BUBBLEGUM effect: the 1.2.5 bubble texture ({@code partBubble}). */
    private static final int PART_BUBBLE = 0;
    private static final float HEAL_AMOUNT = 1.0F;

    public ItemGum() {
        super("gum", "gum");
        setMaxStackSize(64);
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 25;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.eat;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!tryUse(player, world, TAG_LAST_BLOW, BLOW_COOLDOWN)) {
            return stack;
        }
        player.swingItem();
        player.setItemInUse(stack, getMaxItemUseDuration(stack));
        if (world.isRemote) {
            return stack;
        }

        NBTTagCompound tag = player.getEntityData();

        world.playSoundAtEntity(player, SOUND_BLOW, 1.0F, 1.0F);
        world.playSoundAtEntity(player, "random.burp", 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);

        int bubbles = tag.getInteger(TAG_BUBBLES);
        if (bubbles > 5) {
            bubbles = 0;
            if (!player.capabilities.isCreativeMode) {
                stack.stackSize--;
            }
            player.heal(HEAL_AMOUNT);
        } else {
            bubbles++;
        }
        tag.setInteger(TAG_BUBBLES, bubbles);

        float yaw = player.rotationYaw * (float) Math.PI / 180.0F;
        double xHeading = -MathHelper.sin(yaw);
        double zHeading = MathHelper.cos(yaw);
        // 1.2.5 posY was the eye height; the bubble started 0.65 above it.
        CreepsEffects.spawn(world, CreepsEffects.Effect.BUBBLEGUM,
                player.posX + xHeading * 0.95D, player.boundingBox.minY + 1.62D + 0.65D, player.posZ + zHeading * 0.95D,
                world.rand.nextFloat() * 0.5F * (xHeading < 0.0D ? -1.0F : 1.0F), 0.0D,
                world.rand.nextFloat() * 0.5F * (zHeading < 0.0D ? -1.0F : 1.0F),
                PART_BUBBLE, world.rand.nextFloat() * 20.0F);
        return stack;
    }
}
