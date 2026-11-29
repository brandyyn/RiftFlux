/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  baubles.api.BaublesApi
 *  cpw.mods.fml.common.Loader
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.gameevent.PlayerEvent$ItemCraftedEvent
 *  cpw.mods.fml.common.gameevent.PlayerEvent$ItemPickupEvent
 *  cpw.mods.fml.common.gameevent.PlayerEvent$ItemSmeltedEvent
 *  cpw.mods.fml.relauncher.ReflectionHelper
 *  net.minecraft.block.Block
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.effect.EntityLightningBolt
 *  net.minecraft.entity.item.EntityItem
 *  net.minecraft.entity.monster.EntityEnderman
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.init.Blocks
 *  net.minecraft.init.Items
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.ItemTool
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraft.stats.StatBase
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.EnumChatFormatting
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.World
 *  net.minecraftforge.event.entity.EntityEvent$EntityConstructing
 *  net.minecraftforge.event.entity.living.LivingAttackEvent
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.event.entity.living.LivingDropsEvent
 *  net.minecraftforge.event.entity.living.LivingEvent$LivingUpdateEvent
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 *  net.minecraftforge.event.entity.player.ItemTooltipEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$Clone
 *  net.minecraftforge.event.entity.player.PlayerPickupXpEvent
 *  net.minecraftforge.event.world.BlockEvent$HarvestDropsEvent
 */
package net.nmccoy.legendgear;

import baubles.api.BaublesApi;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.legendgear.LegendGearAdditionsContent;
import rpgInventory.accessory.AccessoryRegistry.EffectType;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import java.lang.reflect.Method;
import java.util.Iterator;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.StatBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerPickupXpEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.nmccoy.legendgear.LegendGear2;
import net.nmccoy.legendgear.PlayerStarstatsExtension;
import terraWorld.terraArts.Utils.TAUtils;
import net.nmccoy.legendgear.StarSpirit;
import net.nmccoy.legendgear.entity.EntityFallingStar;
import net.nmccoy.legendgear.entity.EntityHeart;
import net.nmccoy.legendgear.entity.EntitySpellEffect;
import net.nmccoy.legendgear.item.MagicRing;
import net.nmccoy.legendgear.item.StarDust;
import net.nmccoy.legendgear.item.StarglassOrb;
import net.nmccoy.legendgear.item.spell.SpellItem;

public class PlayerEventHandler implements com.voidsrift.riftflux.util.PlayerTicks.Ticker {
    static final String PNT = "PlayerPersisted";
    static final String LG2PD = "LegendGear2PersistedData";
    static final int invThunderChancePerFrame = 1500;
    static final int strikeRadius = 48;
    static final float WISH_RING_BONUS = 0.3f;
    private long lastPoofSoundTime = 0L;

    public static void handleLightningStrike(World world, int strikeX, int strikeY, int strikeZ) {
        if (world == null || world.isRemote || strikeY <= 0) {
            return;
        }

        Block struckBlock = world.getBlock(strikeX, strikeY - 1, strikeZ);
        int struckMeta = world.getBlockMetadata(strikeX, strikeY - 1, strikeZ);
        if (struckBlock == Blocks.sand) {
            if (struckMeta == 1 && LegendGearAdditionsContent.lightningStruckRedSand != null) {
                world.setBlock(strikeX, strikeY - 1, strikeZ,
                        LegendGearAdditionsContent.lightningStruckRedSand, 0, 3);
            } else {
                world.setBlock(strikeX, strikeY - 1, strikeZ,
                        LegendGear2.struckGroundBlock, 0, 3);
            }
        } else if (struckBlock == Blocks.dirt || struckBlock == Blocks.grass || struckBlock == Blocks.mycelium) {
            world.setBlock(strikeX, strikeY - 1, strikeZ, LegendGear2.struckGroundBlock, 1, 3);
        }
    }

    private static int getNightFallingStarProgress(World world, int baseAmount) {
        if (world == null || baseAmount <= 0) {
            return 0;
        }

        float frequency = LegendGear2.CONFIG_NIGHT_FALLING_STAR_FREQUENCY;
        if (frequency <= 0.0f) {
            return 0;
        }

        float scaledAmount = (float)baseAmount * frequency;
        int wholeAmount = (int)scaledAmount;
        float fractionalAmount = scaledAmount - (float)wholeAmount;
        if (fractionalAmount > 0.0f && world.rand.nextFloat() < fractionalAmount) {
            ++wholeAmount;
        }
        return wholeAmount;
    }

    public static void addPlayerStarCharge(EntityPlayer player, int amount, boolean respectCap) {
        PlayerStarstatsExtension pse = PlayerStarstatsExtension.get(player);
        if (respectCap) {
            if (pse.starChargePoints >= LegendGear2.starKarmaCap) {
                return;
            }
            if (pse.starChargePoints + amount >= LegendGear2.starKarmaCap) {
                pse.starChargePoints = LegendGear2.starKarmaCap;
                return;
            }
        }
        pse.starChargePoints += amount;
    }

