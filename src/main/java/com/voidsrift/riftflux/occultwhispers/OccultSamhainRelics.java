package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

final class OccultSamhainRelics {
    private static final String NS = "riftflux.occultwhispers.";
    static Item harp;
    static Item whip;
    static Item head;

    private OccultSamhainRelics() {}

    static void register() {
        harp = new Relic("aillens_harp", "harp", 1000, true);
        head = new Relic("dullahan_head", "dullahan_head", 30, false);
        whip = new ItemSword(Item.ToolMaterial.WOOD) {
            @Override @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
                lines.add(StatCollector.translateToLocal("tooltip." + NS + "dullahan_whip"));
            }
        }.setMaxDamage(10).setUnlocalizedName(NS + "dullahan_whip").setTextureName("riftflux:occultwhispers/spine");
        GameRegistry.registerItem(harp, "occultwhispers_aillens_harp");
        GameRegistry.registerItem(whip, "occultwhispers_dullahan_whip");
        GameRegistry.registerItem(head, "occultwhispers_dullahan_head");
    }

    @SuppressWarnings("unchecked")
    static boolean lull(WorldServer world, EntityLivingBase source, EntityPlayer owner, double radius, int amplifier) {
        double x = source.posX, y = source.posY, z = source.posZ;
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius));
        boolean affected = false;
        for (EntityLivingBase target : targets) {
            if (target == source || !target.isEntityAlive() || target.isPotionActive(Potion.poison)
                    || target instanceof OccultSamhainBoss || source.getDistanceSqToEntity(target) > radius * radius
                    || (owner != null && !OccultElementalField.eligible(owner, target)) || !source.canEntityBeSeen(target)) continue;
            target.addPotionEffect(new PotionEffect(Potion.blindness.id, 120, 0));
            target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 120, amplifier));
            target.addPotionEffect(new PotionEffect(Potion.weakness.id, 120, amplifier));
            if (owner == null && target.isPotionActive(Potion.fireResistance)) target.removePotionEffect(Potion.fireResistance.id);
            affected = true;
        }
        world.playSoundAtEntity(source, "note.harp", 1, 0.7F + world.rand.nextFloat() * 0.6F);
        world.func_147487_a("note", x, y + source.height * 0.7, z, 12, 0.45, 0.3, 0.45, 0.1);
        return affected;
    }

    private static final class Relic extends Item {
        private final String tip;
        private final boolean harp;

        Relic(String id, String sprite, int durability, boolean harp) {
            this.harp = harp;
            tip = "tooltip." + NS + id;
            setUnlocalizedName(NS + id);
            setTextureName("riftflux:occultwhispers/" + sprite);
            setCreativeTab(CreativeTabs.tabTools);
            setMaxDamage(durability);
            setMaxStackSize(1);
            setFull3D();
        }

        @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.bow; }
        @Override public int getMaxItemUseDuration(ItemStack stack) { return harp ? 72000 : 100; }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            player.setItemInUse(stack, getMaxItemUseDuration(stack));
            return stack;
        }

        @Override
        public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
            if (!harp || player.worldObj.isRemote || remaining % 20 != 1) return;
            if (lull((WorldServer) player.worldObj, player, player, 15, 0)) stack.damageItem(1, player);
        }

        @Override
        public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
            if (harp || world.isRemote || (!player.capabilities.isCreativeMode && player.experienceLevel < 1)) return stack;
            EntityLivingBase target = ChthonicKnife.lookedAt(world, player, 30);
            if (target == null || target instanceof IBossDisplayData || !OccultElementalField.eligible(player, target)) return stack;
            if (target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(player, player), target.getMaxHealth() * 2)) {
                if (!player.capabilities.isCreativeMode) {
                    player.addExperienceLevel(-1);
                    stack.damageItem(1, player);
                }
                CultStatue.tell(player, "samhain.named", target.getCommandSenderName());
                world.playSoundAtEntity(target, "mob.wither.spawn", 0.8F, 1);
            }
            return stack;
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal(tip));
        }
    }
}
