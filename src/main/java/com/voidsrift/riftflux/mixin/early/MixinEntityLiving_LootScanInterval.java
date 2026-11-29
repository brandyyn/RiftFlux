package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Mobs that can pick up loot (some zombies and skeletons, many modded mobs) looked up the mobGriefing rule by name and
 * searched for nearby items every tick. They now do both every MobLootPickupInterval ticks, staggered by entity ID so
 * mobs spread across ticks. The rule lookup is the last check before the search, so returning false on other ticks
 * skips the search too. Items lie still, so a mob next to one picks it up at most an interval later.
 */
@Mixin(EntityLiving.class)
public abstract class MixinEntityLiving_LootScanInterval {
    @WrapOperation(method = "onLivingUpdate", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/GameRules;getGameRuleBooleanValue(Ljava/lang/String;)Z"))
    private boolean riftflux$lootScanTick(GameRules rules, String rule, Operation<Boolean> original) {
        EntityLiving self = (EntityLiving) (Object) this;
        if ((self.ticksExisted + self.getEntityId()) % ModConfig.mobLootPickupInterval != 0) {
            return false;
        }
        return original.call(rules, rule);
    }
}
