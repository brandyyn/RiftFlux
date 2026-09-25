package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.util.TorchRenderRules;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@SideOnly(Side.CLIENT)
public final class TorchBillboardRenderer {
    private static final int HORIZONTAL_SCAN_RADIUS = 48;
    private static final int VERTICAL_SCAN_RADIUS = 24;
    private static final int RESCAN_INTERVAL_TICKS = 10;
    private static final int RESCAN_BLOCK_DELTA = 8;
    private static final int SCAN_X_COLUMNS_PER_TICK = 4;
    private static final int COORD_BITS = 26;
    private static final int COORD_MASK = (1 << COORD_BITS) - 1;
    private static final TorchBillboardRenderer INSTANCE = new TorchBillboardRenderer();

    private static boolean bootstrapped;

    private long[] torches = new long[0];
    private int torchCount;
    private long[] pendingTorches = new long[0];
    private int pendingTorchCount;
    private boolean scanActive;
    private int scanNextX;
    private int scanMaxX;
    private int scanCenterZ;
    private int scanMinY;
    private int scanMaxY;
    private int scanChunkCheckY;
    private int lastScanWorkTick = Integer.MIN_VALUE;
    private World cachedWorld;
    private int lastScanTick = Integer.MIN_VALUE;
    private int lastScanX = Integer.MIN_VALUE;
    private int lastScanY = Integer.MIN_VALUE;
    private int lastScanZ = Integer.MIN_VALUE;

