package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.carvablepumpkins.CarvablePumpkinsContent;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Converts existing vanilla pumpkins at interaction, without chunk scans. */
@Mixin(Block.class)
public abstract class MixinBlock_NormalPumpkinActivation {
    @Inject(method="onBlockActivated",at=@At("HEAD"),cancellable=true)
    private void riftflux$activateExistingPumpkin(World world,int x,int y,int z,EntityPlayer player,int side,float hitX,float hitY,float hitZ,CallbackInfoReturnable<Boolean> ci) {
        if ((Object)this!=Blocks.pumpkin || side<2 || side>5) return;
        if (!CarvablePumpkinsContent.canInteract(player.getCurrentEquippedItem())) return;
        if (!player.canPlayerEdit(x,y,z,side,player.getCurrentEquippedItem()) || !world.canMineBlock(player,x,y,z)) return;
        if (world.isRemote) { ci.setReturnValue(true);return; }
        ci.setReturnValue(CarvablePumpkinsContent.activate(world,x,y,z,player,side));
    }
}
