package com.voidsrift.riftflux.mixin.early.battlegear;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;

/**
 * Ports Battlegear's safe Ender Arrow ground-hit path without editing its JAR.
 *
 * The original path removes the targeted block directly and manufactures an
 * ItemStack from it. That bypasses protection/harvest hooks and can put an
 * invalid stack into a player's inventory. Keep the normal teleport path in
 * Battlegear, but replace only the sneaking-player block path with the Forge
 * harvest sequence used by the maintained fork.
 */
@Mixin(targets = "mods.battlegear2.items.arrows.EntityEnderArrow", remap = false)
public abstract class MixinEntityEnderArrow_SafeGroundHit {

    @Inject(method = "onHitGround(III)V", at = @At("HEAD"), cancellable = true)
    private void riftflux$replaceUnsafeGroundHit(int x, int y, int z, CallbackInfo ci) {
        EntityArrow arrow = (EntityArrow) (Object) this;
        World world = arrow.worldObj;
        Entity shooter = arrow.shootingEntity;
        // Ground-hit handling is authoritative on the server. The original
        // implementation also mutates the client world, which can diverge
        // before the server sends the real block state.
        if (world.isRemote) {
            arrow.setDead();
            ci.cancel();
            return;
        }

        if (!(shooter instanceof EntityPlayer) || !shooter.isSneaking()) {
            return;
        }

        arrow.setDead();
        ci.cancel();

        EntityPlayer player = (EntityPlayer) shooter;
        if (!(player instanceof EntityPlayerMP)) {
            return;
        }
        if (!world.getGameRules().getGameRuleBooleanValue("doTileDrops")) {
            return;
        }

        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        if (!riftflux$canHarvestBlock(world, block, x, y, z)) {
            return;
        }

        EntityPlayerMP playerMP = (EntityPlayerMP) player;
        if (ForgeHooks.onBlockBreakEvent(
                world,
                playerMP.theItemInWorldManager.getGameType(),
                playerMP,
                x,
                y,
                z
        ).isCanceled()) {
            return;
        }

        ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
        if (block.canSilkHarvest(world, player, x, y, z, meta)) {
            ItemStack silkDrop = riftflux$createSilkTouchDrop(block, meta);
            if (silkDrop != null) {
                drops.add(silkDrop);
            }
        } else {
            drops.addAll(block.getDrops(world, x, y, z, meta, 0));
        }
        if (drops.isEmpty()) {
            return;
        }

        block.onBlockHarvested(world, x, y, z, meta, player);
        if (!block.removedByPlayer(world, player, x, y, z, true)) {
            return;
        }
        block.onBlockDestroyedByPlayer(world, x, y, z, meta);
        world.setBlockToAir(x, y, z);

        for (ItemStack drop : drops) {
            if (drop == null || drop.getItem() == null) {
                continue;
            }
            if (player.inventory.addItemStackToInventory(drop)) {
                continue;
            }
            EntityItem entityItem = ForgeHooks.onPlayerTossEvent(player, drop, true);
            if (entityItem != null) {
                entityItem.delayBeforeCanPickup = 0;
                entityItem.func_145797_a(player.getCommandSenderName());
            }
        }
    }

    @Unique
    private static boolean riftflux$canHarvestBlock(World world, Block block, int x, int y, int z) {
        if (block == null || block == Blocks.air || block == Blocks.bedrock
                || block.getBlockHardness(world, x, y, z) < 0.0F) {
            return false;
        }
        return true;
    }

    @Unique
    private static ItemStack riftflux$createSilkTouchDrop(Block block, int meta) {
        Item item = Item.getItemFromBlock(block);
        if (item == null) {
            return null;
        }
        return new ItemStack(item, 1, item.getHasSubtypes() ? meta : 0);
    }
}
