package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraftforge.common.config.Configuration;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

/** Adds RiftFlux's Battlegear item disables before Battlegear registers items and recipes. */
@Pseudo
@Mixin(value = BattlegearConfig.class, remap = false)
public abstract class MixinBattlegearConfig_DisableItems {
    @Inject(
            method = "getConfig",
            at = @At(
                    value = "FIELD",
                    target = "Lmods/battlegear2/utils/BattlegearConfig;disabledItems:[Ljava/lang/String;",
                    opcode = Opcodes.PUTSTATIC,
                    shift = At.Shift.AFTER,
                    remap = false
            ),
            remap = false,
            require = 0
    )
    private static void riftflux$disableConfiguredItems(Configuration config, CallbackInfo ci) {
        if (ModConfig.battlegearDisableChainItem) {
            riftflux$addDisabledItem("chain");
        }
        if (ModConfig.battlegearDisableQuiver) {
            riftflux$addDisabledItem("quiver");
        }
        if (ModConfig.battlegearDisableFlagPoles) {
            riftflux$addDisabledItem("flagpole");
        }
        if (ModConfig.battlegearDisableFlagSystem) {
            riftflux$addDisabledItem("heraldric");
            riftflux$addDisabledItem("flagpole");
        }
    }

    @Inject(
            method = "getConfig",
            at = @At(
                    value = "FIELD",
                    target = "Lmods/battlegear2/utils/BattlegearConfig;mobBowIron:Lnet/minecraft/item/ItemBow;",
                    opcode = Opcodes.PUTSTATIC,
                    shift = At.Shift.AFTER,
                    remap = false
            ),
            remap = false,
            require = 0
    )
    private static void riftflux$disableIronBow(Configuration config, CallbackInfo ci) {
        if (ModConfig.battlegearDisableIronBow) {
            BattlegearConfig.mobBowIron = null;
        }
    }

    @Inject(
            method = "getConfig",
            at = @At(
                    value = "FIELD",
                    target = "Lmods/battlegear2/utils/BattlegearConfig;modBowDiamond:Lnet/minecraft/item/ItemBow;",
                    opcode = Opcodes.PUTSTATIC,
                    shift = At.Shift.AFTER,
                    remap = false
            ),
            remap = false,
            require = 0
    )
    private static void riftflux$disableDiamondBow(Configuration config, CallbackInfo ci) {
        if (ModConfig.battlegearDisableDiamondBow) {
            BattlegearConfig.modBowDiamond = null;
        }
    }

    private static void riftflux$addDisabledItem(String itemName) {
        String[] disabledItems = BattlegearConfig.disabledItems;
        for (String disabledItem : disabledItems) {
            if (itemName.equals(disabledItem)) {
                return;
            }
        }

        BattlegearConfig.disabledItems = Arrays.copyOf(disabledItems, disabledItems.length + 1);
        BattlegearConfig.disabledItems[disabledItems.length] = itemName;
    }
}
