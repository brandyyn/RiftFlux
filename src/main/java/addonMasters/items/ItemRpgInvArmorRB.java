/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraft.util.DamageSource
 */
package addonMasters.items;

import addonMasters.RpgMastersAddon;
import addonMasters.RogueDaggerLunge;
import addonMasters.models.DaggerShield;
import addonMasters.models.LionHead;
import addonMasters.models.ModelDaggerR;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.item.armor.ItemRpgInvArmor;
import rpgInventory.models.MainShield;

@cpw.mods.fml.common.Optional.Interface(iface = "mods.battlegear2.api.IUsableItem", modid = "battlegear2")
public class ItemRpgInvArmorRB
extends ItemRpgInvArmor implements mods.battlegear2.api.IUsableItem {
    /** Rogue Dagger right-click belongs to its dash/combo ability, not an offhand swing. */
    @cpw.mods.fml.common.Optional.Method(modid = "battlegear2")
    public boolean isUsedOverAttack(ItemStack stack) {
        return this == RpgMastersAddon.daggers;
    }
    private LionHead lion = new LionHead();
    private DaggerShield rogueBashModel = new DaggerShield();
    private ModelDaggerR normalDaggerModel = new ModelDaggerR();

    public ItemRpgInvArmorRB(int par4, int maxDamage, String name, String resourcelocation) {
        super(par4, maxDamage, -1, resourcelocation);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (this == RpgMastersAddon.daggers) {
            // Rogue Dagger right-click is an ability action; never fall through
            // to ItemRpgInvArmor's auto-equip/bauble-slot insertion path.
            RogueDaggerLunge.tryStart(player);
            return stack;
        }
        return super.onItemRightClick(stack, world, player);
    }

    @Override
    public String bindShieldToArmorClass() {
        if (((Object)((Object)this)).equals(RpgMastersAddon.beastShield)) {
            return RpgMastersAddon.CLASSBEASTMASTER;
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.daggers)) {
            return RpgMastersAddon.CLASSROGUE;
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.rogueBash)) {
            return RpgMastersAddon.CLASSROGUE;
        }
        return super.bindShieldToArmorClass();
    }

    @Override
    public MainShield getShieldModel() {
        if (((Object)((Object)this)).equals(RpgMastersAddon.beastShield)) {
            return this.lion;
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.daggers)) {
            return this.normalDaggerModel;
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.rogueBash)) {
            return this.rogueBashModel;
        }
        return super.getShieldModel();
    }

    public boolean hitEntity(ItemStack par1ItemStack, EntityLivingBase par2EntityLiving, EntityLivingBase par3EntityLiving) {
        return hitEntityWithDamageMultiplier(par1ItemStack, par2EntityLiving,
                par3EntityLiving, 1.0F);
    }

    /** Applies one Rogue Dagger hit, optionally scaling only its dagger damage. */
    public boolean hitEntityWithDamageMultiplier(ItemStack par1ItemStack,
            EntityLivingBase par2EntityLiving, EntityLivingBase par3EntityLiving,
            float damageMultiplier) {
        EntityPlayer player = (EntityPlayer)par3EntityLiving;
        PlayerRpgInventory.get(player);
        // Use the stack that actually delivered the hit. This matters for
        // Backhand/offhand and the dual-dagger crouch attack, where the
        // current inventory slot is not necessarily the attacking stack.
        if (par1ItemStack != null && par1ItemStack.getItem() == RpgMastersAddon.daggers) {
            float classBonusDamage = 0.0F;
            if (RpgInventoryMod.playerHasClass(player, RpgMastersAddon.CLASSROGUESHIELDED)) {
                par2EntityLiving.addPotionEffect(new PotionEffect(Potion.poison.id, 60, 1));
            } else if (RpgInventoryMod.playerHasClass(player, RpgMastersAddon.CLASSROGUE)) {
                par2EntityLiving.addPotionEffect(new PotionEffect(Potion.poison.id, 30, 0));
                if (player.worldObj.isDaytime()) {
                    classBonusDamage = 10.0F;
                }
            }
            float baseDamage = player.worldObj.isDaytime() ? 6.0F : 10.0F;
            float scaledDamage = (baseDamage + classBonusDamage)
                    * Math.max(0.0F, damageMultiplier);
            if (scaledDamage > 0.0F) {
                par2EntityLiving.attackEntityFrom(
                        DamageSource.causePlayerDamage(player), scaledDamage);
            }
        }
        return false;
    }

    @Override
    public String shieldClass() {
        if (((Object)((Object)this)).equals(RpgMastersAddon.beastShield)) {
            return RpgMastersAddon.CLASSBEASTMASTERSHIELDED;
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.daggers)) {
            return RpgMastersAddon.CLASSROGUESHIELDED;
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.rogueBash)) {
            return RpgMastersAddon.CLASSROGUESHIELDED;
        }
        return super.shieldClass();
    }

    @Override
    public double getBlockChancePercent() {
        if (((Object)((Object)this)).equals(RpgMastersAddon.beastShield)) {
            return configuredBlockChance(10.0D);
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.daggers)) {
            return configuredBlockChance(6.0D);
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.rogueBash)) {
            return configuredBlockChance(6.0D);
        }
        return super.getBlockChancePercent();
    }

    @Override
    public double getInnateDamageReductionPercent() {
        if (((Object)((Object)this)).equals(RpgMastersAddon.beastShield)
                || ((Object)((Object)this)).equals(RpgMastersAddon.daggers)
                || ((Object)((Object)this)).equals(RpgMastersAddon.rogueBash)) {
            return configuredDamageReduction(
                    ((Object)((Object)this)).equals(RpgMastersAddon.beastShield) ? 27.0D : 16.0D);
        }
        return super.getInnateDamageReductionPercent();
    }

    @Override
    public double getInnateMeleeDamageReductionPercent() {
        if (((Object)((Object)this)).equals(RpgMastersAddon.beastShield)) {
            return configuredMeleeDamageReduction(27.0D);
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.daggers)) {
            return configuredMeleeDamageReduction(16.0D);
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.rogueBash)) {
            return configuredMeleeDamageReduction(16.0D);
        }
        return super.getInnateMeleeDamageReductionPercent();
    }

    @Override
    public double getInnateRangedDamageReductionPercent() {
        if (((Object)((Object)this)).equals(RpgMastersAddon.beastShield)) {
            return configuredRangedDamageReduction(16.0D);
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.daggers)) {
            return configuredRangedDamageReduction(28.0D);
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.rogueBash)) {
            return configuredRangedDamageReduction(28.0D);
        }
        return super.getInnateRangedDamageReductionPercent();
    }
}
