/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.tileentity.TileEntity
 */
package tk.nukeduck.hearts.block;

import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.init.Items;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import tk.nukeduck.hearts.HeartCrystal;
import tk.nukeduck.hearts.HeartColorData;
import tk.nukeduck.hearts.HeartsConfig;

public class TileEntityHeartLantern
extends TileEntity {
    private static final int DEFAULT_AURA_DURATION_TICKS = 80;
    private static final int MIN_AURA_REFRESH_INTERVAL_TICKS = 1;
    private static final int MAX_AURA_REFRESH_INTERVAL_TICKS = 10;
    private static final int CHARGE_TICK_INTERVAL = 4;
    private static final float CHARGE_TICK_CHANCE = 0.2f;
    private static final float CHARGE_INCREMENT = 0.05f;
    private static final String AURA_EFFECTS_KEY = "AuraEffects";
    private static final String AURA_EFFECT_POTION_ID_KEY = "PotionId";
    private static final String AURA_EFFECT_AMPLIFIER_KEY = "Amplifier";
    private static final String AURA_EFFECT_DURATION_KEY = "Duration";
    float chargeLevel;
    public static final String CHARGE_KEY = "ChargeLevel";
    private int heartColor = HeartColorData.NO_TINT;
    private final List<HeartsConfig.LanternAuraEffect> infusedAuraEffects = new ArrayList<HeartsConfig.LanternAuraEffect>();

    @Override
    public void updateEntity() {
        this.chargeLevel = Math.max(0.0f, Math.min(1.0f, this.chargeLevel));
        if (this.worldObj == null || this.worldObj.isRemote) {
            return;
        }

        long tick = this.worldObj.getTotalWorldTime() + this.getTickOffset();
        boolean changed = false;
        if (tick % (long)CHARGE_TICK_INTERVAL == 0L && this.chargeLevel < 1.0f && HeartCrystal.random.nextFloat() < CHARGE_TICK_CHANCE) {
            float nextCharge = Math.min(1.0f, this.chargeLevel + CHARGE_INCREMENT);
            if (nextCharge != this.chargeLevel) {
                this.chargeLevel = nextCharge;
                changed = true;
            }
        }

        // Keep the aura boundary continuously maintained. Potion timers may be advanced
        // by RiftFlux's low-TPS compensation, so a fixed refresh interval can expire an
        // aura before the next scheduled check even while the player remains in range.
        this.refreshLanternAura();

        if (changed) {
            this.markDirty();
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        this.chargeLevel = compound.getFloat(CHARGE_KEY);
        this.heartColor = compound.hasKey(HeartColorData.COLOR_TAG, 3)
                ? compound.getInteger(HeartColorData.COLOR_TAG) & 0xFFFFFF
                : HeartColorData.NO_TINT;
        this.infusedAuraEffects.clear();
        NBTTagList effectList = compound.getTagList(AURA_EFFECTS_KEY, 10);
        for (int i = 0; i < effectList.tagCount(); ++i) {
            NBTTagCompound effectTag = effectList.getCompoundTagAt(i);
            int potionId = effectTag.getInteger(AURA_EFFECT_POTION_ID_KEY);
            int amplifier = Math.max(0, effectTag.getInteger(AURA_EFFECT_AMPLIFIER_KEY));
            if (potionId < 0 || potionId >= Potion.potionTypes.length || Potion.potionTypes[potionId] == null) {
                continue;
            }
            int durationTicks = effectTag.hasKey(AURA_EFFECT_DURATION_KEY, 3)
                    ? Math.max(1, effectTag.getInteger(AURA_EFFECT_DURATION_KEY))
                    : DEFAULT_AURA_DURATION_TICKS;
            this.mergeInfusedAuraEffect(new HeartsConfig.LanternAuraEffect(potionId, amplifier, durationTicks));
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setFloat(CHARGE_KEY, this.chargeLevel);
        if (this.heartColor != HeartColorData.NO_TINT) {
            compound.setInteger(HeartColorData.COLOR_TAG, this.heartColor);
        }
        NBTTagList effectList = new NBTTagList();
        for (HeartsConfig.LanternAuraEffect effect : this.infusedAuraEffects) {
            if (effect == null) {
                continue;
            }
            NBTTagCompound effectTag = new NBTTagCompound();
            effectTag.setInteger(AURA_EFFECT_POTION_ID_KEY, effect.getPotionId());
            effectTag.setInteger(AURA_EFFECT_AMPLIFIER_KEY, effect.getAmplifier());
            effectTag.setInteger(AURA_EFFECT_DURATION_KEY, effect.getDurationTicks());
            effectList.appendTag(effectTag);
        }
        compound.setTag(AURA_EFFECTS_KEY, effectList);
    }

    public int getHeartColor() {
        return this.heartColor;
    }

    public void setHeartColor(int heartColor) {
        this.heartColor = heartColor == HeartColorData.NO_TINT
                ? HeartColorData.NO_TINT
                : heartColor & 0xFFFFFF;
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound data = new NBTTagCompound();
        this.writeToNBT(data);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 1, data);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        this.readFromNBT(packet.func_148857_g());
    }

    private void refreshLanternAura() {
        if (!this.isAuraEnabled()) {
            return;
        }

        List<HeartsConfig.LanternAuraEffect> effects = this.getAuraEffects();
        if (effects == null || effects.isEmpty()) {
            return;
        }

        float radius = this.getAuraRadius();
        if (radius <= 0.0f) {
            return;
        }

        double centerX = (double)this.xCoord + 0.5;
        double centerY = (double)this.yCoord + 0.5;
        double centerZ = (double)this.zCoord + 0.5;
        double radiusSq = (double)radius * (double)radius;
        // Include entities whose hitbox reaches the aura boundary. The exact check below
        // uses the nearest point on the hitbox, so this margin only broadens the candidate query.
        double queryRadius = (double)radius + 1.0D;
        AxisAlignedBB bounds = AxisAlignedBB.getBoundingBox(centerX - queryRadius, centerY - queryRadius, centerZ - queryRadius, centerX + queryRadius, centerY + queryRadius, centerZ + queryRadius);
        List<EntityPlayer> players = this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, bounds);

        for (EntityPlayer player : players) {
            if (player == null || !player.isEntityAlive()) {
                continue;
            }
            AxisAlignedBB playerBounds = player.boundingBox;
            double nearestX = Math.max(playerBounds.minX, Math.min(centerX, playerBounds.maxX));
            double nearestY = Math.max(playerBounds.minY, Math.min(centerY, playerBounds.maxY));
            double nearestZ = Math.max(playerBounds.minZ, Math.min(centerZ, playerBounds.maxZ));
            double dx = nearestX - centerX;
            double dy = nearestY - centerY;
            double dz = nearestZ - centerZ;
            if (dx * dx + dy * dy + dz * dz > radiusSq) {
                continue;
            }
            this.applyLanternEffects(player, effects);
        }
    }

    private void applyLanternEffects(EntityPlayer player, List<HeartsConfig.LanternAuraEffect> effects) {
        for (HeartsConfig.LanternAuraEffect effectDef : effects) {
            if (effectDef == null) {
                continue;
            }
            int potionId = effectDef.getPotionId();
            if (potionId < 0 || potionId >= Potion.potionTypes.length) {
                continue;
            }
            Potion potion = Potion.potionTypes[potionId];
            if (potion == null) {
                continue;
            }
            int auraDurationTicks = effectDef.getDurationTicks();
            int minRemainingTicks = this.getAuraMinRemainingTicks(auraDurationTicks);
            PotionEffect active = player.getActivePotionEffect(potion);
            if (active != null && active.getAmplifier() == effectDef.getAmplifier() && active.getDuration() > minRemainingTicks) {
                continue;
            }
            player.addPotionEffect(new PotionEffect(potionId, auraDurationTicks, effectDef.getAmplifier(), true));
        }
    }

    public boolean canAcceptPotionEffects(ItemStack stack) {
        return !this.extractPotionEffects(stack).isEmpty();
    }

    public boolean addPotionEffects(ItemStack stack) {
        List<HeartsConfig.LanternAuraEffect> effects = this.extractPotionEffects(stack);
        if (effects.isEmpty()) {
            return false;
        }
        boolean changed = false;
        for (HeartsConfig.LanternAuraEffect effect : effects) {
            changed |= this.mergeInfusedAuraEffect(effect);
        }
        if (!changed) {
            return false;
        }
        this.markDirty();
        if (this.worldObj != null) {
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }
        return true;
    }

    private int getAuraRefreshIntervalTicks() {
        int shortestDurationTicks = Integer.MAX_VALUE;
        for (HeartsConfig.LanternAuraEffect effect : this.getAuraEffects()) {
            if (effect != null) {
                shortestDurationTicks = Math.min(shortestDurationTicks, effect.getDurationTicks());
            }
        }
        if (shortestDurationTicks == Integer.MAX_VALUE) {
            shortestDurationTicks = DEFAULT_AURA_DURATION_TICKS;
        }
        return Math.max(
                MIN_AURA_REFRESH_INTERVAL_TICKS,
                Math.min(MAX_AURA_REFRESH_INTERVAL_TICKS, shortestDurationTicks / 2)
        );
    }

    private int getAuraMinRemainingTicks(int auraDurationTicks) {
        return Math.min(auraDurationTicks - 1, Math.max(
                auraDurationTicks / 2,
                this.getAuraRefreshIntervalTicks()
        ));
    }

    private long getTickOffset() {
        return ((long)this.xCoord * 31L + (long)this.yCoord * 17L + (long)this.zCoord * 13L) & 255L;
    }

    protected boolean isAuraEnabled() {
        HeartsConfig config = this.getLanternConfig();
        return config != null && config.isHeartLanternAuraEnabled();
    }

    protected float getAuraRadius() {
        HeartsConfig config = this.getLanternConfig();
        return config != null ? config.getHeartLanternAuraRadius() : 0.0f;
    }

    protected HeartsConfig getLanternConfig() {
        return HeartCrystal.config;
    }

    protected List<HeartsConfig.LanternAuraEffect> getBaseAuraEffects() {
        HeartsConfig config = this.getLanternConfig();
        if (config == null) {
            return Collections.emptyList();
        }
        List<HeartsConfig.LanternAuraEffect> effects = config.getHeartLanternAuraEffects();
        return effects != null ? effects : Collections.<HeartsConfig.LanternAuraEffect>emptyList();
    }

    private List<HeartsConfig.LanternAuraEffect> getAuraEffects() {
        Int2ObjectLinkedOpenHashMap<HeartsConfig.LanternAuraEffect> merged = new Int2ObjectLinkedOpenHashMap<HeartsConfig.LanternAuraEffect>();
        this.mergeAuraEffects(merged, this.getBaseAuraEffects());
        this.mergeAuraEffects(merged, this.infusedAuraEffects);
        if (merged.isEmpty()) {
            return Collections.emptyList();
        }
        return new ArrayList<HeartsConfig.LanternAuraEffect>(merged.values());
    }

    private void mergeAuraEffects(Int2ObjectMap<HeartsConfig.LanternAuraEffect> merged, List<HeartsConfig.LanternAuraEffect> effects) {
        if (effects == null || effects.isEmpty()) {
            return;
        }
        for (HeartsConfig.LanternAuraEffect effect : effects) {
            if (effect == null) {
                continue;
            }
            HeartsConfig.LanternAuraEffect existing = merged.get(effect.getPotionId());
            if (existing != null) {
                if (existing.getAmplifier() > effect.getAmplifier()) {
                    continue;
                }
                if (existing.getAmplifier() == effect.getAmplifier()
                        && existing.getDurationTicks() >= effect.getDurationTicks()) {
                    continue;
                }
            }
            merged.put(effect.getPotionId(), effect);
        }
    }

    private List<HeartsConfig.LanternAuraEffect> extractPotionEffects(ItemStack stack) {
        if (stack == null || stack.getItem() != Items.potionitem) {
            return Collections.emptyList();
        }
        ItemPotion potionItem = (ItemPotion)Items.potionitem;
        List potionEffects = potionItem.getEffects(stack);
        if (potionEffects == null || potionEffects.isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList<HeartsConfig.LanternAuraEffect> extracted = new ArrayList<HeartsConfig.LanternAuraEffect>();
        for (Object effectObject : potionEffects) {
            if (!(effectObject instanceof PotionEffect)) {
                continue;
            }
            PotionEffect effect = (PotionEffect)effectObject;
            int potionId = effect.getPotionID();
            if (potionId < 0 || potionId >= Potion.potionTypes.length) {
                continue;
            }
            Potion potion = Potion.potionTypes[potionId];
            if (potion == null || potion.isInstant()) {
                continue;
            }
            extracted.add(new HeartsConfig.LanternAuraEffect(
                    potionId,
                    Math.max(0, effect.getAmplifier()),
                    Math.max(1, effect.getDuration())
            ));
        }
        if (extracted.isEmpty()) {
            return Collections.emptyList();
        }
        return extracted;
    }

    private boolean mergeInfusedAuraEffect(HeartsConfig.LanternAuraEffect effect) {
        if (effect == null) {
            return false;
        }
        int potionId = effect.getPotionId();
        for (int i = 0; i < this.infusedAuraEffects.size(); ++i) {
            HeartsConfig.LanternAuraEffect existing = this.infusedAuraEffects.get(i);
            if (existing == null || existing.getPotionId() != potionId) {
                continue;
            }
            if (existing.getAmplifier() > effect.getAmplifier()
                    || (existing.getAmplifier() == effect.getAmplifier()
                    && existing.getDurationTicks() >= effect.getDurationTicks())) {
                return false;
            }
            this.infusedAuraEffects.set(i, effect);
            return true;
        }
        this.infusedAuraEffects.add(effect);
        return true;
    }
}
