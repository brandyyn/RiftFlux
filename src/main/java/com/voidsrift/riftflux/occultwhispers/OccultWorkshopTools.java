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
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;

final class OccultWorkshopTools {
    private static final String NS = "riftflux.occultwhispers.";
    private static final String[] ELEMENTS = {"blast", "fire", "frost", "venom"};
    private static Item bolt;
    private static Item cold;
    private static Item hot;

    private OccultWorkshopTools() {}

    static Blueprint[] register(Item plate, Item steamthrower) {
        bolt = register(new Guide("crossbow_bolt", "bolt", 64));
        Item bolas = register(new Launcher("bolas", "bolas", 16, OccultWorkshopShot.BOLAS));
        Item grenade = register(new Launcher("grenade", "grenadebase", 16, OccultWorkshopShot.GRENADE));
        grenade.setHasSubtypes(true);
        Item mine = OccultWorkshopTrap.register();
        Item hook = register(new Launcher("hookshot", "hookshotloaded", 1, OccultWorkshopShot.HOOK));
        Item crossbow = register(new Launcher("elemental_crossbow", "crossbow", 1, OccultWorkshopShot.BOLT));
        Item hammer = register(new ShockHammer());
        cold = register(new Brand(false));
        hot = register(new Brand(true));
        GameRegistry.addSmelting(cold, new ItemStack(hot), 0);
        GameRegistry.addRecipe(new ItemStack(bolt, 16), " G ", "IAI", " G ", 'G', Items.gunpowder, 'I', plate, 'A', Items.arrow);
        GameRegistry.addRecipe(new ItemStack(bolas, 4), "C  ", "III", "  C", 'C', OccultSteam.ironCapsule, 'I', Items.iron_ingot);
        Object[] reagents = {Items.blaze_rod, Blocks.ice, Items.fermented_spider_eye};
        for (int element = 1; element <= 3; element++) {
            for (boolean blast : new boolean[]{false, true}) {
                ItemStack output = new ItemStack(crossbow);
                tag(output).setByte("Element", (byte) element);
                output.getTagCompound().setBoolean("Blast", blast);
                GameRegistry.addRecipe(output, "III", blast ? "FCT" : "FCF", "III", 'I', plate, 'F', reagents[element - 1],
                        'C', crossbow, 'T', Blocks.tnt);
            }
        }
        OccultEntityRegistry.registerModEntity(OccultWorkshopShot.class, "occultwhispers.workshop_shot",
                riftflux.instance, 80, 2, true);
        return new Blueprint[]{
                new Blueprint(new ItemStack(steamthrower), 200, 14, 18, 3, 4),
                new Blueprint(new ItemStack(cold), 65, 4, 0, 0, 0, 2),
                new Blueprint(new ItemStack(grenade, 4, 0), 84, 0, 0, 4, 0, 0, 14),
                new Blueprint(new ItemStack(grenade, 4, 1), 84, 0, 0, 4, 0, 0, 6, 4),
                new Blueprint(new ItemStack(grenade, 4, 2), 84, 0, 0, 4, 0, 0, 6, 0, 8),
                new Blueprint(new ItemStack(grenade, 4, 3), 84, 0, 0, 4, 0, 0, 6, 0, 0, 4),
                new Blueprint(new ItemStack(mine, 3, 0), 110, 6, 0, 0, 0, 0, 18),
                new Blueprint(new ItemStack(mine, 3, 1), 110, 6, 0, 0, 0, 0, 8, 5),
                new Blueprint(new ItemStack(mine, 3, 2), 110, 6, 0, 0, 0, 0, 8, 0, 10),
                new Blueprint(new ItemStack(mine, 3, 3), 110, 6, 0, 0, 0, 0, 8, 0, 0, 8),
                new Blueprint(new ItemStack(hook), 134, 6, 3, 1),
                new Blueprint(new ItemStack(crossbow), 230, 9, 13, 0, 3, 5),
                new Blueprint(new ItemStack(hammer), 270, 18, 0, 3, 0, 7),
        };
    }

