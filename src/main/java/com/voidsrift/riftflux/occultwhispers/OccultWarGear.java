package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;

public final class OccultWarGear {
    private static final String NS = "riftflux.occultwhispers.";
    static Item gladius;
    static Item bow;

    private OccultWarGear() {}

    static void register() {
        gladius = new Gladius();
        bow = new SunBow();
        Item horn = new WarHorn();
        Item bullHorn = part("bull_horn", "bullhorn");
        Item bullSkull = OccultAttire.registerSkull();
        Block banner = new Banner();
        GameRegistry.registerItem(gladius, "occultwhispers_gladius");
        GameRegistry.registerItem(bow, "occultwhispers_solar_bow");
        GameRegistry.registerItem(horn, "occultwhispers_war_horn");
        GameRegistry.registerBlock(banner, BannerItem.class, "occultwhispers_war_banner");
        GameRegistry.registerTileEntity(BannerTile.class, "riftflux.occultwhispers.war_banner");
        GameRegistry.addRecipe(new ItemStack(horn), "LHL", 'L', Items.leather, 'H', bullHorn);
        GameRegistry.addRecipe(new ItemStack(banner), "WWW", "WGW", " S ",
                'W', Blocks.wool, 'G', gladius, 'S', Items.stick);
        MinecraftForge.EVENT_BUS.register(new CowLoot(bullHorn, bullSkull));
        OccultEntityRegistry.registerModEntity(OccultWarrior.class, "occultwhispers.warrior",
                riftflux.instance, 80, 3, true);
    }

    private static Item part(String name, String icon) {
        Item item = new Item().setUnlocalizedName(NS + name).setTextureName("riftflux:occultwhispers/" + icon)
                .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(item, "occultwhispers_" + name);
        return item;
    }

    public static final class CowLoot {
        private final Item horn;
        private final Item skull;

        CowLoot(Item horn, Item skull) { this.horn = horn; this.skull = skull; }

        @SubscribeEvent
        public void onDrop(LivingDropsEvent event) {
            if (!(event.entityLiving instanceof EntityCow) || event.entityLiving.worldObj.isRemote) return;
            EntityLivingBase cow = event.entityLiving;
            int drop = cow.getRNG().nextInt(7);
            if (drop == 2 || drop == 4) {
                event.drops.add(new EntityItem(cow.worldObj, cow.posX, cow.posY, cow.posZ, new ItemStack(drop == 2 ? horn : skull)));
            }
        }
    }

    private static final class WarHorn extends Item {
        private static final String MODE = "Orders";
        private static final String[] MODES = {"command", "soldier", "archer"};
        private static final int[] SPAWN = {-3, 0, 3, 0, 0, -3, 0, 3, -2, -2, 2, 2, -2, 2, 2, -2};

        WarHorn() {
            setUnlocalizedName(NS + "war_horn");
            setTextureName("riftflux:occultwhispers/warhorn");
            setCreativeTab(CreativeTabs.tabCombat);
            setMaxStackSize(1);
            setFull3D();
        }

        private static int mode(ItemStack stack) {
            return stack.hasTagCompound() ? MathHelper.clamp_int(stack.getTagCompound().getInteger(MODE), 0, 2) : 0;
        }

        @Override
        public boolean onEntitySwing(EntityLivingBase holder, ItemStack stack) {
            if (!(holder instanceof EntityPlayer) || holder.worldObj.isRemote || !holder.isSneaking()) return false;
            EntityPlayer player = (EntityPlayer) holder;
            if (!"thor".equals(OccultWhispersPlayerData.get(player).cult)) return false;
            if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
            int next = (mode(stack) + 1) % MODES.length;
            stack.getTagCompound().setInteger(MODE, next);
            CultStatue.tell(player, "thor.horn." + MODES[next]);
            return true;
        }

