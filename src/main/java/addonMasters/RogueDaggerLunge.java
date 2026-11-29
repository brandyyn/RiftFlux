package addonMasters;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.BackhandCompat;
import com.voidsrift.riftflux.compat.BattlegearCompat;
import com.voidsrift.riftflux.legendgear.LegendGearContent;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import de.rinonline.korinrpg.Helper.NBT.RINPlayer2;
import java.util.Collections;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import addonMasters.items.ItemRpgInvArmorRB;
import addonMasters.packets.PacketRogueDaggerDashParticles;
import com.voidsrift.riftflux.vortex.item.ItemButterflyKnife;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.nmccoy.legendgear.PlayerStarstatsExtension;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.entities.EntityGrindStar;
import com.voidsrift.riftflux.rpginventory.RpgInventoryBaubleBridge;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.handlers.ServerTickHandler;
import rpgInventory.item.armor.ItemRpgInvArmor;

/** Server-side movement and contact handling for Rogue Dagger right-click abilities. */
public final class RogueDaggerLunge {
    // Rogue Bash is deliberately separate from the two-dagger Star-Rail dash:
    // it is a short, grounded burst followed by an area-impact slam.
    /** Players whose air dash is spent until they land. Server thread only; replaces a per-tick NBT flag. */
    private static final Set<EntityPlayer> DASH_USED_PLAYERS = Collections.newSetFromMap(
            new WeakHashMap<EntityPlayer, Boolean>());
    private static final double ROGUE_BASH_SPEED = 0.9D;
    private static final int ROGUE_BASH_TICKS = 4;
    private static final double ROGUE_BASH_IMPACT_RADIUS = 1.35D;
    private static final double ROGUE_BASH_KNOCKBACK_MULTIPLIER = 1.5D;
    private static final float DUAL_DAGGER_ATTACK_ANIMATION_TICKS = 6.17284F;
    private static final int LEFT_CLICK_DAGGER_ATTACK_ANIMATION_TICKS = 7;
    private static final Map<EntityPlayer, BashState> ACTIVE =
            new WeakHashMap<EntityPlayer, BashState>();
    private static final Map<EntityPlayer, ClientDualDaggerAttackAnimation>
            CLIENT_DUAL_DAGGER_ATTACK_ANIMATIONS =
                    new WeakHashMap<EntityPlayer, ClientDualDaggerAttackAnimation>();
    private static final Map<EntityPlayer, ClientDaggerAttackAnimation>
            CLIENT_LEFT_CLICK_DAGGER_ATTACK_ANIMATIONS =
                    new WeakHashMap<EntityPlayer, ClientDaggerAttackAnimation>();
    private static final Set<EntityPlayer> SNEAK_CLICK_LATCHED = Collections.newSetFromMap(
            new WeakHashMap<EntityPlayer, Boolean>());
    private static final Set<EntityPlayer> CLIENT_SNEAK_CLICK_LATCHED = Collections.newSetFromMap(
            new WeakHashMap<EntityPlayer, Boolean>());
    private static boolean registered;

    private RogueDaggerLunge() {
    }

