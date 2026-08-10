package com.voidsrift.riftflux.invasion.wyrm;

import com.voidsrift.riftflux.invasion.wyrm.WyrmBossMusicSound;
import com.voidsrift.riftflux.invasion.wyrm.EntityWormSegment;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

@SideOnly(value=Side.CLIENT)
public class WyrmMusicTicker {
    private static final String WYRM_BOSS_SOUND = "riftflux:void_wyrm_boss_music";
    private static final double BOSS_MUSIC_RANGE = 256.0;
    private final Minecraft mc;
    private WyrmBossMusicSound currentBossMusic = null;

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
    }

    public boolean isPlayingBossMusic() {
        return this.currentBossMusic != null && !this.currentBossMusic.isDonePlaying();
    }

    private EntityWormSegment findActiveHead() {
        if (this.mc.theWorld == null || this.mc.thePlayer == null) {
            return null;
        }
        for (Object obj : this.mc.theWorld.loadedEntityList) {
            Entity entity = (Entity)obj;
            if (!(entity instanceof EntityWormSegment)) continue;
            EntityWormSegment seg = (EntityWormSegment)entity;
            if (seg.segNumber != 0 || seg.isDead || seg.getHealth() <= 0.0f) continue;
            double dist = seg.getDistanceToEntity(this.mc.thePlayer);
            if (dist > 256.0) {
                continue;
            }
            return seg;
        }
        return null;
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
}
