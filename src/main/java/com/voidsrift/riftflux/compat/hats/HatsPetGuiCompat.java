package com.voidsrift.riftflux.compat.hats;

import com.voidsrift.riftflux.net.MsgPetHatSelection;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.Loader;
import hats.client.core.TickHandlerClient;
import hats.client.gui.GuiHatSelection;
import hats.common.core.CommonProxy;
import hats.common.core.HatInfo;
import hats.common.entity.EntityHat;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import net.minecraft.nbt.NBTTagCompound;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;

/** Optional Hats integration for selecting a hat on a roster pet. */
public final class HatsPetGuiCompat {
    /** Mod presence is fixed after loading; resolved once instead of a map lookup per call. */
    private static final boolean HATS_LOADED = com.voidsrift.riftflux.util.ModPresence.isLoaded("Hats");
    private static UUID targetPetUuid;
    private static EntityLivingBase targetRenderEntity;
    private static EntityHat targetHat;
    private static GuiHatSelection targetGui;
    private static GuiScreen returnScreen;
    private static GuiScreen inventoryReturnScreen;
    private static EntityHat previousTargetMapHat;
    private static int targetHatMapEntityId;
    private static boolean targetHatMapInstalled;

    /*
     * Hat sync can arrive before the corresponding mob spawn packet.  Do not
     * discard that state: keep only the latest entry per entity and apply it
     * as soon as the client has the live parent.  This also covers a pet being
     * replaced by a dimension/teleport respawn with the same entity id.
     */
    private static final Int2ObjectOpenHashMap<PendingHatSync> PENDING_SYNCS =
            new Int2ObjectOpenHashMap<PendingHatSync>();
    private static World pendingWorld;
    private static int clientTick;

    private HatsPetGuiCompat() {
    }

    public static boolean isAvailable() {
        return HATS_LOADED;
    }

    /** Called from the client tick bus only while Hats is loaded. */
    public static void tickClient() {
        if (!isAvailable()) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        World world = minecraft.theWorld;
        clientTick++;
        if (world != pendingWorld) {
            pendingWorld = world;
            PENDING_SYNCS.clear();
        }
        if (world == null) {
            return;
        }

        applyPendingSyncs(world);
        // Hats stores the parent object, not just its id. Rebind that pointer
        // after a client-side entity replacement so the hat follows the new
        // live mob instead of staying on a stale object.
        if ((clientTick & 7) == 0) {
            rebindLoadedHats(world);
        }
    }

    /** Opens the normal Hats selector, with the late mixin redirecting it to this pet. */
    public static boolean openForPet(UUID petUuid, EntityLivingBase renderEntity, EntityLivingBase sourceEntity) {
        if (!isAvailable() || petUuid == null || renderEntity == null) {
            return false;
        }
        clearInventoryReturnScreen();
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.thePlayer == null || renderEntity.worldObj == null) {
            return false;
        }

        // A live entity's cache entry also receives authoritative hat syncs.
        // Give the selector its own entity id so closing it cannot restore an
        // old hat over a sync that arrived while the selector was open.
        if (renderEntity == sourceEntity) {
            NBTTagCompound snapshot = new NBTTagCompound();
            if (!renderEntity.writeToNBTOptional(snapshot)) {
                return false;
            }
            Entity preview = EntityList.createEntityFromNBT(snapshot, renderEntity.worldObj);
            if (!(preview instanceof EntityLivingBase)) {
                return false;
            }
            renderEntity = (EntityLivingBase) preview;
        }

        // A selector can be reopened without the normal Hats screen lifecycle
        // reaching onGuiClosed. Restore any previous temporary cache binding
        // before replacing the target state.
        restoreTargetHatFromMobCache();

        EntityHat sourceHat = findExistingHat(sourceEntity, renderEntity);
        String hatName = sourceHat == null || sourceHat.hatName == null ? "" : sourceHat.hatName;
        int colourR = sourceHat == null ? 255 : sourceHat.getR();
        int colourG = sourceHat == null ? 255 : sourceHat.getG();
        int colourB = sourceHat == null ? 255 : sourceHat.getB();
        int alpha = sourceHat == null ? 255 : sourceHat.getA();

