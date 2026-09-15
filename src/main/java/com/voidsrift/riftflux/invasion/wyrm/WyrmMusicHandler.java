package com.voidsrift.riftflux.invasion.wyrm;

import com.voidsrift.riftflux.invasion.wyrm.WyrmMusicTicker;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.sound.PlaySoundEvent17;

@SideOnly(value=Side.CLIENT)
public class WyrmMusicHandler {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final WyrmMusicTicker musicTicker = new WyrmMusicTicker(this.mc);
    private boolean wasAlive = true;

    @SubscribeEvent
    @SideOnly(value=Side.CLIENT)
    public void onClientTick(TickEvent.ClientTickEvent event) {
        boolean aliveNow;
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (this.mc.thePlayer == null) {
            this.wasAlive = true;
            return;
        }
        boolean bl = aliveNow = this.mc.thePlayer.getHealth() > 0.0f;
        if (this.wasAlive && !aliveNow) {
            this.musicTicker.onPlayerDied();
        }
        this.wasAlive = aliveNow;
        if (!this.mc.isGamePaused()) {
            this.musicTicker.update();
        }
    }

    @SubscribeEvent
    @SideOnly(value=Side.CLIENT)
    public void onPlaySound(PlaySoundEvent17 event) {
        ISound sound = event.result;
        if (sound == null) {
            return;
        }
        if (event.category != SoundCategory.MUSIC) {
            return;
        }
        if (this.musicTicker.isPlayingBossMusic()) {
            ResourceLocation location = sound.getPositionedSoundLocation();
            if (location == null
                    || !"riftflux".equals(location.getResourceDomain())
                    || !"void_wyrm_boss_music".equals(location.getResourcePath())) {
                event.result = null;
            }
        }
    }
}
