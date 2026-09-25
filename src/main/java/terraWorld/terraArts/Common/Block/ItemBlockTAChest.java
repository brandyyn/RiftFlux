/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.item.ItemBlock
 */
package terraWorld.terraArts.Common.Block;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import com.voidsrift.riftflux.terramine.BlockTerraMineChest;
import com.voidsrift.riftflux.terramine.TerraMineChestLockInfo;
import terraWorld.terraArts.Common.Registry.ItemRegistry;
import terraWorld.terraArts.Utils.TAConfig;

import java.util.List;

public class ItemBlockTAChest
extends ItemBlock {
    public ItemBlockTAChest(Block p_i45328_1_) {
        super(p_i45328_1_);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        String displayName = super.getItemStackDisplayName(stack);
        if (stack == null) {
            return displayName;
        }
        Block block = Block.getBlockFromItem(stack.getItem());
        if (!(block instanceof BlockTerraMineChest)) {
            return displayName;
        }
        return TerraMineChestLockInfo.getTierColor(getChestTier(stack, (BlockTerraMineChest) block))
                + displayName
                + EnumChatFormatting.RESET;
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        super.addInformation(stack, player, tooltip, advanced);

        Block block = Block.getBlockFromItem(stack.getItem());
        if (!(block instanceof BlockTerraMineChest)) {
            return;
        }

        if (!TAConfig.chestsRequireKeys || ItemRegistry.key == null) {
            return;
        }

        NBTTagCompound tag = stack.getTagCompound();
        if (tag != null && tag.getBoolean("unlocked")) {
            return;
        }

        int tier = getChestTier(stack, (BlockTerraMineChest) block);
        tooltip.add(TerraMineChestLockInfo.getLockedTooltip(tier));
    }

    private static int getChestTier(ItemStack stack, BlockTerraMineChest block) {
        NBTTagCompound tag = stack == null ? null : stack.getTagCompound();
        if (tag != null && tag.hasKey("rarity")) {
            return tag.getInteger("rarity");
        }
        return block.getRequiredKeyTier(null);
    }
}
