package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

final class OccultUrns {
    static final String[] PARTICLES = {"mobSpell", "mobSpell", "happyVillager", "smoke", "cloud", "cloud",
            "mobSpell", "crit", "portal", "largeexplode", "happyVillager", "magicCrit", "portal", "mobSpell",
            "mobSpell", "cloud", "flame", "magicCrit", "reddust", "splash", "fireworksSpark", "witchMagic",
            "largesmoke", "mobSpell", "crit"};
    private static final int[] MANA_RECOVERY = {30, 45, 60, 80};
    private static final String PREFIX = "riftflux.occultwhispers.";
    static Item bloodUrn;
    static Item krakenInk;
    static Item catBone;
    static Item nightAir;
    static Item bloodOfDamned;

    private OccultUrns() {}

    static void register() {
        Item clay = new Item().setUnlocalizedName(PREFIX + "clay_urn")
                .setTextureName("riftflux:occultwhispers/clayurn").setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(clay, "occultwhispers_clay_urn");
        bloodUrn = new BloodUrn();
        GameRegistry.registerItem(bloodUrn, "occultwhispers_blood_urn");
        GameRegistry.addRecipe(new ItemStack(clay, 5), "C C", "C C", " C ", 'C', Items.clay_ball);
        GameRegistry.addSmelting(clay, new ItemStack(bloodUrn), 0);
        Item[] reagents = OccultBotanicals.register();
        krakenInk = reagents[19] = OccultBotanicals.reagent("kraken_ink", "kraken_ink", 19);
        reagents[20] = OccultFairyContent.milkOfDanu;
        Item sap = reagents[21] = OccultBotanicals.reagent("elder_sap", "elder_sap", 21);
        nightAir = reagents[22] = OccultBotanicals.reagent("night_air", "night_air", 22);
        bloodOfDamned = reagents[23] = OccultBotanicals.reagent("blood_of_the_damned", "blood_of_the_damned", 23);
        reagents[24] = OccultFairyContent.jotunnBlood;
        GameRegistry.addShapelessRecipe(new ItemStack(sap), Blocks.sapling, Items.glass_bottle,
                GameRegistry.findItem("riftflux", "occultwhispers_mortar_pestle"));
        catBone = new Item().setUnlocalizedName(PREFIX + "cat_bone")
                .setTextureName("riftflux:occultwhispers/catbone").setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(catBone, "occultwhispers_cat_bone");
        MinecraftForge.EVENT_BUS.register(new CatDrops());
        GameRegistry.addRecipe(new UpgradeRecipe(reagents));
        OccultEntityRegistry.registerModEntity(OccultUrnProjectile.class, "occultwhispers.blood_urn",
                riftflux.instance, 64, 3, true);
        OccultEntityRegistry.registerModEntity(OccultUrnField.class, "occultwhispers.urn_field",
                riftflux.instance, 64, 20, false);
        OccultEntityRegistry.registerModEntity(OccultDeathOmen.class, "occultwhispers.death_omen",
                riftflux.instance, 64, 20, false);
        OccultEntityRegistry.registerModEntity(OccultDemonMob.class, "occultwhispers.demon",
                riftflux.instance, 80, 3, true);
        OccultCorpse.register();
    }

    @SideOnly(Side.CLIENT)
    static String effectName(int effect) {
        return StatCollector.translateToLocal("tooltip." + PREFIX + "urn.effect." + effect);
    }

    static int effect(NBTTagCompound data) {
        return data == null ? 0 : MathHelper.clamp_int(data.getInteger("Effect"), 0, PARTICLES.length - 1);
    }

    static boolean supports(int effect) {
        return effect >= 1 && effect <= 24 && effect != 5 && effect != 12;
    }

    private static final class BloodUrn extends Item {
        BloodUrn() {
            setUnlocalizedName(PREFIX + "blood_urn");
            setTextureName("riftflux:occultwhispers/blood_urn");
            setCreativeTab(CreativeTabs.tabTools);
            setMaxStackSize(16);
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (world.isRemote) return stack;
            NBTTagCompound data = stack.getTagCompound();
            if (supports(effect(data))) {
                if (world.spawnEntityInWorld(new OccultUrnProjectile(world, player, data))) {
                    world.playSoundAtEntity(player, "random.bow", 0.65F, 1);
                    if (!player.capabilities.isCreativeMode) --stack.stackSize;
                }
            } else {
                CultStatue.tell(player, "urn.unprepared");
            }
            return stack;
        }

