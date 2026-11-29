package com.voidsrift.riftflux.fishing.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.client.ScaledResolutionCache;
import com.voidsrift.riftflux.compat.BackhandCompat;
import com.voidsrift.riftflux.dualhotbar.RenderHandler;
import com.voidsrift.riftflux.fishing.FishingRodCompatibility;
import com.voidsrift.riftflux.fishing.FishingCatch;
import com.voidsrift.riftflux.fishing.FishingCatalog;
import com.voidsrift.riftflux.fishing.FishingLootPools;
import com.voidsrift.riftflux.fishing.FishingSpot;
import com.voidsrift.riftflux.mist.MistRenderer;
import com.voidsrift.riftflux.fishing.ItemToontownFish;
import com.voidsrift.riftflux.net.MsgFishingCast;
import com.voidsrift.riftflux.net.MsgFishingPull;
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
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.world.WorldEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;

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
    private boolean castingPull;
    private Item castingRodItem;
    private boolean castingOffhand;
    private int castChargeTicks;
    private int castBarTop = Integer.MIN_VALUE;
    private int castBarResolutionWidth = -1;
    private int castBarResolutionHeight = -1;
    private int catchOverlayTicks;
    private ItemStack[] catchStacks = new ItemStack[0];
    private String catchMessage;
    private String catchMessageFontText;
    private int catchMessageWidth = -1;
    private int catchMessageColor = 0xFFFFE36E;
    private Item localHookRodItem;
    private boolean localHookOffhand;
    private boolean localRetractRequested;
    /**
     * Set when a use press retracts hooks. The use key is usually still held
     * when the server's empty-hook state arrives, and both the held-key tick
     * fallback and vanilla's repeating right-click would otherwise start a new
     * charge that casts at minimum strength on release.
     */
    private boolean awaitUseRelease;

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
        return beginCharge(null);
    }

    /** Starts from the interaction's exact stack so Backhand cannot select another rod. */
    public static boolean beginCharge(ItemStack preferredRod) {
        EntityPlayer player = INSTANCE.minecraft.thePlayer;
        ItemStack rod = FishingRodCompatibility.isSupported(preferredRod)
                ? preferredRod
                : getFishingRod(player);
        boolean activeHooks = hasActiveHooks(player, rod);
        if (player == null || player.worldObj == null || rod == null
                || !FishingRodCompatibility.isSupported(rod)
                || activeHooks && !hasAttachedHook(player)) {
            if (activeHooks && player != null) {
                // The caller retracts these unattached hooks for this press.
                INSTANCE.awaitUseRelease = true;
            }
            return false;
        }
        if (INSTANCE.awaitUseRelease) {
            // Consume the held press so a vanilla rod cannot run its native
            // cast either; a fresh press is required to cast again.
            return true;
        }
        if (INSTANCE.casting) {
            return true;
        }
        INSTANCE.casting = true;
        INSTANCE.castingPull = activeHooks;
        INSTANCE.castingRodItem = rod.getItem();
        INSTANCE.castingOffhand = BackhandCompat.isOffhandStack(player, rod);
        INSTANCE.castChargeTicks = 0;
        return true;
    }

    public static void applyServerState(
            int ownerEntityId,
            boolean active,
            long seed,
            int searchRadius,
            int activeHookCount,
            boolean attachedHook,
            String hookTexture,
            FishingSpot[] spots
    ) {
        ClientFishingSession session = INSTANCE.fishingSessions.get(ownerEntityId);
        if (session == null) {
            session = new ClientFishingSession();
            INSTANCE.fishingSessions.put(ownerEntityId, session);
        }
        session.ticksSinceUpdate = 0;
        session.searchRadius = Math.max(1, searchRadius);
        session.activeHookCount = Math.max(0, activeHookCount);
        session.attachedHook = attachedHook;
        session.attachedHookStateKnown = true;
        session.hookTexture = hookTexture == null ? "" : hookTexture.trim();
        session.hookTextureLocation = session.hookTexture.isEmpty()
                ? null
                : new ResourceLocation(session.hookTexture);
        EntityPlayer localPlayer = INSTANCE.minecraft.thePlayer;
        if (localPlayer != null && ownerEntityId == localPlayer.getEntityId()) {
            if (!active || session.activeHookCount <= 0) {
                INSTANCE.localHookRodItem = null;
                INSTANCE.localHookOffhand = false;
                INSTANCE.localRetractRequested = false;
            } else if (INSTANCE.localHookRodItem == null) {
                ItemStack localRod = getFishingRod(localPlayer);
                if (FishingRodCompatibility.isSupported(localRod)) {
                    INSTANCE.localHookRodItem = localRod.getItem();
                    INSTANCE.localHookOffhand = BackhandCompat.isOffhandStack(localPlayer, localRod);
                }
            }
        }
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

    public static void applyServerRodProfile(
            int itemId,
            boolean supported,
            boolean requireJellybeans,
            int jellybeanCost,
            float minimumRange,
            float maximumRange,
            int chargeTicks,
            int searchRadius,
            int shadowCount,
            String lootPoolId,
            int maximumHooks,
            float multiHookChargeThreshold,
            int multiHookJellybeanCost,
            float secondaryHookRangeReductionPercent,
            String hookTexture
    ) {
        FishingRodCompatibility.applyServerProfile(
                itemId,
                supported,
                requireJellybeans,
                jellybeanCost,
                minimumRange,
                maximumRange,
                chargeTicks,
                searchRadius,
                shadowCount,
                lootPoolId,
                maximumHooks,
                multiHookChargeThreshold,
                multiHookJellybeanCost,
                secondaryHookRangeReductionPercent,
                hookTexture
        );
    }

    public static boolean hasActiveHooks(EntityPlayer player) {
        return hasActiveHooks(player, null);
    }

    /** Ignores an orphaned native Jellybean bobber while its server state is absent. */
    public static boolean hasActiveHooks(EntityPlayer player, ItemStack selectedRod) {
        if (player == null) {
            return false;
        }
        ClientFishingSession session = INSTANCE.fishingSessions.get(player.getEntityId());
        if (session != null) {
            // Server state is authoritative for RiftFlux hooks.  Do not let a
            // stale player.fishEntity reference from an earlier native cast
            // block Jellybean Lace's next charge or trigger a random retract.
            return session.activeHookCount > 0;
        }
        if (player.fishEntity != null && !player.fishEntity.isDead
                && selectedRod != null
                && selectedRod.getItem() instanceof com.voidsrift.riftflux.fishing.ItemJellybeanLace) {
            return false;
        }
        return player.fishEntity != null && !player.fishEntity.isDead;
    }

    /** Finds any live hook attached to an entity, including secondary hooks. */
    public static boolean hasAttachedHook(EntityPlayer player) {
        if (player == null || INSTANCE.minecraft.theWorld == null) {
            return false;
        }

        // The shared attachment flag is sent periodically, so it can still be
        // false for a few ticks after the client bobber has latched onto a mob.
        // Check the live hook entities first; otherwise the interaction path
        // mistakes a newly attached hook for a plain cast and retracts it.
        if (ClientFishingHooks.isAttached(player.fishEntity, player)) {
            return true;
        }
        if (((ClientFishingHooks) INSTANCE.minecraft.theWorld).riftflux$hasAttachedFishingHook(player)) {
            return true;
        }

        ClientFishingSession session = INSTANCE.fishingSessions.get(player.getEntityId());
        if (session != null && session.attachedHookStateKnown) {
            return session.attachedHook;
        }
        return false;
    }

    /** Resolves server-synced hook texture for any visible rod owner. */
    public static ResourceLocation getHookTexture(EntityFishHook hook) {
        if (hook == null || hook.field_146042_b == null) {
            return null;
        }

        EntityPlayer owner = hook.field_146042_b;
        ClientFishingSession session = INSTANCE.fishingSessions.get(owner.getEntityId());
        if (session != null && session.hookTextureLocation != null) {
            return session.hookTextureLocation;
        }

        // The spawn packet can render one frame before the server's fishing
        // state packet arrives.  Resolve the configured texture from the
        // owner's currently equipped supported rod for that short window.
        // Once state exists, the server-sent session texture above remains
        // authoritative across hand swaps.
        ItemStack ownerRod = getFishingRod(owner);
        FishingRodCompatibility.RodProfile profile =
                FishingRodCompatibility.getProfile(ownerRod);
        if (profile != null && profile.getHookTextureLocation() != null) {
            return profile.getHookTextureLocation();
        }

        // Untracked hooks intentionally use the renderer's vanilla default.
        return null;
    }

    public static void showCatch(ItemStack caughtStack) {
        showCatch(caughtStack == null ? null : new ItemStack[]{caughtStack});
    }

    public static void showCatch(ItemStack[] caughtStacks) {
        showCatch(caughtStacks, null, null);
    }

    /** Items show as icons and names; caught entities add their translated names to the message. */
    public static void showCatch(ItemStack[] caughtStacks, String[] entityNames, int[] entityCounts) {
        if (caughtStacks == null) {
            caughtStacks = new ItemStack[0];
        }
        int entityCount = entityNames == null || entityCounts == null
                ? 0 : Math.min(entityNames.length, entityCounts.length);
        int validCount = 0;
        for (ItemStack stack : caughtStacks) {
            if (stack != null && stack.getItem() != null) {
                validCount++;
            }
        }
        if (validCount == 0 && entityCount == 0) {
            return;
        }

        INSTANCE.catchStacks = new ItemStack[validCount];
        String[] names = new String[validCount + entityCount];
        for (int index = 0; index < entityCount; index++) {
            names[validCount + index] = formatCount(entityCounts[index], getEntityDisplayName(entityNames[index]));
        }
        int outputIndex = 0;
        for (ItemStack stack : caughtStacks) {
            if (stack == null || stack.getItem() == null) {
                continue;
            }
            ItemStack copy = stack.copy();
            INSTANCE.catchStacks[outputIndex] = copy;
            names[outputIndex] = formatCount(copy.stackSize, getCatchDisplayName(copy));
            outputIndex++;
        }
        INSTANCE.catchMessage = buildCatchMessage(names);
        INSTANCE.catchMessageFontText = null;
        INSTANCE.catchMessageWidth = -1;
        INSTANCE.catchMessageColor = 0xFFFFE36E;
        INSTANCE.catchOverlayTicks = 80;
    }

    public static void showNotice(String translationKey) {
        String message = StatCollector.translateToLocal(translationKey == null ? "" : translationKey);
        if (message == null || message.length() == 0) {
            return;
        }
        INSTANCE.catchStacks = new ItemStack[0];
        INSTANCE.catchMessage = message;
        INSTANCE.catchMessageFontText = null;
        INSTANCE.catchMessageWidth = -1;
        INSTANCE.catchMessageColor = 0xFFFF5555;
        INSTANCE.catchOverlayTicks = 80;
    }

    /** Uses the entity's own lang entry, as its nameplate would; falls back to the registry name. */
    private static String getEntityDisplayName(String entityName) {
        String key = "entity." + entityName + ".name";
        String translated = StatCollector.translateToLocal(key);
        return translated == null || translated.equals(key) ? entityName : translated;
    }

    /** Common/white loot inherits the notification color instead of forcing white text. */
    private static String getCatchDisplayName(ItemStack stack) {
        String name = stack.getDisplayName();
        if (!isWhiteTier(stack)) {
            return name;
        }
        return EnumChatFormatting.getTextWithoutFormattingCodes(name);
    }

    private static boolean isWhiteTier(ItemStack stack) {
        if (stack.getItem() instanceof ItemToontownFish) {
            FishingCatch fish = FishingCatalog.get(stack.getItemDamage());
            return FishingCatalog.getRarityColor(fish) == EnumChatFormatting.WHITE;
        }
        EnumRarity rarity = stack.getItem().getRarity(stack);
        return rarity == null || rarity.rarityColor == EnumChatFormatting.WHITE;
    }

    /** "3x Zombie" style quantity; a single item or mob shows its name alone. */
    private static String formatCount(int count, String name) {
        return count > 1
                ? StatCollector.translateToLocalFormatted("fishing.catch.count", count, name)
                : name;
    }

    /**
     * Joins names through lang patterns rather than English separators:
     * "A, B" for every inner join and "A and B" for the final one, then the
     * whole list goes into the "Caught %s!" message.
     */
    private static String buildCatchMessage(String[] names) {
        String list = names[0];
        for (int index = 1; index < names.length; index++) {
            String key = index == names.length - 1 ? "fishing.catch.list_last" : "fishing.catch.list_next";
            list = StatCollector.translateToLocalFormatted(key, list, names[index]);
        }
        return StatCollector.translateToLocalFormatted("fishing.catch.message", list);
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
        this.updateLocalHookEquipment(player);
        boolean activeHooks = hasActiveHooks(player);
        if (this.awaitUseRelease && !this.minecraft.gameSettings.keyBindUseItem.getIsKeyPressed()) {
            this.awaitUseRelease = false;
        }
        if (!this.casting && !this.awaitUseRelease && this.minecraft.currentScreen == null
                && isFishingRod(player)
                // Key state first: the attached-hook check can scan every loaded entity.
                && this.minecraft.gameSettings.keyBindUseItem.getIsKeyPressed()
                && (!activeHooks || hasAttachedHook(player))) {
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
                FishingRodCompatibility.RodProfile profile =
                        FishingRodCompatibility.getProfile(getCastingRod(player));
                int oneWayTicks = profile == null
                        ? ModConfig.fishingCastChargeTicks
                        : profile.getChargeTicks();
                int cycleTicks = Math.max(1, oneWayTicks) * 2;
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
        boolean fishing = this.casting || hasActiveHooks(player);
        if (!fishing) {
            return;
        }

        this.cancelCharge();
        // This is only an input report. The dedicated/integrated server decides whether
        // the fishing config permits retraction; never trust the client config here.
        if (RFNetwork.CH != null) {
            RFNetwork.CH.sendToServer(new MsgFishingRetract(true));
        }
    }

    /**
     * Network-spawned hooks receive their position through EntityFishHook's
     * client constructor, which only calls setPosition. Seed the normal
     * interpolation history at the entity boundary so every renderer starts
     * from the actual launch position, just like a locally created entity.
     */
    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event == null || event.world == null || !event.world.isRemote
                || !(event.entity instanceof EntityFishHook)) {
            return;
        }
        EntityFishHook hook = (EntityFishHook) event.entity;
        hook.prevPosX = hook.posX;
        hook.prevPosY = hook.posY;
        hook.prevPosZ = hook.posZ;
        hook.lastTickPosX = hook.posX;
        hook.lastTickPosY = hook.posY;
        hook.lastTickPosZ = hook.posZ;
        hook.prevRotationYaw = hook.rotationYaw;
        hook.prevRotationPitch = hook.rotationPitch;
    }

    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        if (event == null || event.itemStack == null) {
            return;
        }
        FishingRodCompatibility.RodProfile profile =
                FishingRodCompatibility.getProfile(event.itemStack);
        if (profile != null) {
            if (FishingRodCompatibility.isJellybeanRequirementEnabled()) {
                event.toolTip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.sjellybeans_required_s", EnumChatFormatting.AQUA, profile.getJellybeanCost()));
            }
            String poolId = profile.getLootPoolId();
            String poolKey = FishingLootPools.getPoolDisplayKey(poolId);
            String poolName = StatCollector.translateToLocal(poolKey);
            if (poolName == null || poolName.equals(poolKey)) {
                poolName = formatPoolName(poolId);
            }
            event.toolTip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.sfishing_pool_s", EnumChatFormatting.AQUA, poolName));
            if (profile.getMaximumHooks() > 1) {
                String special = net.minecraft.util.StatCollector.translateToLocalFormatted("tooltip.riftflux.fishing.special_lures",
                        profile.getMaximumHooks(), Math.round(profile.getMultiHookChargeThreshold() * 100.0F));
                if (FishingRodCompatibility.isJellybeanRequirementEnabled()) {
                    int multiHookCost = profile.getMultiHookJellybeanCost();
                    special += net.minecraft.util.StatCollector.translateToLocalFormatted(
                            multiHookCost == 1 ? "tooltip.riftflux.fishing.jellybean_cost_one" : "tooltip.riftflux.fishing.jellybean_cost",
                            multiHookCost);
                }
                event.toolTip.add(
                        EnumChatFormatting.AQUA + special
                );
            }
        }
    }

    private static String formatPoolName(String poolId) {
        if (poolId == null || poolId.length() == 0) {
            return net.minecraft.util.StatCollector.translateToLocal("tooltip.riftflux.fishing.standard_pool");
        }
        StringBuilder result = new StringBuilder(poolId.length() + 9);
        boolean capitalize = true;
        for (int index = 0; index < poolId.length(); index++) {
            char character = poolId.charAt(index);
            if (character == '_' || character == '-' || character == '.') {
                result.append(' ');
                capitalize = true;
            } else {
                result.append(capitalize ? Character.toUpperCase(character) : character);
                capitalize = false;
            }
        }
        return StatCollector.translateToLocalFormatted("fishing.pool.unnamed", result.toString());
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
                | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LINE_BIT | GL11.GL_FOG_BIT);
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
                        this.renderSpot(
                                clientSpot.spot,
                                worldTime,
                                clientSpot.visibility,
                                event.partialTicks,
                                cameraX,
                                cameraY,
                                cameraZ
                        );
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
        if (this.catchOverlayTicks > 0 && this.catchMessage != null) {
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
                    this.catchMessageColor
            );

            int columns = Math.min(8, this.catchStacks.length);
            if (columns > 0) {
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
        }
        if (this.casting && isFishingRod(this.minecraft.thePlayer)) {
            this.renderCastBar(resolution, event.renderTickTime);
        }
    }

    @SubscribeEvent
    public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        this.clearShadows();
        FishingRodCompatibility.clearServerProfiles();
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event != null && event.world != null && event.world.isRemote) {
            this.clearShadows();
            FishingRodCompatibility.clearServerProfiles();
        }
    }

    private void renderCatchIcon(ItemStack stack, int x, int y) {
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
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
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTextureBinding);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
        }
    }

    private void renderSpot(
            FishingSpot spot,
            double worldTime,
            float visibility,
            float partialTicks,
            double cameraX,
            double cameraY,
            double cameraZ
    ) {
        double x = spot.getX(worldTime);
        double y = spot.getY(this.minecraft.theWorld, worldTime);
        double z = spot.getZ(worldTime);
        Tessellator tessellator = Tessellator.instance;

        // Each spot is its own world object. Feed its renderer-relative origin to
        // the same per-object fog path used by entities/TESRs; a single batch fog
        // coordinate made the shadow alpha vary with screen position.
        MistRenderer.applyObjectFog(partialTicks, x - cameraX, y - cameraY, z - cameraZ);
        try {
            renderShadowCircle(tessellator, x, y, z, SHADOW_RADIUS, visibility);
        } finally {
            MistRenderer.clearObjectFog();
        }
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
        this.localHookRodItem = null;
        this.localHookOffhand = false;
        this.localRetractRequested = false;
        this.awaitUseRelease = false;
        this.resetCastBarAnchor();
    }

    /** Retracts before a different held item can invoke its native hook path. */
    private void updateLocalHookEquipment(EntityPlayer player) {
        if (this.localHookRodItem == null || !hasActiveHooks(player)) {
            return;
        }

        ItemStack equipped = this.localHookOffhand
                ? BackhandCompat.getOffhandItem(player)
                : BackhandCompat.getMainhandItem(player);
        ItemStack current = player.getHeldItem();
        ItemStack otherHand = this.localHookOffhand
                ? BackhandCompat.getMainhandItem(player)
                : BackhandCompat.getOffhandItem(player);
        if (hasRodItem(equipped) || hasRodItem(current) || hasRodItem(otherHand)) {
            this.localRetractRequested = false;
            return;
        }

        this.cancelCharge();
        if (!this.localRetractRequested && RFNetwork.CH != null) {
            RFNetwork.CH.sendToServer(new MsgFishingRetract(false));
        }
        this.localRetractRequested = true;
    }

    private boolean hasRodItem(ItemStack stack) {
        return stack != null && stack.getItem() == this.localHookRodItem;
    }

    private void resetCastBarAnchor() {
        this.castBarTop = Integer.MIN_VALUE;
        this.castBarResolutionWidth = -1;
        this.castBarResolutionHeight = -1;
    }

    private void updateFishingSessions(EntityPlayer player) {
        int localEntityId = player.getEntityId();
        boolean screenOpen = this.minecraft.currentScreen != null;
        ObjectIterator<Int2ObjectMap.Entry<ClientFishingSession>> iterator =
                this.fishingSessions.int2ObjectEntrySet().fastIterator();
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
                    double radius = Math.max(1, session.searchRadius);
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
                    session.spots.int2ObjectEntrySet().fastIterator();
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
        boolean pulling = this.castingPull;
        this.cancelCharge();
        if (RFNetwork.CH != null) {
            if (pulling) {
                RFNetwork.CH.sendToServer(new MsgFishingPull(charge));
            } else {
                RFNetwork.CH.sendToServer(new MsgFishingCast(charge));
            }
        }
    }

    private void cancelCharge() {
        this.casting = false;
        this.castingPull = false;
        this.castingRodItem = null;
        this.castingOffhand = false;
        this.castChargeTicks = 0;
    }

    private float getChargeProgress() {
        return this.getChargeProgress(0.0F);
    }

    private float getChargeProgress(float partialTicks) {
        FishingRodCompatibility.RodProfile profile =
                FishingRodCompatibility.getProfile(this.minecraft.thePlayer == null
                        ? null : getCastingRod(this.minecraft.thePlayer));
        int oneWayTicks = profile == null
                ? ModConfig.fishingCastChargeTicks
                : profile.getChargeTicks();
        oneWayTicks = Math.max(1, oneWayTicks);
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
        if (this.castBarResolutionWidth != resolution.getScaledWidth()
                || this.castBarResolutionHeight != resolution.getScaledHeight()) {
            this.castBarResolutionWidth = resolution.getScaledWidth();
            this.castBarResolutionHeight = resolution.getScaledHeight();
            this.castBarTop = Integer.MIN_VALUE;
        }

        // Update anchor only while tooltip exists. Once tooltip fades, retain last
        // real tooltip position across cancel/recast cycles. No hidden-tooltip
        // recalculation can pull bar over HUD.
        boolean tooltipVisible = RenderHandler.isHeldItemTooltipVisible(this.minecraft, this.minecraft.thePlayer);
        if (tooltipVisible) {
            this.castBarTop = this.getTooltipAnchoredCastBarTop(resolution, height);
        } else if (this.castBarTop == Integer.MIN_VALUE) {
            // First cast before tooltip became visible: use exact same anchor math
            // once, then freeze it until tooltip/resolution/world changes.
            this.castBarTop = this.getTooltipAnchoredCastBarTop(resolution, height);
        }
        int top = this.castBarTop;

        Gui.drawRect(left - 1, top - 1, left + width + 1, top + height + 1, 0xB0000000);
        this.renderCastGradient(left, top, width, height);

        float charge = this.getChargeProgress(partialTicks);
        int markerX = left + Math.round(charge * (width - 1));
        Gui.drawRect(markerX, top - 1, markerX + 1, top + height + 1, 0xFF202020);

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        String label = StatCollector.translateToLocal(
                this.castingPull ? "fishing.cast_bar.pull" : "fishing.cast_bar.cast");
        int labelWidth = this.minecraft.fontRenderer.getStringWidth(label);
        this.minecraft.fontRenderer.drawStringWithShadow(
                label,
                left + (width - labelWidth) / 2,
                top - 9,
                0xFFFFFFFF
        );
    }

    private int getTooltipAnchoredCastBarTop(ScaledResolution resolution, int height) {
        int tooltipY = RenderHandler.getHeldItemTooltipTopY(this.minecraft, this.minecraft.thePlayer);
        if (tooltipY == Integer.MIN_VALUE) {
            tooltipY = resolution.getScaledHeight() - 59;
        }
        return tooltipY - CAST_BAR_TOOLTIP_GAP_PIXELS - height;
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

    private static ItemStack getFishingRod(EntityPlayer player) {
        if (player == null) {
            return null;
        }

        ItemStack current = player.getHeldItem();
        if ((BackhandCompat.isUsingOffhand(player)
                || BackhandCompat.isOffhandItemInUse(player)
                || BackhandCompat.isExecutingOffhandAction())
                && FishingRodCompatibility.isSupported(current)) {
            return current;
        }

        ItemStack mainhand = BackhandCompat.getMainhandItem(player);
        if (FishingRodCompatibility.isSupported(mainhand)) {
            return mainhand;
        }

        ItemStack offhand = BackhandCompat.getOffhandItem(player);
        if (FishingRodCompatibility.isSupported(offhand)) {
            return offhand;
        }

        return FishingRodCompatibility.isSupported(current) ? current : null;
    }

    private static ItemStack getCastingRod(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        if (!INSTANCE.casting || INSTANCE.castingRodItem == null) {
            return getFishingRod(player);
        }

        ItemStack selected = INSTANCE.castingOffhand
                ? BackhandCompat.getOffhandItem(player)
                : BackhandCompat.getMainhandItem(player);
        if (selected != null && selected.getItem() == INSTANCE.castingRodItem) {
            return selected;
        }

        ItemStack current = player.getHeldItem();
        return current != null && current.getItem() == INSTANCE.castingRodItem ? current : null;
    }

    private static boolean isFishingRod(EntityPlayer player) {
        ItemStack rod = INSTANCE.casting ? getCastingRod(player) : getFishingRod(player);
        return FishingRodCompatibility.isSupported(rod);
    }

    private static final class ClientFishingSession {
        private final Int2ObjectOpenHashMap<ClientFishingSpot> spots =
                new Int2ObjectOpenHashMap<ClientFishingSpot>();
        private boolean active;
        private long seed;
        private int searchRadius = 1;
        private int activeHookCount;
        private boolean attachedHook;
        private boolean attachedHookStateKnown;
        private String hookTexture = "";
        private ResourceLocation hookTextureLocation;
        private int ticksSinceUpdate;
    }

    private static final class ClientFishingSpot {
        private FishingSpot spot;
        private boolean present;
        private float visibility;
    }

}
