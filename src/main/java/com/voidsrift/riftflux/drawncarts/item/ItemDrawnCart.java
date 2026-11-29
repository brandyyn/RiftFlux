package com.voidsrift.riftflux.drawncarts.item;

import com.voidsrift.riftflux.drawncarts.entity.EntityDrawn;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/** Places a cart where the player looks, facing the player. Port of AstikorCarts' {@code CartItem}. */
public final class ItemDrawnCart extends Item {
    public interface Factory {
        EntityDrawn create(World world);
    }

    private final Factory factory;

    public ItemDrawnCart(Factory factory) {
        this.factory = factory;
        setMaxStackSize(1);
        setCreativeTab(CreativeTabs.tabTransport);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, true);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return stack;
        }
        Vec3 look = player.getLook(1.0F);
        List<?> entities = world.getEntitiesWithinAABBExcludingEntity(player, player.boundingBox
                .addCoord(look.xCoord * 5.0D, look.yCoord * 5.0D, look.zCoord * 5.0D).expand(1.0D, 1.0D, 1.0D));
        // As ItemBoat: the client player's posY is already at eye level (yOffset 1.62), the server player's is not.
        Vec3 eye = Vec3.createVectorHelper(player.posX, player.posY + 1.62D - player.yOffset, player.posZ);
        for (int i = 0; i < entities.size(); i++) {
            Entity entity = (Entity) entities.get(i);
            if (entity.canBeCollidedWith()) {
                float border = entity.getCollisionBorderSize();
                AxisAlignedBB box = entity.boundingBox.expand(border, border, border);
                if (box.isVecInside(eye)) {
                    return stack;
                }
            }
        }
        EntityDrawn cart = this.factory.create(world);
        cart.setPosition(hit.hitVec.xCoord, hit.hitVec.yCoord, hit.hitVec.zCoord);
        cart.rotationYaw = (player.rotationYaw + 180.0F) % 360.0F;
        cart.prevRotationYaw = cart.rotationYaw;
        if (!world.getCollidingBoundingBoxes(cart, cart.boundingBox.expand(0.1D, -0.1D, 0.1D)).isEmpty()) {
            return stack;
        }
        if (!world.isRemote) {
            world.spawnEntityInWorld(cart);
            world.playSoundAtEntity(cart, "riftflux:drawncarts.place", 0.75F, 0.8F);
        }
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        player.addStat(StatList.objectUseStats[Item.getIdFromItem(this)], 1);
        return stack;
    }
}
