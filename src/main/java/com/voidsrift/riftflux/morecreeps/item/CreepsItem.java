package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.List;

/**
 * Base item for the More Creeps port. {@code itemName} is the 1.12.2 registry path; it becomes the
 * {@code morecreeps.<itemName>} unlocalized name and registry name, and {@code textureName} selects
 * {@code assets/morecreeps/textures/items/<textureName>.png} (taken from the 1.12.2 item model).
 */
public class CreepsItem extends Item {
    private final String itemName;
    private final String tooltipKey;

    public CreepsItem(String itemName, String textureName, boolean noCreativeTab) {
        this.itemName = itemName;
        setUnlocalizedName(MoreCreeps.MODID + "." + itemName);
        setTextureName(MoreCreeps.prefix(textureName));
        if (!noCreativeTab) {
            setCreativeTab(MoreCreeps.CREATIVE_TAB);
        }
        tooltipKey = tooltipKey(this);
    }

    public CreepsItem(String itemName, String textureName) {
        this(itemName, textureName, false);
    }

    public String getItemName() {
        return itemName;
    }

    public float getSoundVolume() {
        return 0.5F;
    }

    public float getSoundPitch() {
        return 0.4F / ((itemRand.nextFloat() * 0.4F) + 0.8F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        addTooltip(tooltipKey, lines);
    }

    /** {@code item.morecreeps.<name>.tooltip}; computed once per item so tooltips build no keys per frame. */
    static String tooltipKey(Item item) {
        return item.getUnlocalizedName() + ".tooltip";
    }

    /** Adds the gray one-line tooltip stored under {@code key}, when the language defines it. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    static void addTooltip(String key, List lines) {
        if (StatCollector.canTranslate(key)) {
            lines.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal(key));
        }
    }

    /**
     * Per-player use cooldown kept as the world time of the last accepted use in the player's entity data (not
     * in the stack, so stackable items keep stacking). Each side keeps its own copy, so the client predicts the
     * same result the server enforces. Returns false while fewer than {@code ticks} ticks have passed since the
     * last accepted use; otherwise records this use and returns true.
     */
    static boolean tryUse(EntityPlayer player, World world, String tag, int ticks) {
        long now = world.getTotalWorldTime();
        NBTTagCompound data = player.getEntityData();
        if (ticks > 0 && data.hasKey(tag)) {
            long last = data.getLong(tag);
            // A time in the future (world time reset, edited data) never blocks.
            if (now >= last && now - last < ticks) {
                return false;
            }
        }
        data.setLong(tag, now);
        return true;
    }
}
