package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.EnumHelper;

final class OccultLegacyItems {
    private static final String NS = "riftflux.occultwhispers.";

    private OccultLegacyItems() {}

    static void register() {
        register(visual(), "stave_spell", "stave_spell");
        register(visual(), "poseidon_spell", "posspell");
        register(visual(), "blank", "blank");
        register(visual(), "lightball", "lightball");
        register(visual(), "brightlight", "brightlight");
        register(visual(), "evil_light", "evillight");
        register(visual(), "hookshot_hook", "hookshothook");
        register(new Kinesis(), "telekinesis", "tfspellpagebase");
        register(new TestParchment(), "test_parchment", "tfspellpagebase");

        ItemFood ointment = new ItemFood(5, 4, false) {
            @Override public int getMaxItemUseDuration(ItemStack stack) { return 16; }
            @Override
            protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    OccultWhispersPlayerData.get(player).changeSoulTaint(player, -5);
                    player.heal(6);
                }
            }
            @Override @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
                lines.add(StatCollector.translateToLocal("tooltip." + NS + "triton_ointment"));
            }
        };
        ointment.setAlwaysEdible();
        ointment.setCreativeTab(CreativeTabs.tabFood);
        register(ointment, "triton_ointment", "triton_ointment");

        ItemFood candy = new ItemFood(5, 4, false) {
            @Override public int getMaxItemUseDuration(ItemStack stack) { return 16; }
            @Override
            protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) player.heal(6);
            }
            @Override @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
                lines.add(StatCollector.translateToLocal("tooltip." + NS + "samhain_candy"));
            }
        };
        candy.setAlwaysEdible();
        register(candy, "samhain_candy", "candy");

        Item.ToolMaterial hellish = EnumHelper.addToolMaterial("RIFTFLUX_OCCULT_HELLISH", 4, 2500, 30, 27.5F, 6);
        Item blade = new ItemSword(hellish) {
            @Override @SideOnly(Side.CLIENT) public boolean hasEffect(ItemStack stack, int pass) { return true; }
            @Override @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
                lines.add(StatCollector.translateToLocal("tooltip." + NS + "ice_blade"));
            }
        }.setMaxDamage(1).setCreativeTab(CreativeTabs.tabCombat);
        register(blade, "ice_blade", "iceblade");
    }

    private static Item visual() {
        final String tip = "tooltip." + NS + "spell_sprite";
        return new Item() {
            @Override @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
                lines.add(StatCollector.translateToLocal(tip));
            }
        }.setCreativeTab(null);
    }

    private static void register(Item item, String id, String sprite) {
        item.setUnlocalizedName(NS + id).setTextureName("riftflux:occultwhispers/" + sprite);
        GameRegistry.registerItem(item, "occultwhispers_" + id);
    }

    private static final class Kinesis extends Item {
        Kinesis() {
            setMaxStackSize(1);
            setMaxDamage(44);
            setCreativeTab(CreativeTabs.tabTools);
        }

        @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.bow; }
        @Override public int getMaxItemUseDuration(ItemStack stack) { return 72000; }
        @Override public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            player.setItemInUse(stack, getMaxItemUseDuration(stack));
            return stack;
        }

        @Override
        public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
            int elapsed = getMaxItemUseDuration(stack) - remaining + 1;
            if (player.worldObj.isRemote || elapsed % 4 != 0) return;
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            int manaUnits = elapsed % 20 == 0 ? 12 : 13;
            if (!"zeus".equals(data.cult) || data.faith < 80 || !data.hasManaUnits(player, manaUnits)) return;
            if (player.motionY < 0.6) player.addVelocity(0, Math.min(0.4, 0.6 - player.motionY), 0);
            data.spendManaUnits(player, manaUnits);
        }

        @Override
        @SuppressWarnings("unchecked")
        public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int remaining) {
            if (world.isRemote) return;
            double x = player.posX, y = player.posY, z = player.posZ;
            float sign = player.isSneaking() ? -1 : 1;
            List<Entity> entities = world.getEntitiesWithinAABBExcludingEntity(player,
                    AxisAlignedBB.getBoundingBox(x - 8, y - 1.6, z - 8, x + 8, y + 4, z + 8));
            for (Entity entity : entities) {
                double square = player.getDistanceSqToEntity(entity);
                if (square >= 64 || square <= 0.0001 || (entity instanceof EntityLivingBase
                        && !OccultElementalField.eligible(player, (EntityLivingBase) entity))) continue;
                double scale = sign * 1.25 / Math.sqrt(square);
                entity.addVelocity((entity.posX - x) * scale, 0.21, (entity.posZ - z) * scale);
            }
            stack.damageItem(1, player);
            ((WorldServer) world).func_147487_a("cloud", x, y + 0.7, z, 28, 2.5, 0.85, 2.5, 0.03);
            world.playSoundAtEntity(player, "random.fizz", 0.75F, 1);
        }

        @Override
        public void onUpdate(ItemStack stack, World world, Entity holder, int slot, boolean selected) {
            if (world.isRemote || !selected || !stack.isItemDamaged() || !(holder instanceof EntityPlayer)
                    || (holder.ticksExisted + holder.getEntityId()) % 20 != 0) return;
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get((EntityPlayer) holder);
            if ("zeus".equals(data.cult) && data.faith >= 130) stack.setItemDamage(Math.max(0, stack.getItemDamage() - 40));
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip." + NS + "telekinesis"));
        }
    }

    private static final class TestParchment extends Item {
        TestParchment() { setMaxDamage(200); setMaxStackSize(1); }
        @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.block; }
        @Override public int getMaxItemUseDuration(ItemStack stack) { return 11; }
        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (player.capabilities.isCreativeMode) player.setItemInUse(stack, 11);
            return stack;
        }
        @Override
        public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
            if (player.worldObj.isRemote || !player.capabilities.isCreativeMode || remaining != 7) return;
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            if (player.isSneaking()) {
                if (!data.cult.isEmpty()) data.faith = Math.max(1000, data.faith);
                data.knowledge = Math.max(1000, data.knowledge);
            } else {
                player.worldObj.spawnEntityInWorld(new OccultDemonFireball(player.worldObj, player, 5));
            }
        }
        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip." + NS + "test_parchment"));
        }
    }
}
