package com.voidsrift.riftflux.deepresonance.item;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.radiation.RadiationManager;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

/**
 * Radiation monitor. While held, the server measures twice a second and stores the reading in the stack, which vanilla
 * inventory sync delivers to the client (the original polled the server with packets four times a second).
 */
public class ItemRadiationMonitor extends Item {
    public static final String TAG = "radiation";
    private final IIcon[] levels = new IIcon[10];

    public ItemRadiationMonitor() {
        setMaxStackSize(1);
        setUnlocalizedName("riftflux.deepresonance.radiation_monitor");
        setCreativeTab(DeepResonanceContent.tab);
    }

    public static int reading(ItemStack stack) {
        return stack.getTagCompound() == null ? 0 : stack.getTagCompound().getInteger(TAG);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
        if (world.isRemote || !held || (world.getTotalWorldTime() + entity.getEntityId()) % 10 != 0) {
            return;
        }
        int value = DeepResonanceConfig.radiation
                ? (int) RadiationManager.get(world).strengthAt(world, entity.posX, entity.posY, entity.posZ) : 0;
        if (value != reading(stack)) {
            if (stack.getTagCompound() == null) {
                stack.setTagCompound(new NBTTagCompound());
            }
            stack.getTagCompound().setInteger(TAG, value);
        }
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            int value = DeepResonanceConfig.radiation
                    ? (int) RadiationManager.get(world).strengthAt(world, player.posX, player.posY, player.posZ) : 0;
            player.addChatComponentMessage(value <= 0
                    ? new ChatComponentTranslation("riftflux.deepresonance.radiation.none")
                    : new ChatComponentTranslation("riftflux.deepresonance.radiation.strength", value));
        }
        return stack;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister reg) {
        for (int i = 0; i < levels.length; i++) {
            levels[i] = reg.registerIcon(DeepResonanceContent.tex("radiationMonitorItem" + i));
        }
        itemIcon = levels[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack) {
        int level = (int) (10.0F * reading(stack) / DeepResonanceConfig.maxRadiationMeter);
        return levels[Math.max(0, Math.min(9, level))];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass) {
        return getIconIndex(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        int value = reading(stack);
        list.add(value <= 0 ? EnumChatFormatting.GREEN + StatCollector.translateToLocal("riftflux.deepresonance.radiation.none")
                : EnumChatFormatting.RED + StatCollector.translateToLocalFormatted("riftflux.deepresonance.radiation.strength", value));
    }
}
