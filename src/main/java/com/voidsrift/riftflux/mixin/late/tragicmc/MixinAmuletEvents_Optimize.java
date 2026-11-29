package com.voidsrift.riftflux.mixin.late.tragicmc;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.voidsrift.riftflux.compat.tragicmc.TragicAmuletSyncState;

import tragicneko.tragicmc.TragicMC;
import tragicneko.tragicmc.events.AmuletEvents;
import tragicneko.tragicmc.network.MessageAmulet;
import tragicneko.tragicmc.properties.PropertyAmulets;
import tragicneko.tragicmc.util.AmuletHelper;

/**
 * TragicMC's amulet player tick (every player, every tick):
 * <ul>
 * <li>sent a full amulet-inventory NBT packet to the player even when nothing changed. The inventory is still
 * serialized each tick (amulet stacks can be mutated in place, so no setter covers every change), but the packet is
 * only sent when the serialized tag differs from the last one sent to that player's amulet property.</li>
 * <li>stripped amulet modifiers by calling {@code func_111122_c()} (getModifiers, unnamed in MCP and therefore identical in dev and production) on every attribute, which builds a new HashSet of
 * all modifiers per attribute. The same modifiers are removed through the UUID-indexed {@code getModifier} lookup
 * and the original loop iterates an empty set.</li>
 * </ul>
 */
@Mixin(AmuletEvents.class)
public abstract class MixinAmuletEvents_Optimize {
    @Redirect(method = "onAmuletTick", at = @At(value = "INVOKE",
            target = "Ltragicneko/tragicmc/events/AmuletEvents;sendAmuletUpdateMessage(Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            remap = false), remap = false, require = 1)
    private void riftflux$sendOnlyOnChange(AmuletEvents self, EntityPlayerMP player) {
        PropertyAmulets amulets = PropertyAmulets.get(player);
        NBTTagCompound tag = new NBTTagCompound();
        amulets.saveNBTData(tag);
        TragicAmuletSyncState state = (TragicAmuletSyncState) amulets;
        if (tag.equals(state.riftflux$getLastSentAmuletTag())) {
            return;
        }
        state.riftflux$setLastSentAmuletTag(tag);
        MessageAmulet message = new MessageAmulet();
        message.tag = tag;
        TragicMC.net.sendTo(message, player);
    }

    @Redirect(method = "onAmuletTick", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/entity/ai/attributes/IAttributeInstance;func_111122_c()Ljava/util/Collection;"),
            remap = false, require = 1)
    private Collection<?> riftflux$removeAmuletModifiersByUuid(IAttributeInstance instance) {
        UUID[] uuids = AmuletHelper.uuids;
        for (int i = 0; i < uuids.length; i++) {
            AttributeModifier modifier = instance.getModifier(uuids[i]);
            if (modifier != null) {
                instance.removeModifier(modifier);
            }
        }
        return Collections.emptySet();
    }
}