    private static Item register(Guide item) {
        GameRegistry.registerItem(item, "occultwhispers_" + item.id);
        return item;
    }

    static NBTTagCompound tag(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        return stack.getTagCompound();
    }

    static String element(int metadata) { return ELEMENTS[MathHelper.clamp_int(metadata, 0, 3)]; }

    static final class Blueprint {
        final ItemStack result;
        final int knowledge;
        final int[] parts;

        Blueprint(ItemStack result, int knowledge, int... parts) {
            this.result = result;
            this.knowledge = knowledge;
            this.parts = parts;
        }
    }

    private static class Guide extends Item {
        final String id;
        final String tip;

        Guide(String id, String sprite, int limit) {
            this.id = id;
            tip = "tooltip." + NS + id;
            setUnlocalizedName(NS + id);
            setTextureName("riftflux:occultwhispers/" + sprite);
            setCreativeTab(CreativeTabs.tabTools);
            setMaxStackSize(limit);
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal(tip));
        }
    }

    private static final class Launcher extends Guide {
        final int kind;

        Launcher(String id, String sprite, int limit, int kind) {
            super(id, sprite, limit);
            this.kind = kind;
            setFull3D();
        }

        @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.bow; }
        @Override public int getMaxItemUseDuration(ItemStack stack) { return 72000; }
        @Override public String getUnlocalizedName(ItemStack stack) {
            return kind == OccultWorkshopShot.GRENADE
                    ? getUnlocalizedName() + "." + element(stack.getItemDamage()) : getUnlocalizedName();
        }

        @Override @SideOnly(Side.CLIENT)
        @SuppressWarnings("unchecked")
        public void getSubItems(Item item, CreativeTabs tab, List variants) {
            for (int i = 0; i < (kind == OccultWorkshopShot.GRENADE ? 4 : 1); i++) variants.add(new ItemStack(item, 1, i));
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (kind != OccultWorkshopShot.BOLT || player.capabilities.isCreativeMode || player.inventory.hasItem(bolt)) {
                player.setItemInUse(stack, getMaxItemUseDuration(stack));
            }
            return stack;
        }

        @Override
        public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int remaining) {
            if (world.isRemote) return;
            int drawn = getMaxItemUseDuration(stack) - remaining;
            NBTTagCompound saved = stack.getTagCompound();
            if (kind == OccultWorkshopShot.HOOK && saved != null
                    && saved.getLong("HookReadyAt") > world.getTotalWorldTime()) return;
            float speed = kind == OccultWorkshopShot.HOOK ? 1.7F : kind == OccultWorkshopShot.BOLAS ? 1.4F : 1.1F;
            int power = 0;
            boolean blast = false;
            if (kind == OccultWorkshopShot.BOLT) {
                if (!player.capabilities.isCreativeMode && !player.inventory.hasItem(bolt)) return;
                ArrowLooseEvent event = new ArrowLooseEvent(player, stack, drawn);
                if (MinecraftForge.EVENT_BUS.post(event)) return;
                float charge = Math.min(1F, event.charge / 20F);
                charge = (charge * charge + 2 * charge) / 3;
                if (charge < 0.1F) return;
                speed = 3 * charge;
                power = saved == null ? 0 : saved.getByte("Element") & 3;
                blast = saved != null && saved.getBoolean("Blast");
            } else if (kind == OccultWorkshopShot.GRENADE) {
                power = MathHelper.clamp_int(stack.getItemDamage(), 0, 3);
            }
            OccultWorkshopShot shot = new OccultWorkshopShot(world, player, kind, power, blast, speed);
            if (!world.spawnEntityInWorld(shot)) return;
            if (kind == OccultWorkshopShot.HOOK) tag(stack).setLong("HookReadyAt", world.getTotalWorldTime() + 300);
            if (!player.capabilities.isCreativeMode) {
                if (kind == OccultWorkshopShot.BOLT) player.inventory.consumeInventoryItem(bolt);
                if (kind == OccultWorkshopShot.BOLAS || kind == OccultWorkshopShot.GRENADE) stack.stackSize--;
            }
            world.playSoundAtEntity(player, "random.bow", 0.65F, 1);
        }
    }

    private static final class Brand extends Guide {
        final boolean heated;

        Brand(boolean hotBrand) {
            super(hotBrand ? "hot_branding_iron" : "branding_iron", hotBrand ? "brandingironhot" : "brandingironcold", 1);
            heated = hotBrand;
            setFull3D();
        }

        @Override
        public void onUpdate(ItemStack stack, World world, Entity carrier, int slot, boolean selected) {
            if (!heated || world.isRemote || !(carrier instanceof EntityPlayer)) return;
            NBTTagCompound saved = stack.getTagCompound();
            long now = world.getTotalWorldTime();
            if (saved == null || !saved.hasKey("CoolAt", 4)) {
                tag(stack).setLong("CoolAt", now + 6000);
            } else if (now >= saved.getLong("CoolAt")) {
                ItemStack cooled = new ItemStack(cold);
                if (stack.hasDisplayName()) cooled.setStackDisplayName(stack.getDisplayName());
                ((EntityPlayer) carrier).inventory.setInventorySlotContents(slot, cooled);
            }
        }

        @Override
        public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
            if (!heated || attacker.worldObj.isRemote
                    || !(attacker instanceof EntityPlayer) || !OccultElementalField.eligible((EntityPlayer) attacker, target)) return false;
            target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, 1));
            target.setFire(13);
            return true;
        }
    }

    private static final class ShockHammer extends Guide {
        ShockHammer() {
            super("shockwave_hammer", "shockwavehammer", 1);
            setFull3D();
        }

        @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.bow; }
        @Override public int getMaxItemUseDuration(ItemStack stack) { return 72000; }

        private int charges(ItemStack stack) {
            return stack.hasTagCompound() ? MathHelper.clamp_int(stack.getTagCompound().getByte("Shocks"), 0, 40) : 0;
        }

        @Override
        public boolean onEntitySwing(EntityLivingBase holder, ItemStack stack) {
            if (!(holder instanceof EntityPlayer) || holder.worldObj.isRemote || !holder.isSneaking()
                    || charges(stack) != 0 || !OccultSteamGear.loadCapsule((EntityPlayer) holder)) return false;
            tag(stack).setByte("Shocks", (byte) 40);
            return true;
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (charges(stack) > 0 || player.capabilities.isCreativeMode) player.setItemInUse(stack, getMaxItemUseDuration(stack));
            return stack;
        }

        @Override
        @SuppressWarnings("unchecked")
        public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int left) {
            if (world.isRemote || (charges(stack) == 0 && !player.capabilities.isCreativeMode)) return;
            if (!player.capabilities.isCreativeMode) tag(stack).setByte("Shocks", (byte) (charges(stack) - 1));
            double x = player.posX, y = player.posY, z = player.posZ;
            List<EntityLivingBase> nearby = world.getEntitiesWithinAABB(EntityLivingBase.class,
                    AxisAlignedBB.getBoundingBox(x - 5, y - 5, z - 5, x + 5, y + 5, z + 5));
            for (EntityLivingBase target : nearby) {
                double dsq = target.getDistanceSqToEntity(player);
                if (dsq >= 25 || dsq <= 0.0001 || !OccultElementalField.eligible(player, target)
                        || !player.canEntityBeSeen(target)) continue;
                double inv = 1.5 / Math.sqrt(dsq);
                target.addVelocity((target.posX - x) * inv, 0.35, (target.posZ - z) * inv);
            }
            world.playSoundAtEntity(player, "random.explode", 0.8F, 0.75F);
            ((WorldServer) world).func_147487_a("cloud", x, y + 0.5, z, 24, 1.4, 0.3, 1.4, 0.08);
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            super.addInformation(stack, player, lines, advanced);
            lines.add(StatCollector.translateToLocalFormatted(tip + ".charge", charges(stack)));
        }
    }
}
