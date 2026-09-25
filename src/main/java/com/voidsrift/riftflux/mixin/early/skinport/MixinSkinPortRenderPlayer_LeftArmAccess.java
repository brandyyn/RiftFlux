package com.voidsrift.riftflux.mixin.early.skinport;

import com.voidsrift.riftflux.client.skinport.SkinPortRenderFlagsAccess;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = {
        "lain.mods.skinport.impl.forge.SkinPortRenderPlayer",
        "lain.mods.skinport.impl.forge.compat.SkinPortRenderPlayer_MPM",
        "lain.mods.skinport.impl.forge.compat.SkinPortRenderPlayer_RPA"
}, remap = false)
@Pseudo
public abstract class MixinSkinPortRenderPlayer_LeftArmAccess implements SkinPortRenderFlagsAccess {
    @Invoker(value = "getFlags", remap = false)
    protected abstract int riftflux$invokeGetFlags(EntityPlayer player);

    @Override
    @Unique
    public int riftflux$getSkinCustomizationFlags(EntityPlayer player) {
        return this.riftflux$invokeGetFlags(player);
    }
}
