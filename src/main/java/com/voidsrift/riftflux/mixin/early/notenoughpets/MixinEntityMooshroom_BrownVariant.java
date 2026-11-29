package com.voidsrift.riftflux.mixin.early.notenoughpets;

import com.voidsrift.riftflux.notenoughpets.MooshroomVariant;
import net.minecraft.block.BlockBush;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.init.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Brown mooshrooms: the colour, calves taking after a random parent, and brown mushrooms when sheared. */
@Mixin(EntityMooshroom.class)
public abstract class MixinEntityMooshroom_BrownVariant implements MooshroomVariant {
    @Unique
    private int riftflux$mooshroomType;

    @Override
    public int riftflux$getMooshroomType() {
        return riftflux$mooshroomType;
    }

    @Override
    public void riftflux$setMooshroomType(int type) {
        riftflux$mooshroomType = type;
    }

    @Inject(method = "createChild(Lnet/minecraft/entity/EntityAgeable;)Lnet/minecraft/entity/passive/EntityMooshroom;",
            at = @At("RETURN"))
    private void riftflux$inheritColour(EntityAgeable other, CallbackInfoReturnable<EntityMooshroom> cir) {
        EntityMooshroom calf = cir.getReturnValue();
        if (calf == null) return;
        EntityMooshroom self = (EntityMooshroom) (Object) this;
        int type = other instanceof MooshroomVariant && self.getRNG().nextBoolean()
                ? ((MooshroomVariant) other).riftflux$getMooshroomType() : riftflux$mooshroomType;
        ((MooshroomVariant) calf).riftflux$setMooshroomType(type);
    }

    /** onSheared is Forge's IShearable method (not obfuscated); the mushroom field is vanilla. */
    @Redirect(method = "onSheared", remap = false,
            at = @At(value = "FIELD", target = "Lnet/minecraft/init/Blocks;red_mushroom:Lnet/minecraft/block/BlockBush;", remap = true))
    private BlockBush riftflux$shearedMushroom() {
        return riftflux$mooshroomType == BROWN ? Blocks.brown_mushroom : Blocks.red_mushroom;
    }
}
