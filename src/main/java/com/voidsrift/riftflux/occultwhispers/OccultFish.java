package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public final class OccultFish extends EntitySquid implements IEntityAdditionalSpawnData {
    private int variant;

    public OccultFish(World world) {
        super(world);
        if (!world.isRemote) {
            variant = rand.nextInt(4);
        }
    }

    public int getVariant() {
        return variant;
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        entityDropItem(new ItemStack(Items.fish), 0);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setByte("Variant", (byte) variant);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey("Variant", 1)) {
            variant = MathHelper.clamp_int(tag.getByte("Variant"), 0, 3);
        }
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeByte(variant);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        variant = MathHelper.clamp_int(buffer.readUnsignedByte(), 0, 3);
    }
}
