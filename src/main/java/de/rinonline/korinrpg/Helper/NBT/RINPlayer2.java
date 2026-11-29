/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraft.enchantment.EnchantmentHelper
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTBase
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.world.World
 *  net.minecraftforge.common.IExtendedEntityProperties
 */
package de.rinonline.korinrpg.Helper.NBT;

import de.rinonline.korinrpg.ConfigurationMoD2;
import de.rinonline.korinrpg.EnchRegistry;
import de.rinonline.korinrpg.Helper.Network.SuperPacketDispatcher;
import de.rinonline.korinrpg.Helper.Network.SyncNewPlayerPropsMessage;
import com.voidsrift.riftflux.avatar.glider.GliderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

public class RINPlayer2
implements IExtendedEntityProperties {
    public static final String RINS_PROP_NAME = "RINSprinting";
    private final EntityPlayer player;
    private int timer;
    private int log;
    private int renderstage = 0;
    private float rendertime = 0.0f;
    private double sprintime;
    private double retime;
    private double MaxSprintingtime = 0.0;
    private double Overchargetime = 0.0;
    private double StaminaRegen = 0.0;
    private boolean isOvercharged;

    public double getStaminaRegen() {
        return this.StaminaRegen;
    }

    public double getOverchargetime() {
        return this.Overchargetime;
    }

    public RINPlayer2(EntityPlayer player) {
        this.player = player;
    }

    public static final void register(EntityPlayer player) {
        player.registerExtendedProperties(RINS_PROP_NAME, (IExtendedEntityProperties)new RINPlayer2(player));
    }

    public static final RINPlayer2 get(EntityPlayer player) {
        return (RINPlayer2)player.getExtendedProperties(RINS_PROP_NAME);
    }

    public void copy(RINPlayer2 props) {
        if (props == null) {
            return;
        }
        this.setSprintime(props.getSprintime());
        this.setOvercharged(props.isOvercharged());
        this.setRetime(props.getRetime());
        this.MaxSprintingtime = props.MaxSprintingtime;
        this.Overchargetime = props.Overchargetime;
        this.StaminaRegen = props.StaminaRegen;
        this.rendertime = props.rendertime;
    }

    public void saveNBTData(NBTTagCompound compound) {
        NBTTagCompound properties = new NBTTagCompound();
        properties.setDouble("sprintime", this.sprintime);
        properties.setDouble("retime", this.retime);
        properties.setBoolean("isOvercharged", this.isOvercharged);
        properties.setDouble("Overchargetime", this.Overchargetime);
        properties.setDouble("MaxSprintingtime", this.MaxSprintingtime);
        properties.setDouble("StaminaRegen", this.StaminaRegen);
        compound.setTag(RINS_PROP_NAME, (NBTBase)properties);
    }

    public void loadNBTData(NBTTagCompound compound) {
        if (compound == null) {
            return;
        }
        NBTTagCompound properties = (NBTTagCompound)compound.getTag(RINS_PROP_NAME);
        if (properties == null) {
            return;
        }
        this.sprintime = properties.getDouble("sprintime");
        this.retime = properties.getDouble("retime");
        this.isOvercharged = properties.getBoolean("isOvercharged");
        this.Overchargetime = properties.getDouble("Overchargetime");
        this.MaxSprintingtime = properties.getDouble("MaxSprintingtime");
        this.StaminaRegen = properties.getDouble("StaminaRegen");
        if (this.rendertime < 0.0f) {
            this.rendertime = 0.0f;
        }
    }

    /** Client side of SyncNewPlayerPropsMessage: the same fields loadNBTData restores, without NBT. */
    public void applySync(double sprintime, double retime, boolean overcharged, double overchargetime,
            double maxSprintingtime, double staminaRegen) {
        this.sprintime = sprintime;
        this.retime = retime;
        this.isOvercharged = overcharged;
        this.Overchargetime = overchargetime;
        this.MaxSprintingtime = maxSprintingtime;
        this.StaminaRegen = staminaRegen;
        if (this.rendertime < 0.0f) {
            this.rendertime = 0.0f;
        }
    }

    public void init(Entity entity, World world) {
        this.sprinttime(0);
        this.setOvercharged(false);
    }

    private void sprinttime(int i) {
    }

    public void onUpdate() {
        if (!this.player.capabilities.isCreativeMode && this.updateTimer()) {
            if (!this.player.worldObj.isRemote) {
                if (this.log == 1) {
                    this.log = 2;
                }
                // Idle player: full bar, nothing pending, not sprinting. Nothing can change, so skip the stat
                // rebuild (enchantment NBT, potions, config) and the sync check. Hover-gliding drains stamina
                // without sprinting, so idle players only skip while nobody is gliding (one empty-set check).
                if (!this.isOvercharged && this.sprintime == 0.0 && this.retime == 0.0
                        && !this.player.isSprinting() && !this.isGliding()) {
                    return;
                }
                if (!this.isOvercharged()) {
                    this.rebuildStats();
                    boolean gliding = false;
                    boolean hovering = false;
                    String gliderName = this.player.getDisplayName();
                    if (gliderName != null
                            && GliderState.isPlayerGliding(gliderName)
                            && !this.player.onGround
                            && !this.player.isInWater()) {
                        gliding = true;
                        hovering = GliderState.isPlayerHovering(gliderName);
                    }

                    if (this.player.isSprinting()) {
                        if (this.sprintime >= this.MaxSprintingtime) {
                            this.sprintime = this.MaxSprintingtime;
                            this.player.setSprinting(false);
                            this.isOvercharged = true;
                            this.retime = this.Overchargetime;
                        } else {
                            this.sprintime += 0.1;
                        }
                    } else if (gliding && hovering) {
                        if (this.sprintime >= this.MaxSprintingtime) {
                            this.sprintime = this.MaxSprintingtime;
                            this.player.setSprinting(false);
                            this.isOvercharged = true;
                            this.retime = this.Overchargetime;
                        } else {
                            this.sprintime += 0.1;
                        }
                    } else if (!gliding) {
                        this.recharge();
                    }
                } else {
                    if (this.retime == 0.0) {
                        this.isOvercharged = false;
                        this.retime = 0.0;
                        this.sprintime = 0.0;
                    } else {
                        this.player.setSprinting(false);
                    }
                    boolean gliding = false;
                    String gliderName = this.player.getDisplayName();
                    if (gliderName != null
                            && GliderState.isPlayerGliding(gliderName)
                            && !this.player.onGround
                            && !this.player.isInWater()) {
                        gliding = true;
                    }
                    if (!gliding) {
                        this.recharge();
                    }
                }
                this.syncIfChanged();
            } else {
                if (this.isOvercharged() || this.retime > 0.0D) {
                    KeyBinding.setKeyBindState((int)Minecraft.getMinecraft().gameSettings.keyBindSprint.getKeyCode(), (boolean)false);
                    // Clearing the key state alone leaves the client sprint
                    // flag (and its movement-speed/FOV modifier) latched when
                    // recovery starts while already sprinting.
                    if (this.player.isSprinting()) {
                        this.player.setSprinting(false);
                    }
                }
                if (this.player.isSprinting() || this.sprintime != 0.0) {
                    float maxAlpha = (float)(ConfigurationMoD2.transparency / 100.0);
                    if (this.rendertime <= maxAlpha) {
                        this.rendertime += 0.1f;
                        if (this.rendertime > maxAlpha) {
                            this.rendertime = maxAlpha;
                        }
                    }
                } else if (this.retime == 0.0 && this.sprintime == 0.0 && this.rendertime >= 0.0f) {
                    this.rendertime -= 0.05f;
                    if (this.rendertime < 0.0f) {
                        this.rendertime = 0.0f;
                    }
                }
            }
        }
    }

    /** Rebuilds max stamina, recovery time and regen from config, chest enchantments and potions. */
    private void rebuildStats() {
        this.MaxSprintingtime = ConfigurationMoD2.MaxSprintime;
        this.Overchargetime = ConfigurationMoD2.OverchargeSprintime;
        this.StaminaRegen = ConfigurationMoD2.rechargeSprintime;
        if (this.player.getEquipmentInSlot(1) != null && this.player.getEquipmentInSlot(1).isItemEnchanted()) {
            this.MaxSprintingtime += (double)EnchantmentHelper.getEnchantmentLevel((int)EnchRegistry.MaxStamina.effectId, (ItemStack)this.player.getEquipmentInSlot(1)) * ConfigurationMoD2.EnchantmentMaxStamina;
            this.Overchargetime -= (double)EnchantmentHelper.getEnchantmentLevel((int)EnchRegistry.Overloadreduction.effectId, (ItemStack)this.player.getEquipmentInSlot(1)) * ConfigurationMoD2.EnchantmentOverloadreduction;
            this.StaminaRegen += (double)EnchantmentHelper.getEnchantmentLevel((int)EnchRegistry.StaminaRegen.effectId, (ItemStack)this.player.getEquipmentInSlot(1)) * ConfigurationMoD2.EnchantmentStaminaRegen;
        }
        if (ConfigurationMoD2.EnablePotionEffects) {
            // ID lists are parsed once at config load (ConfigurationMoD2), not split every update.
            for (int id : ConfigurationMoD2.regenSpeedPotionIds) {
                if (!this.player.isPotionActive(id)) continue;
                this.StaminaRegen += this.StaminaRegen * ConfigurationMoD2.PotionEffectregenerationspeed;
            }
            for (int id : ConfigurationMoD2.reduceRegenPotionIds) {
                if (!this.player.isPotionActive(id)) continue;
                this.StaminaRegen -= this.StaminaRegen * ConfigurationMoD2.PotionEffectreduceregen;
            }
            for (int id : ConfigurationMoD2.reduceMaxTimePotionIds) {
                if (!this.player.isPotionActive(id)) continue;
                this.MaxSprintingtime -= this.MaxSprintingtime * ConfigurationMoD2.PotionEffectreducemaxtime;
            }
            for (int id : ConfigurationMoD2.expandMaxTimePotionIds) {
                if (!this.player.isPotionActive(id)) continue;
                this.MaxSprintingtime += this.MaxSprintingtime * ConfigurationMoD2.PotionEffectexpandmaxtime;
            }
        }
    }

    /**
     * Server tick of the last teleport drain. One teleport can pass several hooks in the same tick (an ender
     * pearl's event and its relocation, a dimension change and its position set); only the first one drains.
     */
    private int teleportDrainTick = Integer.MIN_VALUE;

    /** Claims this server tick's teleport drain; false when an earlier hook already handled this teleport. */
    public boolean claimTeleportDrain(int serverTick) {
        if (this.teleportDrainTick == serverTick) {
            return false;
        }
        this.teleportDrainTick = serverTick;
        return true;
    }

    /**
     * Server: drains {@code fraction} of the full bar. Reaching empty starts the normal recovery lockout, and a
     * full drain while already recovering restarts it. Idle players skip the stat rebuild in onUpdate, so the
     * bar size is rebuilt here first (recovery keeps the size it had when the lockout started, as onUpdate does).
     */
    public void drainStaminaFraction(double fraction) {
        if (fraction <= 0.0 || this.player.capabilities.isCreativeMode) {
            return;
        }
        de.rinonline.korinrpg.Helper.StaminaTracker.activate(this.player);
        if (!this.isOvercharged) {
            this.rebuildStats();
        }
        double max = this.MaxSprintingtime;
        if (max <= 0.0) {
            return;
        }
        this.sprintime = Math.min(max, this.sprintime + max * fraction);
        if (this.sprintime >= max) {
            this.player.setSprinting(false);
            this.retime = this.Overchargetime;
            this.isOvercharged = true;
        }
        if (this.player instanceof EntityPlayerMP) {
            this.syncIfChanged();
        }
    }

    public boolean isOvercharged() {
        return this.isOvercharged;
    }

    private void recharge() {
        this.retime -= 0.1;
        this.sprintime -= 0.1;
        if (this.sprintime < 0.0) {
            this.sprintime = 0.0;
        }
        if (this.retime < 0.0) {
            this.retime = 0.0;
        }
        this.syncIfChanged();
    }

    // Last values sent to the client. The sync packet is a GZIP-compressed NBT compound; it went out every
    // 2 ticks for every player (twice when recharging) even when nothing changed.
    private boolean synced;
    private double syncedSprintime;
    private double syncedRetime;
    private boolean syncedOvercharged;
    private double syncedOverchargetime;
    private double syncedMaxSprintingtime;
    private double syncedStaminaRegen;

    /** The client copy was reset (world or dimension join): the next update sends the full state again. */
    public void forceResync() {
        this.synced = false;
    }

    /** Sends the stamina state only when a value the client shows has changed since the last send. */
    private void syncIfChanged() {
        if (this.synced
                && this.sprintime == this.syncedSprintime
                && this.retime == this.syncedRetime
                && this.isOvercharged == this.syncedOvercharged
                && this.Overchargetime == this.syncedOverchargetime
                && this.MaxSprintingtime == this.syncedMaxSprintingtime
                && this.StaminaRegen == this.syncedStaminaRegen) {
            return;
        }
        this.synced = true;
        this.syncedSprintime = this.sprintime;
        this.syncedRetime = this.retime;
        this.syncedOvercharged = this.isOvercharged;
        this.syncedOverchargetime = this.Overchargetime;
        this.syncedMaxSprintingtime = this.MaxSprintingtime;
        this.syncedStaminaRegen = this.StaminaRegen;
        SuperPacketDispatcher.sendTo(new SyncNewPlayerPropsMessage(this.player), (EntityPlayerMP) this.player);
    }

    private boolean updateTimer() {
        ++this.timer;
        if (this.timer >= 2) {
            this.timer = 0;
            return true;
        }
        return false;
    }

    public double getSprintime() {
        return this.sprintime;
    }

    public void setSprintime(double sprintime) {
        this.sprintime = sprintime;
    }

    public double getRetime() {
        return this.retime;
    }

    public void setRetime(double retime) {
        this.retime = retime;
    }

    public void setOvercharged(boolean isOvercharged) {
        this.isOvercharged = isOvercharged;
    }

    public float getRendertime() {
        return this.rendertime;
    }

    /** Global empty check first, then this player's own glide state. */
    private boolean isGliding() {
        return GliderState.anyGliding() && GliderState.isPlayerGliding(this.player.getDisplayName());
    }

    /** Server: nothing pending and not sprinting, so stamina cannot change until the next transition. */
    public boolean isIdle() {
        return !this.isOvercharged && this.sprintime == 0.0 && this.retime == 0.0
                && !this.player.isSprinting() && !this.isGliding();
    }

    public void onAttack() {
        if (this.player.isSprinting()) {
            this.log = 1;
        }
    }

    public double getMaxSprintingtime() {
        return this.MaxSprintingtime;
    }

    public void subtracttamina(int amount) {
        de.rinonline.korinrpg.Helper.StaminaTracker.activate(this.player);
        this.sprintime += (double)(amount / 10);
        if (this.sprintime >= this.MaxSprintingtime) {
            this.sprintime = this.MaxSprintingtime;
            this.player.setSprinting(false);
            this.retime = this.Overchargetime;
            this.isOvercharged = true;
            SuperPacketDispatcher.sendTo(new SyncNewPlayerPropsMessage(this.player), (EntityPlayerMP)this.player);
        }
    }

    /**
     * Consumes an exact amount of the currently configured stamina bar.
     * The original command API only accepts whole tenths, which is not enough
     * precision for percentage-based ability costs.
     */
    public boolean tryConsumeStamina(double amount) {
        de.rinonline.korinrpg.Helper.StaminaTracker.activate(this.player);
        if (amount <= 0.0) {
            return true;
        }
        double available = this.MaxSprintingtime - this.sprintime;
        if (this.MaxSprintingtime <= 0.0 || available + 1.0E-8 < amount) {
            return false;
        }
        this.sprintime = Math.min(this.MaxSprintingtime, this.sprintime + amount);
        if (this.sprintime >= this.MaxSprintingtime) {
            this.player.setSprinting(false);
            this.retime = this.Overchargetime;
            this.isOvercharged = true;
        }
        if (this.player instanceof EntityPlayerMP) {
            SuperPacketDispatcher.sendTo(new SyncNewPlayerPropsMessage(this.player), (EntityPlayerMP)this.player);
        }
        return true;
    }

    public void restoreStamina(double amount) {
        de.rinonline.korinrpg.Helper.StaminaTracker.activate(this.player);
        if (amount <= 0.0) {
            return;
        }
        this.sprintime = Math.max(0.0, this.sprintime - amount);
        if (this.retime > 0.0) {
            this.retime = Math.max(0.0, this.retime - amount);
        }
        if (this.retime == 0.0 && this.sprintime == 0.0) {
            this.isOvercharged = false;
        }
        if (this.player instanceof EntityPlayerMP) {
            SuperPacketDispatcher.sendTo(new SyncNewPlayerPropsMessage(this.player), (EntityPlayerMP)this.player);
        }
    }

    public void refillStamina() {
        de.rinonline.korinrpg.Helper.StaminaTracker.activate(this.player);
        this.sprintime = 0.0;
        this.retime = 0.0;
        this.Overchargetime = 0.0;
        this.isOvercharged = false;
        SuperPacketDispatcher.sendTo(new SyncNewPlayerPropsMessage(this.player), (EntityPlayerMP)this.player);
    }
}
