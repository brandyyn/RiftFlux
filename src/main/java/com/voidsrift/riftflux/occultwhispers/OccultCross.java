package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

final class OccultCross extends Item {
    private static final String NS = "riftflux.occultwhispers.";
    private final int damage;
    private final int fireSeconds;
    private final boolean staff;

    OccultCross(String id, String texture, int durability, int damage, int fireSeconds, boolean staff) {
        this.damage = damage;
        this.fireSeconds = fireSeconds;
        this.staff = staff;
        setUnlocalizedName(NS + id);
        setTextureName("riftflux:occultwhispers/" + texture);
        setMaxStackSize(1);
        setFull3D();
        setMaxDamage(durability);
        setNoRepair();
        setCreativeTab(CreativeTabs.tabTools);
    }

    static void register(Item gold) {
        Item wood = new OccultCross("wood_cross", "woodcruc", 15, 14, 5, false);
        Item iron = new OccultCross("iron_cross", "ironcruc", 60, 5, 15, false);
        Item staff = new OccultCross("popes_staff", "popestick", 300, 3, 28, true);
        GameRegistry.registerItem(wood, "occultwhispers_wood_cross");
        GameRegistry.registerItem(iron, "occultwhispers_iron_cross");
        GameRegistry.registerItem(staff, "occultwhispers_popes_staff");
        GameRegistry.addRecipe(new ItemStack(wood), " S ", "SSS", " S ", 'S', Items.stick);
        GameRegistry.addRecipe(new ItemStack(iron), " I ", "III", " I ", 'I', Items.iron_ingot);
        GameRegistry.addRecipe(new ItemStack(staff), "GCG", " G ", " G ", 'G', Blocks.gold_block, 'C', gold);
        OccultEntityRegistry.registerModEntity(OccultHealingBolt.class, "occultwhispers.healing_bolt",
                riftflux.instance, 64, 2, true);
    }

    @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.bow; }
    @Override public int getMaxItemUseDuration(ItemStack stack) { return 72000; }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote || canPray(OccultWhispersPlayerData.get(player), player.isSneaking() ? 30 : staff ? 215 : 60)) {
            player.setItemInUse(stack, getMaxItemUseDuration(stack));
        }
        return stack;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity holder, int slot, boolean selected) {
        if (!selected || world.isRemote || !(holder instanceof EntityPlayer)
                || (holder.ticksExisted + holder.getEntityId()) % 20 != 0) return;
        int taint = OccultWhispersPlayerData.get((EntityPlayer) holder).soulTaint();
        if (taint > 50) {
            holder.setFire(6);
            holder.attackEntityFrom(DamageSource.magic, taint * 0.005F);
        }
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity target) {
        if (!(target instanceof EntityLivingBase) || !unholy((EntityLivingBase) target)) return false;
        if (player.worldObj.isRemote) return true;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (!"lord".equals(data.cult) || !data.hasSoul() || data.soulTaint() >= 10 || data.faith <= 1) return false;
        if (target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(player, player), damage)) {
            target.setFire(fireSeconds);
            stack.damageItem(5, player);
            data.faith--;
        }
        return true;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int remaining) {
        if (world.isRemote || staff || player.isSneaking()) return;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (canPray(data, 60) && data.hasMana(player, 2) && world.spawnEntityInWorld(new OccultHealingBolt(world, player))) {
            data.spendMana(player, 2);
            world.playSoundAtEntity(player, "random.fizz", 0.8F, 1.1F);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
        if (player.worldObj.isRemote) return;
        boolean heal = player.isSneaking();
        int elapsed = getMaxItemUseDuration(stack) - remaining + 1;
        if (heal ? elapsed % 40 != 0 : !staff || elapsed % 20 != 0) return;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        final int mana = heal ? 1 : 5;
        if (!canPray(data, heal ? 30 : 215) || !data.hasMana(player, mana)) return;
        WorldServer world = (WorldServer) player.worldObj;
        double radius = heal ? 5 : 7;
        double x = player.posX, y = player.posY, z = player.posZ;
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius));
        boolean helped = false;
        for (EntityLivingBase target : targets) {
            if (target == player || !target.isEntityAlive() || player.getDistanceSqToEntity(target) > radius * radius
                    || !player.canEntityBeSeen(target)) continue;
            if (heal) {
                if (unholy(target) || target.getHealth() >= target.getMaxHealth()) continue;
                target.heal(data.faith * 0.01F);
                helped = true;
            } else if (OccultElementalField.eligible(player, target)) {
                boolean tainted = target instanceof EntityPlayer
                        && OccultWhispersPlayerData.get((EntityPlayer) target).soulTaint() >= 50;
                if (!tainted && !unholy(target)) continue;
                target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(player, player), 1);
                target.addPotionEffect(new PotionEffect(Potion.blindness.id, 60, 0));
                target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
                if (tainted || target.isEntityUndead()) target.setFire(10);
            }
        }
        // The staff groups the original twenty quarter-Mana flashes into one pulse.
        data.spendMana(player, mana);
        if (helped && data.faith <= Integer.MAX_VALUE - 3) data.faith += 3;
        world.func_147487_a(heal ? "heart" : "cloud", x, y + 0.6, z, 20, radius * 0.4, 0.4, radius * 0.4, 0.04);
    }

    static boolean unholy(EntityLivingBase mob) {
        return mob.isEntityUndead() || mob instanceof EntityWitch || mob instanceof OccultDemonMob
                || mob instanceof OccultDamnedSoul || mob instanceof OccultHellDuke || mob instanceof OccultGhost
                || mob instanceof OccultSatanBoss || mob instanceof OccultImp || mob instanceof OccultBrownie
                || mob instanceof OccultFomorian || mob instanceof OccultBoggart || mob instanceof OccultWildFae.Spriggan
                || mob instanceof OccultSamhainBoss;
    }

    static boolean canPray(OccultWhispersPlayerData data, int faith) {
        return "lord".equals(data.cult) && data.faith >= faith && data.hasSoul() && data.soulTaint() == 0;
    }

    @Override @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip." + NS + "cross"));
        lines.add(StatCollector.translateToLocal("tooltip." + NS + "cross.wave"));
        lines.add(StatCollector.translateToLocal("tooltip." + NS + (staff ? "popes_staff" : "cross.bolt")));
    }
}