        @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.bow; }
        @Override public int getMaxItemUseDuration(ItemStack stack) { return 72000; }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (world.isRemote || "thor".equals(OccultWhispersPlayerData.get(player).cult)) {
                player.setItemInUse(stack, getMaxItemUseDuration(stack));
            }
            return stack;
        }

        @Override
        @SuppressWarnings("unchecked")
        public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int remaining) {
            if (world.isRemote || getMaxItemUseDuration(stack) - remaining < 8) return;
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            if (!"thor".equals(data.cult)) return;
            int mode = mode(stack);
            if (mode == 0) {
                if (data.faith < 260) return;
                List<OccultWarrior> allies = world.getEntitiesWithinAABB(OccultWarrior.class, player.boundingBox.expand(20, 12, 20));
                for (OccultWarrior ally : allies) {
                    if (ally.func_152114_e(player) && ally.getDistanceSqToEntity(player) < 400) ally.setPhalanx(player.isSneaking());
                }
                world.playSoundAtEntity(player, "mob.enderdragon.growl", 0.6F, 0.7F);
                return;
            }
            boolean archer = mode == 2;
            int mana = archer ? 25 : 20;
            if (data.faith < (archer ? 340 : 300) || !data.hasMana(player, mana)) return;
            int x = MathHelper.floor_double(player.posX), y = MathHelper.floor_double(player.boundingBox.minY);
            int z = MathHelper.floor_double(player.posZ);
            int first = world.rand.nextInt(8);
            for (int i = 0; i < 8; i++) {
                int at = ((i + first) & 7) * 2;
                int sx = x + SPAWN[at], sz = z + SPAWN[at + 1];
                if (!world.blockExists(sx, y, sz) || !world.isAirBlock(sx, y, sz) || !world.isAirBlock(sx, y + 1, sz)
                        || !World.doesBlockHaveSolidTopSurface(world, sx, y - 1, sz)) continue;
                OccultWarrior warrior = new OccultWarrior(world, player, archer, data.faith);
                warrior.setPosition(sx + 0.5, y, sz + 0.5);
                if (world.spawnEntityInWorld(warrior)) {
                    data.faith -= archer ? 8 : 5;
                    data.spendMana(player, mana);
                    world.playSoundAtEntity(warrior, "mob.enderdragon.growl", 0.7F, 0.6F);
                }
                return;
            }
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip." + NS + "war_horn"));
            lines.add(StatCollector.translateToLocal("tooltip." + NS + "war_horn.costs"));
            lines.add(StatCollector.translateToLocal("message." + NS + "thor.horn." + MODES[mode(stack)]));
        }
    }

    private static final class Gladius extends ItemSword {
        Gladius() {
            super(ToolMaterial.IRON);
            setUnlocalizedName(NS + "gladius");
            setTextureName("riftflux:occultwhispers/gladius");
            setMaxDamage(400);
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean onEntitySwing(EntityLivingBase holder, ItemStack stack) {
            if (!(holder instanceof EntityPlayer) || holder.worldObj.isRemote || !holder.isSneaking()) return false;
            EntityPlayer player = (EntityPlayer) holder;
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            long now = holder.worldObj.getTotalWorldTime();
            if (data.faith < 240 || !"thor".equals(data.cult) || now < data.nextWarCleave) return false;
            data.nextWarCleave = now + 10;
            DamageSource damage = null;
            List<EntityLivingBase> targets = holder.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, holder.boundingBox.expand(4, 3, 4));
            for (EntityLivingBase target : targets) {
                if (holder.getDistanceSqToEntity(target) >= 16 || !OccultElementalField.eligible(player, target)
                        || !holder.canEntityBeSeen(target)) continue;
                if (damage == null) damage = DamageSource.causePlayerDamage(player);
                target.attackEntityFrom(damage, 5);
            }
            if (damage != null) stack.damageItem(1, holder);
            return false;
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip." + NS + "gladius"));
        }
    }

    private static final class SunBow extends ItemBow {
        @SideOnly(Side.CLIENT) private IIcon[] frames;

        SunBow() {
            setUnlocalizedName(NS + "solar_bow");
            setMaxDamage(200);
            setNoRepair();
        }

        @Override
        public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int remaining) {
            if (world.isRemote) return;
            ArrowLooseEvent loose = new ArrowLooseEvent(player, stack, getMaxItemUseDuration(stack) - remaining);
            if (MinecraftForge.EVENT_BUS.post(loose)) return;
            boolean free = player.capabilities.isCreativeMode || EnchantmentHelper.getEnchantmentLevel(Enchantment.infinity.effectId, stack) > 0;
            if (!free && !player.inventory.hasItem(Items.arrow)) return;
            float pull = loose.charge / 20.0F;
            pull = Math.min(1, (pull * pull + 2 * pull) / 3);
            if (pull < 0.1) return;
            EntityArrow arrow = new EntityArrow(world, player, pull * 2);
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            boolean blessed = player.isSneaking() && "thor".equals(data.cult) && data.faith >= 200;
            arrow.setIsCritical(blessed || pull >= 1);
            if (blessed || EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, stack) > 0) arrow.setFire(100);
            int power = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, stack);
            if (power > 0) arrow.setDamage(arrow.getDamage() + power * 0.5 + 0.5);
            int punch = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, stack);
            if (punch > 0) arrow.setKnockbackStrength(punch);
            if (free) arrow.canBePickedUp = 2;
            if (world.spawnEntityInWorld(arrow)) {
                stack.damageItem(1, player);
                if (!free) player.inventory.consumeInventoryItem(Items.arrow);
                world.playSoundAtEntity(player, "random.bow", 0.9F, 0.75F + pull * 0.5F);
            }
        }

        @Override @SideOnly(Side.CLIENT)
        public void registerIcons(IIconRegister icons) {
            itemIcon = icons.registerIcon("riftflux:occultwhispers/rabow_standby");
            frames = new IIcon[3];
            for (int i = 0; i < frames.length; i++) frames[i] = icons.registerIcon("riftflux:occultwhispers/rabow_pulling_" + i);
        }

        @Override @SideOnly(Side.CLIENT) public IIcon getItemIconForUseDuration(int stage) { return frames[stage]; }
        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip." + NS + "solar_bow"));
        }
    }

    public static final class BannerItem extends ItemBlock {
        public BannerItem(Block block) { super(block); }
        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip." + NS + "war_banner"));
        }
    }

    private static final class Banner extends BlockContainer {
        Banner() {
            super(Material.wood);
            setBlockName(NS + "war_banner");
            setBlockTextureName("riftflux:occultwhispers/war_banner");
            setCreativeTab(CreativeTabs.tabDecorations);
            setHardness(0.75F);
            setBlockBounds(0.375F, 0, 0.375F, 0.625F, 1, 0.625F);
        }

        @Override public boolean isOpaqueCube() { return false; }
        @Override public boolean renderAsNormalBlock() { return false; }
        @Override public int getRenderType() { return OccultPropRenderId.id; }
        @Override public TileEntity createNewTileEntity(World world, int meta) { return new BannerTile(); }

        @Override
        public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
            if (world.isRemote || !(placer instanceof EntityPlayer)) return;
            world.setBlockMetadataWithNotify(x, y, z,
                    net.minecraft.util.MathHelper.floor_float(placer.rotationYaw * 4F / 360F + 0.5F) & 3, 2);
            EntityPlayer player = (EntityPlayer) placer;
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof BannerTile && "thor".equals(data.cult) && data.faith >= 320) {
                ((BannerTile) tile).owner = player.getUniqueID();
                tile.markDirty();
                world.scheduleBlockUpdate(x, y, z, this, 1 + ((x ^ z) & 19));
            }
        }

        @Override
        @SuppressWarnings("unchecked")
        public void updateTick(World world, int x, int y, int z, Random random) {
            if (world.isRemote) return;
            TileEntity tile = world.getTileEntity(x, y, z);
            UUID owner = tile instanceof BannerTile ? ((BannerTile) tile).owner : null;
            if (owner == null) return;
            // Vanilla sends no event when a warrior walks into the banner's radius.
            world.scheduleBlockUpdate(x, y, z, this, 20);
            List<OccultWarrior> soldiers = world.getEntitiesWithinAABB(OccultWarrior.class,
                    AxisAlignedBB.getBoundingBox(x - 20, y - 10, z - 20, x + 21, y + 11, z + 21));
            for (OccultWarrior soldier : soldiers) {
                if (!soldier.hasOwner(owner) || soldier.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) >= 400) continue;
                soldier.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 40, 2));
                soldier.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 40, 1));
                soldier.addPotionEffect(new PotionEffect(Potion.resistance.id, 40, 2));
            }
        }
    }

    public static final class BannerTile extends TileEntity {
        private UUID owner;
        @Override public boolean canUpdate() { return false; }
        @Override public void writeToNBT(NBTTagCompound data) {
            super.writeToNBT(data);
            if (owner != null) {
                data.setLong("OwnerMost", owner.getMostSignificantBits());
                data.setLong("OwnerLeast", owner.getLeastSignificantBits());
            }
        }
        @Override public void readFromNBT(NBTTagCompound data) {
            super.readFromNBT(data);
            if (data.hasKey("OwnerMost", 4) && data.hasKey("OwnerLeast", 4)) {
                owner = new UUID(data.getLong("OwnerMost"), data.getLong("OwnerLeast"));
            }
        }
    }
}
