package com.voidsrift.riftflux.combat;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.BackhandCompat;
import com.voidsrift.riftflux.compat.BattlegearCompat;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import zairus.worldexplorer.archery.items.LongBow;

import java.util.ArrayDeque;

/**
 * Resolves the bow that actually fired a projectile.  Battlegear and Backhand
 * can fire from a dedicated offhand stack while {@link EntityLivingBase#getHeldItem()}
 * still points at the normal hotbar stack, so projectile centering cannot use
 * the vanilla held-item accessor alone.
 */
public final class BowCenteringHelper {
    /**
     * Battlegear dispatches ArrowLooseEvent listeners from inside a bow's
     * release method.  Each listener may temporarily publish the event bow;
     * a single ThreadLocal value let the inner listener erase the outer bow
     * before the Battlegear bow constructed its vanilla arrow.  Keep scoped
     * release contexts as a stack so nested hooks restore their caller.
     */
    private static final ThreadLocal<ArrayDeque<FiringBowContext>> FIRING_BOW =
            new ThreadLocal<ArrayDeque<FiringBowContext>>();

    private BowCenteringHelper() {
    }

    /** Marks the stack that is currently constructing a projectile. */
    public static void setFiringBow(EntityLivingBase shooter, ItemStack bow) {
        setFiringBow(shooter, bow, true);
    }

    /**
     * Marks a release stack and whether it came from the bow's own release
     * callback. EntityPlayer.stopUsingItem only exposes its generic item-use
     * stack, which can still be the main hand while Battlegear releases its
     * selected left-hand weapon.
     */
    public static void setFiringBow(EntityLivingBase shooter, ItemStack bow, boolean authoritative) {
        ArrayDeque<FiringBowContext> contexts = FIRING_BOW.get();
        if (contexts == null) {
            contexts = new ArrayDeque<FiringBowContext>();
            FIRING_BOW.set(contexts);
        }
        contexts.push(new FiringBowContext(shooter, isBow(bow) ? bow : null, authoritative));
    }

    /** Restores the caller's release context after the owning callback returns. */
    public static void clearFiringBow() {
        ArrayDeque<FiringBowContext> contexts = FIRING_BOW.get();
        if (contexts == null || contexts.isEmpty()) {
            return;
        }
        contexts.pop();
        if (contexts.isEmpty()) {
            FIRING_BOW.remove();
        }
    }

    /** Returns true when the effective firing bow is Rift Explorer's longbow. */
    public static boolean isLongBowSource(EntityLivingBase shooter) {
        ItemStack bow = getEffectiveBow(shooter);
        return bow != null && bow.getItem() instanceof LongBow;
    }

    /** Selects the normal-bow or longbow center setting for an arrow. */
    public static boolean shouldCenterArrow(EntityLivingBase shooter) {
        return shouldCenterArrow(shooter, getEffectiveBow(shooter));
    }

    /**
     * Selects the centering setting from the stack that actually released the
     * arrow.  This overload is important for Battlegear: its weapon-set bow
     * is not necessarily the player's vanilla held stack while the release
     * event is being dispatched.
     */
    public static boolean shouldCenterArrow(EntityLivingBase shooter, ItemStack bow) {
        if (!isBow(bow)) {
            return false;
        }
        return isLongBow(bow)
                ? ModConfig.riftExplorerLongbowArrowsFromScreenCenter
                : ModConfig.bowArrowsFromScreenCenter;
    }

    /** Selects the Rift Explorer special-arrow center setting. */
    public static boolean shouldCenterRiftExplorerArrow(EntityLivingBase shooter) {
        return shouldCenterArrow(shooter);
    }

    /** Selects the first-person hiding distance for a centered arrow. */
    public static double getArrowRenderDistance(EntityLivingBase shooter) {
        return getArrowRenderDistance(shooter, getEffectiveBow(shooter));
    }

    public static double getArrowRenderDistance(EntityLivingBase shooter, ItemStack bow) {
        return isLongBow(bow)
                ? ModConfig.riftExplorerLongbowProjectileRenderDistance
                : ModConfig.bowProjectileRenderDistance;
    }

    /**
     * Applies the screen-centre spawn position to arrows created by a
     * Battlegear quiver.  QuiverArrowRegistry can return arbitrary
     * EntityArrow subclasses, so they do not all pass through vanilla's
     * EntityArrow(World, shooter, power) constructor hook.
     */
    public static void centerArrowIfConfigured(EntityArrow arrow, EntityLivingBase shooter) {
        centerArrowIfConfigured(arrow, shooter, getEffectiveBow(shooter));
    }

    /** Applies centering using an explicitly captured release bow. */
    public static void centerArrowIfConfigured(
            EntityArrow arrow,
            EntityLivingBase shooter,
            ItemStack bow
    ) {
        if (arrow == null || shooter == null || !isBow(bow)) {
            return;
        }
        boolean centered = shouldCenterArrow(shooter, bow);
        rememberCentering(arrow, shooter, bow);
        if (!centered) {
            return;
        }
        setArrowPositionAtScreenCenter(arrow, shooter);
    }

