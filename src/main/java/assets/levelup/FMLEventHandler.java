/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.gameevent.PlayerEvent$ItemCraftedEvent
 *  cpw.mods.fml.common.gameevent.PlayerEvent$ItemSmeltedEvent
 *  cpw.mods.fml.common.gameevent.PlayerEvent$PlayerChangedDimensionEvent
 *  cpw.mods.fml.common.gameevent.PlayerEvent$PlayerLoggedInEvent
 *  cpw.mods.fml.common.gameevent.PlayerEvent$PlayerRespawnEvent
 *  cpw.mods.fml.common.gameevent.TickEvent$Phase
 *  cpw.mods.fml.common.gameevent.TickEvent$PlayerTickEvent
 *  cpw.mods.fml.common.registry.GameData
 *  cpw.mods.fml.relauncher.Side
 *  net.minecraft.block.Block
 *  net.minecraft.entity.SharedMonsterAttributes
 *  net.minecraft.entity.ai.attributes.AttributeModifier
 *  net.minecraft.entity.ai.attributes.IAttributeInstance
 *  net.minecraft.entity.item.EntityItem
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.init.Items
 *  net.minecraft.inventory.ContainerFurnace
 *  net.minecraft.item.EnumAction
 *  net.minecraft.item.ItemDye
 *  net.minecraft.item.ItemHoe
 *  net.minecraft.item.ItemStack
 *  net.minecraft.tileentity.TileEntityFurnace
 *  net.minecraft.world.IBlockAccess
 *  net.minecraft.world.World
 *  net.minecraftforge.common.ForgeHooks
 *  net.minecraftforge.common.IPlantable
 *  net.minecraftforge.common.util.ForgeDirection
 */
package assets.levelup;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import assets.levelup.ClassBonus;
import assets.levelup.LevelUp;
import assets.levelup.PlayerEventHandler;
import assets.levelup.PlayerExtendedProperties;
import assets.levelup.SkillPacketHandler;
import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameData;
import cpw.mods.fml.relauncher.Side;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

public final class FMLEventHandler {
    private static final UUID speedID = UUID.fromString("4f7637c8-6106-4050-96cb-e47f83bfa415");
    private static final UUID sneakID = UUID.fromString("a4dc0b04-f78a-43f6-8805-5ebfbab10b18");
    private static final int maxFurnaceCookTime = 200;
    public static final FMLEventHandler INSTANCE = new FMLEventHandler();
    private ObjectOpenHashSet<IPlantable> blackListedCrops;
    private final Map<EntityPlayer, MovementSkillState> movementSkillStates =
            new WeakHashMap<EntityPlayer, MovementSkillState>();

    private FMLEventHandler() {
    }

