package net.nmccoy.legendgear.legacy.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.CommonProxy;
import net.nmccoy.legendgear.legacy.LegendGear;

public class BlockJar extends BlockContainer {
    private static final Map<String, ItemStack> SILK_DROPS = new HashMap<String, ItemStack>();
    private static final Set<String> SUPPRESSED_CONTENT_DROPS = new HashSet<String>();

    @SideOnly(Side.CLIENT)
    private IIcon topIcon;
    @SideOnly(Side.CLIENT)
    private IIcon bottomIcon;
    @SideOnly(Side.CLIENT)
    private IIcon sideIcon;

    public BlockJar(int par1) {
        super(Material.glass);
        this.setStepSound(soundTypeGlass);
        this.setHardness(0.5f);
        this.setBlockName("blockClayJar");
        this.setCreativeTab(LegendGear.creativeTab);
        this.setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 1.0F, 0.9375F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.topIcon = register.registerIcon("legendgear:blockJar_top");
        this.bottomIcon = register.registerIcon("legendgear:blockJar_bottom");
        this.sideIcon = register.registerIcon("legendgear:blockJar_side");
        this.blockIcon = this.sideIcon;
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        if (side == 1) {
            return this.topIcon;
        }
        if (side == 0) {
            return this.bottomIcon;
        }
        return this.sideIcon;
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
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return true;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public int getRenderType() {
        return CommonProxy.jarRenderID;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityJar();
    }

    @Override
    public float getPlayerRelativeBlockHardness(EntityPlayer player, World world, int x, int y, int z) {
        return Blocks.lever.getPlayerRelativeBlockHardness(player, world, x, y, z);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        String key = this.harvestKey(world, x, y, z);
        boolean suppressContents = SUPPRESSED_CONTENT_DROPS.remove(key);
        if (!world.isRemote && !suppressContents) {
            TileEntityJar tile = this.getJar(world, x, y, z);
            if (tile != null && tile.contents != null) {
                ItemStack dropStack = tile.extractItems(tile.getStoredItemCount());
                if (dropStack != null) {
                    EntityItem drop = new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, dropStack);
                    drop.delayBeforeCanPickup = 10;
                    world.spawnEntityInWorld(drop);
                }
            }
        }

        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    protected boolean canSilkHarvest() {
        return true;
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(this);
    }

    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        if (world != null && player != null && EnchantmentHelper.getSilkTouchModifier(player)) {
            TileEntityJar tile = this.getJar(world, x, y, z);
            if (tile != null) {
                ItemStack drop = tile.createJarDrop(new ItemStack(this));
                if (drop != null) {
                    SILK_DROPS.put(this.harvestKey(world, x, y, z), drop);
                }
            }
            String key = this.harvestKey(world, x, y, z);
            SUPPRESSED_CONTENT_DROPS.add(key);
            if (!world.setBlockToAir(x, y, z)) {
                SUPPRESSED_CONTENT_DROPS.remove(key);
                SILK_DROPS.remove(key);
                return false;
            }
            return true;
        }
        return super.removedByPlayer(world, player, x, y, z, willHarvest);
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        if (world == null || world.isRemote) {
            return;
        }

        ItemStack silkDrop = SILK_DROPS.remove(this.harvestKey(world, x, y, z));
        if (silkDrop != null) {
            this.dropBlockAsItem(world, x, y, z, silkDrop);
            return;
        }

        super.harvestBlock(world, player, x, y, z, meta);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (entity instanceof EntityArrow && !world.isRemote && world.setBlockToAir(x, y, z)) {
            this.dropBlockAsItem(world, x, y, z, new ItemStack(this));
            world.playAuxSFX(2001, x, y, z, Block.getIdFromBlock(this));
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        TileEntityJar tile = this.getJar(world, x, y, z);
        if (tile == null) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }

        ItemStack held = player.getCurrentEquippedItem();
        if (player.isSneaking() && held == null && LegendGear.clayJarSneakPickupEnabled) {
            return this.pickupJar(world, x, y, z, player, tile);
        }

        if (held != null) {
            int inserted = tile.insertItems(held, held.stackSize);
            if (inserted <= 0) {
                return true;
            }
            held.stackSize -= inserted;
            if (held.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
            this.syncPlayerInventory(player);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "mob.chicken.plop", 0.3F, 0.5F + world.rand.nextFloat() * 0.2F);
            return true;
        }

        if (tile.contents == null) {
            return false;
        }

        int extractAmount = tile.contents.getItem().getItemStackLimit(tile.contents);
        ItemStack extracted = tile.extractItems(extractAmount);
        if (extracted == null) {
            return false;
        }
        if (!player.inventory.addItemStackToInventory(extracted)) {
            player.dropPlayerItemWithRandomChoice(extracted, false);
        }
        this.syncPlayerInventory(player);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.pop", 0.2F, 0.9F + world.rand.nextFloat() * 0.2F);
        return true;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        TileEntityJar tile = this.getJar(world, x, y, z);
        if (tile != null) {
            tile.loadFromJarItem(stack);
        }
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        return new ArrayList<ItemStack>();
    }

    private boolean pickupJar(World world, int x, int y, int z, EntityPlayer player, TileEntityJar tile) {
        ItemStack jarStack = tile.createJarDrop(new ItemStack(this));
        if (jarStack == null) {
            return false;
        }

        String key = this.harvestKey(world, x, y, z);
        SUPPRESSED_CONTENT_DROPS.add(key);
        if (!world.setBlockToAir(x, y, z)) {
            SUPPRESSED_CONTENT_DROPS.remove(key);
            return false;
        }

        if (!player.inventory.addItemStackToInventory(jarStack)) {
            player.dropPlayerItemWithRandomChoice(jarStack, false);
        }
        this.syncPlayerInventory(player);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.pop", 0.25F, 0.7F);
        return true;
    }

    private TileEntityJar getJar(World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof TileEntityJar ? (TileEntityJar) tile : null;
    }

    private String harvestKey(World world, int x, int y, int z) {
        int dimension = world != null && world.provider != null ? world.provider.dimensionId : 0;
        return dimension + ":" + x + ":" + y + ":" + z;
    }

    private void syncPlayerInventory(EntityPlayer player) {
        if (player == null) {
            return;
        }
        player.inventory.markDirty();
        if (player instanceof EntityPlayerMP) {
            ((EntityPlayerMP) player).sendContainerToPlayer(player.inventoryContainer);
        }
        if (player.inventoryContainer != null) {
            player.inventoryContainer.detectAndSendChanges();
        }
        if (player.openContainer != null && player.openContainer != player.inventoryContainer) {
            player.openContainer.detectAndSendChanges();
        }
    }
}
