package com.voidsrift.riftflux.invasion.wyrm;

import com.voidsrift.riftflux.invasion.wyrm.WyrmBossMusicSound;
import com.voidsrift.riftflux.invasion.wyrm.EntityWormSegment;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.List;

@SideOnly(value=Side.CLIENT)
public class WyrmMusicTicker {
    private static final String WYRM_BOSS_SOUND = "riftflux:void_wyrm_boss_music";
    private static final double BOSS_MUSIC_RANGE = 256.0;
    private static final int HEAD_SCAN_INTERVAL_TICKS = 5;
    private final Minecraft mc;
    private WyrmBossMusicSound currentBossMusic = null;
    private World cachedWorld;
    private Entity cachedPlayer;
    private EntityWormSegment cachedActiveHead;
    private int headScanCooldown;

    public WyrmMusicTicker(Minecraft mc) {
        this.mc = mc;
    }

    public void update() {
        if (this.mc.thePlayer == null || this.mc.theWorld == null) {
            this.hardStopBossMusic();
            return;
        }
        if (this.mc.gameSettings.getSoundLevel(SoundCategory.MUSIC) == 0.0f) {
            this.hardStopBossMusic();
            return;
        }
        if (this.currentBossMusic != null && !this.mc.getSoundHandler().isSoundPlaying(this.currentBossMusic)) {
            this.currentBossMusic = null;
        }
        EntityWormSegment activeHead = this.findActiveHead();
        if (activeHead != null) {
            if (this.currentBossMusic != null && this.currentBossMusic.entity != activeHead) {
                this.currentBossMusic.stop();
                this.currentBossMusic = null;
            }
            if (this.currentBossMusic == null) {
                this.startBossMusic(activeHead);
            }
        } else {
            if (this.currentBossMusic != null && !this.currentBossMusic.isDonePlaying()) {
                this.currentBossMusic.beginFadeOut();
            }
            if (this.currentBossMusic != null && this.currentBossMusic.isDonePlaying()) {
                this.currentBossMusic = null;
            }
        }
    }

    public void onPlayerDied() {
        this.hardStopBossMusic();
        this.invalidateHeadCache();
    }

    public boolean isPlayingBossMusic() {
        return this.currentBossMusic != null && !this.currentBossMusic.isDonePlaying();
    }

    private EntityWormSegment findActiveHead() {
        if (this.mc.theWorld == null || this.mc.thePlayer == null) {
            return null;
        }
        if (this.cachedWorld != this.mc.theWorld || this.cachedPlayer != this.mc.thePlayer) {
            this.cachedWorld = this.mc.theWorld;
            this.cachedPlayer = this.mc.thePlayer;
            this.cachedActiveHead = null;
            this.headScanCooldown = 0;
        }
        if (this.isActiveHead(this.cachedActiveHead)) {
            return this.cachedActiveHead;
        }
        if (this.cachedActiveHead != null) {
            this.cachedActiveHead = null;
            this.headScanCooldown = 0;
        }
        if (this.headScanCooldown > 0) {
            --this.headScanCooldown;
            return null;
        }

        this.headScanCooldown = HEAD_SCAN_INTERVAL_TICKS;
        AxisAlignedBB bounds = this.mc.thePlayer.boundingBox.expand(
                BOSS_MUSIC_RANGE,
                8.0D,
                BOSS_MUSIC_RANGE
        );
        List<EntityWormSegment> candidates = this.mc.theWorld.getEntitiesWithinAABB(EntityWormSegment.class, bounds);
        EntityWormSegment closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (EntityWormSegment candidate : candidates) {
            if (!this.isActiveHead(candidate)) {
                continue;
            }
            double distance = candidate.getDistanceSqToEntity(this.mc.thePlayer);
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = candidate;
            }
        }
        this.cachedActiveHead = closest;
        return closest;
    }

    private boolean isActiveHead(EntityWormSegment segment) {
        return segment != null
                && segment.worldObj == this.mc.theWorld
                && segment.segNumber == 0
                && !segment.isDead
                && segment.getHealth() > 0.0f
                && Math.abs(segment.posY - this.mc.thePlayer.posY) <= 8.0D
                && segment.getDistanceSqToEntity(this.mc.thePlayer) <= BOSS_MUSIC_RANGE * BOSS_MUSIC_RANGE;
    }

    private void startBossMusic(EntityWormSegment head) {
        ResourceLocation soundLoc = new ResourceLocation(WYRM_BOSS_SOUND);
        this.currentBossMusic = new WyrmBossMusicSound(head, soundLoc, 1.0f, 1.0f);
        this.mc.getSoundHandler().playSound(this.currentBossMusic);
    }

    private void hardStopBossMusic() {
        if (this.currentBossMusic != null) {
            this.currentBossMusic.stop();
            this.currentBossMusic = null;
        }
    }

    private void invalidateHeadCache() {
        this.cachedWorld = null;
        this.cachedPlayer = null;
        this.cachedActiveHead = null;
        this.headScanCooldown = 0;
    }
}
