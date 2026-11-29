package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultWorkshopTrap extends BlockContainer {
    private static final String NS = "riftflux.occultwhispers.";
    private final boolean mine;

    private OccultWorkshopTrap(boolean mine) {
        super(Material.iron);
        this.mine = mine;
        String id = mine ? "workshop_mine" : "bear_trap";
        setBlockName(NS + id);
        setBlockTextureName("riftflux:occultwhispers/" + (mine ? "mine" : "beartrap"));
        setBlockBounds(0.11F, 0, 0.11F, 0.89F, 0.18F, 0.89F);
        setHardness(1);
        setStepSound(soundTypeMetal);
        setCreativeTab(CreativeTabs.tabRedstone);
    }

    static Item register() {
        Block bearTrap = new OccultWorkshopTrap(false);
        Block mine = new OccultWorkshopTrap(true);
        GameRegistry.registerBlock(bearTrap, TrapItem.class, "occultwhispers_bear_trap");
        GameRegistry.registerBlock(mine, TrapItem.class, "occultwhispers_workshop_mine");
        GameRegistry.registerTileEntity(TrapTile.class, "riftflux.occultwhispers.workshop_trap");
        GameRegistry.addRecipe(new ItemStack(bearTrap, 6), "F F", "III", 'F', Items.flint, 'I', Items.iron_ingot);
        return Item.getItemFromBlock(mine);
    }

    @Override public TileEntity createNewTileEntity(World world, int metadata) { return new TrapTile(); }
    @Override public int getRenderType() { return OccultPropRenderId.id; }
    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }
    @Override public int damageDropped(int metadata) { return mine ? metadata & 3 : 0; }
    @Override public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) { return null; }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return World.doesBlockHaveSolidTopSurface(world, x, y - 1, z) && super.canPlaceBlockAt(world, x, y, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!world.isRemote && !World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)) {
            dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        if (world.isRemote || !(placer instanceof EntityPlayer)) return;
        TileEntity raw = world.getTileEntity(x, y, z);
        if (raw instanceof TrapTile) {
            TrapTile tile = (TrapTile) raw;
            tile.ownerId = placer.getUniqueID();
            tile.markDirty();
        }
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (world.isRemote || !(entity instanceof EntityLivingBase) || !entity.isEntityAlive()
                || entity.isSneaking() || entity.ridingEntity != null
                || entity.boundingBox.minY > y + 0.19 || entity.posX < x + 0.05 || entity.posX > x + 0.95
                || entity.posZ < z + 0.05 || entity.posZ > z + 0.95) return;
        TileEntity raw = world.getTileEntity(x, y, z);
        if (!(raw instanceof TrapTile)) return;
        TrapTile trap = (TrapTile) raw;
        int metadata = world.getBlockMetadata(x, y, z);
        if (!mine && (metadata & 4) != 0) return;
        if (trap.ownerId != null && trap.ownerId.equals(entity.getUniqueID())) return;
        EntityPlayerMP owner = trap.ownerId == null ? null : OccultWhispersPlayerData.onlinePlayer(trap.ownerId);
        if (owner != null && owner.worldObj != world) owner = null;
        EntityLivingBase target = (EntityLivingBase) entity;
        if (!OccultWorkshopShot.allowed(owner, target)) return;
        if (mine) {
            if (!world.setBlockToAir(x, y, z)) return;
            OccultWorkshopShot.discharge((WorldServer) world, owner, x + 0.5, y + 0.2, z + 0.5, metadata & 3, 3.5, 11);
        } else {
            world.setBlockMetadataWithNotify(x, y, z, 4, 3);
            if (entity.attackEntityFrom(owner == null ? DamageSource.generic : DamageSource.causePlayerDamage(owner), 5)) {
                target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 200, 5));
            }
            world.playSoundEffect(x + 0.5, y, z + 0.5, "random.anvil_land", 0.65F, 1.5F);
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side,
            float hitX, float hitY, float hitZ) {
        if (mine || (world.getBlockMetadata(x, y, z) & 4) == 0) return false;
        if (!world.isRemote && world.canMineBlock(player, x, y, z) && player.canPlayerEdit(x, y, z, side, player.getHeldItem())) {
            world.setBlockMetadataWithNotify(x, y, z, 0, 3);
            world.playSoundEffect(x + 0.5, y, z + 0.5, "random.click", 0.65F, 1.2F);
        }
        return true;
    }

    public static final class TrapTile extends TileEntity {
        private UUID ownerId;

        @Override public boolean canUpdate() { return false; }

        @Override
        public void readFromNBT(NBTTagCompound data) {
            super.readFromNBT(data);
            ownerId = data.hasKey("OwnerMost", 4) && data.hasKey("OwnerLeast", 4)
                    ? new UUID(data.getLong("OwnerMost"), data.getLong("OwnerLeast")) : null;
        }

        @Override
        public void writeToNBT(NBTTagCompound data) {
            super.writeToNBT(data);
            if (ownerId != null) {
                data.setLong("OwnerMost", ownerId.getMostSignificantBits());
                data.setLong("OwnerLeast", ownerId.getLeastSignificantBits());
            }
        }
    }

    public static final class TrapItem extends ItemBlock {
        private final boolean mine;

        public TrapItem(Block block) {
            super(block);
            mine = ((OccultWorkshopTrap) block).mine;
            if (mine) {
                setHasSubtypes(true);
                setMaxStackSize(8);
                setTextureName("riftflux:occultwhispers/workshop_mine");
            }
        }

        @Override public int getMetadata(int metadata) { return mine ? metadata & 3 : 0; }

        @Override public String getUnlocalizedName(ItemStack stack) {
            String base = super.getUnlocalizedName(stack);
            return mine ? base + "." + OccultWorkshopTools.element(stack.getItemDamage()) : base;
        }

        @Override @SideOnly(Side.CLIENT)
        @SuppressWarnings("unchecked")
        public void getSubItems(Item item, CreativeTabs tab, List variants) {
            for (int i = 0; i < (mine ? 4 : 1); i++) variants.add(new ItemStack(item, 1, i));
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip." + NS + (mine ? "workshop_mine" : "bear_trap")));
        }
    }
}