        EntityHat previewHat = new EntityHat(
                renderEntity.worldObj,
                renderEntity,
                new HatInfo(hatName, colourR, colourG, colourB, alpha)
        );
        previewHat.render = true;
        previewHat.validateHatInfo();
        targetPetUuid = petUuid;
        targetRenderEntity = renderEntity;
        targetHat = previewHat;
        targetGui = null;
        returnScreen = minecraft.currentScreen;
        minecraft.displayGuiScreen(new GuiHatSelection(minecraft.thePlayer));
        return true;
    }

    /** Called by the Hats GUI mixin after its constructor has assigned the player. */
    public static EntityHat attachGui(GuiHatSelection gui) {
        if (gui == null || targetPetUuid == null || targetHat == null) {
            return null;
        }
        targetGui = gui;
        installTargetHatInMobCache();
        return targetHat;
    }

    public static EntityHat getActiveHat() {
        return targetGui == null ? null : targetHat;
    }

    /**
     * Keeps the live Hats preview synchronized with the selector's current hat
     * and colour fields. Hats normally refreshes this through its spawned hat
     * entity; roster previews are not spawned, so refresh before each draw.
     */
    public static void refreshActiveHat(
            GuiHatSelection gui,
            EntityHat guiHat,
            int colourR,
            int colourG,
            int colourB,
            int alpha
    ) {
        if (!isTargetGui(gui) || targetRenderEntity == null || targetHat == null) {
            return;
        }
        EntityHat activeHat = targetHat;
        if (guiHat != null && guiHat != activeHat && guiHat.hatName != null) {
            activeHat.hatName = guiHat.hatName;
        }
        activeHat.parent = targetRenderEntity;
        activeHat.renderingParent = targetRenderEntity;
        activeHat.render = true;
        activeHat.setR(clampColour(colourR));
        activeHat.setG(clampColour(colourG));
        activeHat.setB(clampColour(colourB));
        activeHat.setA(clampColour(alpha));
        activeHat.validateHatInfo();
        installTargetHatInMobCache();
    }

    /**
     * Hats' renderer rejects a mob hat unless the exact EntityHat instance is
     * present in TickHandlerClient.mobHats under its parent's entity id. The
     * selector normally gets that registration from a spawned mob hat, but a
     * roster preview is intentionally not spawned. Keep the temporary preview
     * registered while the selector is open so its normal renderer can draw it.
     */
    private static void installTargetHatInMobCache() {
        if (targetHat == null || targetRenderEntity == null) {
            return;
        }
        TickHandlerClient tickHandler = CommonProxy.tickHandlerClient;
        if (tickHandler == null || tickHandler.mobHats == null) {
            return;
        }
        int entityId = targetRenderEntity.getEntityId();
        if (targetHatMapInstalled && targetHatMapEntityId == entityId
                && tickHandler.mobHats.get(Integer.valueOf(entityId)) == targetHat) {
            return;
        }
        restoreTargetHatFromMobCache();
        Integer key = Integer.valueOf(entityId);
        previousTargetMapHat = tickHandler.mobHats.put(key, targetHat);
        targetHatMapEntityId = entityId;
        targetHatMapInstalled = true;
    }

    private static void restoreTargetHatFromMobCache() {
        if (!targetHatMapInstalled) {
            return;
        }
        TickHandlerClient tickHandler = CommonProxy.tickHandlerClient;
        if (tickHandler != null && tickHandler.mobHats != null) {
            Integer key = Integer.valueOf(targetHatMapEntityId);
            if (tickHandler.mobHats.get(key) == targetHat) {
                if (previousTargetMapHat == null) {
                    tickHandler.mobHats.remove(key);
                } else {
                    tickHandler.mobHats.put(key, previousTargetMapHat);
                }
            }
        }
        previousTargetMapHat = null;
        targetHatMapEntityId = 0;
        targetHatMapInstalled = false;
    }

    public static boolean isTargetGui(GuiHatSelection gui) {
        return gui != null && gui == targetGui && targetPetUuid != null && targetHat != null;
    }

    public static void commit(GuiHatSelection gui, EntityHat hat, int colourR, int colourG, int colourB, int alpha) {
        if (!isTargetGui(gui) || hat == null) {
            return;
        }
        String hatName = hat.hatName == null ? "" : hat.hatName;
        if (RFNetwork.CH != null) {
            RFNetwork.CH.sendToServer(new MsgPetHatSelection(
                    targetPetUuid,
                    hatName,
                    clampColour(colourR),
                    clampColour(colourG),
                    clampColour(colourB),
                    clampColour(alpha)
            ));
        }
        GuiScreen nextScreen = returnScreen;
        Minecraft.getMinecraft().displayGuiScreen(nextScreen);
        clear(gui);
    }

    public static void cancel(GuiHatSelection gui) {
        if (!isTargetGui(gui)) {
            return;
        }
        GuiScreen nextScreen = returnScreen;
        Minecraft.getMinecraft().displayGuiScreen(nextScreen);
        clear(gui);
    }

    public static void clearIf(GuiHatSelection gui) {
        if (gui != null && gui == targetGui) {
            clear(gui);
        }
    }

    public static void setInventoryReturnScreen(GuiScreen screen) {
        inventoryReturnScreen = screen;
    }

    public static void clearInventoryReturnScreen() {
        inventoryReturnScreen = null;
    }

    /** Handles Escape/E before Hats closes its selector or ignores the inventory key. */
    public static boolean handleReturnKey(GuiHatSelection gui, int keyCode) {
        Minecraft minecraft = Minecraft.getMinecraft();
        boolean inventoryKey = minecraft.gameSettings != null
                && keyCode == minecraft.gameSettings.keyBindInventory.getKeyCode();
        if (keyCode != Keyboard.KEY_ESCAPE && !inventoryKey) {
            return false;
        }
        if (isTargetGui(gui)) {
            cancel(gui);
            return true;
        }
        if (inventoryReturnScreen == null) {
            return false;
        }
        GuiScreen nextScreen = inventoryReturnScreen;
        inventoryReturnScreen = null;
        minecraft.displayGuiScreen(nextScreen);
        return true;
    }

    /** Applies a server-authoritative mob-hat update to the client Hats cache. */
    public static void applyClientSync(int entityId, String hatName, int colourR, int colourG, int colourB, int alpha) {
        if (!isAvailable()) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld == null) {
            return;
        }
        if (pendingWorld != minecraft.theWorld) {
            pendingWorld = minecraft.theWorld;
            PENDING_SYNCS.clear();
        }
        Entity entity = minecraft.theWorld.getEntityByID(entityId);
        TickHandlerClient tickHandler = CommonProxy.tickHandlerClient;
        if (!(entity instanceof EntityLivingBase)
                || tickHandler == null
                || tickHandler.mobHats == null) {
            PENDING_SYNCS.put(entityId, new PendingHatSync(
                    hatName,
                    colourR,
                    colourG,
                    colourB,
                    alpha,
                    clientTick + 600
            ));
            return;
        }
        PENDING_SYNCS.remove(entityId);
        applyClientSyncNow(
                (EntityLivingBase) entity,
                entityId,
                hatName,
                colourR,
                colourG,
                colourB,
                alpha
        );
    }

    private static void applyPendingSyncs(World world) {
        if (PENDING_SYNCS.isEmpty()
                || CommonProxy.tickHandlerClient == null
                || CommonProxy.tickHandlerClient.mobHats == null) {
            return;
        }
        IntIterator iterator = PENDING_SYNCS.keySet().iterator();
        while (iterator.hasNext()) {
            int entityId = iterator.nextInt();
            PendingHatSync pending = PENDING_SYNCS.get(entityId);
            Entity entity = world.getEntityByID(entityId);
            if (entity instanceof EntityLivingBase) {
                iterator.remove();
                applyClientSyncNow(
                        (EntityLivingBase) entity,
                        entityId,
                        pending.hatName,
                        pending.colourR,
                        pending.colourG,
                        pending.colourB,
                        pending.alpha
                );
            } else if (pending.expiresAt <= clientTick) {
                iterator.remove();
            }
        }
    }

    private static void applyClientSyncNow(
            EntityLivingBase living,
            int entityId,
            String hatName,
            int colourR,
            int colourG,
            int colourB,
            int alpha
    ) {
        Minecraft minecraft = Minecraft.getMinecraft();
        TickHandlerClient tickHandler = CommonProxy.tickHandlerClient;
        if (tickHandler == null || tickHandler.mobHats == null) {
            return;
        }
        EntityHat oldHat = tickHandler.mobHats.get(Integer.valueOf(entityId));
        if (hatName == null || hatName.isEmpty()) {
            removeMappedAndWorldHats(minecraft.theWorld, tickHandler, entityId, oldHat);
            return;
        }

        HatInfo info = new HatInfo(
                hatName,
                clampColour(colourR),
                clampColour(colourG),
                clampColour(colourB),
                clampColour(alpha)
        );
        if (oldHat == null || oldHat.isDead || !belongsTo(oldHat, living)) {
            if (oldHat != null && !oldHat.isDead) {
                oldHat.setDead();
            }
            oldHat = findWorldHat(minecraft.theWorld, living);
        }
        if (oldHat == null || oldHat.isDead) {
            EntityHat newHat = new EntityHat(minecraft.theWorld, living, info);
            newHat.render = true;
            newHat.validateHatInfo();
            tickHandler.mobHats.put(Integer.valueOf(entityId), newHat);
            updateHatTransform(tickHandler, newHat, living);
            removeDuplicateWorldHats(minecraft.theWorld, newHat);
            minecraft.theWorld.spawnEntityInWorld(newHat);
            return;
        }
        oldHat.parent = living;
        oldHat.renderingParent = living;
        oldHat.hatName = hatName;
        oldHat.setR(info.colourR);
        oldHat.setG(info.colourG);
        oldHat.setB(info.colourB);
        oldHat.setA(info.alpha);
        oldHat.render = true;
        oldHat.validateHatInfo();
        tickHandler.mobHats.put(Integer.valueOf(entityId), oldHat);
        updateHatTransform(tickHandler, oldHat, living);
        removeDuplicateWorldHats(minecraft.theWorld, oldHat);
    }

    private static void rebindLoadedHats(World world) {
        TickHandlerClient tickHandler = CommonProxy.tickHandlerClient;
        if (tickHandler == null || tickHandler.mobHats == null || tickHandler.mobHats.isEmpty()) {
            return;
        }
        for (EntityHat hat : tickHandler.mobHats.values()) {
            if (hat == null || hat.parent == null) {
                continue;
            }
            Entity current = world.getEntityByID(hat.parent.getEntityId());
            if (current instanceof EntityLivingBase && current != hat.parent) {
                hat.parent = (EntityLivingBase) current;
                hat.renderingParent = (EntityLivingBase) current;
                hat.render = true;
                updateHatTransform(tickHandler, hat, (EntityLivingBase) current);
            }
            removeDuplicateWorldHats(world, hat);
        }
    }

    /** Rebinds one entity id immediately when Forge delivers its spawn event. */
    static void rebindEntity(EntityLivingBase living) {
        if (!isAvailable() || living == null) {
            return;
        }
        TickHandlerClient tickHandler = CommonProxy.tickHandlerClient;
        if (tickHandler == null || tickHandler.mobHats == null) {
            return;
        }
        EntityHat hat = tickHandler.mobHats.get(Integer.valueOf(living.getEntityId()));
        if (hat != null && !hat.isDead) {
            hat.parent = living;
            hat.renderingParent = living;
            hat.render = true;
            updateHatTransform(tickHandler, hat, living);
        }
    }

    private static boolean belongsTo(EntityHat hat, EntityLivingBase living) {
        return hat != null && hat.parent != null && living != null
                && (hat.parent == living || hat.parent.getEntityId() == living.getEntityId());
    }

    /**
     * Hats updates EntityHat positions from its render tick.  Sync packets and
     * entity replacement can arrive between render ticks, so update the
     * position immediately when rebinding; otherwise the old hat can render at
     * the pet's previous location for a frame (or until the next Hats pass).
     */
    private static void updateHatTransform(
            TickHandlerClient tickHandler,
            EntityHat hat,
            EntityLivingBase parent
    ) {
        if (tickHandler != null && hat != null && parent != null) {
            tickHandler.updateHatPosAndAngle(hat, parent);
        }
    }

    private static EntityHat findWorldHat(World world, EntityLivingBase parent) {
        if (world == null) {
            return null;
        }
        EntityHat found = null;
        for (Object object : world.loadedEntityList) {
            if (!(object instanceof EntityHat)) {
                continue;
            }
            EntityHat hat = (EntityHat) object;
            if (hat.isDead || !belongsTo(hat, parent)) {
                continue;
            }
            if (found == null) {
                found = hat;
            } else {
                hat.setDead();
            }
        }
        return found;
    }

    private static void removeDuplicateWorldHats(World world, EntityHat keep) {
        if (world == null) {
            return;
        }
        EntityLivingBase parent = keep == null ? null : keep.parent;
        if (parent == null) {
            return;
        }
        for (Object object : world.loadedEntityList) {
            if (!(object instanceof EntityHat)) {
                continue;
            }
            EntityHat hat = (EntityHat) object;
            if (hat != keep && !hat.isDead && belongsTo(hat, parent)) {
                hat.setDead();
            }
        }
    }

    private static void removeMappedAndWorldHats(
            World world,
            TickHandlerClient tickHandler,
            int entityId,
            EntityHat mappedHat
    ) {
        if (mappedHat != null) {
            mappedHat.setDead();
        }
        if (tickHandler != null && tickHandler.mobHats != null) {
            tickHandler.mobHats.remove(Integer.valueOf(entityId));
        }
        if (world == null) {
            return;
        }
        for (Object object : world.loadedEntityList) {
            if (object instanceof EntityHat) {
                EntityHat hat = (EntityHat) object;
                if (!hat.isDead && hat.parent != null && hat.parent.getEntityId() == entityId) {
                    hat.setDead();
                }
            }
        }
    }

    private static final class PendingHatSync {
        private final String hatName;
        private final int colourR;
        private final int colourG;
        private final int colourB;
        private final int alpha;
        private final int expiresAt;

        private PendingHatSync(String hatName, int colourR, int colourG, int colourB, int alpha, int expiresAt) {
            this.hatName = hatName;
            this.colourR = colourR;
            this.colourG = colourG;
            this.colourB = colourB;
            this.alpha = alpha;
            this.expiresAt = expiresAt;
        }
    }

    private static EntityHat findExistingHat(Entity sourceEntity, EntityLivingBase renderEntity) {
        TickHandlerClient tickHandler = CommonProxy.tickHandlerClient;
        if (tickHandler == null) {
            return createHatFromSnapshot(renderEntity);
        }
        if (tickHandler.mobHats != null && sourceEntity != null) {
            EntityHat sourceHat = tickHandler.mobHats.get(Integer.valueOf(sourceEntity.getEntityId()));
            if (sourceHat != null && sourceHat.hatName != null && !sourceHat.hatName.isEmpty()) {
                return sourceHat;
            }
        }
        EntityHat renderHat = tickHandler.mobHats == null
                ? null
                : tickHandler.mobHats.get(Integer.valueOf(renderEntity.getEntityId()));
        return renderHat == null || renderHat.hatName == null || renderHat.hatName.isEmpty()
                ? createHatFromSnapshot(renderEntity)
                : renderHat;
    }

    /** Builds a non-world-spawned hat for an unloaded pet portrait/screen. */
    static EntityHat createHatFromSnapshot(EntityLivingBase entity) {
        if (entity == null || entity.worldObj == null) {
            return null;
        }
        NBTTagCompound data = entity.getEntityData();
        String hatName = data.getString("Hats_hatInfo");
        if (hatName == null || hatName.isEmpty()) {
            return null;
        }
        EntityHat hat = new EntityHat(
                entity.worldObj,
                entity,
                new HatInfo(
                        hatName,
                        getSnapshotColour(data, HatsPetService.PET_HAT_COLOUR_R),
                        getSnapshotColour(data, HatsPetService.PET_HAT_COLOUR_G),
                        getSnapshotColour(data, HatsPetService.PET_HAT_COLOUR_B),
                        getSnapshotColour(data, HatsPetService.PET_HAT_ALPHA)
                )
        );
        hat.render = true;
        hat.validateHatInfo();
        return hat;
    }

    private static int getSnapshotColour(NBTTagCompound data, String key) {
        return data.hasKey(key, 3) ? clampColour(data.getInteger(key)) : 255;
    }

    private static int clampColour(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static void clear(GuiHatSelection gui) {
        if (gui == targetGui) {
            restoreTargetHatFromMobCache();
            targetGui = null;
            targetPetUuid = null;
            targetRenderEntity = null;
            targetHat = null;
            returnScreen = null;
        }
    }
}
