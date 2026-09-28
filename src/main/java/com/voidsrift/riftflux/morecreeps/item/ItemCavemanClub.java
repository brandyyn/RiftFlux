package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.CreepsPlayerData;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSItemCavemanClub}: wooden club, 64 uses, 4 damage, plays cave drums while held. */
public class ItemCavemanClub extends CreepsItemSword {
    public ItemCavemanClub() {
        super("caveman_club", "cavemanclub", ToolMaterial.WOOD, ItemsConfig.CAVEMAN_CLUB_DURABILITY, ItemsConfig.CAVEMAN_CLUB_DAMAGE);
    }

    @Override
    public float func_150893_a(ItemStack stack, Block block) {
        return 3.0F;
    }

    @Override
    public boolean func_150897_b(Block block) {
        return false;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isSelected) {
        super.onUpdate(stack, world, entity, slot, isSelected);

        // The drum timer is per player (1.2.5 kept one timer on the shared item).
        if (isSelected && entity instanceof EntityPlayer) {
            CreepsPlayerData data = CreepsPlayerData.get((EntityPlayer) entity);
            data.setDrumsTime(data.getDrumsTime() - 1);
            if (data.getDrumsTime() < 0) {
                entity.playSound(CreepsSounds.caveDrumsSound, 0.65F, 0.9F);
                data.setDrumsTime(itemRand.nextInt(200) + 150);
            }
        }
    }
}
