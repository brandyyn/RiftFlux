package com.voidsrift.riftflux.leaves;

import com.voidsrift.riftflux.net.MsgSyncSolidLeaves;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.util.MagicPowderBlockHelper;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import com.voidsrift.riftflux.mixin.accessor.ChunkCacheAccessor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.ChunkWatchEvent;
import net.minecraftforge.event.world.WorldEvent;

/**
 * Magic Powder solid leaves: right-clicking leaves with Magic Powder toggles them solid, so they block players and mobs
 * like normal leaves. Registered only when the leaf module and MagicPowderSolidLeaves are enabled.
 *
 * <p>Entries are removed when a player breaks the leaf or places a block in its spot. Leaves that decay leave a stale
 * entry, which only matters if a leaf later grows in exactly that spot.
 */
public final class SolidLeaves {
    /** Server data per loaded dimension, filled on world load so collision never touches MapStorage. */
    private static final Int2ObjectOpenHashMap<SolidLeavesData> SERVER = new Int2ObjectOpenHashMap<SolidLeavesData>();
    /** The client's copy for the world it is in; replaced on client world change. */
    private static SolidLeavesData client = new SolidLeavesData("client");

    private SolidLeaves() {
    }

    static void register() {
        MinecraftForge.EVENT_BUS.register(new SolidLeaves.Events());
    }

    /** Collision check; last in passesLeaf, so it runs only for leaves an entity would otherwise pass. */
    static boolean isSolid(IBlockAccess access, int x, int y, int z) {
        World world;
        if (access instanceof World) {
            world = (World) access;
        } else if (access instanceof ChunkCache) {
            // Pathfinding reads blocks through a ChunkCache; its accessor is registered with the leaf pathfinder.
            world = ((ChunkCacheAccessor) access).riftflux$getWorldObj();
        } else {
            return false;
        }
        SolidLeavesData data = world.isRemote ? client : SERVER.get(world.provider.dimensionId);
        return data != null && !data.isEmpty() && data.contains(x, y, z);
    }

    /** Client thread only (scheduled by the proxy). */
    public static void applySync(boolean fullChunk, boolean solid, int chunkX, int chunkZ, int[] coordinates) {
        if (fullChunk) {
            client.setChunk(chunkX, chunkZ, coordinates);
        } else if (coordinates.length >= 3) {
            if (solid) client.add(coordinates[0], coordinates[1], coordinates[2]);
            else client.remove(coordinates[0], coordinates[1], coordinates[2]);
        }
    }

    private static void sendDelta(World world, int x, int y, int z, boolean solid) {
        int dimension = world.provider.dimensionId;
        RFNetwork.CH.sendToAllAround(MsgSyncSolidLeaves.delta(dimension, x, y, z, solid),
                new NetworkRegistry.TargetPoint(dimension, x + 0.5D, y + 0.5D, z + 0.5D, 512.0D));
    }

    public static final class Events {
        @SubscribeEvent
        public void onWorldLoad(WorldEvent.Load event) {
            if (event.world.isRemote) {
                client = new SolidLeavesData("client");
            } else {
                SERVER.put(event.world.provider.dimensionId, SolidLeavesData.load(event.world));
            }
        }

        @SubscribeEvent
        public void onWorldUnload(WorldEvent.Unload event) {
            if (!event.world.isRemote) SERVER.remove(event.world.provider.dimensionId);
            // The broken-leaf record holds a World reference; never keep an unloaded one alive.
            if (brokenWorld == event.world) brokenWorld = null;
        }

        @SubscribeEvent
        public void onClientChunkUnload(ChunkEvent.Unload event) {
            if (event.world.isRemote) {
                client.clearChunk(event.getChunk().xPosition, event.getChunk().zPosition);
            }
        }

        @SubscribeEvent
        public void onChunkWatch(ChunkWatchEvent.Watch event) {
            EntityPlayerMP player = event.player;
            SolidLeavesData data = SERVER.get(player.worldObj.provider.dimensionId);
            if (data == null || data.isEmpty()) return;
            int[] coordinates = data.chunkCoordinates(event.chunk.chunkXPos, event.chunk.chunkZPos);
            if (coordinates != null) {
                RFNetwork.CH.sendTo(MsgSyncSolidLeaves.chunk(player.worldObj.provider.dimensionId,
                        event.chunk.chunkXPos, event.chunk.chunkZPos, coordinates), player);
            }
        }

