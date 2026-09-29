package com.voidsrift.riftflux.mixin.late.waila;

import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.util.StatCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Waila 1.9.7 shows a mob spawner as "Monster Spawner (&lt;entity id&gt;)" with the raw registry id, which only reads well
 * for vanilla mobs ("Zombie"); modded mobs showed ids such as {@code riftflux.morecreeps.castleguard}. This shows the
 * translated entity name instead, falling back to the id when the entity has no name.
 */
@Pseudo
@Mixin(targets = "mcp.mobius.waila.addons.vanillamc.HUDHandlerVanilla", remap = false)
public abstract class MixinHUDHandlerVanilla_SpawnerName {
    @Redirect(
            method = "getWailaHead",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/tileentity/MobSpawnerBaseLogic;func_98276_e()Ljava/lang/String;",
                    remap = false
            ),
            require = 0
    )
    private String riftflux$translatedSpawnerName(MobSpawnerBaseLogic logic) {
        String id = logic.getEntityNameToSpawn();
        String key = "entity." + id + ".name";
        return StatCollector.canTranslate(key) ? StatCollector.translateToLocal(key) : id;
    }
}