    /**
     * Returns Battlegear's currently selected left-hand bow, when one is
     * equipped. World insertion is the last common point for custom release
     * methods which do not expose their ItemStack to the regular release
     * hooks.
     */
    public static ItemStack getBattlegearOffhandBow(EntityLivingBase shooter) {
        if (!(shooter instanceof EntityPlayer)) {
            return null;
        }
        EntityPlayer player = (EntityPlayer) shooter;
        if (!BattlegearCompat.isBattlemode(player)) {
            return null;
        }
        ItemStack offhand = BattlegearCompat.getOffhandItem(player);
        return isBow(offhand) ? offhand : null;
    }

    /** Returns the BG offhand only while that exact stored stack is being used. */
    public static ItemStack getBattlegearOffhandUseBow(EntityLivingBase shooter) {
        ItemStack offhand = getBattlegearOffhandBow(shooter);
        if (offhand == null || !(shooter instanceof EntityPlayer)) {
            return null;
        }
        EntityPlayer player = (EntityPlayer) shooter;
        return player.isUsingItem() && player.getItemInUse() == offhand ? offhand : null;
    }

    /** Centers both the current and interpolation origins to prevent an offhand launch smear. */
    public static void setArrowPositionAtScreenCenter(EntityArrow arrow, EntityLivingBase shooter) {
        double x = shooter.posX;
        double y = shooter.posY + (double) shooter.getEyeHeight();
        double z = shooter.posZ;
        arrow.setPosition(x, y, z);
        // EntityArrow is constructed at the weapon-side origin. Updating only
        // posX/Y/Z leaves its previous render position at that hand, so the
        // first rendered frame still appears to launch from the side.
        arrow.prevPosX = x;
        arrow.prevPosY = y;
        arrow.prevPosZ = z;
        arrow.lastTickPosX = x;
        arrow.lastTickPosY = y;
        arrow.lastTickPosZ = z;
    }

    /** Stores the release-time setting, including disabled settings, on the projectile. */
    public static void rememberCentering(EntityArrow arrow, EntityLivingBase shooter, ItemStack bow) {
        if (arrow != null && shooter != null && isBow(bow) && arrow instanceof CenteredArrowState) {
            CenteredArrowState state = (CenteredArrowState) arrow;
            state.riftFlux$setCenteredByConfig(
                    shouldCenterArrow(shooter, bow),
                    getArrowRenderDistance(shooter, bow));
        }
    }

    /** Returns the bow captured for the current nested arrow-construction call. */
    public static ItemStack getFiringBow(EntityLivingBase shooter) {
        ArrayDeque<FiringBowContext> contexts = FIRING_BOW.get();
        if (contexts == null || contexts.isEmpty()) {
            return null;
        }
        for (FiringBowContext context : contexts) {
            if (context.shooter == shooter) {
                if (!context.authoritative) {
                    continue;
                }
                return isBow(context.bow) ? context.bow : null;
            }
        }
        return null;
    }

    /** Finds the bow stack that owns the current firing action. */
    public static ItemStack getEffectiveBow(EntityLivingBase shooter) {
        if (!(shooter instanceof EntityPlayer)) {
            return shooter == null ? null : shooter.getHeldItem();
        }

        EntityPlayer player = (EntityPlayer) shooter;

        ItemStack firingBow = getFiringBow(shooter);
        if (firingBow != null) {
            return firingBow;
        }

        // Backhand marks the offhand action explicitly. Prefer it over the
        // ordinary hotbar stack while the offhand bow is being used.
        if (BackhandCompat.isAvailable()
                && (BackhandCompat.isUsingOffhand(player)
                || BackhandCompat.isOffhandItemInUse(player))) {
            ItemStack offhand = BackhandCompat.getOffhandItem(player);
            if (isBow(offhand)) {
                return offhand;
            }
        }

        // Battlegear's selected weapon slot is the actual left-hand item. Its
        // use path does not reliably publish that stack through vanilla's
        // itemInUse/held-item accessors, so resolve it before those fallbacks.
        // Bow release hooks above remain authoritative when the main hand fired.
        ItemStack battlegearOffhand = getBattlegearOffhandBow(player);
        if (battlegearOffhand != null) {
            return battlegearOffhand;
        }

        // Vanilla's active-use stack is useful for non-Battlegear custom bows.
        ItemStack inUse = player.getItemInUse();
        if (isBow(inUse)) {
            return inUse;
        }

        ItemStack mainhand = player.getHeldItem();
        if (isBow(mainhand)) {
            return mainhand;
        }

        ItemStack offhand = BattlegearCompat.getOffhandItem(player);
        if (isBow(offhand) && player.isUsingItem()) {
            return offhand;
        }

        return mainhand;
    }

    private static boolean isLongBow(ItemStack bow) {
        return bow != null && bow.getItem() instanceof LongBow;
    }

    private static final class FiringBowContext {
        private final EntityLivingBase shooter;
        private final ItemStack bow;
        private final boolean authoritative;

        private FiringBowContext(EntityLivingBase shooter, ItemStack bow, boolean authoritative) {
            this.shooter = shooter;
            this.bow = bow;
            this.authoritative = authoritative;
        }
    }

    private static boolean isBow(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }
        return stack.getItem() instanceof ItemBow
                || stack.getItem().getItemUseAction(stack) == EnumAction.bow;
    }
}
