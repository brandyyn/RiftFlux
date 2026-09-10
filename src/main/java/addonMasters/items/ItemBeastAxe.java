package addonMasters.items;

import addonMasters.BeastMasterPetService;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import rpgInventory.item.ItemRpgSword;

/** Beastmaster weapon; right-clicking a creature performs the tame action. */
public class ItemBeastAxe extends ItemRpgSword {
    public ItemBeastAxe(Item.ToolMaterial mat) {
        super(mat);
    }

    public boolean canHarvestBlock(Block block) {
        return block != null && (block.getMaterial() == Material.wood
                || block.getMaterial() == Material.plants
                || block.getMaterial() == Material.vine);
    }

    public boolean onBlockDestroyed(ItemStack stack, World world, Block block,
                                    int x, int y, int z, EntityLivingBase breaker) {
        stack.damageItem(1, breaker);
        return true;
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player,
                                            EntityLivingBase target) {
        if (!BeastMasterPetService.tameWithAxe(player, target)) {
            return false;
        }
        if (!player.worldObj.isRemote && !player.capabilities.isCreativeMode) {
            stack.damageItem(1, player);
        }
        player.swingItem();
        return true;
    }
}
