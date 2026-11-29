package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.util.RegistryIdGuard;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

final class MolochStatue extends CultStatue {
    private final Item ash;

    MolochStatue() {
        super("moloch", "brick", 1);
        int id = OccultWhispersConfig.eternalFirePotionId;
        RegistryIdGuard.requireFreePotionId(id, "Eternal Fire", "occultwhispers.EternalFirePotionId");
        ash = new PhoenixAsh(new EternalFire(id));
        GameRegistry.registerItem(ash, "occultwhispers_phoenix_ash");
    }

    @Override
    boolean useRite(World world, EntityPlayer player, ItemStack held, OccultWhispersPlayerData data) {
        if (held.getItem() == Items.gold_nugget) {
            if (data.faith <= Integer.MAX_VALUE - 2) {
                consume(player, held, 1);
                data.faith += 2;
                world.playSoundAtEntity(player, "fire.ignite", 1.0F, 1.0F);
            }
            tell(player, "faith", data.faith);
            return true;
        }
        if (held.getItem() != Items.coal) {
            return false;
        }
        if (data.faith < 200) {
            tell(player, "moloch.ash_requirements");
            return true;
        }
        consume(player, held, 1);
        data.faith -= 7;
        ItemStack output = new ItemStack(ash, 4);
        if (!player.inventory.addItemStackToInventory(output)) {
            player.dropPlayerItemWithRandomChoice(output, false);
        }
        world.playSoundAtEntity(player, "fire.ignite", 1.0F, 1.0F);
        return true;
    }

    private static final class PhoenixAsh extends Item {
        private final Potion eternalFire;

        PhoenixAsh(Potion eternalFire) {
            this.eternalFire = eternalFire;
            setUnlocalizedName("riftflux.occultwhispers.phoenix_ash");
            setTextureName("riftflux:occultwhispers/phexash");
            setCreativeTab(CreativeTabs.tabBrewing);
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (world.isRemote) {
                return stack;
            }
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            if (!"moloch".equals(data.cult) || data.faith < 10) {
                tell(player, "moloch.ash_use_requirements");
                return stack;
            }
            boolean self = player.isSneaking();
            EntityLivingBase target = self ? player : ChthonicKnife.lookedAt(world, player, 2);
            if (target == null || (!self && target instanceof EntityPlayer && (!MinecraftServer.getServer().isPVPEnabled()
                    || !player.canAttackPlayer((EntityPlayer) target)))) {
                return stack;
            }
            if (!self && target.isPotionActive(Potion.fireResistance)) {
                target.removePotionEffect(Potion.fireResistance.id);
            }
            target.addPotionEffect(new PotionEffect(eternalFire.id, self ? 2400 : 9000, 0));
            data.faith -= 3;
            if (!player.capabilities.isCreativeMode) --stack.stackSize;
            return stack;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.phoenix_ash"));
        }
    }

    private static final class EternalFire extends Potion {
        EternalFire(int id) {
            super(id, true, 0xDD4511);
            setPotionName("potion.riftflux.occultwhispers.immolation");
        }

        @Override
        public boolean isReady(int duration, int amplifier) {
            return duration % 20 == 0;
        }

        @Override
        @SuppressWarnings("unchecked")
        public void performEffect(EntityLivingBase bearer, int amplifier) {
            World world = bearer.worldObj;
            if (world.isRemote) {
                return;
            }
            bearer.setFire(4);
            double x = bearer.posX, y = bearer.posY, z = bearer.posZ;
            List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class,
                    AxisAlignedBB.getBoundingBox(x - 2, y - 0.4, z - 2, x + 2, y + 1, z + 2));
            for (EntityLivingBase target : targets) {
                if (target == bearer || !target.isEntityAlive() || target.getDistanceSqToEntity(bearer) >= 4) {
                    continue;
                }
                if (target instanceof EntityPlayer) {
                    EntityPlayer player = (EntityPlayer) target;
                    if (!MinecraftServer.getServer().isPVPEnabled()
                            || bearer instanceof EntityPlayer && !((EntityPlayer) bearer).canAttackPlayer(player)) {
                        continue;
                    }
                }
                target.setFire(3);
            }
        }
    }
}
