package com.voidsrift.riftflux.fishing.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.ScaledResolutionCache;
import com.voidsrift.riftflux.dualhotbar.RenderHandler;
import com.voidsrift.riftflux.fishing.FishingSpot;
import com.voidsrift.riftflux.net.MsgFishingCast;
import com.voidsrift.riftflux.net.MsgFishingRetract;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** Client-side charge input, shadow rendering, and catch presentation. */
public final class FishingClientController {
    private static final double SHADOW_PIXEL_SIZE = 1.0D / 16.0D;
    private static final double SHADOW_RADIUS = 0.43D;
    private static final double SHADOW_EDGE_RADIUS = SHADOW_RADIUS + SHADOW_PIXEL_SIZE * 1.25D;
    private static final double SHADOW_EDGE_FEATHER = SHADOW_PIXEL_SIZE * 2.0D;
    private static final float SHADOW_ALPHA = 0.14F;
    private static final float SHADOW_EDGE_ALPHA = 0.045F;
    private static final float SHADOW_EDGE_RED = 0.24F;
    private static final float SHADOW_EDGE_GREEN = 0.28F;
    private static final float SHADOW_EDGE_BLUE = 0.31F;
    private static final int CAST_BAR_TOOLTIP_GAP_PIXELS = 4;
    private static final int CAST_BAR_HIDDEN_TOOLTIP_DOWN_OFFSET = 16;
    private static final float SPOT_FADE_IN_STEP = 1.0F / 8.0F;
    private static final float SPOT_FADE_OUT_STEP = 1.0F / 16.0F;
    private static final int REMOTE_STATE_TIMEOUT_TICKS = 40;
    private static final FishingClientController INSTANCE = new FishingClientController();
    private static boolean registered;

    private final Minecraft minecraft = Minecraft.getMinecraft();
    private final RenderItem itemRenderer = RenderItem.getInstance();
    private final Int2ObjectOpenHashMap<ClientFishingSession> fishingSessions =
            new Int2ObjectOpenHashMap<ClientFishingSession>();
    private boolean casting;
    private int castChargeTicks;
    private int catchOverlayTicks;
    private ItemStack[] catchStacks = new ItemStack[0];
    private String catchMessage;
    private String catchMessageFontText;
    private int catchMessageWidth = -1;

    private FishingClientController() {
    }

    public static void bootstrap() {
        if (registered) {
            return;
        }
        registered = true;
        MinecraftForge.EVENT_BUS.register(INSTANCE);
        FMLCommonHandler.instance().bus().register(INSTANCE);
    }

    public static boolean beginCharge() {
        EntityPlayer player = INSTANCE.minecraft.thePlayer;
        if (player == null || player.worldObj == null || !isFishingRod(player)
                || (player.fishEntity != null && !player.fishEntity.isDead)) {
            return false;
        }
        if (INSTANCE.casting) {
            return true;
        }
        INSTANCE.casting = true;
        INSTANCE.castChargeTicks = 0;
        return true;
    }

    public static void applyServerState(int ownerEntityId, boolean active, long seed, FishingSpot[] spots) {
        ClientFishingSession session = INSTANCE.fishingSessions.get(ownerEntityId);
        if (session == null) {
            session = new ClientFishingSession();
            INSTANCE.fishingSessions.put(ownerEntityId, session);
        }
        session.ticksSinceUpdate = 0;
        if (active && spots != null && spots.length > 0) {
            if (session.seed != seed) {
                session.spots.clear();
                session.seed = seed;
            }
            session.active = true;
            ObjectIterator<Int2ObjectMap.Entry<ClientFishingSpot>> oldSpots =
                    session.spots.int2ObjectEntrySet().fastIterator();
            while (oldSpots.hasNext()) {
                oldSpots.next().getValue().present = false;
            }
            for (FishingSpot spot : spots) {
                if (spot == null) {
                    continue;
                }
                ClientFishingSpot clientSpot = session.spots.get(spot.id);
                if (clientSpot == null) {
                    clientSpot = new ClientFishingSpot();
                    session.spots.put(spot.id, clientSpot);
                }
                clientSpot.spot = spot;
                clientSpot.present = true;
            }
        } else {
            // Preserve each old position while its per-spot fade-out plays.
            session.active = false;
            markSpotsMissing(session);
        }
    }

