package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

final class RitualFlask extends Item {
    private final boolean holy;
    private final String id;

    private RitualFlask(boolean holy) {
        this.holy = holy;
        id = holy ? "holy_water" : "hell_broth";
        setUnlocalizedName("riftflux.occultwhispers." + id);
        setTextureName("riftflux:occultwhispers/" + id);
        setCreativeTab(CreativeTabs.tabCombat);
        setMaxStackSize(1);
        setMaxDamage(30);
    }

    static Item register(boolean holy) {
        RitualFlask flask = new RitualFlask(holy);
        GameRegistry.registerItem(flask, "occultwhispers_" + flask.id);
        return flask;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) {
            return stack;
        }
        EntityLivingBase target = ChthonicKnife.lookedAt(world, player, 2);
        if (target == null) {
            return stack;
        }
        float damage = 0;
        if (target instanceof EntityPlayer) {
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get((EntityPlayer) target);
            if (holy && data.soulTaint() >= 50) {
                damage = 3.0F + 0.01F * data.soulTaint();
            } else if (!holy && "lord".equals(data.cult) && data.faith > 0) {
                damage = 3.0F + 0.01F * data.faith;
            }
        } else if (holy && (target.isEntityUndead() || target instanceof OccultBrownie || target instanceof OccultDemon)) {
            damage = 1 + world.rand.nextInt(29);
        }
        if (damage <= 0 || !target.attackEntityFrom(DamageSource.causePlayerDamage(player), damage)) {
            return stack;
        }
        int roll = world.rand.nextInt(10);
        Potion effect = roll < 3 ? Potion.moveSlowdown : roll < 6 ? Potion.weakness
                : roll < 8 ? Potion.blindness : Potion.wither;
        target.addPotionEffect(new PotionEffect(effect.id, 200, 2));
        world.playSoundAtEntity(target, "random.fizz", 1.0F, 1.0F);
        ((WorldServer) world).func_147487_a(holy ? "spell" : "largesmoke",
                target.posX, target.boundingBox.minY + target.height * 0.5, target.posZ,
                8, target.width * 0.5, target.height * 0.25, target.width * 0.5, 0.02);
        stack.damageItem(1, player);
        return stack;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers." + id));
    }
}
