package net.nmccoy.legendgear.legacy.blocks;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.duckling.DucklingContent;
import com.voidsrift.riftflux.legendgear.LegendGearLegacyContent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.IShearable;
import net.minecraftforge.common.util.ForgeDirection;
import net.nmccoy.legendgear.LegendGear2;
import net.nmccoy.legendgear.entity.EntityHeart;
import net.nmccoy.legendgear.legacy.LegendGear;
import zairus.worldexplorer.archery.items.WEArcheryItems;

public class MysticShrub extends BlockBush implements IPlantable, IShearable {
    @SideOnly(Side.CLIENT)
    private IIcon shrubIcon;
    @SideOnly(Side.CLIENT)
    private IIcon subtleShrubIcon;
    @SideOnly(Side.CLIENT)
    private IIcon chargedShrubIcon;
    @SideOnly(Side.CLIENT)
    private IIcon cutShrubIcon;

    public MysticShrub(int par1, Material material) {
        super(material);
        this.setTickRandomly(true);
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setLightLevel(5.0f / 15.0f);
        this.setBlockName("blockMysticShrub");
        this.setStepSound(soundTypeGrass);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.shrubIcon = register.registerIcon("legendgear:mystic_shrub");
        this.subtleShrubIcon = register.registerIcon("legendgear:mystic_shrub_subtle");
        this.chargedShrubIcon = register.registerIcon("legendgear:mystic_shrub_charged");
        this.cutShrubIcon = register.registerIcon("legendgear:mystic_shrub_cut");
        this.blockIcon = this.shrubIcon;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        if (world.getBlockMetadata(x, y, z) == 2) {
            this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 3.0f / 16.0f, 1.0f);
        } else {
            this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 14.0f / 16.0f, 1.0f);
        }
    }

    @Override
    public float getBlockHardness(World world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z) == 2 ? 1.0f : 0.0f;
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        if (meta == 0) {
            return LegendGear.subtleShrubs ? 0 : 5;
        }
        if (meta == 1) {
            return 8;
        }
        return 2;
    }

    @Override
    public int damageDropped(int metadata) {
        return metadata;
    }

    @Override
    public IIcon getIcon(int side, int metadata) {
        if (metadata == 1) {
            return this.chargedShrubIcon;
        }
        if (metadata == 2) {
            return this.cutShrubIcon;
        }
        return LegendGear.subtleShrubs ? this.subtleShrubIcon : this.shrubIcon;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 1;
    }

    @Override
    public EnumPlantType getPlantType(IBlockAccess world, int x, int y, int z) {
        return EnumPlantType.Plains;
    }

    @Override
    public Block getPlant(IBlockAccess world, int x, int y, int z) {
        return this;
    }

    @Override
    public int getPlantMetadata(IBlockAccess world, int x, int y, int z) {
        return 0;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        Block soil = world.getBlock(x, y - 1, z);
        return world.canBlockSeeTheSky(x, y, z)
                && world.getTopSolidOrLiquidBlock(x, z) == y
                && soil != null
                && soil.canSustainPlant(world, x, y - 1, z, ForgeDirection.UP, this);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        super.onNeighborBlockChange(world, x, y, z, neighbor);
        this.checkFlowerChange(world, x, y, z);
    }

    protected final void checkFlowerChange(World world, int x, int y, int z) {
        if (!this.canBlockStay(world, x, y, z)) {
            world.setBlockToAir(x, y, z);
        } else if (world.getBlockMetadata(x, y, z) == 1 && !world.isThundering()) {
            world.setBlockMetadataWithNotify(x, y, z, 0, 3);
        }
    }

    public int countShrubsNear(World world, int x, int y, int z, int radius) {
        int total = 0;
        for (int scanX = -radius; scanX <= radius; ++scanX) {
            for (int scanZ = -radius; scanZ <= radius; ++scanZ) {
                if (world.getBlock(x + scanX, y, z + scanZ) == this) {
                    ++total;
                }
            }
        }
        return total;
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (world.getBlockMetadata(x, y, z) == 1 && entity instanceof EntityLivingBase) {
            if (world.canLightningStrikeAt(x, y, z) && !world.isRemote) {
                world.addWeatherEffect(new EntityLightningBolt(world, x, y, z));
            }
            world.setBlockMetadataWithNotify(x, y, z, 0, 3);
        }
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        this.checkFlowerChange(world, x, y, z);
        if (world.isRaining() ? random.nextInt(4) == 0 : random.nextInt(20) == 0) {
            if (world.getBlockMetadata(x, y, z) == 2) {
                world.setBlockMetadataWithNotify(x, y, z, world.isThundering() ? 1 : 0, 3);
                world.markBlockForUpdate(x, y, z);
            }
        }
    }

    @Override
    public boolean isShearable(ItemStack item, IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public void onBlockDestroyedByPlayer(World world, int x, int y, int z, int meta) {
        if (meta < 2) {
            world.setBlock(x, y, z, this, 2, 3);
        }
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> ret = new ArrayList<ItemStack>();
        if (meta == 1 && LegendGear.shrubSuperPrizes) {
            ConfiguredDrop chargedDrop = chooseWeightedDrop(world.rand, getConfiguredChargedDrops());
            if (chargedDrop != null && chargedDrop.stack != null && chargedDrop.stack.getItem() != null) {
                int count = chargedDrop.minCount;
                if (chargedDrop.maxCount > chargedDrop.minCount) {
                    count += world.rand.nextInt(chargedDrop.maxCount - chargedDrop.minCount + 1);
                }
                if (count > 0) {
                    ItemStack stack = chargedDrop.stack.copy();
                    stack.stackSize = count;
                    ret.add(stack);
                }
            }
        } else if (meta == 0) {
            List<ConfiguredDrop> configuredDrops = getConfiguredNormalDrops();
            for (int i = 0; i < configuredDrops.size(); ++i) {
                ConfiguredDrop drop = configuredDrops.get(i);
                if (drop == null || drop.stack == null || drop.stack.getItem() == null || world.rand.nextFloat() >= drop.chance) {
                    continue;
                }
                int count = drop.minCount;
                if (drop.maxCount > drop.minCount) {
                    count += world.rand.nextInt(drop.maxCount - drop.minCount + 1);
                }
                if (count <= 0) {
                    continue;
                }
                ItemStack stack = drop.stack.copy();
                stack.stackSize = count;
                ret.add(stack);
            }
        }
        return ret;
    }

    @Override
    public void dropBlockAsItemWithChance(World world, int x, int y, int z, int meta, float chance, int fortune) {
        if (world.isRemote) {
            return;
        }

        ArrayList<ItemStack> drops = this.getDrops(world, x, y, z, meta, fortune);
        for (ItemStack stack : drops) {
            if (stack == null || world.rand.nextFloat() > chance) {
                continue;
            }

            if (LegendGear.heartsAllowed && stack.getItem() == LegendGear.heartPickup) {
                for (int i = 0; i < stack.stackSize; i++) {
                    world.spawnEntityInWorld(new EntityHeart(world, x + 0.5D, y + 0.5D, z + 0.5D));
                }
            } else {
                EntityItem entityItem = new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, stack.copy());
                entityItem.delayBeforeCanPickup = 10;
                world.spawnEntityInWorld(entityItem);
            }
        }
    }

    @Override
    public ArrayList<ItemStack> onSheared(ItemStack item, IBlockAccess world, int x, int y, int z, int fortune) {
        ArrayList<ItemStack> ret = new ArrayList<ItemStack>();
        ret.add(new ItemStack(this, 1, 0));
        return ret;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List subItems) {
        subItems.add(new ItemStack(this, 1, 0));
        subItems.add(new ItemStack(this, 1, 1));
    }

    @SideOnly(Side.CLIENT)
    @Override
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        if (meta == 0 && LegendGear.subtleShrubs) {
            return world.getBiomeGenForCoords(x, z).getBiomeGrassColor(x, y, z);
        }
        return 0xFFFFFF;
    }

    private static List<ConfiguredDrop> getConfiguredNormalDrops() {
        ArrayList<ConfiguredDrop> drops = new ArrayList<ConfiguredDrop>();
        String[] entries = ModConfig.legendGearLegacyMysticShrubDropEntries;
        if (entries == null) {
            return drops;
        }
        for (int i = 0; i < entries.length; ++i) {
            ConfiguredDrop drop = parseConfiguredDrop(entries[i]);
            if (drop != null) {
                drops.add(drop);
            }
        }
        return drops;
    }

    private static List<ConfiguredDrop> getConfiguredChargedDrops() {
        ArrayList<ConfiguredDrop> drops = new ArrayList<ConfiguredDrop>();
        String[] entries = ModConfig.legendGearLegacyMysticShrubChargedPrizeEntries;
        if (entries == null) {
            return drops;
        }
        for (int i = 0; i < entries.length; ++i) {
            ConfiguredDrop drop = parseConfiguredDrop(entries[i]);
            if (drop != null) {
                drops.add(drop);
            }
        }
        return drops;
    }

    private static ConfiguredDrop parseConfiguredDrop(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }

        String[] chanceSplit = trimmed.split("\\|", 2);
        float chance = chanceSplit.length > 1 ? parseChance(chanceSplit[1].trim()) : 1.0F;
        if (chance <= 0.0F) {
            return null;
        }

        String itemPart = chanceSplit[0].trim();
        int meta = 0;
        int at = itemPart.lastIndexOf('@');
        if (at >= 0 && at + 1 < itemPart.length()) {
            meta = parseInt(itemPart.substring(at + 1).trim(), 0);
            itemPart = itemPart.substring(0, at).trim();
        }

        int minCount = 1;
        int maxCount = 1;
        int star = itemPart.indexOf('*');
        if (star >= 0 && star + 1 < itemPart.length()) {
            int[] range = parseCountRange(itemPart.substring(star + 1).trim());
            minCount = range[0];
            maxCount = range[1];
            itemPart = itemPart.substring(0, star).trim();
        }

        Item item = resolveConfiguredDropItem(itemPart);
        if (!isAllowedConfiguredDrop(item)) {
            return null;
        }

        return new ConfiguredDrop(new ItemStack(item, 1, Math.max(0, meta)), chance, minCount, maxCount);
    }

    private static ConfiguredDrop chooseWeightedDrop(Random rand, List<ConfiguredDrop> drops) {
        if (rand == null || drops == null || drops.isEmpty()) {
            return null;
        }

        float totalWeight = 0.0F;
        for (int i = 0; i < drops.size(); ++i) {
            ConfiguredDrop drop = drops.get(i);
            if (drop == null || drop.stack == null || drop.stack.getItem() == null || drop.chance <= 0.0F) {
                continue;
            }
            totalWeight += drop.chance;
        }
        if (totalWeight <= 0.0F) {
            return null;
        }

        float choice = rand.nextFloat() * totalWeight;
        float running = 0.0F;
        for (int i = 0; i < drops.size(); ++i) {
            ConfiguredDrop drop = drops.get(i);
            if (drop == null || drop.stack == null || drop.stack.getItem() == null || drop.chance <= 0.0F) {
                continue;
            }
            running += drop.chance;
            if (choice <= running) {
                return drop;
            }
        }
        return drops.get(drops.size() - 1);
    }

    private static Item resolveConfiguredDropItem(String raw) {
        if (raw == null) {
            return null;
        }
        String itemName = raw.trim();
        if (itemName.isEmpty()) {
            return null;
        }

        Item legacyItem = LegendGearLegacyContent.resolveLegacyItemAlias(itemName);
        if (legacyItem != null) {
            return legacyItem;
        }

        Block legacyBlock = LegendGearLegacyContent.resolveLegacyBlockAlias(itemName);
        if (legacyBlock != null) {
            return Item.getItemFromBlock(legacyBlock);
        }

        int colon = itemName.indexOf(':');
        if (colon > 0 && colon < itemName.length() - 1) {
            Item item = GameRegistry.findItem(itemName.substring(0, colon), itemName.substring(colon + 1));
            if (item != null) {
                return item;
            }
            Object registryObject = Item.itemRegistry.getObject(itemName);
            if (registryObject instanceof Item) {
                return (Item) registryObject;
            }
            if (registryObject instanceof Block) {
                return Item.getItemFromBlock((Block) registryObject);
            }
        }

        String alias = normalizeAlias(itemName);
        if ("heartpickup".equals(alias) || "heart".equals(alias)) {
            return LegendGear.heartPickup;
        }
        if ("emeraldshard".equals(alias)) {
            return LegendGear2.emeraldShard;
        }
        if ("arrow".equals(alias) || "arrows".equals(alias)) {
            return Items.arrow;
        }
        if ("starcandy".equals(alias)) {
            return DucklingContent.starCandy;
        }
        if ("pebble".equals(alias)) {
            return WEArcheryItems.pebble;
        }

        Object registryObject = Item.itemRegistry.getObject(itemName);
        if (registryObject instanceof Item) {
            return (Item) registryObject;
        }
        if (registryObject instanceof Block) {
            return Item.getItemFromBlock((Block) registryObject);
        }
        return null;
    }

    private static boolean isAllowedConfiguredDrop(Item item) {
        if (item == null) {
            return false;
        }
        if (item == LegendGear.heartPickup && !LegendGear.heartsAllowed) {
            return false;
        }
        if (item == LegendGear.emeraldShard && !LegendGear.emeraldShardsAllowed) {
            return false;
        }
        return true;
    }

    private static int[] parseCountRange(String value) {
        if (value == null || value.trim().isEmpty()) {
            return new int[]{1, 1};
        }
        String[] parts = value.trim().split("-", 2);
        int min = Math.max(0, parseInt(parts[0], 1));
        int max = parts.length > 1 ? Math.max(min, parseInt(parts[1], min)) : min;
        return new int[]{min, max};
    }

    private static float parseChance(String value) {
        try {
            float chance = Float.parseFloat(value.trim());
            if (chance > 1.0F) {
                chance /= 100.0F;
            }
            if (chance < 0.0F) {
                return 0.0F;
            }
            return Math.min(1.0F, chance);
        } catch (NumberFormatException ignored) {
            return 0.0F;
        }
    }

    private static int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static String normalizeAlias(String value) {
        String lower = value == null ? "" : value.toLowerCase(Locale.ROOT);
        int colon = lower.lastIndexOf(':');
        if (colon >= 0 && colon + 1 < lower.length()) {
            lower = lower.substring(colon + 1);
        }
        StringBuilder out = new StringBuilder(lower.length());
        for (int i = 0; i < lower.length(); ++i) {
            char c = lower.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static final class ConfiguredDrop {
        private final ItemStack stack;
        private final float chance;
        private final int minCount;
        private final int maxCount;

        private ConfiguredDrop(ItemStack stack, float chance, int minCount, int maxCount) {
            this.stack = stack;
            this.chance = chance;
            this.minCount = minCount;
            this.maxCount = maxCount;
        }
    }
}
