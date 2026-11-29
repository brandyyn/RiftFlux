package addonMasters.items;

import com.voidsrift.riftflux.pets.ItemPetOcarina;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

/** Beastmaster whistle using the roster-backed ocarina pet binding protocol. */
public class ItemPetWhistle extends ItemPetOcarina {
    @SideOnly(Side.CLIENT)
    private IIcon whistleIcon;

    public ItemPetWhistle() {
        super();
        setUnlocalizedName("rpginventory.whistle");
    }

    @Override
    protected String getBondItemNameKey() {
        return "text.riftflux.bond_item.whistle";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        whistleIcon = register.registerIcon("rpginventorymod:whistle");
        itemIcon = whistleIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return whistleIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(net.minecraft.item.Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item, 1, 0));
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item.rpginventory.whistle";
    }
}