    public static void showCatch(ItemStack caughtStack) {
        showCatch(caughtStack == null ? null : new ItemStack[]{caughtStack});
    }

    public static void showCatch(ItemStack[] caughtStacks) {
        if (caughtStacks == null || caughtStacks.length == 0) {
            return;
        }
        int validCount = 0;
        for (ItemStack stack : caughtStacks) {
            if (stack != null && stack.getItem() != null) {
                validCount++;
            }
        }
        if (validCount == 0) {
            return;
        }

        INSTANCE.catchStacks = new ItemStack[validCount];
        String[] names = new String[validCount];
        int outputIndex = 0;
        for (ItemStack stack : caughtStacks) {
            if (stack == null || stack.getItem() == null) {
                continue;
            }
            ItemStack copy = stack.copy();
            INSTANCE.catchStacks[outputIndex] = copy;
            String name = copy.getDisplayName();
            names[outputIndex] = copy.stackSize > 1
                    ? copy.stackSize + "x " + name
                    : name;
            outputIndex++;
        }
        INSTANCE.catchMessage = buildCatchMessage(names);
        INSTANCE.catchMessageFontText = null;
        INSTANCE.catchMessageWidth = -1;
        INSTANCE.catchOverlayTicks = 80;
    }

    private static String buildCatchMessage(String[] names) {
        if (names.length == 1) {
            return "Caught " + names[0] + "!";
        }
        StringBuilder message = new StringBuilder("Caught ");
        for (int index = 0; index < names.length; index++) {
            if (index > 0) {
                message.append(index == names.length - 1 ? " and " : ", ");
            }
            message.append(names[index]);
        }
        return message.append('!').toString();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (this.catchOverlayTicks > 0) {
            this.catchOverlayTicks--;
        }

        EntityPlayer player = this.minecraft.thePlayer;
        if (player == null || this.minecraft.theWorld == null) {
            this.clearShadows();
            return;
        }
        this.updateFishingSessions(player);
        if (!this.casting && this.minecraft.currentScreen == null
                && isFishingRod(player)
                && (player.fishEntity == null || player.fishEntity.isDead)
                && this.minecraft.gameSettings.keyBindUseItem.getIsKeyPressed()) {
            // PlayerInteractEvent can be consumed by another client interaction handler.
            // The held-use state is vanilla's authoritative input state, so recover the
            // charge start here without creating a second cast or hook.
            this.beginCharge();
        }
        if (this.casting) {
            if (!isFishingRod(player)) {
                this.cancelCharge();
            } else if (!this.minecraft.gameSettings.keyBindUseItem.getIsKeyPressed()) {
                this.finishCharge();
            } else {
                int cycleTicks = Math.max(1, ModConfig.fishingCastChargeTicks) * 2;
                this.castChargeTicks = (this.castChargeTicks + 1) % cycleTicks;
            }
        }
        // Rendering itself is gated by the held rod; keep the server-synced spots cached
        // so switching back to the rod does not require a redundant state packet.
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event == null || event.gui == null) {
            return;
        }

        EntityPlayer player = this.minecraft.thePlayer;
        boolean fishing = this.casting || (player != null
                && player.fishEntity != null && !player.fishEntity.isDead);
        if (!fishing) {
            return;
        }

