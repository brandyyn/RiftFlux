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
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

final class OccultMunichMagic {
    private static Item[] wartRewards;

    private OccultMunichMagic() {}

    static void register(Item flamethrower) {
        Item venom = new SpellPage(false);
        Item azazel = new SpellPage(true);
        GameRegistry.registerItem(venom, "occultwhispers_poison_spell");
        GameRegistry.registerItem(azazel, "occultwhispers_will_of_azazel");
        OccultEntityRegistry.registerModEntity(OccultDemonFireball.class, "occultwhispers.demon_fireball",
                riftflux.instance, 64, 3, true);
        wartRewards = new Item[]{venom, azazel, flamethrower};
    }

    static boolean offer(World world, EntityPlayer player, ItemStack held, int x, int y, int z) {
        if (held == null || held.getItem() != Items.nether_wart && held.getItem() != Items.redstone) return false;
        if (world.isRemote) return true;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (held.getItem() == Items.nether_wart) {
            if (data.soulTaint() < 80) {
                CultStatue.tell(player, "munich.taint", 80);
            } else {
                Item reward = wartRewards[world.rand.nextInt(wartRewards.length)];
                CultStatue.consume(player, held, 1);
                OccultSteam.give(player, new ItemStack(reward));
                world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.fizz", 0.6F, 1);
            }
        } else if (data.soulTaint() < 50) {
            CultStatue.tell(player, "munich.taint", 50);
        } else if (!data.hasMana(player, 4)) {
            CultStatue.tell(player, "munich.fireball_mana");
        } else if (launch(world, player, 6)) {
            CultStatue.consume(player, held, 1);
            data.spendMana(player, 4);
        }
        return true;
    }

    private static boolean launch(World world, EntityPlayer player, int damage) {
        OccultDemonFireball projectile = new OccultDemonFireball(world, player, damage);
        if (!world.spawnEntityInWorld(projectile)) return false;
        world.playSoundAtEntity(player, "mob.ghast.fireball", 0.5F, 1);
        return true;
    }

    private static final class SpellPage extends Item {
        private final boolean fire;
        private final String hint;

        SpellPage(boolean fire) {
            this.fire = fire;
            String id = fire ? "will_of_azazel" : "poison_spell";
            hint = "tooltip.riftflux.occultwhispers." + id;
            setUnlocalizedName("riftflux.occultwhispers." + id);
            setTextureName("riftflux:occultwhispers/" + (fire ? "tfspellpagebasetwo" : "tfspellpagebase"));
            setCreativeTab(CreativeTabs.tabTools);
            setMaxStackSize(1);
            setMaxDamage(fire ? 32 : 6);
            setNoRepair();
        }

        @Override public int getMaxItemUseDuration(ItemStack stack) { return fire ? 3 : 72000; }
        @Override public EnumAction getItemUseAction(ItemStack stack) { return fire ? EnumAction.block : EnumAction.bow; }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (stack.getItemDamage() < getMaxDamage()) player.setItemInUse(stack, getMaxItemUseDuration(stack));
            return stack;
        }

        @Override
        public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
            World world = player.worldObj;
            if (world.isRemote || stack.stackSize == 0) return;
            if (stack.getItemDamage() >= getMaxDamage()) {
                player.stopUsingItem();
                return;
            }
            if (fire) {
                if (launch(world, player, 3)) stack.damageItem(1, player);
            } else if (remaining % 5 == 0) {
                EntityLivingBase target = ChthonicKnife.lookedAt(world, player, 120);
                if (target == null || target instanceof EntityPlayer && !player.canAttackPlayer((EntityPlayer) target)
                        || target.isPotionActive(Potion.poison) && target.getActivePotionEffect(Potion.poison).getDuration() > 60) {
                    return;
                }
                PotionEffect effect = new PotionEffect(Potion.poison.id, 500, 2);
                if (target.isPotionApplicable(effect)) {
                    target.addPotionEffect(effect);
                    stack.damageItem(1, player);
                    player.getFoodStats().setFoodLevel(Math.max(0, player.getFoodStats().getFoodLevel() - 2));
                    ((WorldServer) world).func_147487_a("witchMagic", target.posX, target.posY + target.height * 0.5,
                            target.posZ, 9, 0.2, 0.25, 0.2, 0.04);
                }
            }
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal(hint));
        }
    }
}
