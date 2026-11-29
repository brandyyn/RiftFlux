package net.nmccoy.legendgear.legacy.items;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.BackhandCompat;
import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksContent;
import com.voidsrift.riftflux.vortex.item.ItemRucksack;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.container.InventoryRucksack;
import com.voidsrift.riftflux.vortex.lib.helper.ContainerHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import makamys.satchels.EntityPropertiesSatchels;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.PlayerStarstatsExtension;
import net.nmccoy.legendgear.magic.IMana;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class MagicMirror extends Item implements IMana {
    private static final String CHARGE_SOUND = "legendgear:sine";
    private static final String NBT_OUTDOORS = "outdoors";
    private static final String NBT_LAST_SKY_X = "lastSkyX";
    private static final String NBT_LAST_SKY_Y = "lastSkyY";
    private static final String NBT_LAST_SKY_Z = "lastSkyZ";
    private static final String NBT_LAST_SKY_DIMENSION = "lastSkyDimension";
    private static final String NBT_LAST_WARP = "lastwarp";
    // Kept only so old stacks can have their transient tags cleaned up when
    // they leave an active use. New use progress lives in activeManaUses.
    private static final String NBT_MANA_USE_ACTIVE = "magicMirrorManaUseActive";
    private static final String NBT_MANA_USE_TOTAL = "magicMirrorManaUseTotal";
    private static final String NBT_MANA_DRAINED = "magicMirrorManaDrained";
    private static final String NBT_MANA_LAST_DRAIN_TICK = "magicMirrorManaLastDrainTick";
    private static final float MANA_EPSILON = 0.0001F;
    /**
     * Tracks mirror stack identities last seen in any supported player inventory.
     * Weak player keys prevent disconnected players from being retained by the item.
     */
    private final Map<EntityPlayer, List<ItemStack>> trackedInventoryMirrors =
            new WeakHashMap<EntityPlayer, List<ItemStack>>();
    /** Players to scan at the next interval (see {@link #markForScan}); weak so a disconnected player is released. */
    private final java.util.Set<EntityPlayer> pendingScans =
            java.util.Collections.newSetFromMap(new WeakHashMap<EntityPlayer, Boolean>());
    /** Reused list of the players scanned this interval (scanning updates the tracked map). */
    private final List<EntityPlayer> scanScratch = new ArrayList<EntityPlayer>();
    /**
     * Mana charge is transient use state, not item state. Writing it to the
     * held stack every tick causes 1.7.10 inventory sync to replace the stack
     * object, which makes EntityPlayer clear itemInUse and restart the charge.
     */
    private final Map<EntityPlayer, ManaUseState> activeManaUses =
            new WeakHashMap<EntityPlayer, ManaUseState>();

    private static final class ManaUseState {
        private final ItemStack stack;
        private final float total;
        private float drained;
        private long lastDrainTick = Long.MIN_VALUE;

        private ManaUseState(ItemStack stack, float total) {
            this.stack = stack;
            this.total = total;
        }
    }

    @SideOnly(Side.CLIENT)
    private IIcon dimIcon;
    @SideOnly(Side.CLIENT)
    private IIcon litIcon;
    @SideOnly(Side.CLIENT)
    private IIcon activeIcon;

    public MagicMirror() {
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabTransport);
        this.setUnlocalizedName("magicMirror");
        this.setMaxDamage(Math.max(0, LegendGear.magicMirrorDurability));
        this.setFull3D();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.dimIcon = iconRegister.registerIcon("legendgear:itemMirror_dim");
        this.litIcon = iconRegister.registerIcon("legendgear:itemMirror_lit");
        this.activeIcon = iconRegister.registerIcon("legendgear:itemMirror_active");
        this.itemIcon = this.dimIcon;
    }

    @Override
    public boolean isDamageable() {
        return this.getMaxDamage() > 0;
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        CreativeTabs itemTab = this.getCreativeTab();
        return LegendGear.creativeTab == null || LegendGear.creativeTab == itemTab
                ? new CreativeTabs[]{itemTab}
                : new CreativeTabs[]{itemTab, LegendGear.creativeTab};
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.block;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 70;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return EnumChatFormatting.GOLD + super.getItemStackDisplayName(stack);
    }

    @Override
    public float getManaCost() {
        return isManaDrainEnabled() ? Math.max(0.0F, ModConfig.legendGearLegacyMagicMirrorManaCost) : 0.0F;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        boolean usableInventoryStack = this.prepareInventoryStackForUse(player, stack);
        if (LocalLooksContent.isEnabled() && player.isSneaking()) {
            if (usableInventoryStack) {
                if (world.isRemote) {
                    LocalLooksContent.openMirrorGui(player, BackhandCompat.isOffhandStack(player, stack));
                }
                return stack;
            }
            clearPositionData(stack);
            clearManaUse(player, stack);
            stopUse(world, player);
            return stack;
        }

        if (!usableInventoryStack) {
            clearPositionData(stack);
            clearManaUse(player, stack);
            rejectUse(world, player);
            return stack;
        }

        if (!LegendGear.magicMirrorAllowed) {
            clearPositionData(stack);
            clearManaUse(player, stack);
            rejectUse(world, player);
            return stack;
        }

        if (this.isNBTOutdoors(stack) || this.isOutdoors(player, world)) {
            rejectUse(world, player);
            return stack;
        }
        if (!this.hasUsablePosition(stack, world)) {
            rejectUse(world, player);
            return stack;
        }
        if (!world.provider.canRespawnHere()) {
            rejectUse(world, player);
            return stack;
        }
        if (!world.isRemote && !beginManaUse(stack, player)) {
            rejectUse(world, player);
            return stack;
        }
        if (!player.isUsingItem()) {
            if (!world.isRemote) {
                resetManaUse(player, stack);
            }
            player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
        }
        return stack;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int useRemaining) {
        clearManaUse(player, stack);
        player.clearItemInUse();
    }

    private boolean isOutdoors(EntityPlayer player, World world) {
        return world.canBlockSeeTheSky(
                (int) Math.floor(player.posX),
                (int) Math.floor(player.posY + 2.1D),
                (int) Math.floor(player.posZ)
        );
    }

    private boolean isNBTOutdoors(ItemStack item) {
        return item != null && item.hasTagCompound() && item.getTagCompound().getBoolean(NBT_OUTDOORS);
    }

    private NBTTagCompound getOrCreateTag(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        return stack.getTagCompound();
    }

    private boolean hasUsablePosition(ItemStack stack, World world) {
        if (stack == null || !stack.hasTagCompound() || world == null || world.provider == null) {
            return false;
        }
        NBTTagCompound nbt = stack.getTagCompound();
        if (!nbt.hasKey(NBT_LAST_SKY_X)
                || !nbt.hasKey(NBT_LAST_SKY_Y)
                || !nbt.hasKey(NBT_LAST_SKY_Z)
                || !nbt.hasKey(NBT_LAST_SKY_DIMENSION)) {
            return false;
        }
        return nbt.getInteger(NBT_LAST_SKY_DIMENSION) == world.provider.dimensionId;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
        if (!(entity instanceof EntityPlayer) || world.isRemote) {
            return;
        }

        EntityPlayer player = (EntityPlayer) entity;
        if (!isUsableInventoryStack(player, stack, slot)) {
            clearPositionData(stack);
            clearManaUse(player, stack);
            return;
        }

        if (!LegendGear.magicMirrorAllowed) {
            clearPositionData(stack);
            clearManaUse(player, stack);
            return;
        }

        this.updateMirrorState(player, stack, world.getTotalWorldTime());
    }

    /**
     * Contents of Satchels and the rucksack do not receive Item.onUpdate calls.
     * Use one server-level gate so the extended-inventory scan is not attached
     * to every player's tick event.
     */
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || event.side.isClient()
                || !ModConfig.legendGearLegacyMagicMirrorInventoryOnly) {
            return;
        }
        int scanIntervalTicks = Math.max(20, ModConfig.legendGearLegacyMagicMirrorInventoryScanIntervalTicks);
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null
                || server.getConfigurationManager() == null
                || server.getTickCounter() % scanIntervalTicks != 0) {
            return;
        }
        // Only players with a mirror in extended storage, or one that may have just arrived there (see
        // markForScan). This used to scan every online player, mirror or not.
        if (this.pendingScans.isEmpty() && this.trackedInventoryMirrors.isEmpty()) {
            return;
        }
        this.scanScratch.clear();
        this.scanScratch.addAll(this.pendingScans);
        for (EntityPlayer tracked : this.trackedInventoryMirrors.keySet()) {
            if (!this.pendingScans.contains(tracked)) {
                this.scanScratch.add(tracked);
            }
        }
        this.pendingScans.clear();
        for (int i = 0; i < this.scanScratch.size(); i++) {
            EntityPlayer player = this.scanScratch.get(i);
            if (!player.isDead) {
                this.scanSupportedInventories(player);
            }
        }
        this.scanScratch.clear();
    }

    /**
     * A mirror may have entered extended storage (Satchels, pouches, rucksack, Backhand offhand): those slots do not
     * tick their items, so the next interval scans this player. Items only get there through an inventory GUI or a
     * pickup, so this is called when the player closes a container, picks up a mirror, logs in or respawns.
     */
    public static void markForScan(EntityPlayer player) {
        if (player != null && !player.worldObj.isRemote && LegendGear.magicMirror instanceof MagicMirror
                && ModConfig.legendGearLegacyMagicMirrorInventoryOnly) {
            ((MagicMirror) LegendGear.magicMirror).pendingScans.add(player);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent event) {
        markForScan(event.player);
    }

    @SubscribeEvent
    public void onPlayerRespawn(cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent event) {
        markForScan(event.player);
    }

    @SubscribeEvent
    public void onItemPickup(cpw.mods.fml.common.gameevent.PlayerEvent.ItemPickupEvent event) {
        ItemStack picked = event.pickedUp == null ? null : event.pickedUp.getEntityItem();
        if (picked != null && picked.getItem() == this) {
            markForScan(event.player);
        }
    }

    private void scanSupportedInventories(EntityPlayer player) {
        long now = player.worldObj.getTotalWorldTime();
        List<ItemStack> previous = this.trackedInventoryMirrors.get(player);
        List<ItemStack> found = new ArrayList<ItemStack>();

        // Main inventory and held mirrors tick through onUpdate and are recognised by slot (isUsableInventoryStack),
        // so only storage whose items do not tick is scanned.
        this.recordSupportedMirror(BackhandCompat.getOffhandItem(player), found);

        EntityPropertiesSatchels satchels = EntityPropertiesSatchels.fromPlayer(player);
        if (satchels != null) {
            satchels.refreshEquipmentCache();
            this.scanInventory(satchels.satchel, found);
            this.scanInventory(satchels.leftPouch, found);
            this.scanInventory(satchels.rightPouch, found);
        }

        if (ModItems.rucksack != null) {
            ItemStack rucksackStack = ItemRucksack.getEquippedRucksack(player);
            if (rucksackStack != null && rucksackStack.getItem() == ModItems.rucksack) {
                InventoryRucksack rucksack = ContainerHelper.getRucksackInventory(rucksackStack);
                this.scanInventory(rucksack, found);
            }
        }

        if (!found.isEmpty()) {
            if (LegendGear.magicMirrorAllowed) {
                boolean outdoors = this.isOutdoors(player, player.worldObj);
                for (ItemStack stack : found) {
                    this.updateMirrorState(player, stack, now, outdoors);
                }
            } else {
                for (ItemStack stack : found) {
                    clearPositionData(stack);
                    clearManaUse(player, stack);
                }
            }
        }

        if (previous != null) {
            for (ItemStack stack : previous) {
                // Moved back into the main inventory or a hand: still a usable mirror, keep its position.
                if (!containsIdentity(found, stack) && !isInMainInventoryOrHands(player, stack)) {
                    clearPositionData(stack);
                    clearManaUse(player, stack);
                }
            }
        }
        if (found.isEmpty()) {
            this.trackedInventoryMirrors.remove(player);
        } else {
            this.trackedInventoryMirrors.put(player, found);
        }
    }

    /** Records a mirror found in extended storage (right-click discovery), until the next scan replaces the list. */
    private void trackInventoryMirror(EntityPlayer player, ItemStack stack) {
        List<ItemStack> tracked = this.trackedInventoryMirrors.get(player);
        if (tracked == null) {
            tracked = new ArrayList<ItemStack>();
            this.trackedInventoryMirrors.put(player, tracked);
        }
        if (!containsIdentity(tracked, stack)) {
            tracked.add(stack);
        }
    }

    private static boolean isInMainInventoryOrHands(EntityPlayer player, ItemStack stack) {
        ItemStack[] main = player.inventory.mainInventory;
        for (int i = 0; i < main.length; i++) {
            if (main[i] == stack) {
                return true;
            }
        }
        return BackhandCompat.getMainhandItem(player) == stack;
    }

    private void scanInventory(IInventory inventory, List<ItemStack> found) {
        if (inventory == null) {
            return;
        }
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            this.recordSupportedMirror(inventory.getStackInSlot(slot), found);
        }
    }

    private void recordSupportedMirror(ItemStack stack, List<ItemStack> found) {
        if (stack == null || stack.getItem() != this || containsIdentity(found, stack)) {
            return;
        }
        found.add(stack);
    }

    private static boolean containsIdentity(List<ItemStack> stacks, ItemStack target) {
        for (ItemStack stack : stacks) {
            if (stack == target) {
                return true;
            }
        }
        return false;
    }

    private void updateMirrorState(EntityPlayer player, ItemStack stack, long now) {
        this.updateMirrorState(player, stack, now, this.isOutdoors(player, player.worldObj));
    }

    private void updateMirrorState(EntityPlayer player, ItemStack stack, long now, boolean outdoors) {
        World world = player.worldObj;
        NBTTagCompound nbt = stack.getTagCompound();

        if (outdoors) {
            if (nbt == null) {
                nbt = this.getOrCreateTag(stack);
            }
            if (!nbt.hasKey(NBT_LAST_SKY_X)
                    || Double.compare(nbt.getDouble(NBT_LAST_SKY_X), player.posX) != 0) {
                nbt.setDouble(NBT_LAST_SKY_X, player.posX);
            }
            if (!nbt.hasKey(NBT_LAST_SKY_Y)
                    || Double.compare(nbt.getDouble(NBT_LAST_SKY_Y), player.posY) != 0) {
                nbt.setDouble(NBT_LAST_SKY_Y, player.posY);
            }
            if (!nbt.hasKey(NBT_LAST_SKY_Z)
                    || Double.compare(nbt.getDouble(NBT_LAST_SKY_Z), player.posZ) != 0) {
                nbt.setDouble(NBT_LAST_SKY_Z, player.posZ);
            }
            if (!nbt.hasKey(NBT_LAST_SKY_DIMENSION)
                    || nbt.getInteger(NBT_LAST_SKY_DIMENSION) != world.provider.dimensionId) {
                nbt.setInteger(NBT_LAST_SKY_DIMENSION, world.provider.dimensionId);
            }
            if (!nbt.getBoolean(NBT_OUTDOORS)) {
                nbt.setBoolean(NBT_OUTDOORS, true);
            }
        } else if (nbt != null && nbt.hasKey(NBT_LAST_WARP)
                && now < nbt.getLong(NBT_LAST_WARP) + 60L
                && nbt.hasKey(NBT_LAST_SKY_X)
                && nbt.getInteger(NBT_LAST_SKY_DIMENSION) == world.provider.dimensionId) {
            if (!nbt.getBoolean(NBT_OUTDOORS)) {
                nbt.setBoolean(NBT_OUTDOORS, true);
            }
        } else if (nbt != null && nbt.getBoolean(NBT_OUTDOORS)) {
            nbt.setBoolean(NBT_OUTDOORS, false);
        }
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
        int duration = this.getMaxItemUseDuration(stack) - count;

        if (player.worldObj.isRemote) {
            if (ModConfig.legendGearLegacyMagicMirrorTeleportEffectsEnabled
                    && LegendGear.proxy != null) {
                float progress = duration / (float) this.getMaxItemUseDuration(stack);
                double theta = Math.PI * 6.0D * progress;
                double radius = 2.0D * (1.0D - progress);
                for (int i = 0; i < 3; i++) {
                    LegendGear.proxy.addRuneParticle(
                            player.worldObj,
                            player.posX + Math.cos(theta) * radius,
                            player.posY - player.yOffset,
                            player.posZ + Math.sin(theta) * radius,
                            0.0D,
                            0.1D,
                            0.0D,
                            1.5F
                    );
                    theta += Math.PI * 2.0D / 3.0D;
                }
            }
            return;
        }

        // Keep active-use validation authoritative on the server. The
        // client-side item stack can be replaced by an inventory-sync packet;
        // identity-checking it on the client would cancel vanilla use and
        // make right-click restart the charge.
        if (!isUsableInventoryStack(player, stack, -1)
                || !drainManaForTick(stack, player, count)) {
            clearManaUse(player, stack);
            player.clearItemInUse();
            return;
        }
        if (ModConfig.legendGearLegacyMagicMirrorTeleportEffectsEnabled && duration % 8 == 0) {
            player.worldObj.playSoundAtEntity(player, CHARGE_SOUND, 0.3F, 0.2F * (2 + duration / 8));
        }
    }

    private boolean beginManaUse(ItemStack stack, EntityPlayer player) {
        if (!isManaDrainEnabled()
                || player.capabilities.isCreativeMode) {
            return true;
        }
        ManaUseState activeUse = this.activeManaUses.get(player);
        if (activeUse != null && activeUse.stack == stack) {
            return true;
        }
        PlayerStarstatsExtension stats = PlayerStarstatsExtension.get(player);
        return stats != null && 20.0F - stats.getMana() > MANA_EPSILON;
    }

    private boolean drainManaForTick(ItemStack stack, EntityPlayer player, int count) {
        if (!isManaDrainEnabled()
                || player.capabilities.isCreativeMode) {
            return true;
        }

        ManaUseState activeUse = this.activeManaUses.get(player);
        if (activeUse == null) {
            return false;
        }
        float total = activeUse.total;

        int elapsed = this.getMaxItemUseDuration(stack) - count;
        if (elapsed < 1) {
            return true;
        }
        if (elapsed > this.getMaxItemUseDuration(stack)) {
            elapsed = this.getMaxItemUseDuration(stack);
        }

        int maxDuration = this.getMaxItemUseDuration(stack);
        // onUsingTick normally receives count=1 for the final charge tick and
        // onEaten runs immediately after it. Charge the exact configured total
        // there instead of ending one tick short and cancelling teleportation.
        boolean finalChargeTick = count <= 1 || elapsed >= maxDuration;
        float targetDrained = finalChargeTick
                ? total
                : total * elapsed / (float) maxDuration;
        float alreadyDrained = activeUse.drained;
        float amount = targetDrained - alreadyDrained;
        if (amount <= MANA_EPSILON) {
            return true;
        }

        long currentTick = player.worldObj.getTotalWorldTime();
        if (!finalChargeTick
                && activeUse.lastDrainTick == currentTick) {
            // Some inventory/use integrations can re-enter onUsingTick. Do not
            // charge a stack more than once per server tick; the final tick is
            // exempt so it can settle the exact configured total.
            return true;
        }

        PlayerStarstatsExtension stats = PlayerStarstatsExtension.get(player);
        if (stats == null) {
            return false;
        }
        float available = Math.max(0.0F, 20.0F - stats.getMana());
        if (available <= MANA_EPSILON) {
            return false;
        }

        float paid = Math.min(amount, available);
        stats.expendMana(stack, paid);
        activeUse.drained = alreadyDrained + paid;
        activeUse.lastDrainTick = currentTick;
        return paid + MANA_EPSILON >= amount;
    }

    private boolean isManaUseComplete(ItemStack stack, EntityPlayer player) {
        if (player.worldObj.isRemote) {
            return true;
        }
        if (!isManaDrainEnabled()
                || player.capabilities.isCreativeMode) {
            return true;
        }
        ManaUseState activeUse = this.activeManaUses.get(player);
        return activeUse != null
                && activeUse.drained + MANA_EPSILON >= activeUse.total;
    }

    private void resetManaUse(EntityPlayer player, ItemStack stack) {
        ManaUseState activeUse = this.activeManaUses.get(player);
        if (activeUse != null && activeUse.stack == stack) {
            return;
        }
        this.activeManaUses.put(player, new ManaUseState(stack, this.getManaCost()));
    }

    private static boolean isManaDrainEnabled() {
        return ModConfig.enableLegendGearModule
                && ModConfig.legendGearLegacyMagicMirrorManaEnabled
                && ModConfig.legendGearLegacyMagicMirrorManaCost > 0.0F;
    }

    private void clearManaUse(EntityPlayer player, ItemStack stack) {
        if (player != null) {
            ManaUseState activeUse = this.activeManaUses.get(player);
            if (activeUse != null && (stack == null || activeUse.stack == stack)) {
                this.activeManaUses.remove(player);
            }
        }
        clearLegacyManaTags(stack);
    }

    private static void clearLegacyManaTags(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) {
            return;
        }
        NBTTagCompound nbt = stack.getTagCompound();
        nbt.removeTag(NBT_MANA_USE_ACTIVE);
        nbt.removeTag(NBT_MANA_USE_TOTAL);
        nbt.removeTag(NBT_MANA_DRAINED);
        nbt.removeTag(NBT_MANA_LAST_DRAIN_TICK);
    }

    private void clearPositionData(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) {
            return;
        }
        NBTTagCompound nbt = stack.getTagCompound();
        nbt.removeTag(NBT_OUTDOORS);
        nbt.removeTag(NBT_LAST_SKY_X);
        nbt.removeTag(NBT_LAST_SKY_Y);
        nbt.removeTag(NBT_LAST_SKY_Z);
        nbt.removeTag(NBT_LAST_SKY_DIMENSION);
        nbt.removeTag(NBT_LAST_WARP);
    }

    private void stopUse(World world, EntityPlayer player) {
        if (!world.isRemote) {
            world.playSoundAtEntity(player, "random.fizz", 0.5F, 0.5F);
        }
        player.clearItemInUse();
    }

    private void rejectUse(World world, EntityPlayer player) {
        stopUse(world, player);
    }

    private boolean isUsableInventoryStack(EntityPlayer player, ItemStack stack, int slot) {
        if (!ModConfig.legendGearLegacyMagicMirrorInventoryOnly) {
            return true;
        }
        if (player == null || player.inventory == null || stack == null) {
            return false;
        }
        if (slot >= 0
                && slot < player.inventory.mainInventory.length
                && player.inventory.mainInventory[slot] == stack) {
            return true;
        }
        if (player.getHeldItem() == stack) {
            return true;
        }
        if (BackhandCompat.getMainhandItem(player) == stack
                || BackhandCompat.getOffhandItem(player) == stack) {
            return true;
        }
        List<ItemStack> tracked = this.trackedInventoryMirrors.get(player);
        return tracked != null && containsIdentity(tracked, stack);
    }

    /**
     * Extended inventories are scanned on a server interval, not every tick.
     * A right-click can discover its exact stack once so the active-use path
     * can use the cached identity without repeatedly walking satchels/rucksacks.
     */
    private boolean prepareInventoryStackForUse(EntityPlayer player, ItemStack stack) {
        if (isUsableInventoryStack(player, stack, -1)) {
            return true;
        }
        if (!ModConfig.legendGearLegacyMagicMirrorInventoryOnly
                || player == null
                || stack == null
                || stack.getItem() != this) {
            return false;
        }

        EntityPropertiesSatchels satchels = EntityPropertiesSatchels.fromPlayer(player);
        if (satchels != null) {
            satchels.refreshEquipmentCache();
            if (containsInventoryStack(satchels.satchel, stack)
                    || containsInventoryStack(satchels.leftPouch, stack)
                    || containsInventoryStack(satchels.rightPouch, stack)) {
                this.trackInventoryMirror(player, stack);
                return true;
            }
        }

        if (ModItems.rucksack != null) {
            ItemStack rucksackStack = ItemRucksack.getEquippedRucksack(player);
            if (rucksackStack != null && rucksackStack.getItem() == ModItems.rucksack
                    && containsInventoryStack(ContainerHelper.getRucksackInventory(rucksackStack), stack)) {
                this.trackInventoryMirror(player, stack);
                return true;
            }
        }
        return false;
    }

    private static boolean containsInventoryStack(IInventory inventory, ItemStack target) {
        if (inventory == null || target == null) {
            return false;
        }
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            if (inventory.getStackInSlot(slot) == target) {
                return true;
            }
        }
        return false;
    }

    public static boolean isLocalLooksStackActive(EntityPlayer player, boolean offhand) {
        if (player == null || LegendGear.magicMirror == null) {
            return false;
        }
        ItemStack stack = offhand
                ? BackhandCompat.getOffhandItem(player)
                : BackhandCompat.getMainhandItem(player);
        if (stack != null && stack.getItem() == LegendGear.magicMirror) {
            return true;
        }
        if (!ModConfig.legendGearLegacyMagicMirrorInventoryOnly) {
            return false;
        }

        // LocalLooks can be opened from a mirror inside Satchels or the
        // equipped rucksack. Validate that location on the server too; the
        // old hand-only check rejected a legitimate GUI submission and left
        // the saved world state at the default skin.
        return LegendGear.magicMirror instanceof MagicMirror
                && ((MagicMirror) LegendGear.magicMirror).hasSupportedInventoryMirror(player);
    }

    /**
     * One-shot authorization check for the rare LocalLooks save packet. The
     * normal mirror position scan remains interval-based; this check only
     * walks supported inventories when a skin change is submitted, preventing
     * the interval cache from authorizing a mirror that has already moved.
     */
    private boolean hasSupportedInventoryMirror(EntityPlayer player) {
        if (player == null) {
            return false;
        }
        if (player.inventory != null && player.inventory.mainInventory != null) {
            for (ItemStack stack : player.inventory.mainInventory) {
                if (stack != null && stack.getItem() == this) {
                    return true;
                }
            }
        }
        ItemStack mainhand = BackhandCompat.getMainhandItem(player);
        ItemStack offhandStack = BackhandCompat.getOffhandItem(player);
        if (mainhand != null && mainhand.getItem() == this) {
            return true;
        }
        if (offhandStack != null && offhandStack.getItem() == this) {
            return true;
        }

        EntityPropertiesSatchels satchels = EntityPropertiesSatchels.fromPlayer(player);
        if (satchels != null) {
            satchels.refreshEquipmentCache();
            if (containsMirror(satchels.satchel)
                    || containsMirror(satchels.leftPouch)
                    || containsMirror(satchels.rightPouch)) {
                return true;
            }
        }

        if (ModItems.rucksack != null) {
            ItemStack rucksackStack = ItemRucksack.getEquippedRucksack(player);
            if (rucksackStack != null && rucksackStack.getItem() == ModItems.rucksack
                    && containsMirror(ContainerHelper.getRucksackInventory(rucksackStack))) {
                return true;
            }
        }
        return false;
    }

    private boolean containsMirror(IInventory inventory) {
        if (inventory == null) {
            return false;
        }
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack != null && stack.getItem() == this) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        // Item#onEaten runs on both sides.  The server may have cancelled the
        // use because mana ran out, so never apply a client-side preview move;
        // otherwise the player appears to teleport locally and is then left at
        // the old server position.  A successful server move is synchronized
        // back to the client by setPositionAndUpdate.
        if (world.isRemote) {
            return stack;
        }

        boolean usableInventoryStack = isUsableInventoryStack(player, stack, -1);
        if (!LegendGear.magicMirrorAllowed
                || !usableInventoryStack
                || !this.hasUsablePosition(stack, world)
                || this.isOutdoors(player, world)
                || !world.provider.canRespawnHere()
                || !isManaUseComplete(stack, player)) {
            clearManaUse(player, stack);
            return stack;
        }

        player.fallDistance = 0.0F;

        if (!stack.hasTagCompound()) {
            clearManaUse(player, stack);
            return stack;
        }

        NBTTagCompound nbt = stack.getTagCompound();
        double tx = nbt.getDouble(NBT_LAST_SKY_X);
        double ty = nbt.getDouble(NBT_LAST_SKY_Y);
        double tz = nbt.getDouble(NBT_LAST_SKY_Z);

        if (ModConfig.legendGearLegacyMagicMirrorTeleportEffectsEnabled) {
            world.spawnParticle("hugeexplosion", player.posX, player.posY, player.posZ, 0.0D, 0.0D, 0.0D);
        }

        player.setPositionAndUpdate(tx, ty, tz);
        while (player.isEntityInsideOpaqueBlock()) {
            player.setPositionAndUpdate(player.posX, player.posY + 2.0D, player.posZ);
        }

        if (ModConfig.legendGearLegacyMagicMirrorTeleportEffectsEnabled) {
            world.playSoundAtEntity(player, "portal.travel", 1.0F, 1.0F);
            world.spawnParticle("hugeexplosion", tx, ty, tz, 0.0D, 0.0D, 0.0D);
        }

        nbt.setLong(NBT_LAST_WARP, world.getTotalWorldTime());
        nbt.setBoolean(NBT_OUTDOORS, true);
        clearManaUse(player, stack);
        if (!world.isRemote) {
            this.damageMirror(stack, player);
        }
        return stack;
    }

    private void damageMirror(ItemStack stack, EntityPlayer player) {
        if (stack == null || player == null || this.getMaxDamage() <= 0) {
            return;
        }
        stack.damageItem(1, player);
        if (stack.stackSize <= 0 && player.inventory.getCurrentItem() == stack) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.shold_right_click_underground_to_return_to_your", EnumChatFormatting.GRAY));
        if (LocalLooksContent.isEnabled()) {
            tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("item.magicMirror.localLooks"));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.dimIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack) {
        return this.isNBTOutdoors(stack) ? this.litIcon : this.dimIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass) {
        return this.getIconIndex(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int renderPass, EntityPlayer player, ItemStack usingItem, int useRemaining) {
        if (usingItem == stack) {
            return this.activeIcon;
        }
        return this.isNBTOutdoors(stack) ? this.litIcon : this.dimIcon;
    }

    @SideOnly(Side.CLIENT)
    public IIcon getItemIconForUseDuration(int useRemaining) {
        return this.activeIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack) {
        return false;
    }
}
