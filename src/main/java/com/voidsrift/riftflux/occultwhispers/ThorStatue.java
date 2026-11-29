package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class ThorStatue extends CultStatue {
    private static final int REQUIRED_FAITH = 450;
    private static final int FAITH_COST = 50;
    private static final Item[] INGREDIENTS = {Items.potionitem, Items.blaze_powder, Items.magma_cream,
            Items.arrow, Items.gold_ingot};
    static final Item DRAUGHT = new Item() {
        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!world.isRemote && world.spawnEntityInWorld(new DraughtProjectile(world, player))) {
                if (!player.capabilities.isCreativeMode) --stack.stackSize;
                world.playSoundAtEntity(player, "random.bow", 1.0F, 1.0F);
            }
            return stack;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.thor.draught"));
        }
    }.setUnlocalizedName("riftflux.occultwhispers.draught").setTextureName("riftflux:occultwhispers/draught")
            .setMaxStackSize(8).setCreativeTab(CreativeTabs.tabBrewing);

    ThorStatue() {
        super("thor", "cobblestone", 1);
        GameRegistry.registerItem(DRAUGHT, "occultwhispers_draught");
        OccultEntityRegistry.registerModEntity(DraughtProjectile.class, "occultwhispers.draught",
                riftflux.instance, 64, 10, true);
    }

    @Override
    void activate(World world, EntityPlayer player, ItemStack held, OccultWhispersPlayerData data) {
        boolean member = id.equals(data.cult);
        super.activate(world, player, held, data);
        if (!member && id.equals(data.cult)) AbrahamicAltar.award(player, OccultWarGear.gladius);
    }

    @Override
    boolean useRite(World world, EntityPlayer player, ItemStack held, OccultWhispersPlayerData data) {
        if (held.getItem() == Items.bow && data.faith >= 220) {
            consume(player, held, 1);
            AbrahamicAltar.award(player, OccultWarGear.bow);
            return true;
        }
        if (held.getItem() != Items.iron_sword) {
            return false;
        }
        if (data.faith >= 40 && (data.faith < REQUIRED_FAITH || player.isSneaking())) {
            consume(player, held, 1);
            AbrahamicAltar.award(player, OccultWarGear.gladius);
            return true;
        }
        if (data.faith < REQUIRED_FAITH) {
            tell(player, "thor.faith", REQUIRED_FAITH);
            return true;
        }
        int[] slots = new int[INGREDIENTS.length];
        for (int i = 0; i < INGREDIENTS.length; i++) {
            slots[i] = -1;
            for (int slot = 0; slot < player.inventory.mainInventory.length; slot++) {
                ItemStack stack = player.inventory.mainInventory[slot];
                if (stack != null && stack.stackSize > 0 && stack.getItem() == INGREDIENTS[i]
                        && (i != 0 || stack.getItemDamage() == 0)) {
                    slots[i] = slot;
                    break;
                }
            }
            if (slots[i] < 0) {
                tell(player, "thor.ingredients");
                return true;
            }
        }
        if (!player.capabilities.isCreativeMode) {
            for (int slot : slots) {
                player.inventory.decrStackSize(slot, 1);
            }
        }
        consume(player, held, 1);
        data.faith -= FAITH_COST;
        AbrahamicAltar.award(player, DRAUGHT);
        world.playSoundAtEntity(player, "mob.wither.spawn", 1.0F, 1.0F);
        return true;
    }

    public static final class DraughtProjectile extends EntityThrowable {
        public DraughtProjectile(World world) {
            super(world);
        }

        DraughtProjectile(World world, EntityLivingBase thrower) {
            super(world, thrower);
        }

        @Override
        protected float getGravityVelocity() {
            return 0.1F;
        }

        @Override
        @SuppressWarnings("unchecked")
        protected void onImpact(MovingObjectPosition hit) {
            if (worldObj.isRemote) {
                return;
            }
            WorldServer world = (WorldServer) worldObj;
            double x = hit.hitVec.xCoord;
            double y = hit.hitVec.yCoord;
            double z = hit.hitVec.zCoord;
            List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class,
                    AxisAlignedBB.getBoundingBox(x - 3, y - 3, z - 3, x + 3, y + 3, z + 3));
            for (EntityLivingBase living : targets) {
                if (!living.isEntityAlive() || living.getDistanceSq(x, y, z) >= 9.0) {
                    continue;
                }
                living.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 3600, 2));
                living.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 3600, 4));
                living.addPotionEffect(new PotionEffect(Potion.resistance.id, 3600, 2));
                living.addPotionEffect(new PotionEffect(Potion.digSpeed.id, 3600, 2));
                living.addPotionEffect(new PotionEffect(Potion.jump.id, 3600, 2));
            }
            world.playSoundEffect(x, y, z, "dig.glass", 1.0F, 1.0F);
            world.func_147487_a("mobSpell", x, y, z, 24, 0.75, 0.25, 0.75, 0.1);
            setDead();
        }
    }
}
