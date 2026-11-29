package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.IExtendedEntityProperties;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

final class OccultWhispersPlayerData implements IExtendedEntityProperties {
    private static final String KEY = "RiftFluxOccultWhispers";
    private static final Map<UUID, WeakReference<EntityPlayerMP>> ONLINE = new WeakHashMap<>();

    String cult = "";
    int faith;
    int knowledge;
    private boolean halfKnowledge;
    private int soulTaint;
    private boolean soulless;
    int omenTicks;
    int omenChoice;
    private int maximumMana;
    private boolean gifted;
    private long fullManaAt;
    private long tritonBlessingUntil;
    private long fireWardUntil;
    private long windWardUntil;
    private long nextNatureMeal;
    long meditationRestUntil;
    MeditationMat.Session meditation;
    StatueSite ritualStatue;
    StatueSite cultShrine;
    long nextWinterPrayer;
    long nextWarCleave;
    private long nextSacrifice;

    int soulTaint() {
        return soulTaint;
    }

    void learnHalfPoint() {
        if (halfKnowledge && knowledge < Integer.MAX_VALUE) knowledge++;
        halfKnowledge = !halfKnowledge;
    }

    void changeSoulTaint(EntityPlayer player, int delta) {
        soulTaint = (int) Math.max(0L, Math.min(Integer.MAX_VALUE, (long) soulTaint + delta));
        if (soulTaint >= 500 && !cult.isEmpty() && !"hephaestus".equals(cult)) {
            cult = "";
            faith = 0;
            cultShrine = null;
            CultStatue.tell(player, "soul.abandoned");
        }
    }

    boolean hasSoul() {
        return !soulless;
    }

    void setSoulless(boolean value) {
        soulless = value;
        if (!value) omenTicks = 0;
    }

    int maximumMana(EntityPlayer player) {
        if (maximumMana == 0) {
            gifted = player.getRNG().nextInt(7) == 0;
            maximumMana = gifted ? 100 + player.getRNG().nextInt(50) : 10;
            fullManaAt = manaClock(player) + maximumMana * 40L;
        }
        return maximumMana;
    }

    float mana(EntityPlayer player) {
        return manaUnits(player) / 40.0F;
    }

    private long manaUnits(EntityPlayer player) {
        return Math.max(0L, maximumMana(player) * 40L - Math.max(0L, fullManaAt - manaClock(player)));
    }

    boolean hasMana(EntityPlayer player, int cost) {
        return hasManaUnits(player, cost * 40L);
    }

    void spendMana(EntityPlayer player, int cost) {
        spendManaUnits(player, cost * 40L);
    }

    boolean hasManaUnits(EntityPlayer player, long units) {
        return manaUnits(player) >= units;
    }

    void spendManaUnits(EntityPlayer player, long units) {
        fullManaAt = Math.max(fullManaAt, manaClock(player)) + units;
    }

    void restoreMana(EntityPlayer player, int percentage) {
        long units = maximumMana(player) * 40L * percentage / 100;
        long now = manaClock(player);
        fullManaAt = Math.max(now, fullManaAt - units);
    }

    private static long manaClock(EntityPlayer player) {
        return player.worldObj.getTotalWorldTime();
    }

    boolean hasTritonBlessing(EntityPlayer player) {
        return "poseidon".equals(cult) && faith >= 120 && tritonBlessingUntil > manaClock(player);
    }

    void increaseMaximumMana(EntityPlayer player, int gain) {
        maximumMana(player);
        long now = manaClock(player);
        fullManaAt = Math.max(now, fullManaAt) + 40L * gain;
        maximumMana += gain;
    }

    boolean isGifted() {
        return gifted;
    }

    static OccultWhispersPlayerData get(EntityPlayer player) {
        return (OccultWhispersPlayerData) player.getExtendedProperties(KEY);
    }

    static EntityPlayerMP onlinePlayer(UUID id) {
        WeakReference<EntityPlayerMP> reference = ONLINE.get(id);
        return reference == null ? null : reference.get();
    }

    @Override
    public void init(Entity entity, World world) {}

    NBTTagCompound statueRewards;

