package com.voidsrift.riftflux.invasion.wyrm;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import invmod.common.mod_Invasion;
import invmod.common.nexus.TileEntityNexus;
import java.util.Locale;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.EnumHelper;

public final class VoidWyrmContent {
    public static ItemWyrmBlade wishUponTheVoid;
    public static Item voidGodSpawnEgg;

    private static Item activationItem;
    private static int activationMetadata = -1;
    private static boolean activationItemResolved;

    private VoidWyrmContent() {
    }

    public static void preInit() {
        VoidWyrmChunkLoader.register();
        Item.ToolMaterial material = EnumHelper.addToolMaterial(
                "RIFTFLUX_VOID_WISH",
                4,
                2500,
                12.0F,
                30.0F,
                24);
        wishUponTheVoid = (ItemWyrmBlade)new ItemWyrmBlade(material)
                .setUnlocalizedName("wish_upon_the_void")
                .setCreativeTab(mod_Invasion.tabInvmod);
        GameRegistry.registerItem(wishUponTheVoid, "wish_upon_the_void");

        voidGodSpawnEgg = new ItemVoidGodSpawnEgg(0x2B073D, 0xD8AD32)
                .setUnlocalizedName("void_god_spawn_egg");
        GameRegistry.registerItem(voidGodSpawnEgg, "void_god_spawn_egg");

        RiftFluxEntityRegistry.registerModEntity(
                EntityWormSegment.class, "VoidGodCosmicWish", riftflux.instance, 384, 1, true);
        RiftFluxEntityRegistry.registerModEntity(
                EntityWormLaser.class, "VoidGodCosmicWishLaser", riftflux.instance, 384, 1, false);
        RiftFluxEntityRegistry.registerModEntity(
                EntityWyrmSpit.class, "VoidGodCosmicWishSpit", riftflux.instance, 192, 2, true);
        RiftFluxEntityRegistry.registerModEntity(
                EntityMiniWorm.class, "VoidSpit", riftflux.instance, 128, 1, true);
    }

    public static boolean isExtendedInvasionCatalyst(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }
        resolveActivationItem();
        return activationItem != null
                && stack.getItem() == activationItem
                && (activationMetadata < 0 || stack.getItemDamage() == activationMetadata);
    }

    private static void resolveActivationItem() {
        if (activationItemResolved) {
            return;
        }
        activationItemResolved = true;
        String configured = ModConfig.invasionVoidWyrmActivationItem;
        if (configured == null) {
            return;
        }
        String itemId = configured.trim();
        int at = itemId.lastIndexOf('@');
        if (at >= 0) {
            activationMetadata = parseInt(itemId.substring(at + 1), -1);
            itemId = itemId.substring(0, at).trim();
        }
        int colon = itemId.indexOf(':');
        if (colon <= 0 || colon >= itemId.length() - 1) {
            return;
        }
        activationItem = GameRegistry.findItem(
                itemId.substring(0, colon).toLowerCase(Locale.ROOT),
                itemId.substring(colon + 1));
        if (activationItem == null) {
            Object registered = Item.itemRegistry.getObject(itemId);
            if (registered instanceof Item) {
                activationItem = (Item)registered;
            }
        }
    }

    public static void dropConfiguredLoot(EntityWormSegment boss, double x, double y, double z) {
        if (boss == null || boss.worldObj == null || boss.worldObj.isRemote) {
            return;
        }
        String[] entries = ModConfig.invasionVoidWyrmDrops;
        if (entries == null) {
            return;
        }
        for (String raw : entries) {
            DropEntry entry = parseDrop(raw);
            if (entry == null || boss.getRNG().nextFloat() > entry.chance) {
                continue;
            }
            ItemStack stack = new ItemStack(entry.item, entry.count, entry.metadata);
            EntityItem drop = new EntityItem(boss.worldObj, x, y, z, stack);
            drop.delayBeforeCanPickup = 20;
            drop.motionX = 0.0D;
            drop.motionY = 0.0D;
            drop.motionZ = 0.0D;
            boss.worldObj.spawnEntityInWorld(drop);
        }
    }

    public static void notifyNexusOfDeath(EntityWormSegment boss) {
        if (boss == null || boss.worldObj == null || boss.worldObj.isRemote) {
            return;
        }
        TileEntity tile = boss.worldObj.getTileEntity(
                boss.getInvasionNexusX(),
                boss.getInvasionNexusY(),
                boss.getInvasionNexusZ());
        if (tile instanceof TileEntityNexus) {
            ((TileEntityNexus)tile).onVoidWyrmKilled(boss);
        }
    }

    private static DropEntry parseDrop(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String value = raw.trim();
        float chance = 1.0F;
        int pipe = value.indexOf('|');
        if (pipe >= 0) {
            chance = parseChance(value.substring(pipe + 1));
            value = value.substring(0, pipe).trim();
        }
        int count = 1;
        int star = value.indexOf('*');
        if (star >= 0) {
            count = Math.max(1, parseInt(value.substring(star + 1), 1));
            value = value.substring(0, star).trim();
        }
        int metadata = 0;
        int at = value.lastIndexOf('@');
        if (at >= 0) {
            metadata = Math.max(0, parseInt(value.substring(at + 1), 0));
            value = value.substring(0, at).trim();
        }
        int colon = value.indexOf(':');
        if (colon <= 0 || colon >= value.length() - 1 || chance <= 0.0F) {
            return null;
        }
        Item item = GameRegistry.findItem(
                value.substring(0, colon).toLowerCase(Locale.ROOT),
                value.substring(colon + 1));
        if (item == null) {
            Object registered = Item.itemRegistry.getObject(value);
            if (registered instanceof Item) {
                item = (Item)registered;
            }
        }
        return item == null ? null : new DropEntry(item, metadata, count, chance);
    }

    private static float parseChance(String raw) {
        try {
            float value = Float.parseFloat(raw.trim());
            if (value > 1.0F) {
                value /= 100.0F;
            }
            return MathHelper.clamp_float(value, 0.0F, 1.0F);
        } catch (RuntimeException ignored) {
            return 1.0F;
        }
    }

    private static int parseInt(String raw, int fallback) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static final class DropEntry {
        private final Item item;
        private final int metadata;
        private final int count;
        private final float chance;

        private DropEntry(Item item, int metadata, int count, float chance) {
            this.item = item;
            this.metadata = metadata;
            this.count = count;
            this.chance = chance;
        }
    }
}