        @Override @SideOnly(Side.CLIENT)
        public boolean hasEffect(ItemStack stack, int pass) {
            return supports(effect(stack.getTagCompound()));
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            NBTTagCompound data = stack.getTagCompound();
            int effect = effect(data);
            lines.add(StatCollector.translateToLocal("tooltip." + PREFIX + "urn.craft"));
            if (supports(effect)) {
                lines.add(StatCollector.translateToLocalFormatted("tooltip." + PREFIX + "urn.ready", effectName(effect),
                        data.getInteger("Power") + 1, data.getInteger("Duration") + 1,
                        StatCollector.translateToLocal("tooltip." + PREFIX
                                + (data.getBoolean("Linger") ? "urn.linger" : "urn.splash"))));
            }
            lines.add(StatCollector.translateToLocal("tooltip." + PREFIX + "urn.upgrade"));
        }
    }

    private static final class UpgradeRecipe implements IRecipe {
        // Register with Forge's recipe sorter so the class gets a sort position (no "Unknown recipe class" log).
        static {
            net.minecraftforge.oredict.RecipeSorter.register("riftflux:occult_urn_upgrade", UpgradeRecipe.class,
                    net.minecraftforge.oredict.RecipeSorter.Category.SHAPED, "after:minecraft:shaped before:minecraft:shapeless");
        }

        private final Item[] reagents;
        private final Item[] power = {Item.getItemFromBlock(Blocks.tallgrass), Items.gold_nugget, Items.emerald};
        private final Item[] duration = {Item.getItemFromBlock(Blocks.brown_mushroom),
                Items.redstone, Item.getItemFromBlock(Blocks.red_mushroom)};
        private final Item endStone = Item.getItemFromBlock(Blocks.end_stone);

        UpgradeRecipe(Item[] reagents) {
            this.reagents = reagents;
        }

        // Code 1 and 2 replace tiers, 3 and 4 choose dispersal, and 5+ encode the resulting effect.
        private int operation(InventoryCrafting grid) {
            if (grid.getSizeInventory() != 9) return 0;
            ItemStack urn = grid.getStackInSlot(7);
            ItemStack input = grid.getStackInSlot(4);
            if (urn == null || urn.getItem() != bloodUrn || input == null) return 0;
            for (int i = 0; i < 9; i++) {
                if (i != 4 && i != 7 && grid.getStackInSlot(i) != null) return 0;
            }
            NBTTagCompound data = urn.getTagCompound();
            int currentEffect = effect(data);
            int currentPower = data == null ? 0 : MathHelper.clamp_int(data.getInteger("Power"), 0, 3);
            int currentDuration = data == null ? 0 : MathHelper.clamp_int(data.getInteger("Duration"), 0, 3);
            boolean linger = data != null && data.getBoolean("Linger");
            Item ingredient = input.getItem();
            if (currentPower < 3 && power[currentPower] == ingredient) return 1;
            if (currentDuration < 3 && duration[currentDuration] == ingredient) return 2;
            if (ingredient == Items.gunpowder && linger) return 3;
            if (ingredient == endStone && !linger) return 4;
            for (int i = 1; i < reagents.length; i++) {
                if (reagents[i] == ingredient && i != currentEffect && supports(i)) return i + 5;
            }
            return 0;
        }

        @Override public boolean matches(InventoryCrafting grid, World world) { return operation(grid) != 0; }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting grid) {
            int op = operation(grid);
            if (op == 0) return null;
            ItemStack result = grid.getStackInSlot(7).copy();
            result.stackSize = 1;
            if (!result.hasTagCompound()) result.setTagCompound(new NBTTagCompound());
            NBTTagCompound data = result.getTagCompound();
            if (op == 1) data.setInteger("Power", MathHelper.clamp_int(data.getInteger("Power"), 0, 2) + 1);
            else if (op == 2) data.setInteger("Duration", MathHelper.clamp_int(data.getInteger("Duration"), 0, 2) + 1);
            else if (op == 3 || op == 4) data.setBoolean("Linger", op == 4);
            else data.setInteger("Effect", op - 5);
            return result;
        }

