/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.world.World
 */
package addonMasters.entity.pet;

import addonMasters.entity.BeastMasterPet;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class BullPet
extends BeastMasterPet {
    private static final ResourceLocation normal = new ResourceLocation("subaraki:mob/bull.png");
    private static final ResourceLocation saddled = new ResourceLocation("subaraki:mob/bull_saddled.png");
    private static final ResourceLocation cowTexture = new ResourceLocation("textures/entity/cow/cow.png");

    public BullPet(World par1World) {
        super(par1World, 3, null, null);
        this.getNavigator().setAvoidsWater(false);
        this.getNavigator().setCanSwim(true);
    }

    public BullPet(World par1World, EntityPlayer owner, ItemStack is) {
        super(par1World, 3, owner, is);
        this.getNavigator().setAvoidsWater(true);
        this.getNavigator().setCanSwim(true);
    }

    @Override
    public int getAttackDamage() {
        return 4 + MathHelper.floor_double((double)((double)this.getLevel() * 1.0 / 14.18));
    }

    @Override
    protected float getBaseHeight() {
        return 0.7f;
    }

    @Override
    public float getBaseWidth() {
        return 0.5f;
    }

    @Override
    public String getDefaultName() {
        return net.minecraft.util.StatCollector.translateToLocal("entity.riftflux.pet.bull.default_name");
    }

    @Override
    public ModelBase getModel() {
        return this.getLevel() < 50 ? this.getModel(4) : this.getModel(5);
    }

    @Override
    public float getMountedSpeed() {
        return 0.02f;
    }

    @Override
    public double getMountedYOffset() {
        return (double)this.height + (double)this.getLevel() * 1.0 / 350.0;
    }

    @Override
    public float getPetSize() {
        return this.petSize;
    }

    @Override
    public ResourceLocation getTexture() {
        return this.getLevel() < 50 ? cowTexture : (!this.isSaddled() ? normal : saddled);
    }

    @Override
    protected float jumpHeight() {
        return 0.48f;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        this.petSize = this.getLevel() <= 200 ? 0.5f + (float)this.getLevel() / 200.0f * 1.5f : 2.0f;
    }

    @Override
    public double getHealthIncreaseForLeveling() {
        return 30.0 + (double)MathHelper.floor_double((double)((double)this.getLevel() / 1.538));
    }

    @Override
    public double getSpeedIncreaseForLeveling() {
        return 0.2 + (double)this.getLevel() / 500.0;
    }

    @Override
    public int regenDelay() {
        return 40;
    }

    protected void updateAITick() {
        super.updateAITick();
    }
}

