package net.nmccoy.legendgear.legacy.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet3D;
import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

public class BlockChained extends Block {
    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockChained(int par1) {
        super(Material.wood);
        this.setHardness(-1.0f);
        this.setResistance(6000000.0F);
        this.setTickRandomly(true);
        this.setBlockName("blockChained");
        this.setStepSound(soundTypeWood);
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[5];
        this.icons[0] = register.registerIcon("legendgear:chain");
        this.icons[1] = register.registerIcon("legendgear:chain_open");
        this.icons[2] = register.registerIcon("legendgear:chain_iron");
        this.icons[3] = register.registerIcon("legendgear:chain_gold");
        this.icons[4] = register.registerIcon("legendgear:chain_diamond");
        this.blockIcon = this.icons[0];
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        int index = Math.max(0, Math.min(meta, 4));
        return this.icons != null && this.icons[index] != null ? this.icons[index] : this.blockIcon;
    }

    @Override
    public int tickRate(World world) {
        return 10;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.getBlockMetadata(x, y, z) == 1) {
            if (this.unlockedComponentTouchesLockedBlock(world, x, y, z)) {
                this.convertUnlockedComponentToChain(world, x, y, z);
            } else {
                world.setBlockToAir(x, y, z);
            }
        }
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        // Unlocking is handled by flood-fill from the key use so different lock tiers cannot chain through open metadata.
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        int meta = world.getBlockMetadata(x, y, z);
        ItemStack held = player.getCurrentEquippedItem();
        if (meta > 1
                && held != null
                && held.getItem() == LegendGear.itemKey
                && held.getItemDamage() == meta - 2) {
            this.unlockConnectedLocks(world, x, y, z, meta);
            world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "legendgear:unchain", 1.0f, 1.0f);
            if (!player.capabilities.isCreativeMode) {
                --held.stackSize;
            }
            return true;
        }
        return false;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List subItems) {
        subItems.add(new ItemStack(this, 1, 0));
        subItems.add(new ItemStack(this, 1, 2));
        subItems.add(new ItemStack(this, 1, 3));
        subItems.add(new ItemStack(this, 1, 4));
    }


    // Flood fills over connected chain blocks. Positions are packed into GTNHLib's HashSet3D (a FastUtil
    // LongOpenHashSet) and queued as three ints in a FastUtil FIFO queue, so a fill allocates nothing per
    // block (previously an "x:y:z" String and an int[] for every visited position). A position is marked
    // visited when first queued, so each one is queued and examined at most once.

    private void unlockConnectedLocks(World world, int x, int y, int z, int lockMeta) {
        IntArrayFIFOQueue queue = new IntArrayFIFOQueue();
        HashSet3D visited = new HashSet3D();
        IntArrayList unlockedLocks = new IntArrayList();
        enqueue(queue, visited, x, y, z);

        while (!queue.isEmpty()) {
            int px = queue.dequeueInt();
            int py = queue.dequeueInt();
            int pz = queue.dequeueInt();
            if (world.getBlock(px, py, pz) != this || world.getBlockMetadata(px, py, pz) != lockMeta) {
                continue;
            }

            this.animateUnlockedChainBlock(world, px, py, pz);
            unlockedLocks.add(px);
            unlockedLocks.add(py);
            unlockedLocks.add(pz);
            enqueue(queue, visited, px + 1, py, pz);
            enqueue(queue, visited, px - 1, py, pz);
            enqueue(queue, visited, px, py + 1, pz);
            enqueue(queue, visited, px, py - 1, pz);
            enqueue(queue, visited, px, py, pz + 1);
            enqueue(queue, visited, px, py, pz - 1);
        }

        for (int i = 0; i < unlockedLocks.size(); i += 3) {
            this.removeUnlockedChainComponent(world,
                    unlockedLocks.getInt(i), unlockedLocks.getInt(i + 1), unlockedLocks.getInt(i + 2));
        }
    }

    private void removeUnlockedChainComponent(World world, int x, int y, int z) {
        if (world.getBlock(x, y, z) != this || world.getBlockMetadata(x, y, z) > 1) {
            return;
        }

        IntArrayFIFOQueue queue = new IntArrayFIFOQueue();
        HashSet3D visited = new HashSet3D();
        IntArrayList component = new IntArrayList();
        enqueue(queue, visited, x, y, z);

        while (!queue.isEmpty()) {
            int px = queue.dequeueInt();
            int py = queue.dequeueInt();
            int pz = queue.dequeueInt();
            if (world.getBlock(px, py, pz) != this) {
                continue;
            }
            if (world.getBlockMetadata(px, py, pz) > 1) {
                // Touches a locked block: this component stays.
                return;
            }

            component.add(px);
            component.add(py);
            component.add(pz);
            this.enqueueAdjacentChains(world, queue, visited, px, py, pz);
        }

        for (int i = 0; i < component.size(); i += 3) {
            int px = component.getInt(i);
            int py = component.getInt(i + 1);
            int pz = component.getInt(i + 2);
            if (world.getBlock(px, py, pz) == this && world.getBlockMetadata(px, py, pz) <= 1) {
                this.animateUnlockedChainBlock(world, px, py, pz);
            }
        }
    }

    private void animateUnlockedChainBlock(World world, int x, int y, int z) {
        if (world.getBlock(x, y, z) != this) {
            return;
        }
        if (world.getBlockMetadata(x, y, z) != 1) {
            world.setBlockMetadataWithNotify(x, y, z, 1, 3);
        }
        world.markBlockForUpdate(x, y, z);
        world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world));
    }

    private static void enqueue(IntArrayFIFOQueue queue, HashSet3D visited, int x, int y, int z) {
        if (visited.add(x, y, z)) {
            queue.enqueue(x);
            queue.enqueue(y);
            queue.enqueue(z);
        }
    }

    /** Queues only neighbours that are chain blocks, as before. */
    private void enqueueAdjacentChains(World world, IntArrayFIFOQueue queue, HashSet3D visited, int x, int y, int z) {
        this.enqueueIfChain(world, queue, visited, x + 1, y, z);
        this.enqueueIfChain(world, queue, visited, x - 1, y, z);
        this.enqueueIfChain(world, queue, visited, x, y + 1, z);
        this.enqueueIfChain(world, queue, visited, x, y - 1, z);
        this.enqueueIfChain(world, queue, visited, x, y, z + 1);
        this.enqueueIfChain(world, queue, visited, x, y, z - 1);
    }

    private void enqueueIfChain(World world, IntArrayFIFOQueue queue, HashSet3D visited, int x, int y, int z) {
        if (!visited.contains(x, y, z) && world.getBlock(x, y, z) == this) {
            enqueue(queue, visited, x, y, z);
        }
    }

    private boolean unlockedComponentTouchesLockedBlock(World world, int x, int y, int z) {
        IntArrayFIFOQueue queue = new IntArrayFIFOQueue();
        HashSet3D visited = new HashSet3D();
        enqueue(queue, visited, x, y, z);

        while (!queue.isEmpty()) {
            int px = queue.dequeueInt();
            int py = queue.dequeueInt();
            int pz = queue.dequeueInt();
            if (world.getBlock(px, py, pz) != this) {
                continue;
            }
            if (world.getBlockMetadata(px, py, pz) > 1) {
                return true;
            }
            this.enqueueAdjacentChains(world, queue, visited, px, py, pz);
        }
        return false;
    }

    private void convertUnlockedComponentToChain(World world, int x, int y, int z) {
        IntArrayFIFOQueue queue = new IntArrayFIFOQueue();
        HashSet3D visited = new HashSet3D();
        enqueue(queue, visited, x, y, z);

        while (!queue.isEmpty()) {
            int px = queue.dequeueInt();
            int py = queue.dequeueInt();
            int pz = queue.dequeueInt();
            if (world.getBlock(px, py, pz) != this) {
                continue;
            }

            int meta = world.getBlockMetadata(px, py, pz);
            if (meta > 1) {
                continue;
            }
            if (meta == 1) {
                world.setBlockMetadataWithNotify(px, py, pz, 0, 3);
                world.markBlockForUpdate(px, py, pz);
            }
            this.enqueueAdjacentChains(world, queue, visited, px, py, pz);
        }
    }
}