    public static void considerGrassDrops(EntityPlayer player, World world, int x, int y, int z, int fortune) {
        int randomRoll;
        int die;
        PlayerStarstatsExtension pse = PlayerStarstatsExtension.get(player);
        if (pse.grassEmeraldSupply > 0 && LegendGear2.CONFIG_ALLOW_EMERALD_DROPS) {
            die = 6 - fortune;
            if (die < 1) {
                die = 1;
            }
            randomRoll = world.rand.nextInt(die);
            boolean arrowSubstitute = false;
            if (MagicRing.PlayerWears(player, MagicRing.RingType.ARROWFIND_RING)) {
                int arrowChance = 2;
                if (MagicRing.PlayerWears(player, MagicRing.RingType.RESONANCE_RING)) {
                    arrowChance = 3;
                }
                if (world.rand.nextInt(4) < arrowChance) {
                    arrowSubstitute = true;
                }
            }
            if (randomRoll == 0) {
                EntityItem ei = arrowSubstitute ? new EntityItem(world, (double)x + 0.5, (double)y + 0.5, (double)z + 0.5, new ItemStack(Items.arrow, 1, 0)) : new EntityItem(world, (double)x + 0.5, (double)y + 0.5, (double)z + 0.5, new ItemStack((Item)LegendGear2.emeraldShard, 1, 0));
                ei.delayBeforeCanPickup = 10;
                world.spawnEntityInWorld((Entity)ei);
                --pse.grassEmeraldSupply;
            }
        }
        if (player.getHealth() < player.getMaxHealth() && LegendGear2.CONFIG_ALLOW_HEART_DROPS) {
            die = 6 - fortune;
            if (die < 1) {
                die = 1;
            }
            if ((randomRoll = world.rand.nextInt(die)) == 0) {
                world.spawnEntityInWorld((Entity)new EntityHeart(world, (double)x + 0.5, (double)y + 0.5, (double)z + 0.5));
            }
        }
    }

    @SubscribeEvent
    public void onCrafting(PlayerEvent.ItemCraftedEvent event) {
        if (event.crafting.getItem() == LegendGear2.starsteelIngot) {
            event.player.addStat((StatBase)LegendGear2.achievementStarsteel, 1);
        }
    }

    @SubscribeEvent
    public void onSmelting(PlayerEvent.ItemSmeltedEvent event) {
        if (event.smelting.getItem() == LegendGear2.starsteelIngot) {
            event.player.addStat((StatBase)LegendGear2.achievementStarsteel, 1);
        }
    }

    @SubscribeEvent
    public void addTooltipInfo(ItemTooltipEvent event) {
        if (ModConfig.legendGearSoulTetherEnabled
                && event.itemStack.hasTagCompound()
                && event.itemStack.getTagCompound().getBoolean("soulTether")) {
            event.toolTip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.ssoul_tethered", EnumChatFormatting.DARK_PURPLE));
        }
        this.addUseTooltipInfo(event);
    }

