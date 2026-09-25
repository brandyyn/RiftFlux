package com.voidsrift.riftflux.mixin.early.skinport;

import com.voidsrift.riftflux.client.skinport.SkinPortLeftArmwearAccess;
import net.minecraft.client.model.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = {
        "lain.mods.skinport.impl.forge.SkinPortModelPlayer",
        "lain.mods.skinport.impl.forge.compat.SkinPortModelPlayer_MPM",
        "lain.mods.skinport.impl.forge.compat.SkinPortModelPlayer_RPA"
}, remap = false)
@Pseudo
public abstract class MixinSkinPortModelPlayer_LeftArmAccess implements SkinPortLeftArmwearAccess {
    @Override
    @Accessor(value = "bipedLeftArmwear", remap = false)
    public abstract ModelRenderer riftflux$getLeftArmwear();
}