        @Override public int getRecipeSize() { return 2; }
        @Override public ItemStack getRecipeOutput() { return null; }
    }

    static boolean isTerrainEffect(int effect) {
        return effect == 6 || effect == 9 || effect == 16 || effect == 23 || effect == 24;
    }

    static void terrain(WorldServer world, EntityPlayer owner, double x, double y, double z,
            int effect, int power, int duration) {
        if (effect == 23) {
            int bx = MathHelper.floor_double(x), by = MathHelper.floor_double(y + 0.2), bz = MathHelper.floor_double(z);
            if (world.difficultySetting != net.minecraft.world.EnumDifficulty.PEACEFUL && world.blockExists(bx, by, bz)
                    && world.isAirBlock(bx, by + 1, bz) && world.isAirBlock(bx, by + 2, bz)
                    && world.isAirBlock(bx, by + 3, bz)) {
                OccultDemonMob demon = new OccultDemonMob(world);
                demon.summonFor(200 + duration * 60);
                demon.setPosition(bx + 0.5, by + 1, bz + 0.5);
                world.spawnEntityInWorld(demon);
            }
            return;
        }
        if (effect == 24) {
            OccultElementalField tremor = new OccultElementalField(world, owner, OccultElementalField.EARTHQUAKE,
                    90 + power * 45);
            tremor.setPosition(x, y, z);
            world.spawnEntityInWorld(tremor);
            return;
        }
        if (effect == 9) {
            // Let Forge's explosion events handle terrain protection, using the initiating player for attribution.
            int bx = MathHelper.floor_double(x), by = MathHelper.floor_double(y), bz = MathHelper.floor_double(z);
            int reach = (power + 1) * 3;
            if (world.checkChunksExist(bx - reach, by, bz - reach, bx + reach, by, bz + reach)) {
                world.newExplosion(owner, x, y, z, 1 + power, false, true);
            }
            return;
        }
        Block placed = effect == 16 ? Blocks.fire : OccultKnifeRites.decayingLumber();
        int originX = MathHelper.floor_double(x), originY = MathHelper.floor_double(y), originZ = MathHelper.floor_double(z);
        int radius = effect == 16 ? (power > 1 ? 2 : power) : 2;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius || effect == 6 && world.rand.nextBoolean()) continue;
                int bx = originX + dx, bz = originZ + dz;
                if (!world.blockExists(bx, originY, bz)) continue;
                for (int dy = -1; dy <= 1; dy++) {
                    int by = originY + dy;
                    if (!world.isAirBlock(bx, by, bz) || !World.doesBlockHaveSolidTopSurface(world, bx, by - 1, bz)) continue;
                    if (world.canMineBlock(owner, bx, by, bz)
                            && owner.canPlayerEdit(bx, by, bz, 1, owner.getHeldItem())
                            && !MinecraftForge.EVENT_BUS.post(new BlockEvent.PlaceEvent(
                                    new BlockSnapshot(world, bx, by, bz, Blocks.air, 0), world.getBlock(bx, by - 1, bz), owner))
                            && world.isAirBlock(bx, by, bz)) {
                        world.setBlock(bx, by, bz, placed, 0, 3);
                    }
                    break;
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    static void pulse(WorldServer world, Entity source, EntityPlayer owner, double x, double y, double z,
            int effect, int power, int duration, int radius, boolean cloud) {
        double height = cloud ? 1 : radius;
        AxisAlignedBB limits = AxisAlignedBB.getBoundingBox(x - radius, y - height, z - radius,
                x + radius, y + height, z + radius);
        if (effect == 14) {
            for (Object entry : world.getEntitiesWithinAABB(OccultCorpse.class, limits)) {
                OccultCorpse corpse = (OccultCorpse) entry;
                if (corpse.getDistanceSq(x, y, z) <= radius * radius) corpse.raise(owner);
            }
            world.func_147487_a(PARTICLES[effect], x, y + 0.3, z, 24, radius * 0.5, 0.3, radius * 0.5, 0.02);
            return;
        }
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class, limits);
        int time = (duration + 1) * 100;
        DamageSource magic = null;
        for (EntityLivingBase target : targets) {
            double distanceSquared = target.getDistanceSq(x, y, z);
            if (distanceSquared > radius * radius || !target.isEntityAlive()) continue;
            EntityPlayer player = target instanceof EntityPlayer ? (EntityPlayer) target : null;
            if (player != null && player != owner && effect != 2 && effect != 11 && !owner.canAttackPlayer(player)) {
                continue;
            }
            if (magic == null) magic = DamageSource.causeIndirectMagicDamage(source, owner);
            OccultWhispersPlayerData data = player == null ? null : OccultWhispersPlayerData.get(player);
            int magnitude = 4 * (power + 1);
            switch (effect) {
                case 1:
                    potion(target, Potion.poison, time, power);
                    break;
                case 2:
                    potion(target, Potion.regeneration, time, power);
                    break;
                case 3:
                    if (target != owner && target.attackEntityFrom(magic, 2 + power)) potion(target, Potion.poison, 40, 0);
                    break;
                case 4:
                    target.attackEntityFrom(magic, 3 + power);
                    potion(target, Potion.moveSlowdown, time, power);
                    break;
                case 7:
                    double dx = target.posX - x, dz = target.posZ - z;
                    double length = Math.sqrt(dx * dx + dz * dz);
                    if (length > 0.05) {
                        double force = power == 0 ? 0.7 : -0.4 - power * 0.15;
                        target.addVelocity(dx * force / length, 0.15, dz * force / length);
                    }
                    break;
                case 8:
                    if (target instanceof EntityWitch || data != null && data.knowledge > 0) {
                        target.attackEntityFrom(magic, magnitude + (data == null ? 0 : Math.min(20, data.knowledge * 0.06F)));
                    }
                    break;
                case 10:
                    if (data != null && !data.cult.isEmpty() && !"lord".equals(data.cult) && !"hephaestus".equals(data.cult)) {
                        target.attackEntityFrom(magic, magnitude + Math.min(20, data.faith * 0.06F));
                    }
                    break;
                case 11:
                    if (data != null) data.restoreMana(player, MANA_RECOVERY[power]);
                    break;
                case 13:
                    if (target != owner) {
                        world.spawnEntityInWorld(new OccultDeathOmen(world, owner, target, x, y + 0.4, z));
                    }
                    break;
                case 15:
                    if (target instanceof OccultDemon || target instanceof OccultBrownie || target instanceof OccultGhost
                            || target instanceof OccultFomorian || target.isEntityUndead()) {
                        target.attackEntityFrom(magic, 5 * (power + 1));
                        if (target instanceof OccultDemonMob) ((OccultDemonMob) target).exorcise();
                    }
                    break;
                case 17:
                    target.attackEntityFrom(magic, 6 << power);
                    break;
                case 18:
                    if (target != owner) {
                        float before = target.getHealth();
                        if (target.attackEntityFrom(magic, 3 * (power + 1))) {
                            owner.heal(Math.max(0, before - target.getHealth()));
                        }
                    }
                    break;
                case 19:
                    target.attackEntityFrom(DamageSource.drown, 3 + power);
                    break;
                case 20:
                    if (target instanceof OccultDemon || target instanceof OccultGhost
                            || target instanceof OccultFomorian || target.isEntityUndead()
                            || data != null && data.soulTaint() > 0) {
                        target.attackEntityFrom(magic, magnitude + (data == null ? 0 : Math.min(25, data.soulTaint() * 0.06F)));
                    }
                    break;
                case 21:
                    potion(target, Potion.moveSlowdown, 100, 3);
                    potion(target, Potion.poison, time, power);
                    break;
                case 22:
                    if (data != null && "lord".equals(data.cult) && data.faith > 0) {
                        target.attackEntityFrom(magic, magnitude + Math.min(25, data.faith * 0.06F));
                    }
                    break;
                default:
                    break;
            }
        }
        world.func_147487_a(PARTICLES[effect], x, y + 0.3, z, cloud ? 15 : 24, radius * 0.5, 0.3, radius * 0.5, 0.02);
    }

    private static void potion(EntityLivingBase target, Potion potion, int duration, int power) {
        PotionEffect current = target.getActivePotionEffect(potion);
        if (current == null || current.getAmplifier() <= power && current.getDuration() < duration - 20) {
            target.addPotionEffect(new PotionEffect(potion.id, duration, power));
        }
    }

    public static final class CatDrops {
        @SubscribeEvent
        public void drops(LivingDropsEvent event) {
            if (!(event.entityLiving instanceof EntityOcelot) || event.entityLiving.worldObj.isRemote) return;
            EntityLivingBase animal = event.entityLiving;
            event.drops.add(new EntityItem(animal.worldObj, animal.posX, animal.posY, animal.posZ, new ItemStack(catBone)));
        }
    }
}