        @SubscribeEvent
        public void onInteract(PlayerInteractEvent event) {
            // Fires for every interaction: the held-item check rejects almost all of them before any world read.
            if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) return;
            EntityPlayer player = event.entityPlayer;
            if (!MagicPowderBlockHelper.isMagicPowder(player.getCurrentEquippedItem())) return;
            World world = event.world;
            // The client must still send the click, so only the server acts and cancels.
            if (world.isRemote) return;
            int x = event.x, y = event.y, z = event.z;
            Block block = world.getBlock(x, y, z);
            if (!block.isLeaves(world, x, y, z) || !player.canPlayerEdit(x, y, z, event.face, player.getCurrentEquippedItem())) {
                return;
            }
            SolidLeavesData data = SERVER.get(world.provider.dimensionId);
            if (data == null) return;
            boolean solid = !data.contains(x, y, z);
            if (solid) data.add(x, y, z);
            else data.remove(x, y, z);
            event.setCanceled(true);
            MagicPowderBlockHelper.consume(player);
            sendDelta(world, x, y, z, solid);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "legendgear:sprinkle", 0.2F, 1.0F);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "legendgear:transform", 1.0F,
                    0.7F + world.rand.nextFloat() * 0.5F);
        }

        @SubscribeEvent
        public void onBreak(BlockEvent.BreakEvent event) {
            if (clear(event.world, event.x, event.y, event.z)) {
                // BreakEvent fires before the shears' onBlockStartBreak; remember the spot so its drop is marked.
                brokenWorld = event.world;
                brokenX = event.x;
                brokenY = event.y;
                brokenZ = event.z;
            }
        }

        @SubscribeEvent
        public void onPlace(BlockEvent.PlaceEvent event) {
            World world = event.world;
            if (world.isRemote) return;
            if (isInfused(event.itemInHand) && event.placedBlock.isLeaves(world, event.x, event.y, event.z)) {
                SolidLeavesData data = SERVER.get(world.provider.dimensionId);
                if (data != null && data.add(event.x, event.y, event.z)) {
                    sendDelta(world, event.x, event.y, event.z, true);
                }
            } else {
                clear(world, event.x, event.y, event.z);
            }
        }

        @SubscribeEvent
        public void onTooltip(ItemTooltipEvent event) {
            if (isInfused(event.itemStack)) {
                event.toolTip.add(EnumChatFormatting.AQUA
                        + StatCollector.translateToLocal("tooltip.riftflux.jellybean_block.infused"));
            }
        }

        private static boolean clear(World world, int x, int y, int z) {
            if (world.isRemote) return false;
            SolidLeavesData data = SERVER.get(world.provider.dimensionId);
            if (data == null || data.isEmpty() || !data.remove(x, y, z)) return false;
            sendDelta(world, x, y, z, false);
            return true;
        }
    }

    /** NBT flag on a leaf item that places as a solid (Magic Powder) leaf. */
    private static final String NBT_INFUSED = "RiftFluxSolidLeaves";

    /** The last solid leaf broken this tick on the server thread, for the shears drop hook. */
    private static World brokenWorld;
    private static int brokenX, brokenY, brokenZ;

    /** True once if the shears just broke the solid leaf at this spot; clears the record either way. */
    public static boolean consumeBrokenSolid(World world, int x, int y, int z) {
        boolean match = brokenWorld == world && brokenX == x && brokenY == y && brokenZ == z;
        brokenWorld = null;
        return match;
    }

    public static void markInfused(ItemStack stack) {
        if (stack == null) return;
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        tag.setBoolean(NBT_INFUSED, true);
    }

    static boolean isInfused(ItemStack stack) {
        return stack != null && stack.hasTagCompound() && stack.getTagCompound().getBoolean(NBT_INFUSED);
    }
}
