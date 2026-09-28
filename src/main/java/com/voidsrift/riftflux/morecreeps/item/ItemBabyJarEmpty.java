package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityBigBaby;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * 1.2.5 {@code CREEPSItemBabyJarEmpty}. A shrunken Big Baby is put into the jar by the Big Baby itself; using the
 * jar with no Big Baby within 8 blocks plays the "find a baby" hint.
 */
public class ItemBabyJarEmpty extends CreepsItem {
    /** Needs a {@code babyjarempty} entry in sounds.json (the .ogg ships with the module). */
    private static final String HINT_SOUND = "morecreeps:babyjarempty";
    private static final String HINT_TAG = "MoreCreepsBabyJarHint";
    /** 1.2.5 played the hint once per game session; once per six seconds per player is close without spamming. */
    private static final int HINT_COOLDOWN = 120;

    public ItemBabyJarEmpty() {
        super("baby_jar_empty", "babyjarempty");
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.getEntitiesWithinAABB(EntityBigBaby.class, player.boundingBox.expand(8.0D, 8.0D, 8.0D)).isEmpty()
                && tryUse(player, world, HINT_TAG, HINT_COOLDOWN)) {
            player.playSound(HINT_SOUND, 1.0F, 1.0F);
        }
        return stack;
    }
}
