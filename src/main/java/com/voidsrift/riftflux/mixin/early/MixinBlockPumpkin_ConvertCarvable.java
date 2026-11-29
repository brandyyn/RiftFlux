package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.carvablepumpkins.CarvablePumpkinsContent;
import com.voidsrift.riftflux.carvablepumpkins.TileEntityCarvablePumpkin;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.util.IIcon;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import java.util.ArrayList;

/** Normal pumpkin placements enter the carvable lifecycle; lanterns are separate. */
@Mixin(BlockPumpkin.class)
public abstract class MixinBlockPumpkin_ConvertCarvable extends Block {
    protected MixinBlockPumpkin_ConvertCarvable() { super(Material.gourd); }
    @Inject(method = "getIcon(II)Lnet/minecraft/util/IIcon;", at = @At("HEAD"), cancellable = true)
    private void riftflux$blankNormalSides(int side,int metadata,CallbackInfoReturnable<IIcon> ci) {
        if ((Object)this == Blocks.pumpkin && side >= 2) ci.setReturnValue(blockIcon);
    }
    @Override public boolean hasTileEntity(int metadata) { return (Object)this==Blocks.pumpkin || super.hasTileEntity(metadata); }
    @Override public TileEntity createTileEntity(World world,int metadata) {
        return (Object)this==Blocks.pumpkin?new TileEntityCarvablePumpkin():super.createTileEntity(world,metadata);
    }
    // Route both vanilla pumpkins through the handler so alternate chunk
    // renderers use the same horizontal brightness as the vanilla backend.
    @Override public int getRenderType() { return (Object)this==Blocks.pumpkin||(Object)this==Blocks.lit_pumpkin?CarvablePumpkinsContent.renderId:super.getRenderType(); }
    @Override public int getLightValue(IBlockAccess world,int x,int y,int z) {
        if((Object)this!=Blocks.pumpkin) return super.getLightValue(world,x,y,z);
        TileEntity tile=world.getTileEntity(x,y,z);
        return tile instanceof TileEntityCarvablePumpkin&&((TileEntityCarvablePumpkin)tile).data.lit?15:0;
    }
    @Override public boolean removedByPlayer(World world,EntityPlayer player,int x,int y,int z,boolean willHarvest) {
        return ((Object)this==Blocks.pumpkin&&willHarvest)||super.removedByPlayer(world,player,x,y,z,willHarvest);
    }
    @Override public void harvestBlock(World world,EntityPlayer player,int x,int y,int z,int metadata) {
        if((Object)this!=Blocks.pumpkin) { super.harvestBlock(world,player,x,y,z,metadata);return; }
        try { super.harvestBlock(world,player,x,y,z,metadata); } finally { world.setBlockToAir(x,y,z); }
    }
    @Override public ArrayList<ItemStack> getDrops(World world,int x,int y,int z,int metadata,int fortune) {
        ArrayList<ItemStack> drops=super.getDrops(world,x,y,z,metadata,fortune);
        if((Object)this!=Blocks.pumpkin) return drops;
        TileEntityCarvablePumpkin tile=CarvablePumpkinsContent.tile(world,x,y,z);
        if(tile!=null) for(ItemStack stack:drops) tile.data.writeToItem(stack);
        return drops;
    }
    @Override public ItemStack getPickBlock(MovingObjectPosition hit,World world,int x,int y,int z,EntityPlayer player) {
        ItemStack stack=super.getPickBlock(hit,world,x,y,z,player);
        if((Object)this==Blocks.pumpkin&&stack!=null) {
            TileEntityCarvablePumpkin tile=CarvablePumpkinsContent.tile(world,x,y,z);
            if(tile!=null) tile.data.writeToItem(stack);
        }
        return stack;
    }
    @Inject(method = "onBlockPlacedBy", at = @At("TAIL"))
    private void riftflux$restoreNormalPumpkinItem(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack, CallbackInfo ci) {
        if ((Object)this != Blocks.pumpkin) return;
        TileEntityCarvablePumpkin tile = CarvablePumpkinsContent.tile(world,x,y,z);
        if (tile != null && tile.data.readFromItem(stack)) tile.changed();
    }
}