    @SubscribeEvent
    public void onPlayerUpdate(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            int skill;
            double diff;
            int time;
            int bonus;
            ItemStack stack;
            TileEntityFurnace furnace;
            EntityPlayer player = event.player;
            if (!player.worldObj.isRemote
                    && player.openContainer instanceof ContainerFurnace
                    && (furnace = ((ContainerFurnace)player.openContainer).tileFurnace) != null
                    && furnace.isBurning()
                    && furnace.canSmelt()
                    && (stack = furnace.getStackInSlot(0)) != null) {
                boolean cooking = stack.getItem().getItemUseAction(stack) == EnumAction.eat;
                bonus = FMLEventHandler.getSkill(player, cooking ? 7 : 4);
                int speedRange = LevelUpTuning.steps(
                        bonus,
                        cooking ? ModConfig.levelUpCookingSpeedPointsPerStep : ModConfig.levelUpSmeltingSpeedPointsPerStep
                ) * (cooking ? ModConfig.levelUpCookingSpeedExtraTicksPerStep : ModConfig.levelUpSmeltingSpeedExtraTicksPerStep);
                if (speedRange > 1
                        && (time = player.getRNG().nextInt(speedRange)) != 0
                        && furnace.furnaceCookTime + time < 200) {
                    furnace.furnaceCookTime += time;
                }
            }
            PlayerExtendedProperties properties = PlayerExtendedProperties.from(player);
            boolean hasClass = PlayerExtendedProperties.getPlayerClass(player) != 0;
            if ((hasClass || ModConfig.levelUpEarnSkillPointsBeforeClassChoice) && (diff = PlayerEventHandler.xpPerLevel * (double)(player.experienceLevel - 4) + (double)(hasClass ? ClassBonus.getTotalBonus(PlayerExtendedProperties.getPlayerClass(player)) : 0) - (double)properties.getSkillPoints()) >= 1.0) {
                properties.addToSkill("XP", (int)Math.floor(diff));
            }
            if (!player.worldObj.isRemote
                    && player.getCurrentEquippedItem() != null
                    && player.getCurrentEquippedItem().getItem() instanceof ItemHoe
                    && (skill = FMLEventHandler.getSkill(player, 9)) != 0
                    && (player.ticksExisted + player.getEntityId())
                    % Math.max(1, ModConfig.levelUpFarmingGrowthScanIntervalTicks) == 0
                    && LevelUpTuning.rollPerPoint(player.getRNG(), skill, ModConfig.levelUpFarmingGrowthChancePerPointPercent)) {
                this.growCropsAround(
                        player.worldObj,
                        skill / Math.max(1, ModConfig.levelUpFarmingGrowthRangePointsPerBlock),
                        player
                );
            }
            this.updateMovementSkills(player);
        }
    }

    private void updateMovementSkills(EntityPlayer player) {
        MovementSkillState state = this.movementSkillStates.get(player);
        if (state == null) {
            state = new MovementSkillState();
            this.movementSkillStates.put(player, state);
        }

        boolean sprinting = player.isSprinting();
        boolean sneaking = player.isSneaking();
        boolean refresh = !state.initialized || player.ticksExisted >= state.nextRefreshTick;
        if (refresh) {
            state.athleticsSkill = FMLEventHandler.getSkill(player, 6);
            state.sneakingSkill = FMLEventHandler.getSkill(player, 8);
            state.nextRefreshTick = player.ticksExisted + 20;
            state.initialized = true;
        }

        if (refresh || state.sprinting != sprinting) {
            updateSpeedModifier(
                    player,
                    speedID,
                    "SprintingSkillSpeed",
                    state.athleticsSkill,
                    sprinting,
                    ModConfig.levelUpAthleticsSprintSpeedPercentPerPoint
            );
        }
        if (refresh || state.sneaking != sneaking) {
            updateSpeedModifier(
                    player,
                    sneakID,
                    "SneakingSkillSpeed",
                    state.sneakingSkill,
                    sneaking,
                    ModConfig.levelUpSneakingSpeedPercentPerPoint
            );
        }
        state.sprinting = sprinting;
        state.sneaking = sneaking;

        if (state.athleticsSkill != 0 && player.fallDistance > 0.0F) {
            float reduction = (float) LevelUpTuning.steps(
                    state.athleticsSkill,
                    ModConfig.levelUpAthleticsFallReductionPointsPerStep
            ) * ModConfig.levelUpAthleticsFallReductionPercentPerStep / 100.0F;
            player.fallDistance *= Math.max(0.0F, 1.0F - reduction);
        }
    }

    private static void updateSpeedModifier(
            EntityPlayer player,
            UUID modifierId,
            String name,
            int skill,
            boolean active,
            float percentPerPoint
    ) {
        IAttributeInstance attribute = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (attribute == null) {
            return;
        }
        AttributeModifier modifier = attribute.getModifier(modifierId);
        if (skill > 0 && active) {
            double amount = (double) skill * percentPerPoint / 100.0D;
            if (modifier == null || Double.compare(modifier.getAmount(), amount) != 0) {
                if (modifier != null) {
                    attribute.removeModifier(modifier);
                }
                attribute.applyModifier(new AttributeModifier(modifierId, name, amount, 2));
            }
        } else if (modifier != null) {
            attribute.removeModifier(modifier);
        }
    }

    private static final class MovementSkillState {
        private int athleticsSkill;
        private int sneakingSkill;
        private int nextRefreshTick;
        private boolean initialized;
        private boolean sprinting;
        private boolean sneaking;
    }

    private void growCropsAround(World world, int range, EntityPlayer player) {
        int posX = (int)player.posX;
        int posY = (int)player.posY;
        int posZ = (int)player.posZ;
        int dist = Math.min(
                Math.max(0, range / 2 + 2),
                Math.max(1, ModConfig.levelUpFarmingGrowthMaxRadius)
        );
        int maxLookups = Math.max(1, ModConfig.levelUpFarmingGrowthMaxScanBlocks);
        while (dist > 0) {
            long axis = 2L * dist + 1L;
            if (axis * axis * axis <= (long)maxLookups) {
                break;
            }
            --dist;
        }
        int minY = posY - dist;
        int maxY = posY + dist;
        int lookups = 0;
        scan: {
        for (int x = posX - dist; x <= posX + dist; x++) {
            column: for (int z = posZ - dist; z <= posZ + dist; z++) {
                if (lookups++ >= maxLookups) {
                    break scan;
                }
                Block block = world.getBlock(x, minY, z);
                for (int y = minY; y <= maxY; y++) {
                    if (lookups++ >= maxLookups) {
                        break scan;
                    }
                    Block above = world.getBlock(x, y + 1, z);
                    if (above.isAir(world, x, y + 1, z)) {
                        if (!(block instanceof IPlantable)
                                || this.blackListedCrops != null && this.blackListedCrops.contains(block)) {
                            continue column;
                        }
                        if (lookups++ >= maxLookups) {
                            break scan;
                        }
                        Block soil = world.getBlock(x, y - 1, z);
                        if (soil.isAir(world, x, y - 1, z)
                                || !soil.canSustainPlant(world, x, y - 1, z, ForgeDirection.UP, (IPlantable)block)) {
                            continue column;
                        }
                        ItemDye.applyBonemeal(new ItemStack(Items.dye, 1, 15), world, x, y, z, player);
                        continue column;
                    }
                    block = above;
                }
            }
        }
        }
    }

    public void addCropsToBlackList(List<String> blackList) {
        if (this.blackListedCrops == null) {
            this.blackListedCrops = new ObjectOpenHashSet<IPlantable>(blackList.size());
        }
        for (String txt : blackList) {
            Object crop = GameData.getBlockRegistry().getObject(txt);
            if (!(crop instanceof IPlantable)) continue;
            this.blackListedCrops.add((IPlantable)crop);
        }
    }

    public static int getSkill(EntityPlayer player, int id) {
        return PlayerExtendedProperties.getSkillFromIndex(player, id);
    }

    @SubscribeEvent
    public void onSmelting(PlayerEvent.ItemSmeltedEvent event) {
        if (!event.player.worldObj.isRemote) {
            EntityItem entityitem;
            Random random = event.player.getRNG();
            ItemStack add = null;
            if (event.smelting.getItemUseAction() == EnumAction.eat) {
                if (ModConfig.levelUpCookingBonusYieldExtraCopies > 0
                        && LevelUpTuning.rollPerPoint(
                                random,
                                FMLEventHandler.getSkill(event.player, 7),
                                ModConfig.levelUpCookingBonusYieldChancePerPointPercent
                        )) {
                    add = event.smelting.copy();
                    add.stackSize *= ModConfig.levelUpCookingBonusYieldExtraCopies;
                }
            } else if (ModConfig.levelUpSmeltingBonusYieldExtraCopies > 0
                    && LevelUpTuning.rollPerPoint(
                            random,
                            FMLEventHandler.getSkill(event.player, 4),
                            ModConfig.levelUpSmeltingBonusYieldChancePerPointPercent
                    )) {
                add = event.smelting.copy();
                add.stackSize *= ModConfig.levelUpSmeltingBonusYieldExtraCopies;
            }
            if (add != null && (entityitem = ForgeHooks.onPlayerTossEvent((EntityPlayer)event.player, (ItemStack)add, (boolean)true)) != null) {
                entityitem.delayBeforeCanPickup = 0;
                entityitem.func_145797_a(event.player.getCommandSenderName());
            }
        }
    }

    @SubscribeEvent
    public void onCrafting(PlayerEvent.ItemCraftedEvent event) {
        LevelUp.takenFromCrafting(event.player, event.crafting, event.craftMatrix);
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        this.loadPlayer(event.player);
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        this.loadPlayer(event.player);
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            this.loadPlayer(event.player);
            LevelUp.configChannel.sendTo(SkillPacketHandler.getConfigPacket(LevelUp.instance.getServerProperties()), (EntityPlayerMP)event.player);
        }
    }

    public void loadPlayer(EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            byte cl = PlayerExtendedProperties.getPlayerClass(player);
            int[] data = PlayerExtendedProperties.from(player).getPlayerData(false);
            LevelUp.initChannel.sendTo(SkillPacketHandler.getPacket(Side.CLIENT, 0, cl, data), (EntityPlayerMP)player);
        }
    }
}
