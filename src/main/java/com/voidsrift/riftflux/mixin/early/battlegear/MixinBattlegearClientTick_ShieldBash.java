package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.client.settings.KeyBinding;
import cpw.mods.fml.client.registry.ClientRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Removes Battlegear's separate Special keybind when attack-bash is enabled. */
@Pseudo
@Mixin(targets = "mods.battlegear2.client.BattlegearClientTickHandeler", remap = false)
public abstract class MixinBattlegearClientTick_ShieldBash {
    @Redirect(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lcpw/mods/fml/client/registry/ClientRegistry;registerKeyBinding(Lnet/minecraft/client/settings/KeyBinding;)V",
                    ordinal = 1
            ),
            remap = false,
            // The Backhand edition only registers the special key binding,
            // so it has no second registration for this redirect to replace.
            require = 0
    )
    private void riftflux$skipSpecialKeyBinding(KeyBinding keyBinding) {
        if (!ModConfig.battlegearShieldBashOnAttack) {
            ClientRegistry.registerKeyBinding(keyBinding);
        }
    }
}
