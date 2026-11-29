/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.Item
 */
package addonMasters.items;

import addonMasters.RpgMastersAddon;
import com.voidsrift.riftflux.pets.PetRosterService;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.StatCollector;

public class ItemCandy
extends Item {
    public ItemCandy(int par1) {
        this.maxStackSize = 6;
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target) {
        if (this != RpgMastersAddon.petCandy || stack == null || player == null || target == null
                || target.isDead) {
            return false;
        }
        if (player.worldObj.isRemote) {
            return true;
        }
        if (!PetRosterService.isOwnedBy(target, player)) {
            return false;
        }
        IAttributeInstance maxHealth = target.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        if (maxHealth == null) {
            return false;
        }
        PetRosterService.applyRareCandyHealthBonus(target);
        maxHealth.setBaseValue(maxHealth.getBaseValue() + 2.0D);
        target.getEntityData().setDouble(
                PetRosterService.RARE_CANDY_MAX_HEALTH_TAG,
                maxHealth.getBaseValue()
        );
        target.setHealth(Math.min(target.getMaxHealth(), target.getHealth() + 2.0F));
        // The roster snapshot contains the serialized attribute base value.  This is
        // also the snapshot used by crystal storage and necromancy revival.
        PetRosterService.track(target, true);
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.pet_gained_2_max_health_permanently"));
        player.swingItem();
        return true;
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        if (this == RpgMastersAddon.petCandy) {
            list.add(StatCollector.translateToLocal("tooltip.rpginventory.rare_candy"));
        }
    }
}
