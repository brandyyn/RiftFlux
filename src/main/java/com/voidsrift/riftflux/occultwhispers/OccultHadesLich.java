package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultHadesLich extends OccultTameable implements IRangedAttackMob, IEntityAdditionalSpawnData {
    private static final int[] RING = {4, 12, 14, 22};
    private static final String[] TITLE_KEYS = {"entity.riftflux.occult.lich.ar_zelok", "entity.riftflux.occult.lich.im_larz", "entity.riftflux.occult.lich.un_gelkor"};
    private static Item[] offerings;
    private static Item[] focuses;
    private int kind;
    private long nextServant;

    public OccultHadesLich(World world) {
        super(world);
        setSize(0.7F, 2.0F);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, aiSit);
        tasks.addTask(2, new EntityAIArrowAttack(this, 0.75, 40, 18));
        tasks.addTask(3, new EntityAIFollowOwner(this, 1.0, 9, 3));
        tasks.addTask(4, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
    }

    static void register(Item dullGem) {
        Item fireball = new Item() {
            @Override @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
                lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.little_fireball"));
            }

            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote && world.spawnEntityInWorld(new OccultWorkshopShot(world, player,
                        OccultWorkshopShot.GRENADE, 0, false, 1.3F))) {
                    if (!player.capabilities.isCreativeMode) --stack.stackSize;
                    world.playSoundAtEntity(player, "mob.ghast.charge", 0.6F, 1.2F);
                }
                return stack;
            }
        }.setUnlocalizedName("riftflux.occultwhispers.little_fireball").setTextureName("riftflux:occultwhispers/little_fireball")
                .setCreativeTab(CreativeTabs.tabCombat);
        GameRegistry.registerItem(fireball, "occultwhispers_little_fireball");
        GameRegistry.addShapelessRecipe(new ItemStack(fireball, 5),
                GameRegistry.findItem("riftflux", "occultwhispers_neroli"), Items.nether_wart);
        focuses = new Item[]{Items.blaze_rod, Items.diamond, Items.ender_eye};
        offerings = new Item[]{fireball, dullGem, GameRegistry.findItem("riftflux", "occultwhispers_narcissus")};
        OccultEntityRegistry.registerModEntity(OccultHadesLich.class, "occultwhispers.hades_lich", riftflux.instance, 80, 3, true);
    }

    @Override protected boolean isAIEnabled() { return true; }
    @Override protected boolean canDespawn() { return !isTamed(); }
    @Override public EntityAgeable createChild(EntityAgeable partner) { return null; }
    @Override public EnumCreatureAttribute getCreatureAttribute() { return EnumCreatureAttribute.UNDEAD; }
    @Override public int getTotalArmorValue() { return 9; }
    public int kind() { return kind; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25);
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (!func_152114_e(player) || player.getHeldItem() != null) return false;
        if (!worldObj.isRemote) {
            boolean stay = !isSitting();
            aiSit.setSitting(stay);
            setSitting(stay);
            getNavigator().clearPathEntity();
            setAttackTarget(null);
        }
        return true;
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float range) {
        EntityLivingBase controller = getOwner();
        if (worldObj.isRemote || isSitting() || !(controller instanceof EntityPlayer)
                || !OccultElementalField.eligible((EntityPlayer) controller, target)) return;
        EntityPlayer owner = (EntityPlayer) controller;
        if (kind == 0) {
            OccultDemonFireball flame = new OccultDemonFireball(worldObj, owner, 7);
            flame.setPosition(posX, posY + getEyeHeight(), posZ);
            flame.setThrowableHeading(target.posX - posX, target.posY + target.height * 0.55 - flame.posY,
                    target.posZ - posZ, 1.5F, 1.5F);
            worldObj.spawnEntityInWorld(flame);
        } else if (target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, owner), kind == 1 ? 7 : 9)) {
            target.addPotionEffect(new PotionEffect(kind == 1 ? Potion.moveSlowdown.id : Potion.wither.id, 95, 1));
            ((WorldServer) worldObj).func_147487_a(kind == 1 ? "snowshovel" : "smoke",
                    target.posX, target.posY + 0.7, target.posZ, 14, 0.4, 0.3, 0.4, 0.08);
            long now = worldObj.getTotalWorldTime();
            if (kind == 2 && now >= nextServant) {
                OccultRaisedDead servant = new OccultRaisedDead(worldObj, owner, rand.nextBoolean());
                double sx = posX + (posX < target.posX ? 1.5 : -1.5);
                if (ChthonicKnife.isSafeDestination(worldObj, servant, sx, posY, posZ)) {
                    servant.setPosition(sx, posY, posZ);
                    if (worldObj.checkNoEntityCollision(servant.boundingBox) && worldObj.spawnEntityInWorld(servant)) {
                        servant.expireAt(now + 360);
                        servant.setAttackTarget(target);
                        nextServant = now + 500;
                    }
                }
            }
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        kind = MathHelper.clamp_int(data.getByte("Kind"), 0, 2);
        isImmuneToFire = kind == 0;
        nextServant = data.getLong("NextServant");
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setByte("Kind", (byte) kind);
        data.setLong("NextServant", nextServant);
    }

    @Override public void writeSpawnData(ByteBuf data) { data.writeByte(kind); }
    @Override public void readSpawnData(ByteBuf data) { kind = MathHelper.clamp_int(data.readUnsignedByte(), 0, 2); }

    static final class Shrine extends CultStatue {
        Shrine() { super("hades", "obsidian", 1); }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                int face, float hitX, float hitY, float hitZ) {
            ItemStack trigger = player.getHeldItem();
            if (!player.isSneaking() || trigger == null || trigger.getItem() != HadesRites.soulCharm) {
                return super.onBlockActivated(world, x, y, z, player, face, hitX, hitY, hitZ);
            }
            if (world.isRemote) return true;
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            if (!id.equals(data.cult) || data.faith < 490 || !data.hasMana(player, 15)
                    || !HadesCrook.canInvoke(world, player) || !OccultSatanism.hasBlackCandles(world, x, y, z)
                    || !BaphometStatue.isLoadedBlock(world, x, y - 1, z, Blocks.chest)
                    || !world.canMineBlock(player, x, y - 1, z) || !player.canPlayerEdit(x, y - 1, z, face, trigger)) {
                tell(player, "hades.lich_requirements");
                return true;
            }
            TileEntity tile = world.getTileEntity(x, y - 1, z);
            if (!(tile instanceof TileEntityChest) || !world.isAirBlock(x, y + 1, z) || !world.isAirBlock(x, y + 2, z)) return true;
            TileEntityChest chest = (TileEntityChest) tile;
            if (!matches(chest.getStackInSlot(13), Item.getItemFromBlock(Blocks.gold_ore))) return true;
            ItemStack example = chest.getStackInSlot(RING[0]);
            if (example == null) return true;
            int kind = -1;
            for (int i = 0; i < focuses.length; i++) if (matches(example, focuses[i])) kind = i;
            if (kind < 0 || !player.inventory.hasItem(offerings[kind])) return true;
            for (int slot : RING) if (!matches(chest.getStackInSlot(slot), focuses[kind])) return true;
            OccultHadesLich lich = new OccultHadesLich(world);
            lich.kind = kind;
            lich.isImmuneToFire = kind == 0;
            lich.setLocationAndAngles(x + 0.5, y + 1, z + 0.5, player.rotationYaw, 0);
            lich.setTamed(true);
            lich.func_152115_b(player.getUniqueID().toString());
            lich.setCustomNameTag(net.minecraft.util.StatCollector.translateToLocal(TITLE_KEYS[kind]));
            if (!world.checkNoEntityCollision(lich.boundingBox) || !world.spawnEntityInWorld(lich)) return true;
            if (!player.capabilities.isCreativeMode) {
                chest.decrStackSize(13, 1);
                for (int slot : RING) chest.decrStackSize(slot, 1);
                player.inventory.consumeInventoryItem(offerings[kind]);
                consume(player, trigger, 1);
                OccultSteam.give(player, new ItemStack(Items.glass_bottle));
            }
            data.faith -= 20;
            data.spendMana(player, 15);
            world.playSoundAtEntity(lich, "mob.wither.spawn", 0.75F, 0.72F);
            return true;
        }

        private static boolean matches(ItemStack stack, Item item) {
            return stack != null && stack.stackSize > 0 && stack.getItem() == item
                    && stack.getItemDamage() == 0 && !stack.hasTagCompound();
        }
    }
}