    @Override
    public void saveNBTData(NBTTagCompound compound) {
        if (faith > 0 || knowledge > 0 || halfKnowledge || soulTaint > 0 || soulless || maximumMana > 0
                || meditationRestUntil > 0 || statueRewards != null) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("Cult", cult);
            data.setInteger("Faith", faith);
            data.setInteger("Knowledge", knowledge);
            if (halfKnowledge) data.setBoolean("HalfKnowledge", true);
            data.setInteger("SoulTaint", soulTaint);
            data.setBoolean("Soulless", soulless);
            if (omenTicks != 0) {
                data.setInteger("OmenTicks", omenTicks);
                data.setByte("OmenChoice", (byte) omenChoice);
            }
            data.setInteger("MaximumMana", maximumMana);
            data.setBoolean("Gifted", gifted);
            data.setLong("FullManaAt", fullManaAt);
            data.setLong("MeditationRestUntil", meditationRestUntil);
            data.setLong("TritonBlessingUntil", tritonBlessingUntil);
            if (fireWardUntil != 0) data.setLong("FireWardUntil", fireWardUntil);
            if (windWardUntil != 0) data.setLong("WindWardUntil", windWardUntil);
            if (statueRewards != null) data.setTag("StatueRewards", statueRewards.copy());
            compound.setTag(KEY, data);
        }
    }

    @Override
    public void loadNBTData(NBTTagCompound compound) {
        NBTTagCompound data = compound.getCompoundTag(KEY);
        cult = data.getString("Cult");
        faith = Math.max(0, data.getInteger("Faith"));
        knowledge = Math.max(0, data.getInteger("Knowledge"));
        halfKnowledge = data.getBoolean("HalfKnowledge");
        soulTaint = Math.max(0, data.getInteger("SoulTaint"));
        soulless = data.getBoolean("Soulless");
        omenTicks = net.minecraft.util.MathHelper.clamp_int(data.getInteger("OmenTicks"), 0, 26400);
        omenChoice = net.minecraft.util.MathHelper.clamp_int(data.getByte("OmenChoice"), 0, 10);
        maximumMana = Math.max(0, data.getInteger("MaximumMana"));
        gifted = data.getBoolean("Gifted");
        fullManaAt = data.getLong("FullManaAt");
        meditationRestUntil = data.getLong("MeditationRestUntil");
        tritonBlessingUntil = data.getLong("TritonBlessingUntil");
        fireWardUntil = data.getLong("FireWardUntil");
        windWardUntil = data.getLong("WindWardUntil");
        statueRewards = data.hasKey("StatueRewards", 10)
                ? (NBTTagCompound) data.getCompoundTag("StatueRewards").copy() : null;
    }

    public static final class Events {
        @SubscribeEvent
        public void onPlayerLogin(PlayerLoggedInEvent event) {
            trackOnline(event.player);
        }

        @SubscribeEvent
        public void onPlayerRespawn(PlayerRespawnEvent event) {
            trackOnline(event.player);
        }

        @SubscribeEvent
        public void onPlayerLogout(PlayerLoggedOutEvent event) {
            if (event.player instanceof EntityPlayerMP) {
                ONLINE.remove(event.player.getUniqueID());
            }
        }

        private static void trackOnline(EntityPlayer player) {
            if (player instanceof EntityPlayerMP) {
                UUID id = player.getUniqueID();
                // A respawn can supply a new UUID object equal to the one used by the old profile.
                ONLINE.remove(id);
                ONLINE.put(id, new WeakReference<>((EntityPlayerMP) player));
            }
        }

        @SubscribeEvent
        public void onConstruct(EntityEvent.EntityConstructing event) {
            if (event.entity instanceof EntityPlayer) {
                event.entity.registerExtendedProperties(KEY, new OccultWhispersPlayerData());
            }
        }

        @SubscribeEvent
        public void onClone(PlayerEvent.Clone event) {
            OccultWhispersPlayerData old = get(event.original);
            OccultWhispersPlayerData copy = get(event.entityPlayer);
            copy.cult = old.cult;
            copy.faith = old.faith;
            copy.knowledge = old.knowledge;
            copy.halfKnowledge = old.halfKnowledge;
            copy.soulTaint = old.soulTaint;
            copy.soulless = old.soulless;
            copy.omenTicks = old.omenTicks;
            copy.omenChoice = old.omenChoice;
            copy.maximumMana = old.maximumMana;
            copy.gifted = old.gifted;
            copy.fullManaAt = old.fullManaAt;
            copy.meditationRestUntil = old.meditationRestUntil;
            copy.tritonBlessingUntil = old.tritonBlessingUntil;
            if (old.statueRewards != null) copy.statueRewards = (NBTTagCompound) old.statueRewards.copy();
            if (!event.wasDeath) {
                copy.windWardUntil = old.windWardUntil;
                copy.fireWardUntil = old.fireWardUntil;
            }
        }

        @SubscribeEvent
        public void onMeditationTick(TickEvent.PlayerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP)) {
                return;
            }
            OccultWhispersPlayerData data = get(event.player);
            if (data.meditation != null) {
                data.meditation.update(event.player, data);
            }
            int staggeredTick = event.player.ticksExisted + event.player.getEntityId();
            if (staggeredTick % 20 == 0) {
                if (event.player.dimension == 0) OccultSamhain.tryAdvance((EntityPlayerMP) event.player);
                // Vanilla 1.7 has no events for entering water, changes in sunlight or potion application.
                if (data.faith > 0) updatePassiveCultEffects(event.player, data);
                if (data.soulless && data.knowledge >= 240) OccultSoullessOmens.advance((EntityPlayerMP) event.player, data);
            }
            if (data.knowledge >= 46 && staggeredTick % 40 == 0) {
                ItemStack held = event.player.getHeldItem();
                if (held != null && held.getItem() instanceof VeleTome) VeleTome.aimAtTarget(event.player, held, data);
            }
            if (data.soulless && (staggeredTick & 7) == 0) {
                // Vanilla has no pre-1.8 potion-change event. Reapply short effects only for soulless players.
                EntityPlayer player = event.player;
                player.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 10, 3));
                player.addPotionEffect(new PotionEffect(Potion.digSlowdown.id, 10, 3));
                removeIfActive(player, Potion.fireResistance);
                removeIfActive(player, Potion.resistance);
                removeIfActive(player, Potion.damageBoost);
                if (player.getRNG().nextInt(88) == 0) {
                    player.addPotionEffect(new PotionEffect(Potion.blindness.id, 200, 0));
                    player.addPotionEffect(new PotionEffect(Potion.weakness.id, 200, 3));
                }
            }
        }

        private static void updatePassiveCultEffects(EntityPlayer player, OccultWhispersPlayerData data) {
            World world = player.worldObj;
            switch (data.cult) {
                case "poseidon":
                    if (data.faith >= 50) updateTritonBlessing(player, data);
                    break;
                case "cernunnos":
                    if (player.isPotionActive(Potion.poison)) {
                        player.removePotionEffect(Potion.poison.id);
                        player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 45, 2));
                        player.heal(data.faith * 0.0001F);
                    }
                    if (player.getFoodStats().needFood() && world.isDaytime() && data.nextNatureMeal <= world.getTotalWorldTime()
                            && world.canBlockSeeTheSky(MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posY),
                                    MathHelper.floor_double(player.posZ))) {
                        data.nextNatureMeal = world.getTotalWorldTime() + 100;
                        player.getFoodStats().addStats(2, 0);
                    }
                    break;
                case "gaia":
                    if (data.faith < 50 || !player.onGround) break;
                    Material below = world.getBlock(MathHelper.floor_double(player.posX),
                            MathHelper.floor_double(player.boundingBox.minY) - 1, MathHelper.floor_double(player.posZ)).getMaterial();
                    if (below == Material.ground || below == Material.rock || below == Material.sand || below == Material.grass) {
                        ensureEffect(player, Potion.resistance, 45, Math.min(4, (int) (data.faith * 0.003)));
                    }
                    break;
                case "hades":
                    if (data.faith >= 66 && player.isPotionActive(Potion.regeneration)) {
                        player.removePotionEffect(Potion.regeneration.id);
                        player.attackEntityFrom(DamageSource.magic, 3);
                    }
                    break;
                case "moloch":
                    if (data.fireWardUntil > manaClock(player) && player.isBurning()) {
                        ensureEffect(player, Potion.resistance, 40, 1);
                        ensureEffect(player, Potion.damageBoost, 40, 0);
                    }
                    if (data.faith >= 300 && player.isWet()) {
                        ensureEffect(player, Potion.weakness, 60, 1);
                        if (data.faith >= 350) ensureEffect(player, Potion.moveSlowdown, 60, 0);
                        if (data.faith >= 400 && player.isInWater()) player.attackEntityFrom(DamageSource.wither, 1);
                    }
                    break;
                default: break;
            }
        }

        private static void ensureEffect(EntityPlayer player, Potion potion, int duration, int level) {
            PotionEffect active = player.getActivePotionEffect(potion);
            if (active == null || active.getAmplifier() < level
                    || (active.getAmplifier() == level && active.getDuration() < 25)) {
                player.addPotionEffect(new PotionEffect(potion.id, duration, level));
            }
        }

        private static void removeIfActive(EntityPlayer player, Potion potion) {
            if (player.isPotionActive(potion)) {
                player.removePotionEffect(potion.id);
            }
        }

        private static void updateTritonBlessing(EntityPlayer player, OccultWhispersPlayerData data) {
            // There is no 1.7.10 event for entering water or becoming wet in rain.
            if (!player.isWet()) {
                return;
            }
            long now = manaClock(player);
            if (data.faith >= 120 && player.isInWater() && data.tritonBlessingUntil < now + 20) {
                data.tritonBlessingUntil = now + 600;
            }
            boolean blessed = data.faith >= 120 && data.tritonBlessingUntil > now;
            refresh(player, Potion.moveSpeed, blessed ? 60 : 40, blessed ? 4 : 1, 20);
            refresh(player, Potion.nightVision, 260, 0, 220);
            if (blessed) {
                refresh(player, Potion.regeneration, 60, 1, 20);
                refresh(player, Potion.waterBreathing, 40, 0, 20);
            }
        }

        private static void refresh(EntityPlayer player, Potion potion, int duration, int amplifier, int renewAt) {
            PotionEffect current = player.getActivePotionEffect(potion);
            if (current == null || current.getAmplifier() < amplifier
                    || current.getAmplifier() == amplifier && current.getDuration() <= renewAt) {
                player.addPotionEffect(new PotionEffect(potion.id, duration, amplifier));
            }
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onKill(LivingDeathEvent event) {
            Entity killer = event.source.getEntity();
            if (!(killer instanceof EntityPlayerMP)) {
                return;
            }
            OccultWhispersPlayerData data = get((EntityPlayer) killer);
            if (event.source.getSourceOfDamage() == killer && "player".equals(event.source.getDamageType())) {
                EntityPlayer player = (EntityPlayer) killer;
                ItemStack weapon = player.getHeldItem();
                if (weapon != null && weapon.getItem() instanceof ChthonicKnife) {
                    if (ChthonicKnife.isMystic(weapon) && ChthonicKnife.charges(weapon) < ChthonicKnife.MAX_CHARGES) {
                        ChthonicKnife.setCharges(weapon, ChthonicKnife.charges(weapon) + 1);
                    }
                    grantSacrifice(event, player, data);
                }
            }
            int gain = 0;
            if (event.entityLiving instanceof EntityAnimal && data.cultShrine != null
                    && data.cultShrine.isNear(killer) && data.cultShrine.isNear(event.entityLiving)
                    && data.cultShrine.isPresent(killer.worldObj, data.cult)) {
                float health = event.entityLiving.getMaxHealth();
                switch (data.cult) {
                    case "poseidon":
                    case "zeus":
                        gain = (int) (health * 2.0F);
                        break;
                    case "hades":
                        if (!event.entityLiving.isEntityUndead()) {
                            int offering = (int) (health * 2.0F);
                            gain = offering + (int) (offering * 0.3);
                        }
                        break;
                    case "amun_ra":
                        int sunOffering = (int) health;
                        gain = sunOffering + (int) (sunOffering * 0.3);
                        break;
                    case "moloch":
                        if (event.entityLiving.isChild() && event.entityLiving.isBurning()) {
                            gain = (int) (health * 3.0F);
                        }
                        break;
                    default: break;
                }
            }
            if ("hades".equals(data.cult) && data.faith >= 110) {
                ((EntityPlayer) killer).heal(data.faith >= 220 ? 4.0F : 2.0F);
            }
            if ("thor".equals(data.cult)) {
                if (event.entityLiving instanceof EntityMob) {
                    gain += 2;
                }
                if (event.entityLiving instanceof IBossDisplayData) {
                    gain += 50;
                }
                if (event.entityLiving instanceof EntityPlayer) {
                    gain += 5;
                }
            } else if ("boreas".equals(data.cult) && "arrow".equals(event.source.getDamageType())
                    && (event.entityLiving instanceof EntityAnimal || event.entityLiving instanceof IBossDisplayData)) {
                gain = (int) event.entityLiving.getMaxHealth();
            }
            data.faith += Math.min(Integer.MAX_VALUE - data.faith, gain);
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onCultDamage(LivingAttackEvent event) {
            DamageSource source = event.source;
            if (source.isFireDamage() && event.entityLiving instanceof EntityPlayerMP) {
                EntityPlayer player = (EntityPlayer) event.entityLiving;
                OccultWhispersPlayerData data = get(player);
                ItemStack held = player.getHeldItem();
                if (held != null && held.getItem() instanceof BaphometGifts.Crozius && data.soulTaint() >= 100) {
                    event.setCanceled(true);
                } else if ("moloch".equals(data.cult) && data.faith >= 150 && (player.isBurning() || source == DamageSource.lava)) {
                    long now = manaClock(player);
                    if (data.fireWardUntil <= now && data.hasMana(player, 3)) {
                        data.spendMana(player, 3);
                        data.fireWardUntil = now + 600;
                    }
                    if (data.fireWardUntil > now) event.setCanceled(true);
                }
                return;
            }
            if ((source != DamageSource.drown && source != DamageSource.wither)
                    || !(event.entityLiving instanceof EntityPlayerMP)) {
                return;
            }
            OccultWhispersPlayerData data = get((EntityPlayer) event.entityLiving);
            if (source == DamageSource.drown && "poseidon".equals(data.cult) && data.faith > 0) {
                event.setCanceled(true);
            } else if (source == DamageSource.wither && "hades".equals(data.cult) && data.faith >= 66) {
                event.setCanceled(true);
                event.entityLiving.heal(1.0F);
            }
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onCultFall(LivingFallEvent event) {
            if (!(event.entityLiving instanceof EntityPlayerMP) || event.distance <= 3) return;
            EntityPlayerMP player = (EntityPlayerMP) event.entityLiving;
            OccultWhispersPlayerData data = get(player);
            if (!"zeus".equals(data.cult) || data.faith == 0) return;
            long now = manaClock(player);
            if (data.windWardUntil <= now && data.hasMana(player, 3)) {
                data.spendMana(player, 3);
                data.windWardUntil = now + 600;
            }
            if (data.windWardUntil > now) event.setCanceled(true);
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onCroziusHit(LivingHurtEvent event) {
            if (!(event.source.getEntity() instanceof EntityPlayerMP)
                    || event.source.getSourceOfDamage() != event.source.getEntity()
                    || !"player".equals(event.source.getDamageType())) {
                return;
            }
            EntityPlayer player = (EntityPlayer) event.source.getEntity();
            ItemStack weapon = player.getHeldItem();
            if (weapon == null || !(weapon.getItem() instanceof BaphometGifts.Crozius) || player.isUsingItem()) {
                return;
            }
            float bonus = Math.min(25.0F, get(player).soulTaint() * 0.03F);
            if (event.entityLiving instanceof EntityPlayer) {
                OccultWhispersPlayerData target = get((EntityPlayer) event.entityLiving);
                if ("lord".equals(target.cult) && target.faith > 0) {
                    bonus *= 1.3F;
                }
            }
            event.ammount += bonus;
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onLightning(EntityStruckByLightningEvent event) {
            if (event.entity instanceof EntityPlayerMP) {
                OccultWhispersPlayerData data = get((EntityPlayer) event.entity);
                if (data.faith > 0 && "zeus".equals(data.cult)) {
                    event.setCanceled(true);
                }
            }
        }

        private static void grantSacrifice(LivingDeathEvent event, EntityPlayer player, OccultWhispersPlayerData data) {
            boolean villager = event.entityLiving instanceof EntityVillager;
            EntityPlayer victim = event.entityLiving instanceof EntityPlayer ? (EntityPlayer) event.entityLiving : null;
            if (data.ritualStatue == null || (victim == null && !villager && !(event.entityLiving instanceof EntityAnimal))
                    || player.worldObj.getTotalWorldTime() < data.nextSacrifice
                    || !data.ritualStatue.isNear(event.entityLiving) || !data.ritualStatue.isNear(player)
                    || !data.ritualStatue.isPresent(player.worldObj, "baphomet")) {
                return;
            }
            int knowledgeGain;
            int taintGain = 0;
            if (victim != null) {
                OccultWhispersPlayerData victimData = get(victim);
                if (!victimData.hasSoul()) {
                    return;
                }
                victimData.setSoulless(true);
                knowledgeGain = 6;
                taintGain = 7;
                CultStatue.tell(victim, "soul.lost");
            } else if (villager) {
                knowledgeGain = 3;
                taintGain = 3;
            } else {
                if (player.getRNG().nextInt(4) != 0) {
                    return;
                }
                int roll = player.getRNG().nextInt(4);
                knowledgeGain = roll == 0 ? 2 : roll;
                if (player.getRNG().nextInt(3) == 0) {
                    taintGain = Math.max(1, player.getRNG().nextInt(5));
                }
            }
            data.nextSacrifice = player.worldObj.getTotalWorldTime() + 20;
            data.knowledge += Math.min(Integer.MAX_VALUE - data.knowledge, knowledgeGain);
            data.changeSoulTaint(player, taintGain);
            CultStatue.tell(player, "baphomet.sacrifice", data.knowledge, data.soulTaint());
        }
    }
}