    private void addUseTooltipInfo(ItemTooltipEvent event) {
        ItemStack stack = event.itemStack;
        if (stack == null || stack.getItem() == null) {
            return;
        }
        Item item = stack.getItem();
        int meta = stack.getItemDamage();
        if (item == LegendGear2.magicBoomerang) {
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocalFormatted("tooltip.legendgear.use.magic_boomerang", this.formatTooltipNumber(ModConfig.legendGearMagicBoomerangDamage)));
            return;
        }
        if (item == LegendGear2.spottingScope) {
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.hold_right_click_to_zoom"));
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.ping_quick_tap_to_place_a"));
            return;
        }
        if (item == LegendGear2.starDust) {
            if (meta == 1) {
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.placeable_star_piece_block"));
            } else if (meta == 2) {
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.placeable_starstone_block"));
            } else if (meta == 4) {
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.placeable_infused_star_piece"));
                if (ModConfig.legendGearInfusedStarPiecesActAsStarbeamRails) {
                    this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.grind_at_star_speed"));
                }
            } else if (meta == 3) {
                if (LegendGear2.CONFIG_SPRINKLE_STARDUST_REQUIRE_SNEAK) {
                    this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.crouch_right_click_to_cast_sprinkle"));
                } else {
                    this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.right_click_to_cast_sprinkle_stardust"));
                }
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.invokes_ritual_blocks_charges_skylens_over"));
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.consumes_1_charged_stardust"));
            } else if (meta == 5) {
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.placeable_infused_starstone_block"));
            }
            return;
        }
        if (item == LegendGear2.emptyOrb) {
            if (meta == StarglassOrb.OrbTypes.empty.ordinal()) {
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.base_orb_for_crafting_other_orb"));
            } else if (meta == StarglassOrb.OrbTypes.water.ordinal()) {
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.right_click_to_throw_creates_flowing"));
            } else if (meta == StarglassOrb.OrbTypes.lava.ordinal()) {
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.right_click_to_throw_creates_flowing_2"));
            } else if (meta == StarglassOrb.OrbTypes.blast.ordinal()) {
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.right_click_to_throw_explosion_spell"));
            } else if (meta == StarglassOrb.OrbTypes.twinkle.ordinal()) {
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.right_click_to_throw_a_twinkle"));
            } else if (meta == StarglassOrb.OrbTypes.fire.ordinal()) {
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.right_click_to_throw_a_fire"));
            } else if (meta == StarglassOrb.OrbTypes.ice.ordinal()) {
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.right_click_to_throw_an_ice"));
            } else if (meta == StarglassOrb.OrbTypes.zap.ordinal()) {
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.right_click_to_throw_a_lightning"));
            } else {
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.throwable_utility_orb"));
            }
            return;
        }
        if (item == LegendGear2.tuningFork) {
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.right_click_a_ritual_block_to"));
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.right_click_elsewhere_to_play_a"));
            return;
        }
        if (item == LegendGear2.dimensionalCatalyst) {
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.right_click_compatible_blocks_to_translocate"));
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.special_right_click_azurite_ore_to"));
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.consumes_1_catalyst_on_successful_transform"));
            return;
        }
        if (item == LegendGear2.reedPipes) {
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.hold_right_click_to_play_look"));
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.sneak_while_playing_for_the_alternate"));
            return;
        }
        if (item == LegendGear2.azureFeather) {
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.midair_right_click_while_wearing_azure"));
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.consumes_1_feather_and_12_mana"));
            return;
        }
        if (item == LegendGear2.spiritEmblem) {
            if (meta == 1) {
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.hold_right_click_to_channel_phoenix"));
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.every_10_ticks_spends_1_mana"));
            }
            return;
        }
        if (item == LegendGear2.fortuneCookie) {
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.eat_to_receive_a_random_fortune"));
            return;
        }
        if (item == Item.getItemFromBlock((Block)LegendGear2.caltropsBlock)) {
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.throwable_spikes"));
            return;
        }
        if (item == LegendGear2.magicRing) {
            this.addMagicRingUseInfo(event, meta);
            return;
        }
        if (item == LegendGear2.charmPendant) {
            this.addCharmPendantUseInfo(event, meta);
            return;
        }
        if (item instanceof SpellItem) {
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.hold_right_click_to_charge_then"));
            this.addSpellUseInfo(event, (SpellItem)item, stack);
        }
    }

    private void addSpellUseInfo(ItemTooltipEvent event, SpellItem spellItem, ItemStack stack) {
        EntitySpellEffect.SpellType spell = spellItem.getSpell(stack);
        if (spell == null) {
            return;
        }
        switch (spell) {
            case Twinkle:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.star_element_spell_damage_also_transforms"));
                break;
            case Fire1:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.fire_element_spell_damage_that_ignites"));
                break;
            case Ice1:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.ice_element_spell_damage_freezes_source"));
                break;
            case Lightning1:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.lightning_element_spell_damage_with_strong"));
                break;
            case ScytheWind:
                if (ModConfig.legendGearScytheWindPlantShearingEnabled) {
                    this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.wind_spell_that_shears_entities_plants"));
                }
                break;
            case Rayfire:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.radiant_fire_burst_extra_effective_against"));
                break;
            case Exit:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.teleports_you_to_the_first_open"));
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.fails_if_bedrock_is_above_you"));
                break;
            default:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.casts_this_item_s_bound_spell"));
                break;
        }
    }

    private void addMagicRingUseInfo(ItemTooltipEvent event, int meta) {
        MagicRing.RingType[] types = MagicRing.RingType.values();
        if (meta < 0 || meta >= types.length) {
            return;
        }

        MagicRing.RingType type = types[meta];
        switch (type) {
            case SPEED_RING:
                if (LegendGear2.CONFIG_DASH_RING_USE_ORIGINAL_BEHAVIOR) {
                    this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.grants_50_speed_while_sprinting_and"));
                } else if (LegendGear2.CONFIG_DASH_RING_MAX_AIR_JUMPS <= 0) {
                    this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.grants_50_speed_while_sprinting_midair"));
                } else {
                    this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocalFormatted("tooltip.legendgear.use.dash_ring_air_jumps", LegendGear2.CONFIG_DASH_RING_MAX_AIR_JUMPS));
                }
                if (LegendGear2.CONFIG_DASH_RING_AIR_JUMP_MANA_COST > 0.0F) {
                    this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocalFormatted("tooltip.legendgear.use.dash_ring_mana_cost", LegendGear2.CONFIG_DASH_RING_AIR_JUMP_MANA_COST, (LegendGear2.CONFIG_DASH_RING_AIR_JUMP_MANA_COST / 2.0F)));
                }
                break;
            case CONVECTION_RING:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.in_lava_grants_buoyant_lift_and"));
                break;
            case SOFT_FALL_RING:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.caps_effective_fall_distance_to_3"));
                break;
            case COLDFEET_RING:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.freezes_source_water_underfoot_into_thawing"));
                break;
            case THIEF_RING:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.while_sneaking_grants_continuous_invisibility_while"));
                break;
            case MAGE_RING:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.reduces_staff_tome_scroll_mana_cost"));
                break;
            case WARRIOR_RING:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.adds_4_melee_damage_per_hit"));
                break;
            case FORTUNE_RING:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.increases_emerald_drop_payout_from_kills"));
                break;
            case ARROWFIND_RING:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.some_emerald_drops_are_converted_into"));
                break;
            case AZUREFIND_RING:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.some_emerald_drops_are_converted_into_2"));
                break;
            case WISH_RING:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.in_darkness_under_open_sky_increases"));
                break;
            case RESONANCE_RING:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.halves_ring_mana_costs_and_boosts"));
                break;
            case PHOENIX_RING:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.converts_incoming_fire_damage_into_healing"));
                break;
            case PLAIN_RING:
                this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.base_ring_with_no_passive_bonus"));
                break;
            default:
                break;
        }
    }

    private void addCharmPendantUseInfo(ItemTooltipEvent event, int meta) {
        if (meta == 0) {
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.phoenix_charm_consumed_to_revive_you"));
        } else if (meta == 1) {
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.azure_mantle_enables_maintains_glide_mechanics"));
        } else if (meta == 2) {
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.phoenix_mantle_grants_fire_immunity_and"));
        } else if (meta == 3) {
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.blast_charm_consumed_to_negate_a"));
        } else if (meta == 4) {
            this.addUseLine(event, net.minecraft.util.StatCollector.translateToLocal("tooltip.legendgear.use.feather_charm_consumed_to_negate_lethal"));
        }
    }

    private void addUseLine(ItemTooltipEvent event, String line) {
        String formatted = EnumChatFormatting.GRAY + this.normalizeTooltipLine(line);
        if (!event.toolTip.contains(formatted)) {
            event.toolTip.add(formatted);
        }
    }

    private String normalizeTooltipLine(String line) {
        if (line == null) {
            return "";
        }
        return line.trim();
    }

    private String formatTooltipNumber(float value) {
        int rounded = Math.round(value);
        if (Math.abs(value - (float)rounded) < 1.0e-4f) {
            return Integer.toString(rounded);
        }
        float tenthRounded = Math.round(value * 10.0f) / 10.0f;
        if (Math.abs(tenthRounded - (float)Math.round(tenthRounded)) < 1.0e-4f) {
            return Integer.toString(Math.round(tenthRounded));
        }
        return Float.toString(tenthRounded);
    }

    @SubscribeEvent
    public void handleGrassDrops(BlockEvent.HarvestDropsEvent event) {
        if (event.block == Blocks.tallgrass && event.harvester != null) {
            EntityPlayer player = event.harvester;
            World world = event.world;
            PlayerEventHandler.considerGrassDrops(player, world, event.x, event.y, event.z, event.fortuneLevel);
        }
    }

    @SubscribeEvent
    public void fulguriteHarvest(BlockEvent.HarvestDropsEvent event) {
        ItemTool tool;
        ItemStack held;
        if (event.harvester == null || event.block != LegendGear2.struckGroundBlock) {
            return;
        }
        held = event.harvester.getHeldItem();
        if (held == null || !(held.getItem() instanceof ItemTool)) {
            return;
        }
        tool = (ItemTool) held.getItem();
        if (!tool.getToolClasses(held).contains("shovel")) {
            return;
        }
        if (ModConfig.legendGearFulguriteRequiresSilkTouch && !event.isSilkTouching) {
            return;
        }
        event.drops.add(new ItemStack(LegendGear2.fulgurite));
    }

    @SubscribeEvent
    public void dimensionalCatalystCraftingSound(PlayerEvent.ItemCraftedEvent event) {
        if (!event.player.worldObj.isRemote && this.lastPoofSoundTime != event.player.worldObj.getWorldTime()) {
            IInventory inv = event.craftMatrix;
            int slots = inv.getSizeInventory();
            for (int i = 0; i < slots; ++i) {
                if (inv.getStackInSlot(i) == null || inv.getStackInSlot(i).getItem() != LegendGear2.dimensionalCatalyst) continue;
                event.player.worldObj.playSoundAtEntity((Entity)event.player, "mob.endermen.portal", 0.5f, 1.0f);
                this.lastPoofSoundTime = event.player.worldObj.getWorldTime();
                break;
            }
        }
    }

    @SubscribeEvent
    public void onEntityConstructing(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityPlayer && PlayerStarstatsExtension.get((EntityPlayer)event.entity) == null) {
            PlayerStarstatsExtension.register((EntityPlayer)event.entity);
        }
    }

    @SubscribeEvent
    public void handleStatTransfer(net.minecraftforge.event.entity.player.PlayerEvent.Clone event) {
        EntityPlayer newCopy = event.entityPlayer;
        EntityPlayer original = event.original;
        NBTTagCompound storage = new NBTTagCompound();
        PlayerStarstatsExtension pseOld = PlayerStarstatsExtension.get(original);
        PlayerStarstatsExtension pseNew = PlayerStarstatsExtension.get(newCopy);
        pseOld.saveNBTData(storage);
        pseNew.loadNBTData(storage);
        // Soul Tethered items are moved by SoulTether; copying the whole dead inventory here duplicated items that
        // other mods (Ars Magica soulbound, EnderIO soulbound, grave compat) also move on respawn.
        pseNew.starwellCharge = 0;
    }

    public static boolean isUnderSky(Entity e) {
        int px = (int)Math.floor(e.posX);
        int py = (int)Math.floor(e.posY);
        int pz = (int)Math.floor(e.posZ);
        return e.worldObj.canBlockSeeTheSky(px, py, pz);
    }

    public static boolean isInTheDark(Entity e) {
        int pz;
        int py;
        int px = (int)Math.floor(e.posX);
        return e.worldObj.getBlockLightValue(px, py = (int)Math.floor(e.posY), pz = (int)Math.floor(e.posZ)) < 5;
    }

    private static int computeEmeralds(int xp, World world, int looting) {
        if (xp < LegendGear2.minXpForEmeralds) {
            return 0;
        }
        float workingAmount = (float)xp * LegendGear2.emeraldsPerXP;
        int guaranteed = (int)(workingAmount * LegendGear2.guaranteedEmeraldRatio);
        int leftover = (int)(workingAmount + world.rand.nextFloat() - (float)guaranteed);
        if ((leftover += (int)(workingAmount * (float)looting / 2.0f)) > 0) {
            leftover = world.rand.nextInt(leftover);
        }
        return guaranteed + leftover;
    }

    @SubscribeEvent
    public void charmGuard(LivingHurtEvent lhe) {
        if (lhe.entityLiving instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)lhe.entityLiving;
            if (com.voidsrift.riftflux.util.ModPresence.isLoaded((String)"Baubles")) {
                if (lhe.source.isExplosion()
                        && lhe.ammount >= player.getHealth()
                        && LegendGearBaublesHelper.consumeFirstMatching(player, LegendGear2.charmPendant, 3)) {
                    lhe.setCanceled(true);
                    player.worldObj.playSoundAtEntity((Entity)player, "random.break", 1.0f, 1.0f);
                }
                if (lhe.source == DamageSource.fall
                        && lhe.ammount >= player.getHealth()
                        && LegendGearBaublesHelper.consumeFirstMatching(player, LegendGear2.charmPendant, 4)) {
                    lhe.setCanceled(true);
                    player.worldObj.playSoundAtEntity((Entity)player, "random.break", 1.0f, 1.0f);
                }
            }
        }
    }

    @SubscribeEvent
    public void warriorRingBoost(LivingHurtEvent lae) {
        EntityPlayer player;
        if (lae.source.getSourceOfDamage() instanceof EntityPlayer && MagicRing.PlayerWears(player = (EntityPlayer)lae.source.getSourceOfDamage(), MagicRing.RingType.WARRIOR_RING) && PlayerStarstatsExtension.availableMana(player) > 0.0f) {
            lae.ammount += MagicRing.WARRIOR_DAMAGE_BOOST;
            MagicRing.spendRingMana(player, MagicRing.WARRIOR_MANA_COST);
            player.worldObj.playSoundAtEntity((Entity)lae.entityLiving, "legendgear:smash", 0.3f, 1.0f);
        }
    }

    @SubscribeEvent
    public void collectItemAchievements(PlayerEvent.ItemPickupEvent ipe) {
        ItemStack item = ipe.pickedUp.getEntityItem();
        if (item.getItem() == LegendGear2.sunfireDiamond) {
            ipe.player.addStat((StatBase)LegendGear2.achievementSunfireDiamond, 1);
        }
    }

    @SubscribeEvent
    public void phoenixRingAbsorb(LivingAttackEvent lhe) {
        if (lhe.entityLiving instanceof EntityPlayer && lhe.source.isFireDamage()) {
            EntityPlayer player = (EntityPlayer)lhe.entityLiving;
            if (MagicRing.PlayerWears(player, MagicRing.RingType.PHOENIX_RING) && PlayerStarstatsExtension.availableMana(player) > 0.0f) {
                if ((float)player.hurtResistantTime > (float)player.maxHurtResistantTime / 2.0f) {
                    lhe.setCanceled(true);
                    return;
                }
                float amount = lhe.ammount;
                player.heal(amount);
                player.hurtResistantTime = player.maxHurtResistantTime;
                MagicRing.spendRingMana(player, amount);
                player.worldObj.playSoundAtEntity((Entity)player, "legendgear:heart", LegendGear2.CONFIG_PICKUP_SOUND_VOLUME, 1.0f);
                lhe.setCanceled(true);
            }
            if (com.voidsrift.riftflux.util.ModPresence.isLoaded((String)"Baubles")
                    && LegendGearBaublesHelper.findFirstMatchingSlot(player, LegendGear2.charmPendant, 2) >= 0) {
                lhe.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void ManaFromXPGain(PlayerPickupXpEvent ppxe) {
        PlayerStarstatsExtension pse = PlayerStarstatsExtension.get(ppxe.entityPlayer);
        pse.adjustManaFatigue((float)(-ppxe.orb.xpValue) * 0.25f);
    }

    private int substituteItems(LivingDropsEvent lde, EntityPlayer player, int emeralds) {
        int roll;
        if (emeralds > 0 && MagicRing.PlayerWears(player, MagicRing.RingType.AZUREFIND_RING)) {
            int chance = 2;
            if (MagicRing.PlayerWears(player, MagicRing.RingType.RESONANCE_RING)) {
                chance = 3;
            }
            if ((roll = player.worldObj.rand.nextInt(16)) < chance) {
                --emeralds;
                lde.drops.add(new EntityItem(lde.entity.worldObj, lde.entity.posX, lde.entity.posY, lde.entity.posZ, new ItemStack((Item)LegendGear2.azurite, 1, 1)));
            }
        }
        if (emeralds > 0 && MagicRing.PlayerWears(player, MagicRing.RingType.ARROWFIND_RING)) {
            int arrowChance = 2;
            if (MagicRing.PlayerWears(player, MagicRing.RingType.RESONANCE_RING)) {
                arrowChance = 3;
            }
            if ((roll = player.worldObj.rand.nextInt(4)) < arrowChance) {
                --emeralds;
                lde.drops.add(new EntityItem(lde.entity.worldObj, lde.entity.posX, lde.entity.posY, lde.entity.posZ, new ItemStack(Items.arrow)));
            }
        }
        return emeralds;
    }

    @SubscribeEvent
    public void handleLootDrop(LivingDropsEvent lde) {
        Entity source;
        if (lde.recentlyHit && LegendGear2.CONFIG_ALLOW_EMERALD_DROPS && (source = lde.source.getEntity()) != null && source instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)source;
            int loot = ((com.voidsrift.riftflux.mixinhooks.EntityExperienceInvoker) lde.entityLiving).riftflux$getExperiencePoints(player);
            if (!(lde.entityLiving instanceof EntityPlayer)) {
                int emeralds = PlayerEventHandler.computeEmeralds(loot, lde.entityLiving.worldObj, lde.lootingLevel);
                if (MagicRing.PlayerWears(player, MagicRing.RingType.FORTUNE_RING)) {
                    int roll = player.worldObj.rand.nextInt(6);
                    int target = 1;
                    if (MagicRing.PlayerWears(player, MagicRing.RingType.RESONANCE_RING)) {
                        target = 2;
                    }
                    if (roll <= target) {
                        emeralds *= 2;
                    }
                }
                int hearts = 0;
                if (player.getHealth() < player.getMaxHealth() && LegendGear2.CONFIG_ALLOW_HEART_DROPS) {
                    int missingHearts = (int)(player.getMaxHealth() / 2.0f - (float)((int)(player.getHealth() / 2.0f)));
                    int rolledHearts = player.worldObj.rand.nextInt(missingHearts + 1);
                    if (rolledHearts > emeralds / 2 && emeralds > 1) {
                        rolledHearts = emeralds / 2;
                    }
                    if (rolledHearts > emeralds) {
                        rolledHearts = emeralds;
                    }
                    hearts = rolledHearts;
                }
                if (emeralds > 0 && player instanceof EntityPlayerMP) {
                    int cz;
                    int dz;
                    PlayerStarstatsExtension pse = PlayerStarstatsExtension.get(player);
                    int cx = (int)Math.floor(player.posX);
                    int dx = pse.lastKillX - cx;
                    double distance = Math.sqrt(dx * dx + (dz = pse.lastKillZ - (cz = (int)Math.floor(player.posZ))) * dz);
                    int bonus = (int)Math.floor(distance / (double)LegendGear2.emeraldAccumulationDistance);
                    if (bonus > 0) {
                        pse.lastKillX = cx;
                        pse.lastKillZ = cz;
                        pse.emeraldDropsRemaining += bonus;
                        PlayerEventHandler.addPlayerStarCharge(player, LegendGear2.huntingKarmaBonus, true);
                        if (StarSpirit.isCarryingEmblem(0, player)) {
                            if (lde.entityLiving.isEntityUndead()) {
                                StarSpirit.observeActivity(0, player, 10);
                            }
                            if (player.getTotalArmorValue() == 0 && loot > 3) {
                                StarSpirit.observeActivity(0, player, 10);
                            }
                        }
                        pse.grassEmeraldSupply += bonus;
                        if (pse.grassEmeraldSupply > LegendGear2.maxEmeraldGrassDropsBanked) {
                            pse.grassEmeraldSupply = LegendGear2.maxEmeraldGrassDropsBanked;
                        }
                    }
                    if (pse.emeraldDropsRemaining > 0) {
                        emeralds -= hearts;
                        if ((emeralds = this.substituteItems(lde, player, emeralds)) > 0 && LegendGear2.CONFIG_ALLOW_EMERALD_DROPS) {
                            ItemStack stack;
                            if (emeralds > LegendGear2.emeraldExchangeRate * LegendGear2.emeraldExchangeRate) {
                                if ((emeralds /= LegendGear2.emeraldExchangeRate * LegendGear2.emeraldExchangeRate) > 64) {
                                    emeralds = 64;
                                }
                                stack = new ItemStack(Items.emerald, emeralds);
                            } else {
                                stack = emeralds > LegendGear2.emeraldExchangeRate ? new ItemStack((Item)LegendGear2.emeraldShard, emeralds /= LegendGear2.emeraldExchangeRate, 1) : new ItemStack((Item)LegendGear2.emeraldShard, emeralds, 0);
                            }
                            lde.drops.add(new EntityItem(lde.entity.worldObj, lde.entity.posX, lde.entity.posY, lde.entity.posZ, stack));
                        }
                        if (pse.emeraldDropsRemaining > LegendGear2.maxEmeraldDropsBanked) {
                            pse.emeraldDropsRemaining = LegendGear2.maxEmeraldDropsBanked;
                        }
                        --pse.emeraldDropsRemaining;
                        if (!player.worldObj.isRemote) {
                            for (int i = 0; i < hearts; ++i) {
                                player.worldObj.spawnEntityInWorld((Entity)new EntityHeart(player.worldObj, lde.entityLiving.posX, lde.entityLiving.posY + 0.5, lde.entityLiving.posZ));
                            }
                        }
                        if (lde.entityLiving instanceof EntityEnderman) {
                            boolean pearl = false;
                            for (EntityItem item : lde.drops) {
                                if (item.getEntityItem().getItem() != Items.ender_pearl) continue;
                                pearl = true;
                                break;
                            }
                            if (!pearl) {
                                ItemStack stack = new ItemStack(Items.ender_pearl);
                                lde.drops.add(new EntityItem(lde.entity.worldObj, lde.entity.posX, lde.entity.posY, lde.entity.posZ, stack));
                            }
                        }
                    }
                }
            }
        }
    }

    private void revivePlayer(EntityPlayer player) {
        player.setHealth(1.0f);
        LegendGear2.addConfiguredPotionEffect(player, LegendGear2.CONFIG_PHOENIX_REVIVE_RESISTANCE_POTION_ID, Potion.resistance, 140, 4, false);
        LegendGear2.addConfiguredPotionEffect(player, LegendGear2.CONFIG_PHOENIX_REVIVE_REGENERATION_POTION_ID, Potion.regeneration, 28, 4, false);
        LegendGear2.addConfiguredPotionEffect(player, LegendGear2.CONFIG_PHOENIX_REVIVE_FIRE_RESISTANCE_POTION_ID, Potion.fireResistance, 140, 0, false);
        player.setFire(7);
        player.worldObj.playSoundAtEntity((Entity)player, "legendgear:revive", 1.0f, 1.0f);
        if (!player.worldObj.isRemote) {
            EntitySpellEffect fire = new EntitySpellEffect(player.worldObj, EntitySpellEffect.SpellType.Fire1, player, Vec3.createVectorHelper((double)player.posX, (double)(player.posY + 1.0), (double)player.posZ), 2.0, 10.0, false);
            player.worldObj.spawnEntityInWorld((Entity)fire);
        }
    }

    @SubscribeEvent
    public void phoenixReviveTrigger(LivingDeathEvent lde) {
        if (lde.entityLiving instanceof EntityPlayer) {
            boolean intervened;
            EntityPlayer player = (EntityPlayer)lde.entityLiving;
            if (com.voidsrift.riftflux.util.ModPresence.isLoaded((String)"Baubles")
                    && LegendGearBaublesHelper.consumeFirstMatching(player, LegendGear2.charmPendant, 0)) {
                lde.setCanceled(true);
                this.revivePlayer(player);
                return;
            }
            if (StarSpirit.isCarryingEmblem(0, player) && (intervened = StarSpirit.attemptIntervention(0, player, 300))) {
                lde.setCanceled(true);
                this.revivePlayer(player);
                return;
            }
        }
    }

    @SubscribeEvent
    public void applyLegendGearJumpPenalty(LivingEvent.LivingJumpEvent event) {
        if (event == null || event.entityLiving == null || LegendGear2.jumpPenaltyPotion == null) {
            return;
        }

        PotionEffect effect = event.entityLiving.getActivePotionEffect(LegendGear2.jumpPenaltyPotion);
        if (effect == null) {
            return;
        }

        double reducedMotionY = event.entityLiving.motionY - (double)(effect.getAmplifier() + 1) * 0.1D;
        event.entityLiving.motionY = Math.max(0.02D, reducedMotionY);
    }

    @SubscribeEvent
    public void onPlayerLoginSparkle(PlayerEvent.PlayerLoggedInEvent event) {
        if (event == null || event.player == null || !ModConfig.legendGearLoginSparkleEffectEnabled) {
            return;
        }
        this.spawnPlayerSparkles(event.player, 28, 1.1f);
    }

    @SubscribeEvent
    public void onPlayerChangedDimensionSparkle(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event == null || event.player == null || !ModConfig.legendGearDimensionChangeSparkleEffectEnabled) {
            return;
        }
        this.spawnPlayerSparkles(event.player, 36, 1.25f);
    }

    private void spawnPlayerSparkles(EntityPlayer player, int count, float scale) {
        World world = player.worldObj;
        if (world == null || !world.isRemote || count <= 0) {
            return;
        }

        for (int i = 0; i < count; i++) {
            double angle = world.rand.nextDouble() * Math.PI * 2.0;
            double radius = 0.2 + world.rand.nextDouble() * 0.75;
            double x = player.posX + Math.cos(angle) * radius;
            double y = player.posY + 0.1 + world.rand.nextDouble() * 1.8;
            double z = player.posZ + Math.sin(angle) * radius;
            double vx = (world.rand.nextDouble() - 0.5) * 0.03;
            double vy = 0.02 + world.rand.nextDouble() * 0.04;
            double vz = (world.rand.nextDouble() - 0.5) * 0.03;
            LegendGear2.proxy.addSparkleParticle(world, x, y, z, vx, vy, vz, scale);
        }
    }

    public void handleGlide(EntityPlayer player) {
        {
            Vec3 realVelocity;
            double energy;
            PlayerStarstatsExtension pse = PlayerStarstatsExtension.get(player);
            if (pse.skylensTagCharge > 0) {
                --pse.skylensTagCharge;
            }
            if (pse.getGlide() == 0.0f) {
                return;
            }
            boolean equipped = false;
            int damage = 0;
            ItemStack neckStack = com.voidsrift.riftflux.util.ModPresence.isLoaded((String)"Baubles")
                    ? LegendGearBaublesHelper.findFirstMatchingStack(player, LegendGear2.charmPendant, 1, 2)
                    : null;
            if (neckStack != null) {
                damage = neckStack.getItemDamage();
                if (neckStack.getItem() == LegendGear2.charmPendant && (damage == 1 || damage == 2)) {
                    equipped = true;
                }
            }
            if (!equipped) {
                pse.setGlide(0.0f);
                return;
            }
            double height = (double)pse.getGlide() - player.posY;
            if (player.onGround || player.isCollided || player.isInWater()) {
                pse.setGlide(0.0f);
                return;
            }
            double gravity = 0.08;
            double drag = 0.01;
            double max_accel = 0.24;
            double overspeed_drag = 0.0;
            double speed_cap = 1.5;
            double min_airspeed = 0.5;
            double glide_ratio = 4.0;
            if (damage == 2) {
                glide_ratio = 7.0;
            }
            if ((energy = gravity * height) < 0.0) {
                energy = 0.0;
            }
            double speed = Math.sqrt(energy);
            Vec3 velocity = player.getLookVec();
            double airspeed = velocity.dotProduct(realVelocity = Vec3.createVectorHelper((double)player.motionX, (double)(player.motionY + gravity), (double)player.motionZ));
            if (airspeed < 0.0) {
                airspeed = 0.0;
            }
            double lift_factor = 1.0;
            if (airspeed < min_airspeed) {
                lift_factor = airspeed / min_airspeed;
            }
            velocity.xCoord *= speed;
            velocity.yCoord *= speed;
            velocity.zCoord *= speed;
            Vec3 neededAccel = realVelocity.subtract(velocity);
            double needed = neededAccel.lengthVector();
            double overspeed = 0.0;
            max_accel = Math.min(max_accel, needed * lift_factor);
            overspeed = needed - max_accel;
            neededAccel = neededAccel.normalize();
            neededAccel.xCoord *= max_accel;
            neededAccel.yCoord *= max_accel;
            neededAccel.zCoord *= max_accel;
            Vec3 result = realVelocity.addVector(neededAccel.xCoord, neededAccel.yCoord, neededAccel.zCoord);
            result.yCoord -= gravity;
            double excess_speed = 0.0;
            if (result.lengthVector() > speed_cap) {
                excess_speed = result.lengthVector() - speed_cap;
                result = result.normalize();
                result.xCoord *= speed_cap;
                result.yCoord *= speed_cap;
                result.zCoord *= speed_cap;
            }
            if (pse.lastGlideCharge + 4.0f < pse.getGlide()) {
                double x = player.posX + result.xCoord * 4.0;
                double y = player.posY + result.yCoord * 4.0;
                double z = player.posZ + result.zCoord * 4.0;
                LegendGear2.proxy.addRippleParticle(player.worldObj, x, y, z, 0.0, 0.0, 0.0, 30.0f);
            }
            player.motionX = result.xCoord;
            player.motionY = result.yCoord;
            player.motionZ = result.zCoord;
            pse.setGlide((float)((height -= result.lengthVector() / glide_ratio) + player.posY));
            if (player.motionY > -0.7) {
                player.fallDistance = 0.0f;
            }
        }
    }

    public void handleTimeTick(EntityPlayer anyPlayer) {
        if (anyPlayer instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) anyPlayer;
            PlayerStarstatsExtension pse = PlayerStarstatsExtension.get((EntityPlayer)player);
            pse.rechargeDelay -= 0.05f;
            if (pse.rechargeDelay <= 0.0f) {
                pse.rechargeDelay = 0.0f;
                if (!TAUtils.isAnkhManaDrainActive(player)
                        && !player.isUsingItem() && !player.worldObj.isRemote) {
                    double manaRegen = 0.0D;
                    PlayerRpgInventory accessoryInventory = PlayerRpgInventory.get((EntityPlayer)player);
                    if (accessoryInventory != null) {
                        manaRegen = accessoryInventory.getAccessoryEffect(EffectType.MANA_REGEN);
                    }
                    float regenMultiplier = 1.0f + (float)Math.max(0.0D, manaRegen) / 100.0f;
                    if (pse.fatigueLevel() == 0) {
                        pse.adjustManaFatigue(LegendGear2.manaRechargeRate * regenMultiplier * -0.05f);
                    } else {
                        pse.adjustManaFatigue(LegendGear2.fatiguedRechargeRate * regenMultiplier * -0.05f);
                    }
                }
            }
            if (PlayerEventHandler.isUnderSky((Entity)player)) {
                int strikeZ;
                int strikeY;
                int strikeX;
                pse.lastSkyX = (int)Math.floor(player.posX);
                pse.lastSkyZ = (int)Math.floor(player.posZ);
                pse.lastSkyWorld = player.dimension;
                if (PlayerEventHandler.isInTheDark((Entity)player) && player.dimension == 0) {
                    int chargeRate = 1;
                    if ((double)player.worldObj.getCurrentMoonPhaseFactor() > 0.9) {
                        ++chargeRate;
                    }
                    if (MagicRing.PlayerWears((EntityPlayer)player, MagicRing.RingType.WISH_RING)) {
                        float bonus = 0.3f;
                        if (MagicRing.PlayerWears((EntityPlayer)player, MagicRing.RingType.RESONANCE_RING)) {
                            bonus = (float)((double)bonus * 1.5);
                        }
                        int chargeBonus = (int)(player.worldObj.rand.nextFloat() + bonus);
                        chargeRate += chargeBonus;
                    }
                    int scaledChargeRate = PlayerEventHandler.getNightFallingStarProgress(player.worldObj, chargeRate);
                    if (scaledChargeRate > 0) {
                        PlayerEventHandler.addPlayerStarCharge((EntityPlayer)player, scaledChargeRate, true);
                    }
                    if (pse.starChargePoints >= LegendGear2.starKarmaCost) {
                        pse.starCooldownTimer += PlayerEventHandler.getNightFallingStarProgress(player.worldObj, 1);
                        if (pse.starCooldownTimer >= LegendGear2.starCooldown) {
                            pse.starChargePoints -= LegendGear2.starKarmaCost;
                            pse.starCooldownTimer = 0 - player.worldObj.rand.nextInt(LegendGear2.starCooldownFuzz);
                            if (!player.worldObj.isRemote) {
                                player.worldObj.spawnEntityInWorld((Entity)new EntityFallingStar((EntityPlayer)player));
                            }
                        }
                    }
                }
                if (!player.worldObj.isRemote && player.worldObj.isThundering() && player.worldObj.rand.nextInt(1500) == 0 && player.worldObj.canLightningStrikeAt(strikeX = (int)player.posX + player.worldObj.rand.nextInt(96) - 48, strikeY = player.worldObj.getPrecipitationHeight(strikeX, strikeZ = (int)player.posZ + player.worldObj.rand.nextInt(96) - 48), strikeZ)) {
                    player.worldObj.addWeatherEffect((Entity)new EntityLightningBolt(player.worldObj, (double)strikeX, (double)strikeY, (double)strikeZ));
                    PlayerEventHandler.handleLightningStrike(player.worldObj, strikeX, strikeY, strikeZ);
                }
            }
        }
    }

    /** Every player on both sides (see {@link com.voidsrift.riftflux.util.PlayerTicks}); replaces LivingUpdateEvent, which fired for every living entity. */
    @Override
    public void tickPlayer(EntityPlayer player) {
        this.handleGlide(player);
        this.handleTimeTick(player);
    }
}
