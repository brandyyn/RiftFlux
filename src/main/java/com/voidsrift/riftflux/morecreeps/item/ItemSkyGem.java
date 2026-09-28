package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Map;
import java.util.WeakHashMap;

public class ItemSkyGem extends CreepsItem {
    private static final double floatMaxCycle = 0.2199999988079071D;

    /**
     * 1.12.2 kept the float state in fields of the single item instance, so every player (and both logical
     * sides in single player) shared one jump boost and float cycle. The state is now per player, with one
     * map per logical side because the integrated server and the client tick on different threads.
     */
    private static final Map<EntityPlayer, FloatState> CLIENT_STATES = new WeakHashMap<EntityPlayer, FloatState>();
    private static final Map<EntityPlayer, FloatState> SERVER_STATES = new WeakHashMap<EntityPlayer, FloatState>();

    private static final class FloatState {
        private float jumpBoost;
        private int usage = 100;
        private double floatCycle;
        private int floatDir = 1;
    }

    public ItemSkyGem() {
        super("sky_gem", "gem5");
        setMaxStackSize(1);
        setMaxDamage(ItemsConfig.SKY_GEM_DURABILITY);
    }

    private static FloatState getState(EntityPlayer player) {
        Map<EntityPlayer, FloatState> states = player.worldObj.isRemote ? CLIENT_STATES : SERVER_STATES;
        FloatState state = states.get(player);
        if (state == null) {
            state = new FloatState();
            states.put(player, state);
        }
        return state;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        FloatState state = getState(player);

        player.playSound(CreepsSounds.skyGemUpSound, 1.0F, 1.0F);
        state.usage -= 10;
        if (state.usage < 0) {
            state.usage = 200;
            if (!world.isRemote) {
                stack.damageItem(1, player);
            }
        }

        state.jumpBoost = 1.0F;
        state.floatCycle = 0.0D;
        state.floatDir = 1;

        double d = -MathHelper.sin((player.rotationYaw * (float) Math.PI) / 180.0F);
        double d1 = MathHelper.cos((player.rotationYaw * (float) Math.PI) / 180.0F);
        player.motionX += d * 0.5D;
        player.motionZ += d1 * 0.5D;
        player.fallDistance = -25.0F;
        return stack;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isSelected) {
        super.onUpdate(stack, world, entity, slot, isSelected);

        if (!(entity instanceof EntityPlayer)) {
            return;
        }

        EntityPlayer player = (EntityPlayer) entity;
        if (player.onGround) {
            player.fallDistance = 0.0F;
        }

        if (!isSelected) {
            return;
        }

        FloatState state = getState(player);
        player.fallDistance = -25.0F;

        if (player.isSwingInProgress) {
            player.playSound(CreepsSounds.skyGemDownSound, 0.6F, 1.0F);
            state.jumpBoost = -0.35F;
            player.fallDistance = -15.0F;
        }

        if (world.isRemote) {
            // 1.2.5 blue CREEPSFxSmoke puff around the player (eye height minus 0.5).
            CreepsEffects.spawn(world, CreepsEffects.Effect.SMOKE,
                    player.posX + itemRand.nextGaussian() * 0.5D - itemRand.nextGaussian() * 0.5D,
                    player.boundingBox.minY + 1.12D + itemRand.nextGaussian() * 0.5D - itemRand.nextGaussian() * 0.5D,
                    player.posZ + itemRand.nextGaussian() * 0.5D - itemRand.nextGaussian() * 0.5D,
                    0.0D, 0.0D, 0.0D, CreepsParticleParts.BLUE, 0.55F);
        }

        if (player.onGround) {
            state.floatDir = 1;
            state.floatCycle = 0.0D;
        }

        if (state.usage-- < 0) {
            state.usage = 200;
            stack.damageItem(1, player);
        }

        if (state.floatDir > 0) {
            state.floatCycle += 0.026499999687075615D;
            if (state.floatCycle > floatMaxCycle) {
                state.floatDir *= -1;
                player.fallDistance -= 1.5F;
            }
        } else {
            state.floatCycle -= 0.0099999997764825821D;
            if (state.floatCycle < -floatMaxCycle) {
                state.floatDir *= -1;
                player.fallDistance -= 1.5F;
            }
        }

        player.posY -= state.floatCycle;
        player.motionY = state.floatCycle + (double) state.jumpBoost;

        if (state.jumpBoost > 0.0F) {
            state.jumpBoost -= 0.055F;
        }
        if (state.jumpBoost < 0.0F) {
            state.jumpBoost += 0.055F;
        }
    }
}
