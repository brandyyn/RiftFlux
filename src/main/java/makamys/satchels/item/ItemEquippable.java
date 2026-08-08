package makamys.satchels.item;

import java.util.List;

import makamys.satchels.compat.BaublesCompat;
import makamys.satchels.gui.TooltippedItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

public class ItemEquippable extends Item implements TooltippedItem {

    protected int getDefaultColor() {
        return CarrierColor.DEFAULT_COLOR;
    }

    public boolean hasColor(ItemStack stack) {
        return CarrierColor.hasColor(stack);
    }

    public int getColor(ItemStack stack) {
        return CarrierColor.getColor(stack, getDefaultColor());
    }

    public void setColor(ItemStack stack, int color) {
        CarrierColor.setColor(stack, color);
    }

    public void removeColor(ItemStack stack) {
        CarrierColor.removeColor(stack);
    }

    @Override
    public int getColorFromItemStack(ItemStack stack, int renderPass) {
        return renderPass == 0 ? getColor(stack) : 0xFFFFFF;
    }

    @Override
    public void getTooltips(List<String> linesNormal, List<String> linesDetails, ItemTooltipEvent event) {
        // No extra hints; equip via Baubles slots.
    }
    
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if(!world.isRemote && stack != null) {
            String[] types = stack.getItem() instanceof ItemSatchel
                    ? BaublesCompat.getTypes(BaublesCompat.ITEM_SATCHEL, BaublesCompat.TYPE_SATCHEL)
                    : (stack.getItem() instanceof ItemPouch
                    ? BaublesCompat.getTypes(BaublesCompat.ITEM_POUCH, BaublesCompat.TYPE_POUCH)
                    : null);
            if(types != null && BaublesCompat.equipToFirstEmpty(player, stack, types)) {
                return stack;
            }
        }
        return stack;
    }

}
