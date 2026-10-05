package com.voidsrift.riftflux.mixin.late.vortex;

import com.artur114.armoredarms.client.modelrender.armor.ArmModelManagerArmor;
import com.artur114.armoredarms.client.util.ItemStackAA;
import com.artur114.armoredarms.client.util.TextureEnchant;
import com.artur114.armoredarms.core.util.ITexture;
import com.voidsrift.riftflux.vortex.lib.helper.ArmoredArmsGlintHelper;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = ArmModelManagerArmor.class, remap = false)
public abstract class MixinArmoredArmsArmorModelManager {
    @Shadow
    public ItemStackAA stack;

    @Inject(method = "newTextureList", at = @At("HEAD"), cancellable = true)
    private void riftflux$useCustomGlintTextureEligibility(CallbackInfoReturnable<List<ITexture>> cir) {
        ItemStack armorStack = ArmoredArmsGlintHelper.setCurrentArmorStack(this.stack == null ? null : this.stack.stack());
        if (ArmoredArmsGlintHelper.isNullGlint(armorStack)) {
            cir.setReturnValue(new ArrayList<ITexture>());
        } else if (ArmoredArmsGlintHelper.hasVisibleCustomGlint(armorStack)) {
            List<ITexture> textures = new ArrayList<ITexture>(2);
            textures.add(TextureEnchant.FIRST);
            textures.add(TextureEnchant.SECOND);
            cir.setReturnValue(textures);
        }
    }
}
