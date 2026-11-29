package com.voidsrift.riftflux.server;

import net.minecraft.block.Block;
import com.voidsrift.riftflux.util.CaseInsensitiveString;
import it.unimi.dsi.fastutil.objects.Reference2ByteOpenHashMap;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.EntityTracker;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.world.WorldServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * Throws everything standing on a chest lid away from the chest's front when a
 * player's block activation opens it. Driven by the server activation hook in
 * {@code MixinItemInWorldManager_ChestLaunch}, so it runs once per open with
 * the clicked coordinates and never polls open containers.
 */
public final class ChestLaunch {

    private static final byte UNCLASSIFIED = 0;
    private static final byte CHEST = 1;
    private static final byte NOT_CHEST = 2;

    /**
     * Per-block result of the name check for mod chests that share no vanilla
     * type. Blocks are registry singletons that live for the whole game, and
     * this is only touched on the server thread when a container opens.
     */
    private static final Reference2ByteOpenHashMap<Block> NAMED_CHESTS = new Reference2ByteOpenHashMap<Block>();

    private ChestLaunch() {}

    /** A block whose registry or unlocalized name says "chest"; resolved once per block. */
    private static boolean isNamedChest(Block block) {
        byte known = NAMED_CHESTS.getByte(block);
        if (known == UNCLASSIFIED) {
            final String id = Block.blockRegistry.getNameForObject(block);
            final boolean chest = (id != null && CaseInsensitiveString.contains(id, "chest"))
                    || CaseInsensitiveString.contains(block.getUnlocalizedName(), "chest");
            known = chest ? CHEST : NOT_CHEST;
            NAMED_CHESTS.put(block, known);
        }
        return known == CHEST;
    }

    private static boolean isHalf(World world, int x, int y, int z, Block block, int facing) {
        return world.getBlock(x, y, z) == block && world.getBlockMetadata(x, y, z) == facing;
    }

    /** Called on the server after {@code Block.onBlockActivated} opened a new container. */
    public static void onChestOpened(World world, int x, int y, int z) {
        final Block block = world.getBlock(x, y, z);
        final int facing;
        int ox = x;
        int oz = z;

        // Vanilla chests (and blocks extending them) skip the tile entity lookup.
        final TileEntity te = block instanceof BlockChest ? null : world.getTileEntity(x, y, z);
        if (te instanceof ChestLaunchSource) {
            // Mods whose facing is not vanilla metadata (BetterStorage, Iron Chests).
            final ChestLaunchSource source = (ChestLaunchSource) te;
            facing = source.riftflux$getLaunchFacing();
            final TileEntity partner = source.riftflux$getLaunchPartner();
            if (partner != null && partner.yCoord == y) {
                ox = partner.xCoord;
                oz = partner.zCoord;
            }
        } else if (block instanceof BlockEnderChest || te instanceof TileEntityEnderChest) {
            // Ender chests never pair.
            facing = world.getBlockMetadata(x, y, z);
        } else if (block instanceof BlockChest || te instanceof TileEntityChest || isNamedChest(block)) {
            facing = world.getBlockMetadata(x, y, z);
            // A double chest is the same block with the same front beside it, along the lid's long
            // side (vanilla's layout). Checking the facing keeps unrelated neighbouring chests apart.
            if (facing == 2 || facing == 3) {
                if (isHalf(world, x - 1, y, z, block, facing)) ox = x - 1;
                else if (isHalf(world, x + 1, y, z, block, facing)) ox = x + 1;
            } else if (facing == 4 || facing == 5) {
                if (isHalf(world, x, y, z - 1, block, facing)) oz = z - 1;
                else if (isHalf(world, x, y, z + 1, block, facing)) oz = z + 1;
            }
        } else {
            return;
        }

        double dx = 0D;
        double dz = 0D;
        switch (facing) {
            case 2: dz = 1D; break;   // front faces -Z: thrown toward +Z
            case 3: dz = -1D; break;
            case 4: dx = 1D; break;
            case 5: dx = -1D; break;
            default: return;
        }

        final int minX = Math.min(x, ox);
        final int maxX = Math.max(x, ox);
        final int minZ = Math.min(z, oz);
        final int maxZ = Math.max(z, oz);
        final AxisAlignedBB lid = AxisAlignedBB.getBoundingBox(minX, y + 0.5D, minZ, maxX + 1, y + 1.5D, maxZ + 1);
        @SuppressWarnings("unchecked")
        final List<Entity> entities = world.getEntitiesWithinAABB(Entity.class, lid);
        if (entities.isEmpty()) return;

        final ChestLaunchProfile profile = ChestLaunchProfile.current();
        final EntityTracker tracker = ((WorldServer) world).getEntityTracker();
        for (int i = 0, n = entities.size(); i < n; i++) {
            final Entity e = entities.get(i);
            // Only items, mobs and players have matched launch physics; arrows, frames, carts and
            // other entities are never touched. Riders travel with their mount.
            final boolean item = e instanceof EntityItem;
            if (!item && !(e instanceof EntityLivingBase)) continue;
            if (e.isDead || e.ridingEntity != null) continue;
            final int bx = MathHelper.floor_double(e.posX);
            final int bz = MathHelper.floor_double(e.posZ);
            if (bx < minX || bx > maxX || bz < minZ || bz > maxZ) continue;
            if (MathHelper.floor_double(e.boundingBox.minY - 1.0E-3D) != y) continue;

            final double h;
            final double u;
            if (item) {
                h = profile.itemHorizontal;
                u = profile.itemUpward;
            } else if (!e.onGround) {
                h = profile.livingAirHorizontal;
                u = profile.livingAirUpward;
                e.isAirBorne = true;
            } else {
                h = profile.livingGroundHorizontal;
                u = profile.livingGroundUpward;
                e.isAirBorne = true;
            }
            // Replace rather than add, so walking or settling motion does not change the throw.
            e.motionX = dx * h;
            e.motionY = u;
            e.motionZ = dz * h;
            // Send the launch velocity now, to watchers and to a launched player, instead of flagging
            // velocityChanged. The tracker only sends after the server has already moved the entity
            // once: a player's next movement packet runs a grounded server tick (ground friction twice
            // with the client's own tick), and clients start items from the lid with the decayed
            // second-tick velocity, so both landed short of the server's throw.
            tracker.func_151248_b(e, new S12PacketEntityVelocity(e));        }
    }
}