    public static void register() {
        if (!registered) {
            registered = true;
            FMLCommonHandler.instance().bus().register(new RogueDaggerLunge());
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new LandingReset());
        }
    }

    /**
     * Starts the applicable Rogue Dagger and/or Rogue Bash ability set.
     * Returning true also consumes the click on the client so ItemRpgInvArmor
     * does not move the dagger into the next empty RPGInventory slot.
     */
    public static boolean tryStart(EntityPlayer player) {
        if (player == null) {
            return false;
        }
        PlayerRpgInventory inventory = PlayerRpgInventory.get(player);
        ItemStack shieldStack = findAbilityShieldStack(player, inventory);
        boolean rogueBash = isRogueBash(shieldStack);
        // These are independent abilities. A Rogue Bash in the shield slot
        // must not hide a valid two-dagger loadout in the other hands.
        boolean dualDaggers = countRogueDaggers(player, shieldStack) >= 2;
        if (!dualDaggers && !rogueBash) {
            return false;
        }
        if (player.isSneaking()) {
            Set<EntityPlayer> clickLatch = player.worldObj.isRemote
                    ? CLIENT_SNEAK_CLICK_LATCHED : SNEAK_CLICK_LATCHED;
            if (!clickLatch.add(player)) {
                return true;
            }
        }
        if (player.worldObj.isRemote) {
            // Start the shared first-person slash locally. The idle check keeps
            // duplicate input callbacks from restarting the per-hand swings.
            if (dualDaggers && player.isSneaking()) {
                animateDualDaggerAttack(player, shieldStack);
            }
            return true;
        }
        double yaw = player.rotationYaw * Math.PI / 180.0D;
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);

        // Sneak-right-click is the dual-dagger close attack. When Rogue Bash
        // is also equipped, execute both actions instead of selecting one.
        if (player.isSneaking()) {
            if (dualDaggers) {
                performDualDaggerAttack(player, shieldStack);
            }
            if (rogueBash && ServerTickHandler.tryStartGlobalCooldown(player,
                    ModConfig.rpgInventoryRogueDaggerDashCooldownTicks())) {
                startBash(player, forwardX, forwardZ, false);
            }
            return true;
        }

        // A dash that never left the ground produces no fall event; recharge lazily here instead.
        if (player.onGround && !DASH_USED_PLAYERS.isEmpty() && !hasPendingStarbeamChain(player)) {
            DASH_USED_PLAYERS.remove(player);
        }
        if (dualDaggers && DASH_USED_PLAYERS.contains(player)) {
            return true;
        }
        boolean dashReady = !dualDaggers || hasDashResources(player);
        if (dualDaggers && !dashReady && !rogueBash) {
            return true;
        }
        if (!ServerTickHandler.tryStartGlobalCooldown(player,
                ModConfig.rpgInventoryRogueDaggerDashCooldownTicks())) {
            return true;
        }

        if (dualDaggers && dashReady) {
            DASH_USED_PLAYERS.add(player);
            consumeDashResources(player);
        }
        if (rogueBash) {
            // Chain the long Star-Rail launch after the short Bash burst and
            // slam. If dash resources are unavailable, Bash still works alone.
            startBash(player, forwardX, forwardZ, dualDaggers && dashReady);
        } else {
            applyStarbeamLaunch(player, forwardX, forwardZ);
        }
        return true;
    }

    /** Clears the server-side crouch-click latch when the client releases use. */
    public static void releaseSneakClick(EntityPlayer player) {
        if (player != null && !player.worldObj.isRemote) {
            SNEAK_CLICK_LATCHED.remove(player);
        }
    }

    /** Called by the client input poller on the use-button release edge. */
    public static boolean releaseClientSneakClick(EntityPlayer player) {
        return player != null && CLIENT_SNEAK_CLICK_LATCHED.remove(player);
    }

    /** Starts the local first-person slash from the left-click input edge. */
    public static void startClientLeftClickAttackAnimation(EntityPlayer player) {
        if (player != null && player.worldObj.isRemote) {
            CLIENT_LEFT_CLICK_DAGGER_ATTACK_ANIMATIONS.put(player,
                    new ClientDaggerAttackAnimation(player.ticksExisted));
        }
    }

    /**
     * Starts only the local crouch X-slash from the use-button edge. Ability
     * execution remains on the normal item-use path; this is render state only.
     */
    public static void startClientDualDaggerAttackAnimation(EntityPlayer player) {
        if (player == null || !player.worldObj.isRemote || !player.isSneaking()) {
            return;
        }
        PlayerRpgInventory inventory = PlayerRpgInventory.get(player);
        ItemStack shieldStack = findAbilityShieldStack(player, inventory);
        if (countRogueDaggers(player, shieldStack) >= 2) {
            animateDualDaggerAttack(player, shieldStack);
        }
    }

    private static boolean startClientDualDaggerAttackAnimationIfIdle(EntityPlayer player) {
        ClientDualDaggerAttackAnimation activeAnimation =
                CLIENT_DUAL_DAGGER_ATTACK_ANIMATIONS.get(player);
        if (activeAnimation != null
                && player.ticksExisted - activeAnimation.startTick
                        < DUAL_DAGGER_ATTACK_ANIMATION_TICKS) {
            return false;
        }
        CLIENT_DUAL_DAGGER_ATTACK_ANIMATIONS.put(player,
                new ClientDualDaggerAttackAnimation(player.ticksExisted));
        return true;
    }

    /** Returns the local first-person slash envelope for a left-click attack. */
    public static float getClientLeftClickAttackProgress(EntityPlayer player,
            float partialTicks) {
        if (player == null || !player.worldObj.isRemote) {
            return 0.0F;
        }
        ClientDaggerAttackAnimation animation =
                CLIENT_LEFT_CLICK_DAGGER_ATTACK_ANIMATIONS.get(player);
        if (animation == null) {
            return 0.0F;
        }
        float progress = (player.ticksExisted - animation.startTick + partialTicks)
                / (float)LEFT_CLICK_DAGGER_ATTACK_ANIMATION_TICKS;
        if (progress >= 1.0F) {
            CLIENT_LEFT_CLICK_DAGGER_ATTACK_ANIMATIONS.remove(player);
            return 0.0F;
        }
        progress = Math.max(0.0F, progress);
        return (float)Math.sin(progress * Math.PI);
    }

    private static void startBash(EntityPlayer player, double forwardX, double forwardZ,
            boolean chainStarbeam) {
        ACTIVE.put(player, new BashState(forwardX, forwardZ, chainStarbeam));
        player.motionX = forwardX * ROGUE_BASH_SPEED;
        player.motionY = Math.min(player.motionY, 0.0D);
        player.motionZ = forwardZ * ROGUE_BASH_SPEED;
        player.velocityChanged = true;
    }

    /**
     * Performs one attack with each of the two dagger-bearing hand slots. A
     * shield-slot dagger is treated as the second hand when paired with the
     * mainhand or Backhand dagger. From behind, the Butterfly Knife's exact
     * backstab angle and armor-bypassing damage are applied as a bonus.
     */
    private static void performDualDaggerAttack(EntityPlayer player, ItemStack shieldStack) {
        EntityLivingBase target = findLookTarget(player);
        ItemStack[] attackStacks = getDualDaggerAttackStacks(player, shieldStack);
        if (attackStacks == null) {
            return;
        }
        ItemStack offhand = getAbilityOffhandItem(player);
        boolean offhandDagger = isRogueDagger(offhand);
        ItemRpgInvArmorRB dagger = (ItemRpgInvArmorRB)RpgMastersAddon.daggers;
        float damageMultiplier = configuredDualDaggerAttackDamageMultiplier();
        for (int i = 0; i < attackStacks.length; ++i) {
            if (target != null) {
                dagger.hitEntityWithDamageMultiplier(attackStacks[i], target, player,
                        damageMultiplier);
            }
            swingDualDaggerStack(player, attackStacks[i], shieldStack, offhand,
                    offhandDagger);
        }

        if (target == null) {
            return;
        }

        if (ItemButterflyKnife.isBackstabTarget(player, target)) {
            float damage = Math.max(0.0F, ModConfig.butterflyKnifeBackstabDamage);
            if (damage > 0.0F) {
                target.attackEntityFrom(
                        DamageSource.causePlayerDamage(player).setDamageBypassesArmor(), damage);
            }
            player.onCriticalHit(target);
            player.worldObj.playSoundAtEntity(target, "riftflux:backstab", 0.4F, 1.0F);
        }
    }

    private static void animateDualDaggerAttack(EntityPlayer player, ItemStack shieldStack) {
        ItemStack[] attackStacks = getDualDaggerAttackStacks(player, shieldStack);
        if (attackStacks == null) {
            return;
        }
        if (!startClientDualDaggerAttackAnimationIfIdle(player)) {
            return;
        }
        ItemStack offhand = getAbilityOffhandItem(player);
        boolean offhandDagger = isRogueDagger(offhand);
        for (int i = 0; i < attackStacks.length; ++i) {
            swingDualDaggerStack(player, attackStacks[i], shieldStack, offhand,
                    offhandDagger);
        }
    }

    /** Returns the local crouch-slash phase, or -1 when no slash is active. */
    public static float getClientDualDaggerAttackPhase(EntityPlayer player,
            float partialTicks) {
        if (player == null || !player.worldObj.isRemote) {
            return -1.0F;
        }
        ClientDualDaggerAttackAnimation animation =
                CLIENT_DUAL_DAGGER_ATTACK_ANIMATIONS.get(player);
        if (animation == null) {
            return -1.0F;
        }
        float progress = (player.ticksExisted - animation.startTick + partialTicks)
                / (float)DUAL_DAGGER_ATTACK_ANIMATION_TICKS;
        if (progress >= 1.0F) {
            CLIENT_DUAL_DAGGER_ATTACK_ANIMATIONS.remove(player);
            return -1.0F;
        }
        return Math.max(0.0F, progress);
    }

    /** Returns the local crouch X-slash envelope. */
    public static float getClientDualDaggerAttackProgress(EntityPlayer player,
            float partialTicks) {
        float phase = getClientDualDaggerAttackPhase(player, partialTicks);
        return phase < 0.0F ? 0.0F : (float)Math.sin(phase * Math.PI);
    }

    private static void swingDualDaggerStack(EntityPlayer player, ItemStack stack,
            ItemStack shieldStack, ItemStack offhand, boolean offhandDagger) {
        // The shield-slot dagger is rendered left unless Backhand already owns
        // the second dagger; in that case the shield copy is rendered right.
        if (stack == offhand || (stack == shieldStack && !offhandDagger)) {
            BackhandCompat.swingOffhandItem(player);
        } else {
            player.swingItem();
        }
    }

    private static ItemStack[] getDualDaggerAttackStacks(EntityPlayer player,
            ItemStack shieldStack) {
        ItemStack[] attackStacks = new ItemStack[2];
        int attackCount = 0;
        ItemStack mainhand = getMainhandItem(player);
        ItemStack offhand = getAbilityOffhandItem(player);
        attackCount = addDistinctDagger(attackStacks, attackCount, mainhand);
        attackCount = addDistinctDagger(attackStacks, attackCount, offhand);
        attackCount = addDistinctDagger(attackStacks, attackCount, shieldStack);
        if (attackCount < attackStacks.length) {
            return null;
        }
        return attackStacks;
    }

    /** Selects the closest living target intersecting the player's look ray. */
    private static EntityLivingBase findLookTarget(EntityPlayer player) {
        Vec3 look = player.getLookVec();
        if (look == null) {
            return null;
        }
        double reach = player.capabilities.isCreativeMode ? 5.0D : 3.0D;
        Vec3 start = Vec3.createVectorHelper(
                player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 end = start.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);
        AxisAlignedBB search = player.boundingBox
                .addCoord(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach)
                .expand(1.0D, 1.0D, 1.0D);
        List entities = player.worldObj.getEntitiesWithinAABBExcludingEntity(player, search);
        EntityLivingBase closest = null;
        double closestDistanceSq = reach * reach;
        for (int i = 0; i < entities.size(); ++i) {
            Object object = entities.get(i);
            if (!(object instanceof EntityLivingBase)) {
                continue;
            }
            EntityLivingBase candidate = (EntityLivingBase)object;
            if (candidate == player || candidate.isDead || !candidate.isEntityAlive()
                    || !candidate.canBeCollidedWith()) {
                continue;
            }
            AxisAlignedBB hitBox = candidate.boundingBox.expand(0.3D, 0.3D, 0.3D);
            double distanceSq;
            if (hitBox.isVecInside(start)) {
                distanceSq = 0.0D;
            } else {
                MovingObjectPosition intercept = hitBox.calculateIntercept(start, end);
                if (intercept == null) {
                    continue;
                }
                double dx = intercept.hitVec.xCoord - start.xCoord;
                double dy = intercept.hitVec.yCoord - start.yCoord;
                double dz = intercept.hitVec.zCoord - start.zCoord;
                distanceSq = dx * dx + dy * dy + dz * dz;
            }
            if (distanceSq < closestDistanceSq) {
                closestDistanceSq = distanceSq;
                closest = candidate;
            }
        }
        return closest;
    }

    private static int countRogueDaggers(EntityPlayer player, ItemStack shieldStack) {
        ItemStack mainhand = getMainhandItem(player);
        ItemStack offhand = getAbilityOffhandItem(player);
        int count = 0;
        if (isRogueDagger(mainhand)) {
            ++count;
        }
        if (isRogueDagger(offhand) && offhand != mainhand) {
            ++count;
        }
        if (isRogueDagger(shieldStack)
                && shieldStack != mainhand
                && shieldStack != offhand) {
            ++count;
        }
        return count;
    }

    /** Adds one physical dagger stack; Backhand may expose one stack twice while using it. */
    private static int addDistinctDagger(ItemStack[] stacks, int count, ItemStack candidate) {
        if (!isRogueDagger(candidate)) {
            return count;
        }
        for (int i = 0; i < count; ++i) {
            if (stacks[i] == candidate) {
                return count;
            }
        }
        if (count < stacks.length) {
            stacks[count] = candidate;
            return count + 1;
        }
        return count;
    }

    /**
     * Battlegear replaces Backhand's offhand while battlemode is active.  The
     * old lookup intentionally suppresses itself in that state, so abilities
     * saw only one dagger even when both Battlegear weapon slots were filled.
     */
    private static ItemStack getAbilityOffhandItem(EntityPlayer player) {
        if (BattlegearCompat.isBattlemode(player)) {
            return BattlegearCompat.getOffhandItem(player);
        }
        return BackhandCompat.getOffhandItem(player);
    }

    /**
     * Reads the live RPG/Baubles shield slot instead of relying only on the
     * old seven-slot mirror.  Configured Baubles Expanded slots are canonical
     * storage too, but the mirror can be empty when a slot override points at
     * a different live slot.  That previously made Backhand + shield dagger
     * look like a single dagger and silently disabled every combo ability.
     */
    private static ItemStack findAbilityShieldStack(EntityPlayer player,
            PlayerRpgInventory inventory) {
        ItemStack shieldStack = inventory == null ? null : inventory.getShield();
        if (isRogueDagger(shieldStack) || isRogueBash(shieldStack)) {
            return shieldStack;
        }

        ItemStack baubleDagger = RpgInventoryBaubleBridge.findEquippedItem(
                player, RpgMastersAddon.daggers);
        if (baubleDagger != null) {
            return baubleDagger;
        }
        ItemStack baubleBash = RpgInventoryBaubleBridge.findEquippedItem(
                player, RpgMastersAddon.rogueBash);
        if (baubleBash != null) {
            return baubleBash;
        }

        // Battlegear weapon slots are handled separately by
        // getAbilityOffhandItem/countRogueDaggers. Do not copy that offhand
        // into the shield value, or one dagger would be counted twice.
        return shieldStack;
    }

    private static boolean isRogueDagger(ItemStack stack) {
        return stack != null && stack.getItem() == RpgMastersAddon.daggers;
    }

    private static boolean isRogueBash(ItemStack stack) {
        return stack != null
                && stack.getItem() == RpgMastersAddon.rogueBash
                && stack.getItem() instanceof ItemRpgInvArmor
                && ((ItemRpgInvArmor)stack.getItem()).armorType == ItemRpgInvArmor.SHIELD;
    }

    /**
     * Backhand tracks the selected mainhand slot separately from the vanilla
     * current slot. During a normal mainhand click that tracker can briefly be
     * stale, so use the actual held stack as the authoritative fallback.
     */
    private static ItemStack getMainhandItem(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        ItemStack held = player.getHeldItem();
        // Outside an offhand action, vanilla's held stack is authoritative on
        // both sides. Backhand's remembered mainhand slot is client-tracked and
        // can lag the server's current hotbar slot.
        if (!BackhandCompat.isUsingOffhand(player) && held != null) {
            return held;
        }
        ItemStack tracked = BackhandCompat.getMainhandItem(player);
        return tracked != null ? tracked : held;
    }

    private static boolean hasDashResources(EntityPlayer player) {
        if (player.capabilities.isCreativeMode) {
            return true;
        }

        float manaCost = configuredManaCost();
        if (manaCost > 0.0F && ModConfig.enableLegendGearModule && LegendGearContent.isEnabled()) {
            PlayerStarstatsExtension stats = PlayerStarstatsExtension.get(player);
            if (stats == null || PlayerStarstatsExtension.availableMana(player) + 1.0E-4F < manaCost) {
                return false;
            }
        }

        double staminaPercent = configuredStaminaPercent();
        if (staminaPercent > 0.0D && ModConfig.dssEnabled) {
            RINPlayer2 props = RINPlayer2.get(player);
            if (props == null || props.getMaxSprintingtime() <= 0.0D) {
                return false;
            }
            // Darwin Sprinting System locks sprinting during overcharge
            // recovery. Treat that lockout as unavailable stamina even when
            // the regenerating bar has already moved above the dash cost.
            if (props.isOvercharged() || props.getRetime() > 0.0D) {
                return false;
            }
            double staminaCost = props.getMaxSprintingtime() * staminaPercent / 100.0D;
            if (props.getMaxSprintingtime() - props.getSprintime() + 1.0E-8D < staminaCost) {
                return false;
            }
        }
        return true;
    }

    private static void consumeDashResources(EntityPlayer player) {
        if (player.capabilities.isCreativeMode) {
            return;
        }

        float manaCost = configuredManaCost();
        if (manaCost > 0.0F && ModConfig.enableLegendGearModule && LegendGearContent.isEnabled()) {
            PlayerStarstatsExtension stats = PlayerStarstatsExtension.get(player);
            if (stats != null) {
                stats.expendMana(null, manaCost);
            }
        }

        double staminaCost = configuredStaminaCost(player);
        if (staminaCost > 0.0D && ModConfig.dssEnabled) {
            RINPlayer2 props = RINPlayer2.get(player);
            if (props != null) {
                props.tryConsumeStamina(staminaCost);
            }
        }
    }

    private static float configuredManaCost() {
        float percent = Math.max(0.0F, Math.min(100.0F,
                ModConfig.rpgInventoryRogueDaggerDashManaPercent));
        return 20.0F * percent / 100.0F;
    }

    private static double configuredStaminaCost(EntityPlayer player) {
        RINPlayer2 props = RINPlayer2.get(player);
        if (props == null || props.getMaxSprintingtime() <= 0.0D) {
            return 0.0D;
        }
        double percent = configuredStaminaPercent();
        return props.getMaxSprintingtime() * percent / 100.0D;
    }

    private static double configuredStaminaPercent() {
        return Math.max(0.0D, Math.min(100.0D,
                ModConfig.rpgInventoryRogueDaggerDashStaminaPercent));
    }

    private static float configuredDualDaggerAttackDamageMultiplier() {
        return Math.max(0.0F, Math.min(1000.0F,
                ModConfig.rpgInventoryRogueDaggerDualAttackDamageMultiplier));
    }

    /**
     * Matches EntityGrindStar.launchRider: launch along the player's normalized
     * look vector using the same LegendGear-configured strength.
     */
    private static void applyStarbeamLaunch(EntityPlayer player,
            double fallbackX, double fallbackZ) {
        DASH_USED_PLAYERS.add(player);
        Vec3 look = player.getLookVec();
        if (look == null || look.lengthVector() < 1.0E-4D) {
            look = Vec3.createVectorHelper(fallbackX, 0.0D, fallbackZ);
        } else {
            look = look.normalize();
        }
        double strength = Math.max(0.0D, LegendGear.starbeamRailLaunchStrength);
        player.motionX = look.xCoord * strength;
        player.motionY = look.yCoord * strength;
        player.motionZ = look.zCoord * strength;
        player.fallDistance = 0.0F;
        player.isAirBorne = true;
        player.velocityChanged = true;
        // EntityGrindStar.bootWithMotion marks the same launch state so the
        // client gets Starbeam particles and the configured no-fall behavior.
        player.getEntityData().setBoolean(EntityGrindStar.STARBEAM_LAUNCH_PARTICLES, true);
        player.getEntityData().setInteger(
                EntityGrindStar.STARBEAM_LAUNCH_PARTICLE_START, player.ticksExisted);
        if (LegendGear.starbeamRailNoFallDamage) {
            player.getEntityData().setBoolean(EntityGrindStar.STARBEAM_NO_FALL_DAMAGE, true);
            player.getEntityData().setInteger(
                    EntityGrindStar.STARBEAM_NO_FALL_DAMAGE_START_TICK, player.ticksExisted);
        }
        if (player instanceof EntityPlayerMP) {
            RpgMastersAddon.SNW.sendTo(
                    new PacketRogueDaggerDashParticles(), (EntityPlayerMP) player);
            ((EntityPlayerMP)player).playerNetServerHandler.sendPacket(
                    new S12PacketEntityVelocity(player));
        }
    }

    /**
     * ACTIVE is the lifecycle index of players mid-Bash (a 4-tick movement burst that has to be
     * driven every tick). One server-tick handler walks only them; dash recharge is event-driven
     * (LandingReset, plus the grounded check in tryStart). Server thread only.
     */
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (ACTIVE.isEmpty() || event.phase != TickEvent.Phase.START) {
            return;
        }
        int count = ACTIVE.size();
        if (bashScratch.length < count) {
            bashScratch = new EntityPlayer[Math.max(count, bashScratch.length * 2)];
        }
        // Copied first: finishing a Bash removes its player from ACTIVE.
        int n = 0;
        for (EntityPlayer player : ACTIVE.keySet()) {
            bashScratch[n++] = player;
        }
        for (int i = 0; i < n; i++) {
            EntityPlayer player = bashScratch[i];
            bashScratch[i] = null;
            BashState bash = ACTIVE.get(player);
            if (bash != null && !player.isDead) {
                tickBash(player, bash);
            } else {
                ACTIVE.remove(player);
            }
        }
    }

    private static EntityPlayer[] bashScratch = new EntityPlayer[4];

    private static void tickBash(EntityPlayer player, BashState bash) {
        if (bash.remainingTicks-- <= 0) {
            finishBash(player, bash);
            return;
        }

        player.motionX = bash.forwardX * ROGUE_BASH_SPEED;
        player.motionY = Math.min(player.motionY, 0.0D);
        player.motionZ = bash.forwardZ * ROGUE_BASH_SPEED;
        hitMobsAlongPath(player, bash);
        if (player.isCollidedHorizontally) {
            finishBash(player, bash);
        }
    }

    private static void finishBash(EntityPlayer player, BashState bash) {
        performGroundSlam(player, bash);
        ACTIVE.remove(player);
        if (bash.chainStarbeam) {
            applyStarbeamLaunch(player, bash.forwardX, bash.forwardZ);
        }
    }

    private static void hitMobsAlongPath(EntityPlayer player, BashState bash) {
        double projectedX = player.posX + bash.forwardX * ROGUE_BASH_SPEED;
        double projectedZ = player.posZ + bash.forwardZ * ROGUE_BASH_SPEED;
        double halfWidth = player.width * 0.5D + 0.2D;
        AxisAlignedBB contactArea = AxisAlignedBB.getBoundingBox(
                Math.min(player.boundingBox.minX, projectedX - halfWidth),
                player.boundingBox.minY - 0.25D,
                Math.min(player.boundingBox.minZ, projectedZ - halfWidth),
                Math.max(player.boundingBox.maxX, projectedX + halfWidth),
                player.boundingBox.maxY + 0.25D,
                Math.max(player.boundingBox.maxZ, projectedZ + halfWidth));
        List entities = player.worldObj.getEntitiesWithinAABBExcludingEntity(player, contactArea);
        if (entities == null || entities.isEmpty()) {
            return;
        }
        for (int i = 0; i < entities.size(); i++) {
            Object object = entities.get(i);
            if (!(object instanceof EntityLivingBase) || object instanceof EntityPlayer) {
                continue;
            }
            EntityLivingBase mob = (EntityLivingBase)object;
            double offsetX = mob.posX - player.posX;
            double offsetZ = mob.posZ - player.posZ;
            double along = offsetX * bash.forwardX + offsetZ * bash.forwardZ;
            double lateral = offsetX * bash.forwardZ - offsetZ * bash.forwardX;
            double reach = ROGUE_BASH_SPEED + player.width * 0.5D + mob.width * 0.5D + 0.2D;
            double lateralReach = player.width * 0.5D + mob.width * 0.5D + 0.2D;
            if (along < -lateralReach || along > reach || Math.abs(lateral) > lateralReach) {
                continue;
            }
            if (bash.hitEntities.contains(mob)) {
                continue;
            }
            bash.hitEntities.add(mob);
            float damage = Math.max(0.0F, ModConfig.rpgInventoryRogueLungeDamage);
            if (damage > 0.0F) {
                mob.attackEntityFrom(net.minecraft.util.DamageSource.causePlayerDamage(player), damage);
            }
            knockAway(player, mob, bash.knockbackMultiplier);
        }
    }

    /** Applies the close-range impact when the grounded Rogue Bash ends. */
    private static void performGroundSlam(EntityPlayer player, BashState bash) {
        AxisAlignedBB impactArea = player.boundingBox.expand(
                ROGUE_BASH_IMPACT_RADIUS, 0.65D, ROGUE_BASH_IMPACT_RADIUS);
        List entities = player.worldObj.getEntitiesWithinAABBExcludingEntity(player, impactArea);
        if (entities != null) {
            for (int i = 0; i < entities.size(); ++i) {
                Object object = entities.get(i);
                if (!(object instanceof EntityLivingBase) || object instanceof EntityPlayer) {
                    continue;
                }
                EntityLivingBase mob = (EntityLivingBase)object;
                if (bash.hitEntities.contains(mob)) {
                    continue;
                }
                bash.hitEntities.add(mob);
                float damage = Math.max(0.0F, ModConfig.rpgInventoryRogueLungeDamage);
                if (damage > 0.0F) {
                    mob.attackEntityFrom(
                            DamageSource.causePlayerDamage(player), damage);
                }
                knockAway(player, mob, bash.knockbackMultiplier);
            }
        }
        player.motionX = 0.0D;
        player.motionZ = 0.0D;
    }

    private static void knockAway(EntityPlayer player, EntityLivingBase mob,
            double knockbackMultiplier) {
        double dx = mob.posX - player.posX;
        double dz = mob.posZ - player.posZ;
        double distanceSq = dx * dx + dz * dz;
        if (distanceSq < 1.0E-4D) {
            dx = -Math.sin(player.rotationYaw * Math.PI / 180.0D);
            dz = Math.cos(player.rotationYaw * Math.PI / 180.0D);
            distanceSq = dx * dx + dz * dz;
        }
        double distance = Math.sqrt(distanceSq);
        double strength = Math.max(0.0D, ModConfig.whoopieCushionKnockbackStrength)
                * Math.max(0.0D, knockbackMultiplier);
        mob.addVelocity(dx / distance * (0.8D * strength), 0.35D * strength,
                dz / distance * (0.8D * strength));
        mob.velocityChanged = true;
    }

    private static final class ClientDualDaggerAttackAnimation {
        private final int startTick;

        private ClientDualDaggerAttackAnimation(int startTick) {
            this.startTick = startTick;
        }
    }

    private static final class ClientDaggerAttackAnimation {
        private final int startTick;

        private ClientDaggerAttackAnimation(int startTick) {
            this.startTick = startTick;
        }
    }

    private static final class BashState {
        private final double forwardX;
        private final double forwardZ;
        private final boolean chainStarbeam;
        private int remainingTicks = ROGUE_BASH_TICKS;
        private final double knockbackMultiplier = ROGUE_BASH_KNOCKBACK_MULTIPLIER;
        private final ReferenceOpenHashSet<Entity> hitEntities = new ReferenceOpenHashSet<Entity>();

        private BashState(double forwardX, double forwardZ, boolean chainStarbeam) {
            this.forwardX = forwardX;
            this.forwardZ = forwardZ;
            this.chainStarbeam = chainStarbeam;
        }
    }

    private static boolean hasPendingStarbeamChain(EntityPlayer player) {
        BashState pending = ACTIVE.get(player);
        return pending != null && pending.chainStarbeam;
    }

    /**
     * Recharges the air dash when the player lands, instead of checking onGround every tick.
     * A Bash that will chain into a Starbeam launch keeps the dash spent, as before.
     */
    public static final class LandingReset {
        @SubscribeEvent
        public void onFall(net.minecraftforge.event.entity.living.LivingFallEvent event) {
            if (DASH_USED_PLAYERS.isEmpty() || !(event.entityLiving instanceof EntityPlayer)
                    || event.entityLiving.worldObj.isRemote) {
                return;
            }
            EntityPlayer player = (EntityPlayer) event.entityLiving;
            if (!hasPendingStarbeamChain(player)) {
                DASH_USED_PLAYERS.remove(player);
            }
        }
    }
}
