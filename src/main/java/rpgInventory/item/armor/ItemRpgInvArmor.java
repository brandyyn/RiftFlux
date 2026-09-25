/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemDye
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.util.StatCollector
 *  net.minecraft.world.World
 */
package rpgInventory.item.armor;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import baubles.api.BaubleType;
import baubles.api.expanded.IBaubleExpanded;
import com.voidsrift.riftflux.combat.RangedAttackHelper;
import rpgInventory.RpgInventoryMod;
import rpgInventory.accessory.AccessoryRegistry;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.item.RpgInventoryTooltips;
import rpgInventory.models.MainShield;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.rpginventory.RpgInventoryBaubleBridge;

public class ItemRpgInvArmor
extends Item implements IBaubleExpanded {
    private final int[] maxDamageArray = new int[]{30, 20, 50, 20, 30, 30};
    public static final int NECKLACE = 0;
    public static final int SHIELD = 1;
    public static final int CLOAK = 2;
    public static final int GLOVES = 3;
    public static final int RING = 4;
    public int armorType;
    private final ResourceLocation TEXTURE;
    private final int colorState;

    public ItemRpgInvArmor(int armorType, int maxDamage, int color, String resourcelocation) {
        this.colorState = color;
        this.armorType = armorType;
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setMaxDamage(maxDamage);
        this.TEXTURE = new ResourceLocation(resourcelocation);
    }

    public ItemRpgInvArmor(int armorType) {
        this(armorType, 0, -1, null);
    }

    public ItemRpgInvArmor(int armortype, int maxdamage, String resourcelocation) {
        this(armortype, maxdamage, -1, resourcelocation);
    }

    public void addInformation(ItemStack stack, EntityPlayer p1, List list, boolean yesno) {
        if (this.armorType == SHIELD) {
            RpgInventoryTooltips.addShieldInformation(list, this);
        }
        AccessoryRegistry.addTooltip(stack, list);
    }

    public String bindShieldToArmorClass() {
        return "none";
    }

    @SideOnly(value=Side.CLIENT)
    public int getColorFromItemStack(ItemStack par1ItemStack, int par2) {
        if (this.colorState < 16 && this.colorState >= 0) {
            return ItemDye.field_150922_c[this.colorState];
        }
        return 0xFFFFFF;
    }

    public ResourceLocation getMantleTexture() {
        return null;
    }

    public int getBlockChance() {
        double percent = getBlockChancePercent();
        return percent <= 0.0D ? 0 : (int)Math.round(100.0D / percent);
    }

    /** Current full-block chance as a percentage in the inclusive range 0-100. */
    public double getBlockChancePercent() {
        return 0.0D;
    }

    /**
     * Legacy/shared innate damage reduction as a percentage. Source-aware
     * shield handling uses the melee/ranged accessors below.
     */
    public double getInnateDamageReductionPercent() {
        return 0.0D;
    }

    /** Configured innate reduction against direct entity (melee) damage. */
    public double getInnateMeleeDamageReductionPercent() {
        return configuredMeleeDamageReduction(getInnateDamageReductionPercent());
    }

    /** Configured innate reduction against projectile (ranged) damage. */
    public double getInnateRangedDamageReductionPercent() {
        return configuredRangedDamageReduction(getInnateDamageReductionPercent());
    }

    /** Returns the configured reduction for this concrete incoming source. */
    public double getInnateDamageReductionPercent(DamageSource source) {
        if (RangedAttackHelper.isRangedDamage(source)) {
            return getInnateRangedDamageReductionPercent();
        }
        if (RangedAttackHelper.isMeleeDamage(source)) {
            return getInnateMeleeDamageReductionPercent();
        }
        return 0.0D;
    }

    /** Reads the shared per-item shield percentage using this item's unlocalized alias. */
    protected final double configuredBlockChance(double fallback) {
        String name = getUnlocalizedName();
        if (name == null) {
            return fallback;
        }
        int separator = name.lastIndexOf('.');
        String alias = separator >= 0 ? name.substring(separator + 1) : name;
        return ModConfig.rpgInventoryShieldBlockChance(alias, fallback);
    }

    /** Reads the shared per-item innate reduction using this item's unlocalized alias. */
    protected final double configuredDamageReduction(double fallback) {
        String name = getUnlocalizedName();
        if (name == null) {
            return fallback;
        }
        int separator = name.lastIndexOf('.');
        String alias = separator >= 0 ? name.substring(separator + 1) : name;
        return ModConfig.rpgInventoryShieldDamageReduction(alias, fallback);
    }

    /** Reads the configured melee reduction using this item's unlocalized alias. */
    protected final double configuredMeleeDamageReduction(double fallback) {
        String name = getUnlocalizedName();
        if (name == null) {
            return fallback;
        }
        int separator = name.lastIndexOf('.');
        String alias = separator >= 0 ? name.substring(separator + 1) : name;
        return ModConfig.rpgInventoryShieldMeleeDamageReduction(alias, fallback);
    }

    /** Reads the configured ranged reduction using this item's unlocalized alias. */
    protected final double configuredRangedDamageReduction(double fallback) {
        String name = getUnlocalizedName();
        if (name == null) {
            return fallback;
        }
        int separator = name.lastIndexOf('.');
        String alias = separator >= 0 ? name.substring(separator + 1) : name;
        return ModConfig.rpgInventoryShieldRangedDamageReduction(alias, fallback);
    }

    int[] getMaxDamageArray() {
        return this.maxDamageArray;
    }

    public MainShield getShieldModel() {
        return new MainShield();
    }

    public ResourceLocation getTexture() {
        return this.TEXTURE;
    }

    public int getRenderColor() {
        if (this.colorState < 16 && this.colorState >= 0) {
            return ItemDye.field_150922_c[this.colorState];
        }
        return 0xFFFFFF;
    }

    @SideOnly(value=Side.CLIENT)
    public boolean hasEffect(ItemStack par1ItemStack) {
        return par1ItemStack.getItem() == RpgInventoryMod.cloakI;
    }

    public boolean isMantle() {
        return false;
    }

    public ItemStack onItemRightClick(ItemStack par1ItemStack, World par2World, EntityPlayer par3EntityPlayer) {
        PlayerRpgInventory inv = PlayerRpgInventory.get(par3EntityPlayer);
        for (int i = 0; i < inv.getSizeInventory(); ++i) {
            if (inv.getStackInSlot(i) != null || !inv.isItemValidForSlot(i, par1ItemStack)) continue;
            inv.setInventorySlotContents(i, par1ItemStack);
            par3EntityPlayer.destroyCurrentEquippedItem();
            break;
        }
        return super.onItemRightClick(par1ItemStack, par2World, par3EntityPlayer);
    }

    public String shieldClass() {
        return "none";
    }

    /** RPGInventory items can live in the matching canonical Baubles slot. */
    @Override
    public String[] getBaubleTypes(ItemStack stack) {
        String type;
        switch (this.armorType) {
            case NECKLACE:
                type = RpgInventoryBaubleBridge.TYPE_AMULET;
                break;
            case SHIELD:
                type = RpgInventoryBaubleBridge.TYPE_SHIELD;
                break;
            case CLOAK:
                type = RpgInventoryBaubleBridge.TYPE_CAPE;
                break;
            case GLOVES:
                type = RpgInventoryBaubleBridge.TYPE_GAUNTLET;
                break;
            case RING:
                type = RpgInventoryBaubleBridge.TYPE_RING;
                break;
            case 5:
                type = RpgInventoryBaubleBridge.TYPE_CHARM;
                break;
            default:
                return new String[0];
        }
        // RPGInventory accessories are deliberately isolated from the
        // ordinary Baubles family.  Do not expand this declaration through
        // user compatibility mappings: a gem slot is a distinct storage
        // slot, not an alias for amulet/ring/shield/cape/etc.
        return new String[]{type};
    }

    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        switch (this.armorType) {
            case NECKLACE:
                return BaubleType.AMULET;
            case RING:
                return BaubleType.RING;
            default:
                return BaubleType.UNIVERSAL;
        }
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase player) {
        // RPGInventoryEventHooks owns RPG effects; this callback is only the
        // Baubles compatibility contract and must not apply them twice.
    }

    @Override
    public void onEquipped(ItemStack stack, EntityLivingBase player) {
    }

    @Override
    public void onUnequipped(ItemStack stack, EntityLivingBase player) {
    }

    @Override
    public boolean canEquip(ItemStack stack, EntityLivingBase player) {
        return stack != null && stack.getItem() == this
                && (this.armorType != 5 || stack.getItemDamage() > 0);
    }

    @Override
    public boolean canUnequip(ItemStack stack, EntityLivingBase player) {
        return true;
    }
}
