package terraWorld.terraArts.Common.Item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import baubles.api.BaubleType;
import baubles.api.expanded.IBaubleExpanded;
import cpw.mods.fml.common.registry.GameRegistry;
import makamys.satchels.compat.BaublesCompat;
import terraWorld.terraArts.API.IArtifact;
import terraWorld.terraArts.Utils.TAUtils;

import java.util.List;

public class ItemArtifact extends Item implements IArtifact, IBaubleExpanded {
    private static final String[] DEFAULT_ACCESSORY_SLOT_TYPES = {"accessories"};
    private ArtifactRarity rarity = ArtifactRarity.GOOD;

    public ItemArtifact setArtifactRarity(ArtifactRarity rarity) {
        this.rarity = rarity;
        return this;
    }

    @Override public String getSpeedModifierName(ItemStack stack) { return null; }
    @Override public float getSpeedModifierValue(ItemStack stack) { return 0.0F; }
    @Override public float getKnockbackModifierValue(ItemStack stack) { return 0.0F; }
    @Override public float setDamage(ItemStack stack, EntityPlayer player, float amount) { return amount; }
    @Override public float setFallDistance(ItemStack stack, EntityPlayer player, float distance) { return distance; }
    @Override public void setJump(ItemStack stack, EntityPlayer player) { }
    @Override public float setDamageOnAttack(ItemStack stack, EntityPlayer player, EntityLivingBase target, float amount) { return amount; }
    @Override public void onArtUpdate(ItemStack stack, EntityPlayer player) { }
    @Override public boolean performJump(ItemStack stack, EntityPlayer player) { return false; }
    @Override public boolean holdJump(ItemStack stack, EntityPlayer player) { return false; }

    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        // Baubles Expanded uses getBaubleTypes for custom slot types.  Keep a
        // valid legacy type for older Baubles code that still asks for it.
        return BaubleType.UNIVERSAL;
    }

    @Override
    public String[] getBaubleTypes(ItemStack stack) {
        GameRegistry.UniqueIdentifier identifier = GameRegistry.findUniqueIdentifierFor(this);
        if (identifier == null) return DEFAULT_ACCESSORY_SLOT_TYPES;
        // Reuse the shared mapping used by Satchels/Rift Flux items.  An
        // explicit mapping can move an artifact to existing Baubles types,
        // e.g. riftflux:wings=wings,accessories; the default remains the
        // dedicated TerraArts accessories slots.
        return BaublesCompat.getTypes(identifier.toString(), DEFAULT_ACCESSORY_SLOT_TYPES);
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase entity) { }

    @Override
    public void onEquipped(ItemStack stack, EntityLivingBase entity) {
        invalidateLoadout(entity);
    }

    @Override
    public void onUnequipped(ItemStack stack, EntityLivingBase entity) {
        invalidateLoadout(entity);
    }

    @Override
    public void onPlayerLoad(ItemStack stack, EntityLivingBase entity) {
        invalidateLoadout(entity);
    }

    @Override
    public boolean canEquip(ItemStack stack, EntityLivingBase entity) {
        return stack != null && stack.getItem() instanceof ItemArtifact && entity != null;
    }

    @Override
    public boolean canUnequip(ItemStack stack, EntityLivingBase entity) {
        return true;
    }

    private static void invalidateLoadout(EntityLivingBase entity) {
        if (entity instanceof EntityPlayer) {
            TAUtils.invalidateInventory((EntityPlayer) entity);
        }
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return rarity.colorCode() + super.getItemStackDisplayName(stack);
    }

    /**
     * All TerraArts accessories share this base class, so their effect
     * descriptions stay consistent and are available in every inventory,
     * Baubles slot, and recipe preview without an event/tick scan.
     */
    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        super.addInformation(stack, player, tooltip, advanced);
        String key = getUnlocalizedName(stack) + ".tooltip";
        if (StatCollector.canTranslate(key)) {
            tooltip.add(EnumChatFormatting.GRAY.toString() + StatCollector.translateToLocal(key));
        }
    }
}