    private TorchBillboardRenderer() {
    }

    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        MinecraftForge.EVENT_BUS.register(INSTANCE);
        FMLCommonHandler.instance().bus().register(INSTANCE);
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event != null && event.world != null && event.world == this.cachedWorld) {
            this.clearCache();
        }
    }

    @SubscribeEvent
    public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        this.clearCache();
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (!ModConfig.billboardTorchRendering) {
            this.clearCache();
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        WorldClient world = minecraft == null ? null : minecraft.theWorld;
        Entity camera = minecraft == null ? null : minecraft.renderViewEntity;
        if (camera == null && minecraft != null) {
            camera = minecraft.thePlayer;
        }
        if (world == null || camera == null) {
            this.clearCache();
            return;
        }

        this.refreshCacheIfNeeded(world, camera);
        if (this.torchCount <= 0) {
            return;
        }

        double cameraX = camera.lastTickPosX + (camera.posX - camera.lastTickPosX) * (double)event.partialTicks;
        double cameraY = camera.lastTickPosY + (camera.posY - camera.lastTickPosY) * (double)event.partialTicks;
        double cameraZ = camera.lastTickPosZ + (camera.posZ - camera.lastTickPosZ) * (double)event.partialTicks;
        double cameraEyeY = cameraY + (double)camera.getEyeHeight();
        this.renderTorches(minecraft, world, cameraX, cameraY, cameraZ, cameraEyeY);
    }

    private void refreshCacheIfNeeded(WorldClient world, Entity camera) {
        int cameraX = MathHelper.floor_double(camera.posX);
        int cameraY = MathHelper.floor_double(camera.posY);
        int cameraZ = MathHelper.floor_double(camera.posZ);
        int tick = camera.ticksExisted;
        boolean worldChanged = this.cachedWorld != world;
        boolean tickExpired = tick - this.lastScanTick >= RESCAN_INTERVAL_TICKS;
        boolean movedFar = Math.abs(cameraX - this.lastScanX) >= RESCAN_BLOCK_DELTA
                || Math.abs(cameraY - this.lastScanY) >= RESCAN_BLOCK_DELTA
                || Math.abs(cameraZ - this.lastScanZ) >= RESCAN_BLOCK_DELTA;

        if (worldChanged) {
            this.clearCache();
            this.cachedWorld = world;
        }
        if (!this.scanActive && (worldChanged || tickExpired || movedFar)) {
            this.beginTorchScan(cameraX, cameraY, cameraZ, tick);
        } else if (this.scanActive && movedFar) {
            this.beginTorchScan(cameraX, cameraY, cameraZ, tick);
        }
        if (this.scanActive && this.lastScanWorkTick != tick) {
            this.lastScanWorkTick = tick;
            this.scanTorchColumns(world);
        }
    }

    private void beginTorchScan(int centerX, int centerY, int centerZ, int tick) {
        this.pendingTorchCount = 0;
        this.scanMinY = Math.max(0, centerY - VERTICAL_SCAN_RADIUS);
        this.scanMaxY = Math.min(255, centerY + VERTICAL_SCAN_RADIUS);
        if (this.scanMinY > this.scanMaxY) {
            this.scanActive = false;
            return;
        }
        this.lastScanTick = tick;
        this.lastScanX = centerX;
        this.lastScanY = centerY;
        this.lastScanZ = centerZ;
        this.scanNextX = centerX - HORIZONTAL_SCAN_RADIUS;
        this.scanMaxX = centerX + HORIZONTAL_SCAN_RADIUS;
        this.scanCenterZ = centerZ;
        this.scanChunkCheckY = Math.max(this.scanMinY, Math.min(this.scanMaxY, centerY));
        this.scanActive = true;
    }

    private void scanTorchColumns(World world) {
        int columns = 0;
        while (this.scanNextX <= this.scanMaxX && columns++ < SCAN_X_COLUMNS_PER_TICK) {
            int x = this.scanNextX++;
            for (int z = this.scanCenterZ - HORIZONTAL_SCAN_RADIUS; z <= this.scanCenterZ + HORIZONTAL_SCAN_RADIUS; z++) {
                if (!world.blockExists(x, this.scanChunkCheckY, z)) {
                    continue;
                }
                for (int y = this.scanMinY; y <= this.scanMaxY; y++) {
                    Block block = world.getBlock(x, y, z);
                    if (!TorchRenderRules.isTorchRenderType(block)
                            || !this.shouldRenderBillboard(block, world.getBlockMetadata(x, y, z))) {
                        continue;
                    }
                    this.addPendingTorch(x, y, z);
                }
            }
        }
        if (this.scanNextX > this.scanMaxX) {
            long[] reusable = this.torches;
            this.torches = this.pendingTorches;
            this.torchCount = this.pendingTorchCount;
            this.pendingTorches = reusable;
            this.pendingTorchCount = 0;
            this.scanActive = false;
            this.lastScanTick = this.lastScanWorkTick;
        }
    }

    private boolean shouldRenderBillboard(Block block, int meta) {
        if (!TorchRenderRules.isTorchRenderType(block)) {
            return false;
        }
        boolean useModernTorchModel = ModConfig.modernTorchRendering
                && TorchRenderRules.isModernTorchRenderingEligible(block, meta);
        return TorchRenderRules.shouldUseBillboardTorchRendering(block, meta, useModernTorchModel);
    }

    private void renderTorches(Minecraft minecraft, World world, double cameraX, double cameraY, double cameraZ, double cameraEyeY) {
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(-cameraX, -cameraY, -cameraZ);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_BLEND);

            minecraft.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            for (int i = 0; i < this.torchCount; i++) {
                this.renderTorch(tessellator, world, this.torches[i], cameraX, cameraEyeY, cameraZ);
            }
            tessellator.draw();
        } finally {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    private void renderTorch(Tessellator tessellator, World world, long packedPos, double cameraX, double cameraY, double cameraZ) {
        int x = unpackX(packedPos);
        int y = unpackY(packedPos);
        int z = unpackZ(packedPos);
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        if (!this.shouldRenderBillboard(block, meta)) {
            return;
        }

        IIcon icon = block.getIcon(0, meta);
        if (icon == null) {
            return;
        }

        double xTilt = this.getXTilt(meta);
        double zTilt = this.getZTilt(meta);
        boolean wallMounted = this.isWallMounted(meta);
        double centerX = x + 0.5D;
        double centerZ = z + 0.5D;
        double originX = wallMounted ? centerX + xTilt * 0.25D : centerX;
        double originZ = wallMounted ? centerZ + zTilt * 0.25D : centerZ;
        double bottomX = originX + xTilt;
        double bottomY = y + (wallMounted ? 0.2D : 0.0D);
        double bottomZ = originZ + zTilt;
        double topX = originX;
        double topY = y + (wallMounted ? 1.2D : 1.0D);
        double topZ = originZ;
        double billboardCenterX = (bottomX + topX) * 0.5D;
        double billboardCenterY = (bottomY + topY) * 0.5D;
        double billboardCenterZ = (bottomZ + topZ) * 0.5D;
        double halfWidth = 0.5D;
        double axisX = topX - bottomX;
        double axisY = topY - bottomY;
        double axisZ = topZ - bottomZ;
        double toCameraX = cameraX - billboardCenterX;
        double toCameraY = cameraY - billboardCenterY;
        double toCameraZ = cameraZ - billboardCenterZ;
        double sideX = axisY * toCameraZ - axisZ * toCameraY;
        double sideY = axisZ * toCameraX - axisX * toCameraZ;
        double sideZ = axisX * toCameraY - axisY * toCameraX;
        double length = Math.sqrt(sideX * sideX + sideY * sideY + sideZ * sideZ);
        if (length > 1.0E-6D) {
            sideX = sideX / length * halfWidth;
            sideY = sideY / length * halfWidth;
            sideZ = sideZ / length * halfWidth;
        } else {
            double horizontalLength = Math.sqrt(toCameraX * toCameraX + toCameraZ * toCameraZ);
            if (horizontalLength > 1.0E-6D) {
                sideX = -toCameraZ / horizontalLength * halfWidth;
                sideY = 0.0D;
                sideZ = toCameraX / horizontalLength * halfWidth;
            } else {
                sideX = halfWidth;
                sideY = 0.0D;
                sideZ = 0.0D;
            }
        }

        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        this.addDoubleSidedQuad(
                tessellator,
                topX - sideX, topY - sideY, topZ - sideZ, icon.getMinU(), icon.getMinV(),
                bottomX - sideX, bottomY - sideY, bottomZ - sideZ, icon.getMinU(), icon.getMaxV(),
                bottomX + sideX, bottomY + sideY, bottomZ + sideZ, icon.getMaxU(), icon.getMaxV(),
                topX + sideX, topY + sideY, topZ + sideZ, icon.getMaxU(), icon.getMinV()
        );
    }

    private double getXTilt(int meta) {
        switch (meta & 7) {
            case 1:
                return -0.4D;
            case 2:
                return 0.4D;
            default:
                return 0.0D;
        }
    }

    private boolean isWallMounted(int meta) {
        int side = meta & 7;
        return side >= 1 && side <= 4;
    }

    private double getZTilt(int meta) {
        switch (meta & 7) {
            case 3:
                return -0.4D;
            case 4:
                return 0.4D;
            default:
                return 0.0D;
        }
    }

    private void addDoubleSidedQuad(
            Tessellator tessellator,
            double x1, double y1, double z1, double u1, double v1,
            double x2, double y2, double z2, double u2, double v2,
            double x3, double y3, double z3, double u3, double v3,
            double x4, double y4, double z4, double u4, double v4) {
        tessellator.addVertexWithUV(x1, y1, z1, u1, v1);
        tessellator.addVertexWithUV(x2, y2, z2, u2, v2);
        tessellator.addVertexWithUV(x3, y3, z3, u3, v3);
        tessellator.addVertexWithUV(x4, y4, z4, u4, v4);
        tessellator.addVertexWithUV(x4, y4, z4, u4, v4);
        tessellator.addVertexWithUV(x3, y3, z3, u3, v3);
        tessellator.addVertexWithUV(x2, y2, z2, u2, v2);
        tessellator.addVertexWithUV(x1, y1, z1, u1, v1);
    }

    private void clearCache() {
        this.cachedWorld = null;
        this.torches = new long[0];
        this.torchCount = 0;
        this.pendingTorches = new long[0];
        this.pendingTorchCount = 0;
        this.scanActive = false;
        this.lastScanWorkTick = Integer.MIN_VALUE;
        this.lastScanTick = Integer.MIN_VALUE;
        this.lastScanX = Integer.MIN_VALUE;
        this.lastScanY = Integer.MIN_VALUE;
        this.lastScanZ = Integer.MIN_VALUE;
    }

    private void addPendingTorch(int x, int y, int z) {
        if (this.pendingTorchCount >= this.pendingTorches.length) {
            int newSize = this.pendingTorches.length == 0 ? 64 : this.pendingTorches.length << 1;
            long[] grown = new long[newSize];
            System.arraycopy(this.pendingTorches, 0, grown, 0, this.pendingTorchCount);
            this.pendingTorches = grown;
        }
        this.pendingTorches[this.pendingTorchCount++] = packPos(x, y, z);
    }

    private static long packPos(int x, int y, int z) {
        return ((long) (x & COORD_MASK) << 38)
                | ((long) (z & COORD_MASK) << 12)
                | (long) (y & 4095);
    }

    private static int unpackX(long packed) {
        return signExtend26((int) (packed >> 38));
    }

    private static int unpackY(long packed) {
        return (int) (packed & 4095L);
    }

    private static int unpackZ(long packed) {
        return signExtend26((int) ((packed >> 12) & COORD_MASK));
    }

    private static int signExtend26(int value) {
        int signBit = 1 << (COORD_BITS - 1);
        return (value ^ signBit) - signBit;
    }
}
