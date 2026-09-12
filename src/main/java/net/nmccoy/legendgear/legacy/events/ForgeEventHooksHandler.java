package net.nmccoy.legendgear.legacy.events;

import baubles.api.BaublesApi;
import com.voidsrift.riftflux.util.CaseInsensitiveString;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.ArrowNockEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.nmccoy.legendgear.entity.EntityHeart;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.entities.EntityBomb;
import net.nmccoy.legendgear.legacy.entities.EntityQuake;
import net.nmccoy.legendgear.legacy.items.AeroAmulet;
import net.nmccoy.legendgear.legacy.items.GeoAmulet;
import net.nmccoy.legendgear.legacy.items.Quiver;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class ForgeEventHooksHandler {
    private static final int BOMB_THROW_GRACE_TICKS = 2;
    private static final String QUIVER_PROXY_ARROW_TAG = "RiftFluxQuiverProxyArrow";
    private static final Item[] RECORD_ITEMS = new Item[]{
            Items.record_13,
            Items.record_cat,
            Items.record_blocks,
            Items.record_chirp,
            Items.record_far,
            Items.record_mall,
            Items.record_mellohi,
            Items.record_stal,
            Items.record_strad,
            Items.record_ward,
            Items.record_11,
            Items.record_wait
    };
    private static Method getExperiencePointsMethod;

    private static final class LocatedStack {
        private final ItemStack stack;
        private final int inventorySlot;
        private final int baublesSlot;

        private LocatedStack(ItemStack stack, int inventorySlot, int baublesSlot) {
            this.stack = stack;
            this.inventorySlot = inventorySlot;
            this.baublesSlot = baublesSlot;
        }
    }

    @SubscribeEvent
    public void handleCollect(EntityItemPickupEvent event) {
        ItemStack item = event.item.getEntityItem();

        if (LegendGear.quiverAllowed && Quiver.isArrowStack(item)) {
            item.stackSize = Quiver.absorbPickup(event.entityPlayer, item);
            return;
        }

        if (LegendGear.allowBombs && item.getItem() == LegendGear.bombItem) {
            int totalBombs = item.stackSize;
            ItemStack bag;
            while (totalBombs > 0 && (bag = this.findNonfullBombBag(event.entityPlayer)) != null) {
                int bombsToTake = Math.min(totalBombs, LegendGear.maxBombBagCapacity - bag.getItemDamage());
                totalBombs -= bombsToTake;
                bag.animationsToGo = 5;
                bag.setItemDamage(bag.getItemDamage() + bombsToTake);
            }
            item.stackSize = totalBombs;
            return;
        }

        if (LegendGear.heartsAllowed && item.getItem() == LegendGear.heartPickup && !event.entityPlayer.worldObj.isRemote) {
            EntityPlayer player = event.entityPlayer;
            player.heal(event.item.getEntityItem().stackSize * 2.0F);
            player.worldObj.playSoundAtEntity(event.item, "legendgear:heart", 0.5F, 1.0F);
            player.onItemPickup(event.item, 1);
            event.item.setDead();
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void handleBombLift(EntityInteractEvent event) {
        if (!LegendGear.allowBombs || event == null || event.entityPlayer == null || event.entityPlayer.worldObj.isRemote) {
            return;
        }

        EntityPlayer player = event.entityPlayer;
        if (player.riddenByEntity instanceof EntityBomb) {
            if (player.getEntityData().getInteger(EntityBomb.PLAYER_BOMB_CARRYING_TIME_TAG) > BOMB_THROW_GRACE_TICKS) {
                EntityBomb carriedBomb = (EntityBomb) player.riddenByEntity;
                carriedBomb.throwFromPlayer(player);
                player.worldObj.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (player.getRNG().nextFloat() * 0.4F + 0.8F));
                player.swingItem();
                event.setCanceled(true);
            }
            return;
        }
        if (!(event.target instanceof EntityBomb)) {
            return;
        }

        EntityBomb bomb = (EntityBomb) event.target;
        if (player.riddenByEntity != null || bomb.ridingEntity != null || bomb.isDead || !bomb.onGround) {
            return;
        }

        bomb.mountEntity(player);
        bomb.motionX = 0.0D;
        bomb.motionY = 0.0D;
        bomb.motionZ = 0.0D;
        bomb.thrower = player;
        player.getEntityData().setBoolean(EntityBomb.PLAYER_BOMB_LIFT_TAG, true);
        player.getEntityData().setInteger(EntityBomb.PLAYER_BOMB_CARRYING_TIME_TAG, 0);
        player.worldObj.playSoundAtEntity(player, "legendgear:lift", 0.2F, 1.2F);
        player.swingItem();
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void handleDrawBow(ArrowNockEvent event) {
        if (!LegendGear.quiverAllowed || event.entityPlayer.capabilities.isCreativeMode) {
            return;
        }

        ItemStack bow = event.result;
        if (bow == null || bow.getItem() == null) {
            return;
        }

        if (bow.getItem() != Items.bow) {
            if (!isBowLike(bow)) {
                return;
            }
            if (EnchantmentHelper.getEnchantmentLevel(Enchantment.infinity.effectId, bow) <= 0
                    && !event.entityPlayer.inventory.hasItem(Items.arrow)
                    && Quiver.findAmmoInEquippedQuiver(event.entityPlayer) != null) {
                // Most Forge bows gate their draw with hasItem(Items.arrow).
                // Give that check a tagged one-arrow proxy, then consume the
                // real quiver arrow when the loose event fires.
                addQuiverProxyArrow(event.entityPlayer);
            }
            return;
        }

        if (Quiver.findNonemptyQuiverForVanillaBow(event.entityPlayer) != null) {
            event.entityPlayer.setItemInUse(event.result, Items.bow.getMaxItemUseDuration(event.result));
            event.setCanceled(true);
        }
    }

    public static ItemStack findDamaged(EntityPlayer player, Item type) {
        ItemStack[] inventory = player.inventory.mainInventory;
        for (ItemStack stack : inventory) {
            if (stack != null && stack.getItem() == type && stack.getItemDamage() > 0) {
                return stack;
            }
        }
        return null;
    }

    @SubscribeEvent
    public void handleHurt(LivingHurtEvent event) {
        if (event.source.getEntity() instanceof EntityPlayer && event.entityLiving.getHealth() == event.entityLiving.getMaxHealth()) {
            event.entityLiving.getEntityData().setBoolean("firstHitByPlayer", true);
        }

        if (!LegendGear.allowMedallions || !(event.entityLiving instanceof EntityPlayer) || event.entityLiving.worldObj.isRemote) {
            return;
        }

        EntityPlayer player = (EntityPlayer) event.entityLiving;
        int amount = MathHelper.ceiling_float_int(event.ammount);

        if ("fall".equals(event.source.damageType)) {
            LocatedStack activeGeoAmulet = this.findActiveAmulet(player, LegendGear.geoAmulet);
            if (activeGeoAmulet != null) {
                int fallDamage = Math.max(1, amount);
                int quakeDamage = Math.max(1, MathHelper.ceiling_float_int((float) fallDamage * LegendGear.geoAmuletQuakeDamageMultiplier));
                activeGeoAmulet.stack.damageItem(fallDamage, event.entityLiving);
                this.cleanupBrokenStack(player, activeGeoAmulet, LegendGear.geoAmulet);
                World world = player.worldObj;
                if (!world.isRemote) {
                    float scale = Math.min((float) fallDamage / 20.0F, 1.0F);
                    double radius = GeoAmulet.MIN_QUAKE_RADIUS + GeoAmulet.MAX_QUAKE_RADIUS * scale;
                    EntityQuake quake = new EntityQuake(world, player.posX, player.posY, player.posZ, player, true, radius);
                    quake.damage_per_hit = quakeDamage;
                    world.spawnEntityInWorld(quake);
                    world.playSoundAtEntity(player, "random.explode", 0.4F + 3.0F * scale, 1.2F - scale * 0.8F);
                    event.setCanceled(true);
                }
            } else {
                ItemStack stack = findDamaged(player, LegendGear.earthMedallion);
                if (stack != null) {
                    stack.setItemDamage(Math.max(0, stack.getItemDamage() - amount));
                    if (stack.getItemDamage() == 0) {
                        player.worldObj.playSoundAtEntity(player, "legendgear:truncatedfullcharge", 0.2F, 1.0F);
                    } else {
                        player.worldObj.playSoundAtEntity(player, "legendgear:partialcharge", 0.2F, 1.0F);
                    }
                }
            }
        }

        if ("arrow".equals(event.source.damageType)) {
            ItemStack stack = findDamaged(player, LegendGear.windMedallion);
            if (stack != null) {
                stack.setItemDamage(Math.max(0, stack.getItemDamage() - amount));
                if (stack.getItemDamage() == 0) {
                    player.worldObj.playSoundAtEntity(player, "legendgear:truncatedfullcharge", 0.2F, 1.0F);
                } else {
                    player.worldObj.playSoundAtEntity(player, "legendgear:partialcharge", 0.2F, 1.0F);
                }
            }
        }

        if (event.source.isFireDamage()) {
            LocatedStack activePyroAmulet = this.findActiveAmulet(player, LegendGear.pyroAmulet);
            if (activePyroAmulet != null) {
                activePyroAmulet.stack.damageItem(amount, event.entityLiving);
                this.cleanupBrokenStack(player, activePyroAmulet, LegendGear.pyroAmulet);
                player.heal(event.ammount);
                player.worldObj.playSoundAtEntity(player, "legendgear:heart", 0.2F, 1.0F);
                player.hurtResistantTime = player.maxHurtResistantTime;
                event.setCanceled(true);
            } else {
                ItemStack stack = findDamaged(player, LegendGear.fireMedallion);
                if (stack != null) {
                    stack.setItemDamage(Math.max(0, stack.getItemDamage() - amount));
                    if (stack.getItemDamage() == 0) {
                        player.worldObj.playSoundAtEntity(player, "legendgear:truncatedfullcharge", 0.2F, 1.0F);
                    } else {
                        player.worldObj.playSoundAtEntity(player, "legendgear:partialcharge", 0.2F, 1.0F);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void passiveAeroAmulet(LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer) || !LegendGear.allowMedallions) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (player.worldObj.isRemote
                && player.isUsingItem()
                && player.getItemInUse() != null
                && player.getItemInUse().getItem() == LegendGear.aeroAmulet) {
            return;
        }
        LocatedStack activeAeroAmulet = this.findActiveAmulet(player, LegendGear.aeroAmulet);
        if (activeAeroAmulet == null) {
            return;
        }
        AeroAmulet.tickRepel(activeAeroAmulet.stack, player, player.ticksExisted);
        if (!player.worldObj.isRemote) {
            this.cleanupBrokenStack(player, activeAeroAmulet, LegendGear.aeroAmulet);
        }
    }

    @SubscribeEvent
    public void handleBombCarryTick(LivingUpdateEvent event) {
        if (event == null || !(event.entityLiving instanceof EntityPlayer)) {
            return;
        }

        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (player.riddenByEntity instanceof EntityBomb) {
            if (player.worldObj.isRemote) {
                EntityBomb bomb = (EntityBomb) player.riddenByEntity;
                for (int i = 0; i < 2; i++) {
                    player.worldObj.spawnParticle(
                            "smoke",
                            bomb.posX + player.getRNG().nextGaussian() * 0.08D,
                            bomb.posY + 0.42D + player.getRNG().nextGaussian() * 0.05D,
                            bomb.posZ + player.getRNG().nextGaussian() * 0.08D,
                            player.getRNG().nextGaussian() * 0.08D,
                            player.getRNG().nextGaussian() * 0.04D,
                            player.getRNG().nextGaussian() * 0.08D
                    );
                }
            } else {
                player.getEntityData().setInteger(
                        EntityBomb.PLAYER_BOMB_CARRYING_TIME_TAG,
                        player.getEntityData().getInteger(EntityBomb.PLAYER_BOMB_CARRYING_TIME_TAG) + 1
                );
            }
            player.getEntityData().setBoolean(EntityBomb.PLAYER_BOMB_LIFT_TAG, true);
        } else if (player.getEntityData().getBoolean(EntityBomb.PLAYER_BOMB_LIFT_TAG)
                || player.getEntityData().getInteger(EntityBomb.PLAYER_BOMB_CARRYING_TIME_TAG) > 0) {
            player.getEntityData().setBoolean(EntityBomb.PLAYER_BOMB_LIFT_TAG, false);
            player.getEntityData().setInteger(EntityBomb.PLAYER_BOMB_CARRYING_TIME_TAG, 0);
        }
    }

    @SubscribeEvent
    public void handleBombThrow(PlayerInteractEvent event) {
        if (!LegendGear.allowBombs || event == null || event.entityPlayer == null || event.entityPlayer.worldObj.isRemote) {
            return;
        }
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR
                && event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (!(event.entityPlayer.riddenByEntity instanceof EntityBomb)) {
            return;
        }

        EntityPlayer player = event.entityPlayer;
        if (player.getEntityData().getInteger(EntityBomb.PLAYER_BOMB_CARRYING_TIME_TAG) <= BOMB_THROW_GRACE_TICKS) {
            return;
        }

        EntityBomb bomb = (EntityBomb) player.riddenByEntity;
        bomb.throwFromPlayer(player);
        player.getEntityData().setBoolean(EntityBomb.PLAYER_BOMB_LIFT_TAG, false);
        player.getEntityData().setInteger(EntityBomb.PLAYER_BOMB_CARRYING_TIME_TAG, 0);
        player.worldObj.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (player.getRNG().nextFloat() * 0.4F + 0.8F));
        player.swingItem();
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void addLegacyTooltips(ItemTooltipEvent event) {
        ItemStack stack = event.itemStack;
        if (stack == null || stack.getItem() == null) {
            return;
        }

        Item item = stack.getItem();
        if (item == LegendGear.magicMirror) {
            this.addTooltip(event, "Hold right-click underground to return to your last open-sky spot.");
        } else if (item == LegendGear.quiver) {
            this.addTooltip(event, "Right-click to absorb arrows from inventory.");
            this.addTooltip(event, "Sneak-right-click to dump arrows back out.");
        } else if (item == LegendGear.heartPickup) {
            this.addTooltip(event, "Pickup heals 1 heart.");
        } else if (item == LegendGear.mysticSeed) {
            this.addTooltip(event, "Plant on grass under open sky to grow a Mystic Shrub cluster.");
        } else if (item == LegendGear.earthMedallion) {
            this.addTooltip(event, "Throw when charged to summon an expanding quake.");
            this.addTooltip(event, "Absorbs fall damage into charge.");
        } else if (item == LegendGear.windMedallion) {
            this.addTooltip(event, "Throw when charged to summon an arrow storm.");
            this.addTooltip(event, "Absorbs arrow damage into charge.");
        } else if (item == LegendGear.fireMedallion) {
            this.addTooltip(event, "Throw when charged to summon a delayed fireblast.");
            this.addTooltip(event, "Absorbs fire damage into charge.");
        } else if (item == LegendGear.enderMedallion) {
            this.addTooltip(event, "Throw when charged to summon an ender bomb.");
            this.addTooltip(event, "Gains charge when Endermen aggro on you.");
        } else if (item == LegendGear.aeroAmulet) {
            this.addTooltip(event, "Repels nearby arrows and sends them back stronger.");
            this.addAmuletModeTooltip(event);
        } else if (item == LegendGear.geoAmulet) {
            this.addTooltip(event, "Negates fall damage and releases a quake.");
            this.addAmuletModeTooltip(event);
        } else if (item == LegendGear.pyroAmulet) {
            this.addTooltip(event, "Converts fire damage into healing.");
            this.addAmuletModeTooltip(event);
        } else if (item == LegendGear.bombItem) {
            this.addTooltip(event, "Right-click to throw a bomb.");
            this.addTooltip(event, "Right-click a grounded bomb to hold it overhead, then right-click to throw it again.");
        } else if (item == LegendGear.bombBag) {
            this.addTooltip(event, "Right-click to throw one stored bomb.");
        } else if (item == LegendGear.titanBand) {
            this.addTooltip(event, "Right-click living mobs to lift them overhead.");
            this.addTooltip(event, "Right-click again to throw your passenger.");
        } else if (item == LegendGear.rockCandy) {
            this.addTooltip(event, this.getRockCandyTooltip(stack.getItemDamage()));
        } else if (item == LegendGear.itemHookshot) {
        } else if (item == LegendGear.itemKey) {
            this.addTooltip(event, "Consumable key item for legacy locks.");
        } else if (item == LegendGear.itemMagicPowder) {
            this.addTooltip(event, "Sprinkles transformation magic.");
        } else if (item == LegendGear.itemSlimeSword) {
            this.addTooltip(event, "Confuses targets on hit.");
        } else if (item == LegendGear.itemHeadband) {
            if (LegendGear.headbandOfValorDamageBonusWithArmor || LegendGear.headbandOfValorHeadBaubleDamageBonus) {
                this.addTooltip(event, "Boosts melee damage.");
            } else {
                this.addTooltip(event, "While unarmored, boosts melee damage/");
            }
        } else if (item == LegendGear.itemWindBoots) {
            this.addTooltip(event, "Air-skimming with the power of a whirlwind.");
        } else if (item == Item.getItemFromBlock(LegendGear.mysticShrub)) {
            this.addTooltip(event, "Placeable shrub that can be charged by storms.");
        } else if (item == Item.getItemFromBlock(LegendGear.bombFlower)) {
            this.addTooltip(event, "Regrows throwable bombs over time.");
        } else if (item == Item.getItemFromBlock(LegendGear.jarBlock)) {
            this.addTooltip(event, "Stores items.");
            if (LegendGear.clayJarSneakPickupEnabled) {
                this.addTooltip(event, "Crouch right-click to pick up.");
            }
        } else if (item == Item.getItemFromBlock(LegendGear.blockPedestal)) {
            this.addTooltip(event, "Displays a sword and emits redstone while occupied.");
        } else if (item == Item.getItemFromBlock(LegendGear.sugarCube)) {
            this.addTooltip(event, "Dense sugar block used to craft Rock Candy.");
        } else if (item == Item.getItemFromBlock(LegendGear.blockGrindNode)) {
            this.addTooltip(event, "Grind at Star Speed!");
        } else if (item == Item.getItemFromBlock(LegendGear.blockSkybeam)) {
            this.addTooltip(event, "Summons a vertical guiding sky beam when activated.");
        } else if (item == Item.getItemFromBlock(LegendGear.blockChained)) {
            this.addTooltip(event, "Decorative chained block that can be unlocked with keys.");
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void handleFireBow(ArrowLooseEvent event) {
        if (!LegendGear.quiverAllowed
                || event.entityPlayer.capabilities.isCreativeMode
                || event.bow == null
                || EnchantmentHelper.getEnchantmentLevel(Enchantment.infinity.effectId, event.bow) > 0) {
            return;
        }

        if (event.bow.getItem() != Items.bow) {
            if (!isBowLike(event.bow)) {
                return;
            }
            if (event.charge >= 3 && hasQuiverProxyArrow(event.entityPlayer)) {
                Quiver.consumeOneArrow(event.entityPlayer, null);
            }
            return;
        }

        ItemStack quiver = Quiver.findNonemptyQuiverForVanillaBow(event.entityPlayer);
        if (quiver == null) {
            return;
        }

        event.setCanceled(true);
        float charge = (float) event.charge / 20.0F;
        charge = (charge * charge + charge * 2.0F) / 3.0F;
        if ((double) charge < 0.1D) {
            return;
        }
        if (charge > 1.0F) {
            charge = 1.0F;
        }

        EntityArrow arrow = new EntityArrow(event.entityPlayer.worldObj, event.entityPlayer, charge * 2.0F);
        if (charge == 1.0F) {
            arrow.setIsCritical(true);
        }

        int power = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, event.bow);
        if (power > 0) {
            arrow.setDamage(arrow.getDamage() + power * 0.5D + 0.5D);
        }

        int punch = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, event.bow);
        if (punch > 0) {
            arrow.setKnockbackStrength(punch);
        }

        if (EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, event.bow) > 0) {
            arrow.setFire(100);
        }

        event.bow.damageItem(1, event.entityPlayer);
        event.entityPlayer.worldObj.playSoundAtEntity(event.entityPlayer, "random.bow", 1.0F, 1.0F / (float) (Math.random() * 0.4D + 1.2D) + charge * 0.5F);
        Quiver.consumeOneArrow(event.entityPlayer, Quiver.getStoredArrow(quiver));

        if (!event.entityPlayer.worldObj.isRemote) {
            event.entityPlayer.worldObj.spawnEntityInWorld(arrow);
            if (LegendGear.allowBombs && LegendGear.enableBombArrows && event.entityPlayer.isSneaking()) {
                ItemStack bombs = this.findNonemptyQuiver(event.entityPlayer, LegendGear.bombBag);
                if (bombs != null) {
                    bombs.setItemDamage(bombs.getItemDamage() - 1);
                    EntityBomb bomb = new EntityBomb(event.entityPlayer.worldObj, event.entityPlayer, EntityBomb.getConfiguredLongFuseTime());
                    event.entityPlayer.worldObj.spawnEntityInWorld(bomb);
                    bomb.mountEntity(arrow);
                    arrow.addVelocity(-arrow.motionX * 0.4D, -arrow.motionY * 0.4D, -arrow.motionZ * 0.4D);
                    arrow.velocityChanged = true;
                }
            }
        }
    }

    private ItemStack findNonfullBombBag(EntityPlayer player) {
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack != null && stack.getItem() == LegendGear.bombBag && stack.getItemDamage() < LegendGear.maxBombBagCapacity) {
                return stack;
            }
        }
        return null;
    }

    @SubscribeEvent
    public void cleanupQuiverProxyArrow(LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (player.getEntityData().getBoolean(QUIVER_PROXY_ARROW_TAG) && !player.isUsingItem()) {
            removeQuiverProxyArrow(player);
        }
    }

    private static void addQuiverProxyArrow(EntityPlayer player) {
        if (player == null || player.inventory == null || hasQuiverProxyArrow(player)) {
            return;
        }
        ItemStack proxy = new ItemStack(Items.arrow);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setBoolean(QUIVER_PROXY_ARROW_TAG, true);
        proxy.setTagCompound(tag);
        if (player.inventory.addItemStackToInventory(proxy)) {
            player.getEntityData().setBoolean(QUIVER_PROXY_ARROW_TAG, true);
            player.inventory.markDirty();
        }
    }

    private static boolean hasQuiverProxyArrow(EntityPlayer player) {
        return findQuiverProxyArrow(player) >= 0;
    }

    private static int findQuiverProxyArrow(EntityPlayer player) {
        if (player == null || player.inventory == null) {
            return -1;
        }
        for (int i = 0; i < player.inventory.mainInventory.length; i++) {
            ItemStack stack = player.inventory.mainInventory[i];
            if (stack != null && stack.getItem() == Items.arrow
                    && stack.hasTagCompound()
                    && stack.getTagCompound().getBoolean(QUIVER_PROXY_ARROW_TAG)) {
                return i;
            }
        }
        return -1;
    }

    private static void removeQuiverProxyArrow(EntityPlayer player) {
        player.getEntityData().setBoolean(QUIVER_PROXY_ARROW_TAG, false);
        int slot = findQuiverProxyArrow(player);
        if (slot < 0) {
            return;
        }
        ItemStack stack = player.inventory.mainInventory[slot];
        if (stack.stackSize <= 1) {
            player.inventory.mainInventory[slot] = null;
        } else {
            stack.stackSize--;
        }
        player.inventory.markDirty();
    }

    private static boolean isBowLike(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }
        Item item = stack.getItem();
        return item instanceof net.minecraft.item.ItemBow
                || CaseInsensitiveString.contains(item.getUnlocalizedName(), "bow")
                || CaseInsensitiveString.contains(item.getClass().getName(), "bow");
    }

    private ItemStack findNonemptyQuiver(EntityPlayer player, Item item) {
        if (item == LegendGear.quiver) {
            return Quiver.findNonemptyQuiver(player);
        }
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack != null && stack.getItem() == item && stack.getItemDamage() > 0) {
                return stack;
            }
        }
        return null;
    }

    private LocatedStack findActiveAmulet(EntityPlayer player, Item item) {
        if (player.isUsingItem()) {
            ItemStack using = player.getItemInUse();
            if (using != null && using.getItem() == item) {
                return new LocatedStack(using, player.inventory.currentItem, -1);
            }
        }

        LocatedStack passive = this.findPassiveAmulet(player, item);
        if (passive != null) {
            return passive;
        }
        return null;
    }

    private LocatedStack findPassiveAmulet(EntityPlayer player, Item item) {
        LocatedStack baublesStack = this.findBaublesStack(player, item);
        if (baublesStack != null) {
            return baublesStack;
        }
        return null;
    }

    private LocatedStack findBaublesStack(EntityPlayer player, Item item) {
        if (!LegendGear.amuletsUseBaublesSlot || !Loader.isModLoaded("Baubles")) {
            return null;
        }

        IInventory baubles = this.getBaublesInventory(player);
        if (baubles == null) {
            return null;
        }

        for (int i = 0; i < baubles.getSizeInventory(); i++) {
            ItemStack stack = baubles.getStackInSlot(i);
            if (stack != null && stack.getItem() == item) {
                return new LocatedStack(stack, -1, i);
            }
        }
        return null;
    }

    private IInventory getBaublesInventory(EntityPlayer player) {
        if (!Loader.isModLoaded("Baubles")) {
            return null;
        }
        try {
            return BaublesApi.getBaubles(player);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void cleanupBrokenStack(EntityPlayer player, LocatedStack locatedStack, Item item) {
        if (locatedStack == null || locatedStack.stack == null || locatedStack.stack.stackSize > 0) {
            return;
        }

        if (locatedStack.inventorySlot >= 0) {
            player.inventory.setInventorySlotContents(locatedStack.inventorySlot, null);
            if (player.inventory.currentItem == locatedStack.inventorySlot && player.isUsingItem() && player.getItemInUse() == locatedStack.stack) {
                player.clearItemInUse();
            }
            player.inventory.markDirty();
        } else if (locatedStack.baublesSlot >= 0) {
            IInventory baubles = this.getBaublesInventory(player);
            if (baubles != null) {
                baubles.setInventorySlotContents(locatedStack.baublesSlot, null);
                baubles.markDirty();
            }
        }
    }

    private void addTooltip(ItemTooltipEvent event, String text) {
        List tooltip = event.toolTip;
        tooltip.add(this.normalizeTooltipLine(text));
    }

    private void addAmuletModeTooltip(ItemTooltipEvent event) {
        if (LegendGear.amuletsUseBaublesSlot) {
            this.addTooltip(event, "Works passively from a Baubles amulet slot.");
        }
        if (!LegendGear.amuletsUseBaublesSlot) {
            this.addTooltip(event, "Hold right-click to channel the amulet.");
        }
    }

    private String normalizeTooltipLine(String text) {
        if (text == null) {
            return "";
        }
        return text.trim();
    }

    private String getRockCandyTooltip(int damage) {
        if (damage == 1) {
            return "Grants Speed III and Strength I for 15 seconds.";
        }
        if (damage == 2) {
            return "Grants Speed III and Jump Boost II for 15 seconds.";
        }
        if (damage == 3) {
            return "Grants Speed III and Haste IV for 15 seconds.";
        }
        if (damage == 4) {
            return "Grants Speed III and Resistance IV for 15 seconds.";
        }
        return "Grants Speed III for 15 seconds.";
    }

    @SubscribeEvent
    public void phoenixEffect(LivingDeathEvent event) {
        if (!LegendGear.allowPFeather || !(event.entityLiving instanceof EntityPlayer)) {
            return;
        }

        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (!player.inventory.hasItem(LegendGear.phoenixFeather)) {
            return;
        }

        if (!player.worldObj.isRemote) {
            player.inventory.consumeInventoryItem(LegendGear.phoenixFeather);
            player.setHealth(1.0F);
            player.hurtResistantTime = 65;
            player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 28, 3));
            player.addPotionEffect(new PotionEffect(Potion.resistance.id, 65, 4));
            player.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 65, 1));
            player.removePotionEffect(Potion.poison.id);
            if (Potion.wither != null) {
                player.removePotionEffect(Potion.wither.id);
            }
            player.setFire(3);
            player.worldObj.playSoundAtEntity(player, "fireworks.launch", 5.0F, 1.0F);
            player.worldObj.playSoundAtEntity(player, "legendgear:windboost", 0.4F, 0.3F);
        }

        event.setCanceled(true);
    }

    @SubscribeEvent
    public void shrubHandler(PlayerInteractEvent event) {
        World world = event.entityPlayer.worldObj;
        if (!LegendGear.shrubSuperPrizes
                || world.isRemote
                || world.rand.nextDouble() >= LegendGear.shrubJackpotChance
                || event.action != PlayerInteractEvent.Action.LEFT_CLICK_BLOCK
                || world.getBlock(event.x, event.y, event.z) != LegendGear.mysticShrub
                || world.getBlockMetadata(event.x, event.y, event.z) != 1
                || !world.canLightningStrikeAt(event.x, event.y, event.z)) {
            return;
        }

        world.addWeatherEffect(new EntityLightningBolt(world, event.x, event.y, event.z));
        ItemStack fabulousPrizes = null;

        switch (world.rand.nextInt(13)) {
            case 0:
                fabulousPrizes = new ItemStack(Items.emerald, 4 + world.rand.nextInt(4));
                break;
            case 1:
                fabulousPrizes = new ItemStack(Items.ender_pearl, 3 + world.rand.nextInt(3));
                break;
            case 2:
                fabulousPrizes = LegendGear.allowPFeather
                        ? new ItemStack(LegendGear.phoenixFeather)
                        : new ItemStack(Items.ghast_tear, 2 + world.rand.nextInt(2));
                break;
            case 3:
                fabulousPrizes = new ItemStack(Items.golden_apple);
                break;
            case 4:
                fabulousPrizes = new ItemStack(Items.fire_charge, 8 + world.rand.nextInt(8));
                break;
            case 5:
                fabulousPrizes = new ItemStack(Items.experience_bottle, 15 + world.rand.nextInt(11));
                break;
            case 6:
                fabulousPrizes = new ItemStack(Items.clock);
                break;
            case 7:
                fabulousPrizes = new ItemStack(Items.cake);
                break;
            case 8:
                fabulousPrizes = new ItemStack(RECORD_ITEMS[world.rand.nextInt(RECORD_ITEMS.length)]);
                break;
            case 9:
                fabulousPrizes = new ItemStack(Blocks.tnt, 8);
                break;
            case 10:
                fabulousPrizes = new ItemStack(Items.diamond);
                break;
            case 11:
                fabulousPrizes = new ItemStack(LegendGear.mysticSeed);
                break;
            default:
                break;
        }

        if (fabulousPrizes != null) {
            world.spawnEntityInWorld(new EntityItem(world, event.x, event.y + 30, event.z, fabulousPrizes));
        } else {
            world.setBlock(event.x, world.getActualHeight() - 3, event.z, Blocks.anvil);
        }
    }

    public ArrayList<ItemStack> getLootFrom(LivingDropsEvent event) {
        EntityLivingBase living = event.entityLiving;
        ArrayList<ItemStack> items = new ArrayList<ItemStack>();
        int bonusLoot = (int) (Math.random() * (event.lootingLevel + 1)) + 1;

        if (living instanceof EntityEnderman
                || living instanceof EntityBlaze
                || living instanceof EntityGhast
                || living instanceof EntityPigZombie
                || living instanceof EntitySkeleton && ((EntitySkeleton) living).getSkeletonType() == 1
                || living instanceof EntityCreeper && ((EntityCreeper) living).getPowered()) {
            switch (living.worldObj.rand.nextInt(10)) {
                case 0:
                case 1:
                    if (LegendGear.heartsAllowed) {
                        for (int i = 0; i < 3; i++) {
                            items.add(new ItemStack(LegendGear.heartPickup));
                        }
                    }
                    break;
                case 2:
                case 3:
                case 4:
                    if (LegendGear.heartsAllowed) {
                        items.add(new ItemStack(LegendGear.heartPickup));
                    }
                    break;
                case 5:
                case 6:
                case 7:
                    if (LegendGear.emeraldShardsAllowed) {
                        items.add(new ItemStack(LegendGear.emeraldShard, bonusLoot, 0));
                    }
                    break;
                case 8:
                    if (LegendGear.emeraldShardsAllowed) {
                        items.add(new ItemStack(LegendGear.emeraldShard, 3 * bonusLoot, 0));
                    }
                    break;
                case 9:
                    if (LegendGear.emeraldShardsAllowed) {
                        items.add(new ItemStack(LegendGear.emeraldShard, bonusLoot, 1));
                    }
                    break;
                default:
                    break;
            }
        } else {
            int chance = getExperienceValue(living) >= 5 ? 5 : 15;
            switch (living.worldObj.rand.nextInt(chance)) {
                case 0:
                case 1:
                    if (LegendGear.heartsAllowed) {
                        items.add(new ItemStack(LegendGear.heartPickup));
                    }
                    break;
                case 2:
                case 3:
                    if (LegendGear.emeraldShardsAllowed) {
                        items.add(new ItemStack(LegendGear.emeraldShard, bonusLoot, 0));
                    }
                    break;
                default:
                    break;
            }
        }

        return items;
    }

    @SubscribeEvent
    public void bonusLoot(LivingDropsEvent event) {
        World world = event.entityLiving.worldObj;
        if (world.isRemote || event.entityLiving instanceof EntityPlayer) {
            return;
        }

        EntityLivingBase entity = event.entityLiving;
        if (event.recentlyHit && (!LegendGear.antiGrinder || entity.getEntityData().getBoolean("firstHitByPlayer"))) {
            for (ItemStack stack : this.getLootFrom(event)) {
                if (LegendGear.heartsAllowed && stack.getItem() == LegendGear.heartPickup) {
                    for (int i = 0; i < stack.stackSize; i++) {
                        world.spawnEntityInWorld(new EntityHeart(world, entity.posX, entity.posY, entity.posZ));
                    }
                } else {
                    event.drops.add(new EntityItem(world, entity.posX, entity.posY, entity.posZ, stack));
                }
            }
        }

        if (LegendGear.allowBombs && entity instanceof EntityCreeper && "explosion".equals(event.source.damageType)) {
            event.drops.add(new EntityItem(world, entity.posX, entity.posY, entity.posZ, new ItemStack(LegendGear.bombItem, 3)));
        }
    }

    private static int getExperienceValue(EntityLivingBase entityLiving) {
        try {
            if (getExperiencePointsMethod == null) {
                getExperiencePointsMethod = ReflectionHelper.findMethod(
                        EntityLivingBase.class,
                        entityLiving,
                        new String[]{"getExperiencePoints", "func_70693_a"},
                        EntityPlayer.class
                );
                if (!getExperiencePointsMethod.isAccessible()) {
                    getExperiencePointsMethod.setAccessible(true);
                }
            }
            Object value = getExperiencePointsMethod.invoke(entityLiving, new Object[]{null});
            return value instanceof Integer ? (Integer) value : 0;
        } catch (Exception ignored) {
            return 0;
        }
    }
}
