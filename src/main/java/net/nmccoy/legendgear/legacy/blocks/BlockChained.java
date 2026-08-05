package net.nmccoy.legendgear.legacy.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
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

    private void unlockConnectedLocks(World world, int x, int y, int z, int lockMeta) {
        Queue<int[]> queue = new ArrayDeque<int[]>();
        Set<String> visited = new HashSet<String>();
        List<int[]> unlockedLocks = new ArrayList<int[]>();
        queue.add(new int[]{x, y, z});

        while (!queue.isEmpty()) {
            int[] pos = queue.remove();
            String key = pos[0] + ":" + pos[1] + ":" + pos[2];
            if (!visited.add(key)) {
                continue;
            }
            if (world.getBlock(pos[0], pos[1], pos[2]) != this || world.getBlockMetadata(pos[0], pos[1], pos[2]) != lockMeta) {
                continue;
            }

            this.animateUnlockedChainBlock(world, pos[0], pos[1], pos[2]);
            unlockedLocks.add(pos);
            queue.add(new int[]{pos[0] + 1, pos[1], pos[2]});
            queue.add(new int[]{pos[0] - 1, pos[1], pos[2]});
            queue.add(new int[]{pos[0], pos[1] + 1, pos[2]});
            queue.add(new int[]{pos[0], pos[1] - 1, pos[2]});
            queue.add(new int[]{pos[0], pos[1], pos[2] + 1});
            queue.add(new int[]{pos[0], pos[1], pos[2] - 1});
        }

        for (int i = 0; i < unlockedLocks.size(); i++) {
            int[] pos = unlockedLocks.get(i);
            this.removeUnlockedChainComponent(world, pos[0], pos[1], pos[2]);
        }
    }

    private void removeUnlockedChainComponent(World world, int x, int y, int z) {
        if (world.getBlock(x, y, z) != this || world.getBlockMetadata(x, y, z) > 1) {
            return;
        }

        Queue<int[]> queue = new ArrayDeque<int[]>();
        Set<String> visited = new HashSet<String>();
        List<int[]> component = new ArrayList<int[]>();
        boolean touchesLockedBlock = false;
        queue.add(new int[]{x, y, z});

        while (!queue.isEmpty()) {
            int[] pos = queue.remove();
            String key = pos[0] + ":" + pos[1] + ":" + pos[2];
            if (!visited.add(key)) {
                continue;
            }
            if (world.getBlock(pos[0], pos[1], pos[2]) != this) {
                continue;
            }

            int meta = world.getBlockMetadata(pos[0], pos[1], pos[2]);
            if (meta > 1) {
                touchesLockedBlock = true;
                continue;
            }

            component.add(pos);
            this.addAdjacentChainPositions(world, queue, pos[0], pos[1], pos[2]);
        }

        if (touchesLockedBlock) {
            return;
        }

        for (int i = 0; i < component.size(); i++) {
            int[] pos = component.get(i);
            if (world.getBlock(pos[0], pos[1], pos[2]) == this && world.getBlockMetadata(pos[0], pos[1], pos[2]) <= 1) {
                this.animateUnlockedChainBlock(world, pos[0], pos[1], pos[2]);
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

    private void addAdjacentChainPositions(World world, Queue<int[]> queue, int x, int y, int z) {
        this.addAdjacentChainPosition(world, queue, x + 1, y, z);
        this.addAdjacentChainPosition(world, queue, x - 1, y, z);
        this.addAdjacentChainPosition(world, queue, x, y + 1, z);
        this.addAdjacentChainPosition(world, queue, x, y - 1, z);
        this.addAdjacentChainPosition(world, queue, x, y, z + 1);
        this.addAdjacentChainPosition(world, queue, x, y, z - 1);
    }

    private void addAdjacentChainPosition(World world, Queue<int[]> queue, int x, int y, int z) {
        if (world.getBlock(x, y, z) == this) {
            queue.add(new int[]{x, y, z});
        }
    }

    private boolean unlockedComponentTouchesLockedBlock(World world, int x, int y, int z) {
        Queue<int[]> queue = new ArrayDeque<int[]>();
        Set<String> visited = new HashSet<String>();
        queue.add(new int[]{x, y, z});

        while (!queue.isEmpty()) {
            int[] pos = queue.remove();
            String key = pos[0] + ":" + pos[1] + ":" + pos[2];
            if (!visited.add(key) || world.getBlock(pos[0], pos[1], pos[2]) != this) {
                continue;
            }

            int meta = world.getBlockMetadata(pos[0], pos[1], pos[2]);
            if (meta > 1) {
                return true;
            }
            this.addAdjacentChainPositions(world, queue, pos[0], pos[1], pos[2]);
        }
        return false;
    }

    private void convertUnlockedComponentToChain(World world, int x, int y, int z) {
        Queue<int[]> queue = new ArrayDeque<int[]>();
        Set<String> visited = new HashSet<String>();
        queue.add(new int[]{x, y, z});

        while (!queue.isEmpty()) {
            int[] pos = queue.remove();
            String key = pos[0] + ":" + pos[1] + ":" + pos[2];
            if (!visited.add(key) || world.getBlock(pos[0], pos[1], pos[2]) != this) {
                continue;
            }

            int meta = world.getBlockMetadata(pos[0], pos[1], pos[2]);
            if (meta > 1) {
                continue;
            }
            if (meta == 1) {
                world.setBlockMetadataWithNotify(pos[0], pos[1], pos[2], 0, 3);
                world.markBlockForUpdate(pos[0], pos[1], pos[2]);
            }
            this.addAdjacentChainPositions(world, queue, pos[0], pos[1], pos[2]);
        }
    }
}
