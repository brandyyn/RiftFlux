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

public class BoarPet
extends BeastMasterPet {
    boolean checked = false;
    ResourceLocation pig = new ResourceLocation("textures/entity/pig/pig.png");
    ResourceLocation normal = new ResourceLocation("subaraki:mob/boar.png");
    ResourceLocation saddled = new ResourceLocation("subaraki:mob/boar_saddled.png");

    public BoarPet(World par1World) {
        this(par1World, null, null);
        this.moveSpeed = 0.58f;
        this.getNavigator().setAvoidsWater(true);
        this.getNavigator().setBreakDoors(true);
        this.getNavigator().setCanSwim(true);
    }

    public BoarPet(World par1World, EntityPlayer owner, ItemStack is) {
        super(par1World, 1, owner, is);
        this.moveSpeed = 0.58f;
        this.getNavigator().setAvoidsWater(true);
        this.getNavigator().setBreakDoors(true);
        this.getNavigator().setSpeed((double)this.moveSpeed);
        this.getNavigator().setCanSwim(true);
    }

    @Override
    public int getAttackDamage() {
        return 7 + MathHelper.floor_double((double)((double)this.getLevel() * 1.0 / 9.52));
    }

    @Override
    protected float getBaseHeight() {
        return 0.5f;
    }

    @Override
    public float getBaseWidth() {
        return 0.5f;
    }

    @Override
    public String getDefaultName() {
        return net.minecraft.util.StatCollector.translateToLocal("entity.riftflux.pet.boar.default_name");
    }

    @Override
    public ModelBase getModel() {
        return this.getLevel() < 50 ? this.getModel(6) : this.getModel(7);
    }

    @Override
    public float getMountedSpeed() {
        return 0.7f;
    }

    @Override
    public double getMountedYOffset() {
        return this.height + (float)(this.getLevel() / 400);
    }

    @Override
    public float getPetSize() {
        return this.petSize;
    }

    @Override
    public ResourceLocation getTexture() {
        return this.getLevel() < 50 ? this.pig : (this.isSaddled() ? this.normal : this.saddled);
    }

    @Override
    protected float jumpHeight() {
        return 0.7f;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        this.petSize = this.getLevel() <= 200 ? 0.5f + (float)this.getLevel() / 200.0f * 1.5f : 2.0f;
    }

    @Override
    public double getHealthIncreaseForLeveling() {
        return 20.0 + (double)MathHelper.floor_double((double)((double)this.getLevel() / 2.5));
    }

    @Override
    public double getSpeedIncreaseForLeveling() {
        return 0.2 + (double)this.getLevel() / 600.0;
    }

    @Override
    public int regenDelay() {
        return 60;
    }
}

