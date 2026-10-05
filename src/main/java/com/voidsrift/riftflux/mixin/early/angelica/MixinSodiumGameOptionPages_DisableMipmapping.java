package com.voidsrift.riftflux.mixin.early.angelica;

import com.google.common.collect.ImmutableList;
import me.jellysquid.mods.sodium.client.gui.options.Option;
import me.jellysquid.mods.sodium.client.gui.options.OptionGroup;
import me.jellysquid.mods.sodium.client.gui.options.OptionPage;
import net.minecraft.client.resources.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = {
        "me.jellysquid.mods.sodium.client.gui.SodiumGameOptionPages",
        "jss.notfine.gui.NotFineGameOptionPages"
}, remap = false)
public abstract class MixinSodiumGameOptionPages_DisableMipmapping {
    // Angelica's Sodium UI puts this in quality(); its NotFine UI uses
    // general(). Each target legitimately lacks one of these methods.
    @Inject(method = {"quality", "general"}, at = @At("RETURN"), cancellable = true, require = 0)
    private static void riftflux$removeMipmapControl(CallbackInfoReturnable<OptionPage> cir) {
        OptionPage page = cir.getReturnValue();
        String mipmapName = I18n.format("options.mipmapLevels");
        ImmutableList.Builder<OptionGroup> groups = ImmutableList.builder();
        for (OptionGroup group : page.getGroups()) {
            OptionGroup.Builder filtered = OptionGroup.createBuilder();
            int retained = 0;
            for (Option<?> option : group.getOptions()) {
                if (!mipmapName.equals(option.getName())) {
                    filtered.add(option);
                    retained++;
                }
            }
            if (retained > 0) {
                groups.add(filtered.build());
            }
        }
        cir.setReturnValue(new OptionPage(page.getName(), groups.build()));
    }
}
