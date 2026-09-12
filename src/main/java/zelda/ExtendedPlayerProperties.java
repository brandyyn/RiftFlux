/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.SharedMonsterAttributes
 *  net.minecraft.entity.ai.attributes.AttributeModifier
 *  net.minecraft.entity.ai.attributes.IAttributeInstance
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.nbt.NBTBase
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.world.World
 *  net.minecraftforge.common.IExtendedEntityProperties
 */
package zelda;

import com.voidsrift.riftflux.util.ConfigResolver;
import com.voidsrift.riftflux.net.sync.IPlayerSyncData;
import com.voidsrift.riftflux.net.sync.PlayerSyncHelper;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;
import tk.nukeduck.hearts.HeartColorData;
import zelda.Config;

public class ExtendedPlayerProperties
implements IExtendedEntityProperties, IPlayerSyncData {
    public static final String EXT_PROP_NAME = "RiftFluxZeldaExtendedPlayer";
    private static final String LEGACY_EXT_PROP_NAME = "ExtendedPlayer";
    private static final String PERSIST_TAG = "ForgeData";
    private static final String HEARTS_TAG = "RiftFluxZeldaHearts";
    private static final String FRESH_TAG = "RiftFluxZeldaFresh";
    private static final String HEALTH_BASELINE_TAG = "RiftFluxZeldaHealthBaseline";
    private static final String HEALTH_BASELINE_KNOWN_TAG = "RiftFluxZeldaHealthBaselineKnown";
    private static final String HEART_CONTAINER_KILLS_TAG = "RiftFluxZeldaHeartContainerKills";
    private static final String HEART_CRYSTAL_COLORS_TAG = "RiftFluxHeartCrystalColors";
    private static final double VANILLA_MAX_HEALTH = 20.0D;
    private static final double HEALTH_EPSILON = 0.0001D;
    /* Stable ownership key. Only this modifier is managed by the heart system. */
    private static final UUID HEART_HEALTH_MODIFIER_UUID =
            UUID.fromString("4f1d3a91-2d75-4b4e-8f1f-7a8d9c2e6b40");
    private static final String HEART_HEALTH_MODIFIER_NAME = "RiftFlux Zelda hearts";
    private final EntityPlayer player;
    private double hearts;
    private boolean fresh;
    private double healthBaseline;
    private boolean healthBaselineKnown;
    private boolean clientHeartSyncReceived;
    private final Set<String> heartContainerKills;
    private final IntArrayList heartCrystalColors;

    public ExtendedPlayerProperties(EntityPlayer player) {
        this.player = player;
        this.hearts = Config.STARTING_HEARTS;
        this.fresh = true;
        this.healthBaseline = VANILLA_MAX_HEALTH;
        this.healthBaselineKnown = false;
        this.clientHeartSyncReceived = false;
        this.heartContainerKills = new LinkedHashSet<String>();
        this.heartCrystalColors = new IntArrayList();
    }

    public static final void register(EntityPlayer player) {
        player.registerExtendedProperties(EXT_PROP_NAME, (IExtendedEntityProperties)new ExtendedPlayerProperties(player));
    }

    public static final ExtendedPlayerProperties get(EntityPlayer player) {
        IExtendedEntityProperties props = player.getExtendedProperties(EXT_PROP_NAME);
        if (props instanceof ExtendedPlayerProperties) {
            return (ExtendedPlayerProperties)props;
        }
        return null;
    }

    public void saveNBTData(NBTTagCompound compound) {
        NBTTagCompound props = new NBTTagCompound();
        props.setDouble("Hearts", this.hearts);
        props.setBoolean("Fresh", this.fresh);
        this.saveHealthBaseline(props);
        props.setString("HeartContainerKills", this.serializeHeartContainerKills());
        props.setIntArray(HEART_CRYSTAL_COLORS_TAG, this.heartCrystalColors.toIntArray());
        compound.setTag(EXT_PROP_NAME, (NBTBase)props);
        this.saveToPersistedData();
    }

    public void loadNBTData(NBTTagCompound compound) {
        NBTTagCompound props = (NBTTagCompound)compound.getTag(EXT_PROP_NAME);
        if (props == null || !props.hasKey("Hearts")) {
            props = (NBTTagCompound)compound.getTag(LEGACY_EXT_PROP_NAME);
        }
        if (props != null && props.hasKey("Hearts")) {
            this.hearts = props.getDouble("Hearts");
            this.fresh = props.getBoolean("Fresh");
            this.loadHealthBaseline(props);
            if (!this.healthBaselineKnown) {
                this.loadHealthBaselineFromPersistedData();
            }
            this.deserializeHeartContainerKills(props.getString("HeartContainerKills"));
            this.loadHeartCrystalColors(props);
            if (this.heartContainerKills.isEmpty()) {
                this.loadHeartContainerKillsFromPersistedData();
            }
        } else {
            this.loadFromPersistedData();
        }
        this.applyHearts(false);
    }

    public void init(Entity entity, World world) {
    }

    public void addHeart() {
        int maxHearts = Math.max(Config.STARTING_HEARTS, Config.MAXIMUM_HEARTS);
        this.hearts = this.clampHearts();
        if (this.hearts >= (double)maxHearts) {
            return;
        }
        this.hearts += 1.0;
        this.applyHearts(true);
        PlayerSyncHelper.sync(this.player, this);
    }

    public void setBaseHearts(double hearts) {
        this.hearts = hearts;
        this.applyHearts(false);
        if (this.player.worldObj != null && this.player.worldObj.isRemote) {
            this.clientHeartSyncReceived = true;
        }
        if (this.fresh) {
            this.fresh = false;
        }
    }

    public void setBaseHeartsMax() {
        this.applyHearts(true);
    }

    public double getMaxHearts() {
        return this.clampHearts();
    }

    public boolean isFresh() {
        return this.fresh;
    }

    public boolean hasReceivedClientHeartSync() {
        return this.clientHeartSyncReceived;
    }

    public boolean hasManagedHealthModifier() {
        IAttributeInstance attributeInstance = this.player.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        return attributeInstance != null && attributeInstance.getModifier(HEART_HEALTH_MODIFIER_UUID) != null;
    }

    public void refreshHealth() {
        this.applyHearts(false);
    }

    public void addHeartCrystalColorUnits(int count, int color) {
        if (count <= 0 || (this.player.worldObj != null && this.player.worldObj.isRemote)) {
            return;
        }
        int normalizedColor = color == HeartColorData.NO_TINT
                ? HeartColorData.NO_TINT
                : color & 0xFFFFFF;
        for (int i = 0; i < count; i++) {
            this.heartCrystalColors.add(normalizedColor);
        }
        this.saveToPersistedData();
        PlayerSyncHelper.sync(this.player, this);
    }

    public int getHeartCrystalColorForBonusVisualIndex(int visualIndex) {
        if (visualIndex < 0) {
            return Integer.MIN_VALUE;
        }
        int unitIndex = visualIndex * 2;
        if (unitIndex < 0 || unitIndex >= this.heartCrystalColors.size()) {
            return Integer.MIN_VALUE;
        }
        int firstColor = this.heartCrystalColors.getInt(unitIndex);
        if (firstColor != HeartColorData.NO_TINT) {
            return firstColor;
        }
        if (unitIndex + 1 < this.heartCrystalColors.size()) {
            int secondColor = this.heartCrystalColors.getInt(unitIndex + 1);
            if (secondColor != HeartColorData.NO_TINT) {
                return secondColor;
            }
        }
        return HeartColorData.NO_TINT;
    }

    public void copyHeartCrystalColorsFrom(ExtendedPlayerProperties source) {
        this.heartCrystalColors.clear();
        if (source == null) {
            return;
        }
        for (int i = 0; i < source.heartCrystalColors.size(); i++) {
            this.heartCrystalColors.add(source.heartCrystalColors.getInt(i));
        }
        this.saveToPersistedData();
    }

    public boolean hasKilledHeartContainerMob(String mobId) {
        String normalizedMobId = this.normalizeHeartContainerMobId(mobId);
        return !normalizedMobId.isEmpty() && this.heartContainerKills.contains(normalizedMobId);
    }

    public boolean addKilledHeartContainerMob(String mobId) {
        String normalizedMobId = this.normalizeHeartContainerMobId(mobId);
        if (normalizedMobId.isEmpty() || !this.heartContainerKills.add(normalizedMobId)) {
            return false;
        }
        this.saveToPersistedData();
        return true;
    }

    private double clampHearts() {
        int maxHearts = Math.max(Config.STARTING_HEARTS, Config.MAXIMUM_HEARTS);
        if (Double.isNaN(this.hearts) || Double.isInfinite(this.hearts)) {
            this.hearts = Config.STARTING_HEARTS;
        } else if (this.hearts < (double)Config.STARTING_HEARTS) {
            this.hearts = Config.STARTING_HEARTS;
        } else if (this.hearts > (double)maxHearts) {
            this.hearts = maxHearts;
        }
        return this.hearts;
    }

    private void applyHearts(boolean setToFull) {
        this.clampHearts();
        IAttributeInstance attributeInstance = this.player.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        if (attributeInstance == null) {
            return;
        }
        double desiredBase = this.hearts * 4.0;
        if (!this.healthBaselineKnown) {
            this.healthBaseline = this.chooseHealthBaseline(attributeInstance.getBaseValue(), desiredBase);
            this.healthBaselineKnown = true;
        }

        double modifierAmount = desiredBase - this.healthBaseline;
        AttributeModifier existing = attributeInstance.getModifier(HEART_HEALTH_MODIFIER_UUID);
        if (Math.abs(modifierAmount) <= HEALTH_EPSILON) {
            if (existing != null) {
                attributeInstance.removeModifier(existing);
            }
        } else if (existing == null
                || Math.abs(existing.getAmount() - modifierAmount) > HEALTH_EPSILON
                || existing.getOperation() != 0) {
            if (existing != null) {
                attributeInstance.removeModifier(existing);
            }
            attributeInstance.applyModifier(new AttributeModifier(
                    HEART_HEALTH_MODIFIER_UUID,
                    HEART_HEALTH_MODIFIER_NAME,
                    modifierAmount,
                    0
            ).setSaved(false));
        }
        this.fresh = false;
        float maxHealth = (float)attributeInstance.getAttributeValue();
        if (setToFull) {
            this.player.setHealth(maxHealth);
        } else if (this.player.getHealth() > maxHealth) {
            this.player.setHealth(maxHealth);
        }
        this.saveToPersistedData();
    }

    private void saveToPersistedData() {
        if (this.player == null) {
            return;
        }
        NBTTagCompound root = this.player.getEntityData();
        NBTTagCompound persisted = root.getCompoundTag(PERSIST_TAG);
        persisted.setDouble(HEARTS_TAG, this.hearts);
        persisted.setBoolean(FRESH_TAG, this.fresh);
        this.saveHealthBaseline(persisted);
        persisted.setString(HEART_CONTAINER_KILLS_TAG, this.serializeHeartContainerKills());
        persisted.setIntArray(HEART_CRYSTAL_COLORS_TAG, this.heartCrystalColors.toIntArray());
        root.setTag(PERSIST_TAG, persisted);
    }

    private void loadFromPersistedData() {
        if (this.player == null) {
            return;
        }
        NBTTagCompound root = this.player.getEntityData();
        NBTTagCompound persisted = root.getCompoundTag(PERSIST_TAG);
        if (persisted.hasKey(HEARTS_TAG)) {
            this.hearts = persisted.getDouble(HEARTS_TAG);
        }
        this.loadHeartCrystalColors(persisted);
        if (persisted.hasKey(FRESH_TAG)) {
            this.fresh = persisted.getBoolean(FRESH_TAG);
        }
        this.loadHealthBaseline(persisted);
        if (persisted.hasKey(HEART_CONTAINER_KILLS_TAG)) {
            this.deserializeHeartContainerKills(persisted.getString(HEART_CONTAINER_KILLS_TAG));
        }
    }

    private double chooseHealthBaseline(double currentBase, double desiredBase) {
        /*
         * Pre-modifier RiftFlux versions wrote the heart total directly into
         * the attribute base. If that exact legacy value is still present, use
         * it as the baseline so the new modifier does not halve health. Every
         * other base is treated as vanilla plus an external-mod delta.
         */
        if (Math.abs(desiredBase - VANILLA_MAX_HEALTH) > HEALTH_EPSILON
                && Math.abs(currentBase - desiredBase) <= HEALTH_EPSILON) {
            return currentBase;
        }
        return VANILLA_MAX_HEALTH;
    }

    private void saveHealthBaseline(NBTTagCompound target) {
        target.setBoolean(HEALTH_BASELINE_KNOWN_TAG, this.healthBaselineKnown);
        if (this.healthBaselineKnown) {
            target.setDouble(HEALTH_BASELINE_TAG, this.healthBaseline);
        }
    }

    private void loadHealthBaseline(NBTTagCompound source) {
        if (source == null
                || !source.getBoolean(HEALTH_BASELINE_KNOWN_TAG)
                || !source.hasKey(HEALTH_BASELINE_TAG)) {
            this.healthBaselineKnown = false;
            return;
        }
        double loadedBaseline = source.getDouble(HEALTH_BASELINE_TAG);
        if (Double.isNaN(loadedBaseline) || Double.isInfinite(loadedBaseline)) {
            this.healthBaselineKnown = false;
            return;
        }
        this.healthBaseline = loadedBaseline;
        this.healthBaselineKnown = true;
    }

    private void loadHealthBaselineFromPersistedData() {
        if (this.player == null) {
            return;
        }
        NBTTagCompound root = this.player.getEntityData();
        NBTTagCompound persisted = root.getCompoundTag(PERSIST_TAG);
        this.loadHealthBaseline(persisted);
    }

    private void loadHeartCrystalColors(NBTTagCompound source) {
        this.heartCrystalColors.clear();
        if (source == null || !source.hasKey(HEART_CRYSTAL_COLORS_TAG, 11)) {
            return;
        }
        int[] colors = source.getIntArray(HEART_CRYSTAL_COLORS_TAG);
        for (int color : colors) {
            this.heartCrystalColors.add(color == HeartColorData.NO_TINT
                    ? HeartColorData.NO_TINT
                    : color & 0xFFFFFF);
        }
    }

    private void loadHeartContainerKillsFromPersistedData() {
        if (this.player == null) {
            return;
        }
        NBTTagCompound root = this.player.getEntityData();
        NBTTagCompound persisted = root.getCompoundTag(PERSIST_TAG);
        if (persisted.hasKey(HEART_CONTAINER_KILLS_TAG)) {
            this.deserializeHeartContainerKills(persisted.getString(HEART_CONTAINER_KILLS_TAG));
        }
    }

    private String normalizeHeartContainerMobId(String mobId) {
        return ConfigResolver.stripKnownEntityPrefixes(ConfigResolver.normalizeToken(mobId));
    }

    private String serializeHeartContainerKills() {
        if (this.heartContainerKills.isEmpty()) {
            return "";
        }

        StringBuilder out = new StringBuilder();
        for (String mobId : this.heartContainerKills) {
            if (mobId == null || mobId.isEmpty()) {
                continue;
            }
            if (out.length() > 0) {
                out.append(',');
            }
            out.append(mobId);
        }
        return out.toString();
    }

    private void deserializeHeartContainerKills(String serialized) {
        this.heartContainerKills.clear();
        if (serialized == null || serialized.isEmpty()) {
            return;
        }

        String[] entries = serialized.split(",");
        for (String entry : entries) {
            String normalizedEntry = this.normalizeHeartContainerMobId(entry);
            if (!normalizedEntry.isEmpty()) {
                this.heartContainerKills.add(normalizedEntry);
            }
        }
    }

    @Override
    public String rf$getSyncKey() {
        return EXT_PROP_NAME;
    }

    @Override
    public void rf$writeSyncData(NBTTagCompound tag) {
        tag.setDouble("Hearts", this.getMaxHearts());
        tag.setIntArray(HEART_CRYSTAL_COLORS_TAG, this.heartCrystalColors.toIntArray());
    }

    @Override
    public void rf$readSyncData(NBTTagCompound tag) {
        if (tag == null || !tag.hasKey("Hearts")) {
            return;
        }
        this.hearts = tag.getDouble("Hearts");
        this.loadHeartCrystalColors(tag);
        this.clampHearts();
        this.fresh = false;
        this.clientHeartSyncReceived = true;
        this.applyHearts(false);
    }
}