        this.cancelCharge();
        // This is only an input report. The dedicated/integrated server decides whether
        // the fishing config permits retraction; never trust the client config here.
        if (RFNetwork.CH != null) {
            RFNetwork.CH.sendToServer(new MsgFishingRetract());
        }
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (this.minecraft.theWorld == null || this.fishingSessions.isEmpty()) {
            return;
        }
        EntityPlayer player = this.minecraft.thePlayer;
        if (player == null) {
            return;
        }
        Entity camera = this.minecraft.renderViewEntity;
        if (camera == null) {
            return;
        }

        double partialTicks = event.partialTicks;
        double cameraX = camera.lastTickPosX + (camera.posX - camera.lastTickPosX) * partialTicks;
        double cameraY = camera.lastTickPosY + (camera.posY - camera.lastTickPosY) * partialTicks;
        double cameraZ = camera.lastTickPosZ + (camera.posZ - camera.lastTickPosZ) * partialTicks;
        double worldTime = this.minecraft.theWorld.getTotalWorldTime() + partialTicks;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT
                | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LINE_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(-cameraX, -cameraY, -cameraZ);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);

            ObjectIterator<Int2ObjectMap.Entry<ClientFishingSession>> iterator =
                    this.fishingSessions.int2ObjectEntrySet().fastIterator();
            while (iterator.hasNext()) {
                ClientFishingSession session = iterator.next().getValue();
                if (session.spots.isEmpty()) {
                    continue;
                }
                ObjectIterator<Int2ObjectMap.Entry<ClientFishingSpot>> spots =
                        session.spots.int2ObjectEntrySet().fastIterator();
                while (spots.hasNext()) {
                    ClientFishingSpot clientSpot = spots.next().getValue();
                    if (clientSpot.visibility > 0.0F && clientSpot.spot != null) {
                        this.renderSpot(clientSpot.spot, worldTime, clientSpot.visibility);
                    }
                }
            }
        } finally {
            GL11.glLineWidth(1.0F);
            GL11.glDepthMask(true);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END || this.minecraft.currentScreen != null
                || this.minecraft.theWorld == null || this.minecraft.thePlayer == null
                || (!this.casting && this.catchOverlayTicks <= 0)) {
            return;
        }
        // Angelica's HUD cache can skip RenderGameOverlayEvent after its cache is warm.
        // RenderTickEvent.END is after both vanilla HUD and cached HUD composition, so
        // this transient fishing UI remains visible on every frame.
        this.minecraft.entityRenderer.setupOverlayRendering();
        ScaledResolution resolution = ScaledResolutionCache.get(this.minecraft);
        if (this.catchOverlayTicks > 0 && this.catchStacks.length > 0 && this.catchMessage != null) {
            int centerX = resolution.getScaledWidth() / 2;
            if (this.catchMessageFontText != this.catchMessage) {
                this.catchMessageFontText = this.catchMessage;
                this.catchMessageWidth = this.minecraft.fontRenderer.getStringWidth(this.catchMessage);
            }
            int titleWidth = this.catchMessageWidth;
            int top = resolution.getScaledHeight() / 3;
            this.minecraft.fontRenderer.drawStringWithShadow(
                    this.catchMessage,
                    centerX - titleWidth / 2,
                    top,
                    0xFFFFE36E
            );

            int columns = Math.min(8, this.catchStacks.length);
            int rows = (this.catchStacks.length + columns - 1) / columns;
            for (int row = 0; row < rows; row++) {
                int rowStart = row * columns;
                int rowCount = Math.min(columns, this.catchStacks.length - rowStart);
                int rowWidth = rowCount * 16 + (rowCount - 1) * 2;
                int rowLeft = centerX - rowWidth / 2;
                for (int column = 0; column < rowCount; column++) {
                    int index = rowStart + column;
                    this.renderCatchIcon(
                            this.catchStacks[index],
                            rowLeft + column * 18,
                            top + 12 + row * 18
                    );
                }
            }
        }
        if (this.casting && isFishingRod(this.minecraft.thePlayer)) {
            this.renderCastBar(resolution, event.renderTickTime);
        }
    }

    @SubscribeEvent
    public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        this.clearShadows();
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event != null && event.world != null && event.world.isRemote) {
            this.clearShadows();
        }
    }

    private void renderCatchIcon(ItemStack stack, int x, int y) {
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            RenderHelper.enableGUIStandardItemLighting();
            try {
                this.itemRenderer.renderItemAndEffectIntoGUI(
                        this.minecraft.fontRenderer,
                        this.minecraft.getTextureManager(),
                        stack,
                        x,
                        y
                );
            } finally {
                RenderHelper.disableStandardItemLighting();
            }
        } finally {
            GL11.glPopAttrib();
        }
    }

    private void renderSpot(FishingSpot spot, double worldTime, float visibility) {
        double x = spot.getX(worldTime);
        double y = spot.getY(this.minecraft.theWorld, worldTime);
        double z = spot.getZ(worldTime);
        Tessellator tessellator = Tessellator.instance;

        renderShadowCircle(tessellator, x, y, z, SHADOW_RADIUS, visibility);
    }

    private static void renderShadowCircle(
            Tessellator tessellator,
            double centerX,
            double centerY,
            double centerZ,
            double radius,
            float visibility
    ) {
        // Keep the silhouette on a 1/16-block pixel grid, but leave its center
        // continuous. Snapping the whole center made a moving shadow jump one
        // pixel at a time instead of gliding smoothly.
        int extent = (int) Math.ceil((radius + SHADOW_EDGE_FEATHER) / SHADOW_PIXEL_SIZE);
        double coreRadius = Math.max(0.0D, radius - SHADOW_EDGE_FEATHER);
        double coreRadiusSquared = coreRadius * coreRadius;
        double edgeRadius = Math.max(SHADOW_EDGE_RADIUS, radius + SHADOW_PIXEL_SIZE);
        double edgeRadiusSquared = edgeRadius * edgeRadius;
        tessellator.startDrawing(GL11.GL_QUADS);
        for (int cellX = -extent; cellX <= extent; cellX++) {
            for (int cellZ = -extent; cellZ <= extent; cellZ++) {
                double offsetX = cellX * SHADOW_PIXEL_SIZE;
                double offsetZ = cellZ * SHADOW_PIXEL_SIZE;
                double distanceSquared = offsetX * offsetX + offsetZ * offsetZ;
                if (distanceSquared > edgeRadiusSquared) {
                    continue;
                }
                double distance = distanceSquared <= coreRadiusSquared
                        ? 0.0D
                        : Math.sqrt(distanceSquared);
                float edgeAmount = (float) ((distance - coreRadius)
                        / (edgeRadius - coreRadius));
                edgeAmount = Math.max(0.0F, Math.min(1.0F, edgeAmount));
                // Smooth only the opacity/shade transition. The individual 1/16-block
                // cells remain crisp, giving a soft shadow without a perfect hard circle.
                float smoothEdge = edgeAmount * edgeAmount * (3.0F - 2.0F * edgeAmount);
                float fillAmount = 1.0F - smoothEdge;
                float alpha = SHADOW_EDGE_ALPHA
                        + (SHADOW_ALPHA - SHADOW_EDGE_ALPHA) * fillAmount;
                tessellator.setColorRGBA_F(
                        SHADOW_EDGE_RED * smoothEdge,
                        SHADOW_EDGE_GREEN * smoothEdge,
                        SHADOW_EDGE_BLUE * smoothEdge,
                        alpha * visibility
                );
                double minX = centerX + offsetX - SHADOW_PIXEL_SIZE * 0.5D;
                double maxX = minX + SHADOW_PIXEL_SIZE;
                double minZ = centerZ + offsetZ - SHADOW_PIXEL_SIZE * 0.5D;
                double maxZ = minZ + SHADOW_PIXEL_SIZE;
                tessellator.addVertex(minX, centerY, minZ);
                tessellator.addVertex(minX, centerY, maxZ);
                tessellator.addVertex(maxX, centerY, maxZ);
                tessellator.addVertex(maxX, centerY, minZ);
            }
        }
        tessellator.draw();
    }

    private void clearShadows() {
        this.fishingSessions.clear();
        this.cancelCharge();
    }

    private void updateFishingSessions(EntityPlayer player) {
        int localEntityId = player.getEntityId();
        boolean screenOpen = this.minecraft.currentScreen != null;
        ObjectIterator<Int2ObjectMap.Entry<ClientFishingSession>> iterator =
                this.fishingSessions.int2ObjectEntrySet().iterator();
        while (iterator.hasNext()) {
            Int2ObjectMap.Entry<ClientFishingSession> entry = iterator.next();
            ClientFishingSession session = entry.getValue();
            if (session.ticksSinceUpdate < Integer.MAX_VALUE) {
                session.ticksSinceUpdate++;
            }
            if (session.active && session.ticksSinceUpdate > REMOTE_STATE_TIMEOUT_TICKS) {
                session.active = false;
                markSpotsMissing(session);
            }

            int ownerEntityId = entry.getIntKey();
            boolean localSession = ownerEntityId == localEntityId;
            if (!localSession) {
                Entity owner = this.minecraft.theWorld.getEntityByID(ownerEntityId);
                if (owner != null && owner.worldObj == this.minecraft.theWorld) {
                    double ownerDistanceX = owner.posX - player.posX;
                    double ownerDistanceZ = owner.posZ - player.posZ;
                    double radius = Math.max(1, ModConfig.fishingSearchRadius);
                    if (ownerDistanceX * ownerDistanceX + ownerDistanceZ * ownerDistanceZ
                            > radius * radius) {
                        // The server stops tracking these spots immediately. This local
                        // cull handles the no-packet edge when the viewer leaves range.
                        session.active = false;
                        markSpotsMissing(session);
                    }
                }
            }
            ObjectIterator<Int2ObjectMap.Entry<ClientFishingSpot>> spots =
                    session.spots.int2ObjectEntrySet().iterator();
            while (spots.hasNext()) {
                ClientFishingSpot clientSpot = spots.next().getValue();
                boolean shouldShow = session.active && clientSpot.present && !screenOpen
                        && (!localSession || isFishingRod(player));
                if (shouldShow) {
                    clientSpot.visibility = Math.min(1.0F, clientSpot.visibility + SPOT_FADE_IN_STEP);
                } else {
                    clientSpot.visibility = Math.max(0.0F, clientSpot.visibility - SPOT_FADE_OUT_STEP);
                }
                if (!clientSpot.present && clientSpot.visibility <= 0.0F) {
                    // Hard-despawn the retired spot so it no longer participates in
                    // rendering or client-side session storage after its fade.
                    spots.remove();
                }
            }
            if (!session.active && session.spots.isEmpty()) {
                iterator.remove();
            }
        }
    }

    private static void markSpotsMissing(ClientFishingSession session) {
        ObjectIterator<Int2ObjectMap.Entry<ClientFishingSpot>> spots =
                session.spots.int2ObjectEntrySet().fastIterator();
        while (spots.hasNext()) {
            spots.next().getValue().present = false;
        }
    }

    private void finishCharge() {
        float charge = this.getChargeProgress();
        this.cancelCharge();
        if (RFNetwork.CH != null) {
            RFNetwork.CH.sendToServer(new MsgFishingCast(charge));
        }
    }

    private void cancelCharge() {
        this.casting = false;
        this.castChargeTicks = 0;
    }

    private float getChargeProgress() {
        return this.getChargeProgress(0.0F);
    }

    private float getChargeProgress(float partialTicks) {
        int oneWayTicks = Math.max(1, ModConfig.fishingCastChargeTicks);
        float renderPartialTicks = Math.max(0.0F, Math.min(1.0F, partialTicks));
        float phase = (this.castChargeTicks + renderPartialTicks) % (oneWayTicks * 2.0F);
        if (phase <= oneWayTicks) {
            return phase / (float) oneWayTicks;
        }
        return 1.0F - (phase - oneWayTicks) / (float) oneWayTicks;
    }

    private void renderCastBar(ScaledResolution resolution, float partialTicks) {
        int width = 96;
        int height = 5;
        int left = resolution.getScaledWidth() / 2 - width / 2;
        // GuiIngameForge and RiftFlux's dual-hotbar renderer can translate the held-item
        // tooltip above extra HUD rows. Reuse that shared layout calculation instead of
        // guessing from screen height, so this remains anchored to the visible tooltip.
        int tooltipY = RenderHandler.getHeldItemTooltipTopY(this.minecraft, this.minecraft.thePlayer);
        if (tooltipY == Integer.MIN_VALUE) {
            tooltipY = resolution.getScaledHeight() - 59;
        }
        boolean tooltipVisible = RenderHandler.isHeldItemTooltipVisible(this.minecraft, this.minecraft.thePlayer);
        int bottom = tooltipVisible
                ? tooltipY - CAST_BAR_TOOLTIP_GAP_PIXELS
                : tooltipY + CAST_BAR_HIDDEN_TOOLTIP_DOWN_OFFSET;
        int top = bottom - height;

        Gui.drawRect(left - 1, top - 1, left + width + 1, top + height + 1, 0xB0000000);
        this.renderCastGradient(left, top, width, height);

        float charge = this.getChargeProgress(partialTicks);
        int markerX = left + Math.round(charge * (width - 1));
        Gui.drawRect(markerX, top - 1, markerX + 1, top + height + 1, 0xFF202020);

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        String label = "CAST";
        int labelWidth = this.minecraft.fontRenderer.getStringWidth(label);
        this.minecraft.fontRenderer.drawStringWithShadow(
                label,
                left + (width - labelWidth) / 2,
                top - 9,
                0xFFFFFFFF
        );
    }

    private void renderCastGradient(int left, int top, int width, int height) {
        // Gui.drawRect is deliberately used for each column here. Older 1.7.10
        // renderers can retain a black tessellator color across the HUD pass,
        // which made the gradient disappear while leaving only the marker visible.
        for (int column = 0; column < width; column++) {
            float position = (column + 0.5F) / width;
            Gui.drawRect(
                    left + column,
                    top,
                    left + column + 1,
                    top + height,
                    0xFF000000 | gradientColor(position)
            );
        }
    }

    private static int gradientColor(float position) {
        if (position <= 0.5F) {
            return interpolateColor(0x4CAF50, 0xFFD740, position * 2.0F);
        }
        return interpolateColor(0xFFD740, 0xEF5350, (position - 0.5F) * 2.0F);
    }

    private static int interpolateColor(int first, int second, float amount) {
        int red = interpolateChannel(first >> 16 & 255, second >> 16 & 255, amount);
        int green = interpolateChannel(first >> 8 & 255, second >> 8 & 255, amount);
        int blue = interpolateChannel(first & 255, second & 255, amount);
        return red << 16 | green << 8 | blue;
    }

    private static int interpolateChannel(int first, int second, float amount) {
        return Math.round(first + (second - first) * amount);
    }

    private static boolean isFishingRod(EntityPlayer player) {
        return player != null && player.getHeldItem() != null
                && player.getHeldItem().getItem() == Items.fishing_rod;
    }

    private static final class ClientFishingSession {
        private final Int2ObjectOpenHashMap<ClientFishingSpot> spots =
                new Int2ObjectOpenHashMap<ClientFishingSpot>();
        private boolean active;
        private long seed;
        private int ticksSinceUpdate;
    }

    private static final class ClientFishingSpot {
        private FishingSpot spot;
        private boolean present;
        private float visibility;
    }

}
