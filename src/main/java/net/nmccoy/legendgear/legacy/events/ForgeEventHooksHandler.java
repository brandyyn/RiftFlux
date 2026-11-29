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
import net.minecraft.util.StatCollector;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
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

public class ForgeEventHooksHandler implements com.voidsrift.riftflux.util.PlayerTicks.Ticker {
    /** Mod presence is fixed after loading; resolved once instead of a map lookup per call. */
    private static final boolean BAUBLES_LOADED = com.voidsrift.riftflux.util.ModPresence.isLoaded("Baubles");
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
            EntityBomb carriedBomb = (EntityBomb) player.riddenByEntity;
            carriedBomb.throwFromPlayer(player);
            player.worldObj.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (player.getRNG().nextFloat() * 0.4F + 0.8F));
            player.swingItem();
            event.setCanceled(true);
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
                    && !event.entityPlayer.inventory.hasItem(Items.arrow)) {
                // Forge bows consume inventory ammunition themselves. Transfer a
                // real arrow so moving it to storage cannot mint unpaid ammunition.
                Quiver.withdrawArrowForVanillaBow(event.entityPlayer);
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

    public void passiveAeroAmulet(EntityPlayer player) {
        if (!LegendGear.allowMedallions) {
            return;
        }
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

    public void handleBombCarryTick(EntityPlayer player) {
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
            }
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
        EntityBomb bomb = (EntityBomb) player.riddenByEntity;
        bomb.throwFromPlayer(player);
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
        if (item == LegendGear.quiver) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.right_click_to_absorb_arrows_from"));
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.sneak_right_click_to_dump_arrows"));
        } else if (item == LegendGear.heartPickup) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.pickup_heals_1_heart"));
        } else if (item == LegendGear.mysticSeed) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.plant_on_grass_under_open_sky"));
        } else if (item == LegendGear.earthMedallion) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.throw_when_charged_to_summon_an"));
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.absorbs_fall_damage_into_charge"));
        } else if (item == LegendGear.windMedallion) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.throw_when_charged_to_summon_an_2"));
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.absorbs_arrow_damage_into_charge"));
        } else if (item == LegendGear.fireMedallion) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.throw_when_charged_to_summon_a"));
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.absorbs_fire_damage_into_charge"));
        } else if (item == LegendGear.enderMedallion) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.throw_when_charged_to_summon_an_3"));
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.gains_charge_when_endermen_aggro_on"));
        } else if (item == LegendGear.aeroAmulet) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.repels_nearby_arrows_and_sends_them"));
            this.addAmuletModeTooltip(event);
        } else if (item == LegendGear.geoAmulet) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.negates_fall_damage_and_releases_a"));
            this.addAmuletModeTooltip(event);
        } else if (item == LegendGear.pyroAmulet) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.converts_fire_damage_into_healing"));
            this.addAmuletModeTooltip(event);
        } else if (item == LegendGear.bombItem) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.right_click_to_throw_a_bomb"));
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.right_click_a_grounded_bomb_to"));
        } else if (item == LegendGear.rockCandy) {
            this.addTooltip(event, this.getRockCandyTooltip(stack.getItemDamage()));
        } else if (item == LegendGear.itemHookshot) {
        } else if (item == LegendGear.itemKey) {
            this.addTooltip(event, StatCollector.translateToLocal("tooltip.legendgear.itemKey"));
        } else if (item == LegendGear.itemMagicPowder) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.sprinkles_transformation_magic"));
        } else if (item == LegendGear.itemSlimeSword) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.confuses_targets_on_hit"));
        } else if (item == LegendGear.itemHeadband) {
            if (LegendGear.headbandOfValorDamageBonusWithArmor || LegendGear.headbandOfValorHeadBaubleDamageBonus) {
                this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.boosts_melee_damage"));
            } else {
                this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.while_unarmored_boosts_melee_damage"));
            }
        } else if (item == LegendGear.itemWindBoots) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.air_skimming_with_the_power_of"));
        } else if (item == Item.getItemFromBlock(LegendGear.mysticShrub)) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.placeable_shrub_that_can_be_charged"));
        } else if (item == Item.getItemFromBlock(LegendGear.bombFlower)) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.regrows_throwable_bombs_over_time"));
        } else if (item == Item.getItemFromBlock(LegendGear.jarBlock)) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.stores_items"));
            if (LegendGear.clayJarSneakPickupEnabled) {
                this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.crouch_right_click_to_pick_up"));
            }
        } else if (item == Item.getItemFromBlock(LegendGear.blockPedestal)) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.displays_a_sword_and_emits_redstone"));
        } else if (item == Item.getItemFromBlock(LegendGear.sugarCube)) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.dense_sugar_block_used_to_craft"));
        } else if (net.minecraft.block.Block.getBlockFromItem(item) instanceof net.nmccoy.legendgear.legacy.blocks.BlockGrindNode) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.grind_at_star_speed"));
        } else if (item == Item.getItemFromBlock(LegendGear.blockSkybeam)) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.summons_a_vertical_guiding_sky_beam"));
        } else if (item == Item.getItemFromBlock(LegendGear.blockChained)) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.decorative_chained_block_that_can_be"));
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
        if (!LegendGear.amuletsUseBaublesSlot || !BAUBLES_LOADED) {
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
        if (!BAUBLES_LOADED) {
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
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.works_passively_from_a_baubles_amulet"));
        }
        if (!LegendGear.amuletsUseBaublesSlot) {
            this.addTooltip(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.hold_right_click_to_channel_the"));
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
            return net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.grants_speed_iii_and_strength_i");
        }
        if (damage == 2) {
            return net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.grants_speed_iii_and_jump_boost");
        }
        if (damage == 3) {
            return net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.grants_speed_iii_and_haste_iv");
        }
        if (damage == 4) {
            return net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.grants_speed_iii_and_resistance_iv");
        }
        return net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.legacy.grants_speed_iii_for_15_seconds");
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
                    if (emeraldDropsAllowed()) {
                        items.add(new ItemStack(LegendGear.emeraldShard, bonusLoot, 0));
                    }
                    break;
                case 8:
                    if (emeraldDropsAllowed()) {
                        items.add(new ItemStack(LegendGear.emeraldShard, 3 * bonusLoot, 0));
                    }
                    break;
                case 9:
                    if (emeraldDropsAllowed()) {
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
                    if (emeraldDropsAllowed()) {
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
        return ((com.voidsrift.riftflux.mixinhooks.EntityExperienceInvoker) entityLiving).riftflux$getExperiencePoints(null);
    }

    /**
     * Legacy emerald shard mob drops follow the module's "drops from grass and mobs" switch (allowEmeraldDrops), like
     * the newer Legend Gear drops; legacyEmeraldShardsAllowed still turns legacy shards off entirely.
     */
    private static boolean emeraldDropsAllowed() {
        return LegendGear.emeraldShardsAllowed && com.voidsrift.riftflux.ModConfig.legendGearAllowEmeraldDrops;
    }

    /** Every player on both sides (see {@link com.voidsrift.riftflux.util.PlayerTicks}); replaces LivingUpdateEvent, which fired for every living entity. */
    @Override
    public void tickPlayer(EntityPlayer player) {
        this.passiveAeroAmulet(player);
        this.handleBombCarryTick(player);
    }
}
