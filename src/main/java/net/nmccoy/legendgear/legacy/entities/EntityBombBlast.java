package net.nmccoy.legendgear.legacy.entities;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import net.nmccoy.legendgear.legacy.LegendGear;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class EntityBombBlast extends Entity {

    private EntityLivingBase owner;

    public EntityBombBlast(World world) {
        super(world);
    }

    public EntityBombBlast(World world, EntityLivingBase thrower, double x, double y, double z) {
        super(world);
        this.owner = thrower;
        this.setPosition(x, y, z);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.ticksExisted == 1) {
            if (this.worldObj.isRemote) {
                for (int i = 0; i < 8; i++) {
                    this.worldObj.spawnParticle("largeexplode", this.posX + this.rand.nextGaussian(), this.posY + this.rand.nextGaussian(), this.posZ + this.rand.nextGaussian(), 0.0D, 0.0D, 0.0D);
                    this.worldObj.spawnParticle("lava", this.posX, this.posY + 0.25D, this.posZ, this.rand.nextGaussian(), this.rand.nextGaussian(), this.rand.nextGaussian());
                    this.worldObj.spawnParticle("explode", this.posX + this.rand.nextGaussian(), this.posY + this.rand.nextGaussian(), this.posZ + this.rand.nextGaussian(), 0.0D, 0.0D, 0.0D);
                }
            } else {
                this.worldObj.playSoundAtEntity(this, "random.explode", 3.0F, 0.7F + (float) Math.random() * 0.2F);

                List entities = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(4.0D, 4.0D, 4.0D));
                DamageSource damage = DamageSource.causeThrownDamage(this, this.owner);
                damage.damageType = "explosion";

                double strength = Math.max(0.0D, LegendGear.bombExplosionStrength);
                double blastRadius = Math.max(0.5D, strength - 0.5D);
                if (strength > 0.0D) {
                    for (Object object : entities) {
                        Entity entity = (Entity) object;
                        Vec3 away = Vec3.createVectorHelper(entity.posX - this.posX, entity.posY - this.posY, entity.posZ - this.posZ);
                        double distance = away.lengthVector();
                        if (distance < blastRadius) {
                            away = away.normalize();
                            if (away.yCoord < 0.6D) {
                                away.yCoord = 0.6D;
                            }
                            double blastForce = strength / (2.0D + distance);
                            if (entity instanceof EntityLivingBase) {
                                entity.attackEntityFrom(damage, LegendGear.bombDamage);
                            }
                            if (!(entity instanceof EntityBomb && ((EntityBomb) entity).unblastable)) {
                                entity.motionX = away.xCoord * blastForce;
                                entity.motionY = away.yCoord * blastForce;
                                entity.motionZ = away.zCoord * blastForce;
                            }
                            entity.fallDistance = 0.0F;
                        }
                    }
                }

                Explosion explosion = null;
                int radius = Math.max(0, Math.round(Math.max(0.0F, LegendGear.bombExplosionStrength) / 4.0F));
                for (int x = (int) Math.floor(this.posX) - radius; x <= (int) Math.floor(this.posX) + radius; x++) {
                    for (int y = (int) Math.floor(this.posY) - radius; y <= (int) Math.floor(this.posY) + radius; y++) {
                        for (int z = (int) Math.floor(this.posZ) - radius; z <= (int) Math.floor(this.posZ) + radius; z++) {
                            Block targetBlock = this.worldObj.getBlock(x, y, z);
                            int meta = this.worldObj.getBlockMetadata(x, y, z);
                            int targetId = Block.getIdFromBlock(targetBlock);
                            if (targetBlock == LegendGear.bombFlower && meta == 0) {
                                LegendGear.bombFlower.onBlockDestroyedByExplosion(this.worldObj, x, y, z, explosion);
                            }
                            if (this.shouldIgniteExplosiveBlock(targetBlock)) {
                                this.igniteExplosiveBlock(targetBlock, x, y, z, explosion);
                            } else if (this.isBombableBlock(targetBlock, meta)) {
                                this.breakBombableBlock(targetBlock, targetId, meta, x, y, z, explosion);
                            }
                        }
                    }
                }
            }
        }

        if (this.ticksExisted > 3) {
            this.setDead();
        }
    }

    @Override
    protected void entityInit() {
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
    }

    private void explodeTntBlockImmediately(int x, int y, int z) {
        this.worldObj.setBlockToAir(x, y, z);
        this.worldObj.createExplosion(
                this.owner == null ? this : this.owner,
                (double) x + 0.5D,
                (double) y + 0.5625D,
                (double) z + 0.5D,
                4.0F,
                true
        );
    }

    private void igniteExplosiveBlock(Block block, int x, int y, int z, Explosion explosion) {
        if (block == Blocks.tnt) {
            this.explodeTntBlockImmediately(x, y, z);
            return;
        }

        this.worldObj.setBlockToAir(x, y, z);
        block.onBlockDestroyedByExplosion(this.worldObj, x, y, z, explosion);
    }

    private void breakBombableBlock(Block block, int blockId, int meta, int x, int y, int z, Explosion explosion) {
        this.worldObj.playAuxSFX(2001, x, y, z, blockId + (meta << 12));
        this.worldObj.setBlockToAir(x, y, z);
        if (!this.isExplosiveBlock(block)) {
            block.onBlockDestroyedByExplosion(this.worldObj, x, y, z, explosion);
        }
    }

    private boolean shouldIgniteExplosiveBlock(Block block) {
        return LegendGear.bombsIgniteExplosiveBlocks && this.isExplosiveBlock(block);
    }

    private boolean isExplosiveBlock(Block block) {
        if (block == null || block == Blocks.air) {
            return false;
        }
        if (block == Blocks.tnt || block.getMaterial() == Material.tnt) {
            return true;
        }

        for (Class<?> type = block.getClass(); type != null; type = type.getSuperclass()) {
            String className = type.getName();
            if ("com.hbm.blocks.bomb.BlockDetonatable".equals(className)
                    || this.implementsNamedInterface(type, "api.hbm.block.IFuckingExplode")) {
                return true;
            }

            String simpleName = type.getSimpleName().toLowerCase(Locale.ROOT);
            if (simpleName.contains("tnt") || simpleName.contains("dynamite") || simpleName.contains("explosive")) {
                return true;
            }
        }

        return false;
    }

    private boolean implementsNamedInterface(Class<?> type, String interfaceName) {
        if (type == null) {
            return false;
        }

        Class<?>[] interfaces = type.getInterfaces();
        for (Class<?> iface : interfaces) {
            if (interfaceName.equals(iface.getName()) || this.implementsNamedInterface(iface, interfaceName)) {
                return true;
            }
        }
        return false;
    }

    private boolean isBombableBlock(Block block, int meta) {
        int targetId = Block.getIdFromBlock(block);
        if (targetId != 0 && Arrays.binarySearch(LegendGear.bombableBlockMetas, this.encodeBlockMeta(targetId, meta)) >= 0) {
            return true;
        }
        if (targetId != 0 && Arrays.binarySearch(LegendGear.bombableBlocks, targetId) >= 0) {
            return true;
        }
        if (LegendGear.bombableBlockOreIds.length <= 0 || block == null) {
            return false;
        }

        Item item = Item.getItemFromBlock(block);
        if (item == null) {
            return false;
        }

        int[] oreIds = OreDictionary.getOreIDs(new ItemStack(item, 1, meta));
        for (int oreId : oreIds) {
            if (Arrays.binarySearch(LegendGear.bombableBlockOreIds, oreId) >= 0) {
                return true;
            }
        }
        return false;
    }

    private int encodeBlockMeta(int blockId, int meta) {
        return blockId << 16 | meta & 0xFFFF;
    }
}
