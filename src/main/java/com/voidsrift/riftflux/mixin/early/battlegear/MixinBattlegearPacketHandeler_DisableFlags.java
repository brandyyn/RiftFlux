package com.voidsrift.riftflux.mixin.early.battlegear;

import java.util.Map;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.voidsrift.riftflux.ModConfig;

import mods.battlegear2.packet.AbstractMBPacket;
import mods.battlegear2.packet.BattlegearBannerPacket;
import mods.battlegear2.packet.BattlegearChangeHeraldryPacket;
import mods.battlegear2.packet.BattlegearPacketHandeler;

/** Removes Battlegear's flag and heraldry packet channels when that system is disabled. */
@Pseudo
@Mixin(value = BattlegearPacketHandeler.class, remap = false)
public abstract class MixinBattlegearPacketHandeler_DisableFlags {
    @Shadow
    @Final
    private Map<String, AbstractMBPacket> map;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false, require = 0)
    private void riftflux$disableFlagPackets(CallbackInfo ci) {
        if (ModConfig.battlegearDisableFlagSystem) {
            map.remove(BattlegearBannerPacket.packetName);
            map.remove(BattlegearChangeHeraldryPacket.packetName);
        }
    }
}
