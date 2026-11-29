package addonMasters.items;

import addonMasters.BeastMasterPetService;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import rpgInventory.item.armor.ItemRpgInvArmor;

/** One dynamic Beastmaster crystal; its tint identifies the stored creature. */
public class ItemCrystal extends ItemRpgInvArmor {
    public ItemCrystal(int armorType, int maxDamage, String name) {
        super(armorType, maxDamage, -1, "");
        this.setHasSubtypes(false);
        this.maxStackSize = 1;
    }

    public static boolean isFilled(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemCrystal
                && stack.hasTagCompound()
                && stack.getTagCompound().getBoolean(BeastMasterPetService.CRYSTAL_PET_TAG)
                && stack.getTagCompound().hasKey(BeastMasterPetService.CRYSTAL_SNAPSHOT_TAG, 10);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        if (!isFilled(stack)) {
            list.add(StatCollector.translateToLocal("item.petCrystal.0.name"));
            return;
        }
        NBTTagCompound tags = stack.getTagCompound();
        String name = tags.getString("PetName");
        String type = tags.getString("PetType");
        if (!name.isEmpty()) {
            list.add(name);
        }
        if (!type.isEmpty()) {
            list.add(type);
        }
        if (tags.hasKey("PetLevel")) {
            list.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.level_s", tags.getInteger("PetLevel")));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int renderPass) {
        if (!isFilled(stack)) {
            return 0x8BD8FF;
        }
        String type = stack.getTagCompound().getString("PetType");
        int hash = type.hashCode();
        int red = 72 + (hash & 0x7F);
        int green = 72 + ((hash >>> 8) & 0x7F);
        int blue = 72 + ((hash >>> 16) & 0x7F);
        return (red << 16) | (green << 8) | blue;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        if (isFilled(stack)) {
            String name = stack.getTagCompound().getString("PetName");
            if (!name.isEmpty()) {
                return name;
            }
        }
        return StatCollector.translateToLocal("item.petCrystal.0.name");
    }

    @Override
    public boolean getShareTag() {
        return true;
    }

    @Override
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item, 1, 0));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack) {
        return stack.isItemEnchanted();
    }

    @Override
    public void onEquipped(ItemStack stack, EntityLivingBase player) {
        if (player instanceof EntityPlayer) {
            BeastMasterPetService.ensureActive((EntityPlayer) player, stack);
        }
    }

    @Override
    public void onUnequipped(ItemStack stack, EntityLivingBase player) {
        if (player instanceof EntityPlayer) {
            BeastMasterPetService.storeActive((EntityPlayer) player, stack);
        }
    }

    @Override
    public boolean canEquip(ItemStack stack, EntityLivingBase player) {
        return stack != null && stack.getItem() == this
                && (stack.getItemDamage() == 0 || isFilled(stack));
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.itemIcon = register.registerIcon("rpginventorymod:petCrystal");
    }
}
