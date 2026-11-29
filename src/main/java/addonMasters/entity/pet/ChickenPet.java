/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.world.World
 */
package addonMasters.entity.pet;

import addonMasters.entity.BeastMasterPet;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class ChickenPet
extends BeastMasterPet {
    ResourceLocation normal = new ResourceLocation("subaraki:mob/rooster.png");
    ResourceLocation saddled = new ResourceLocation("subaraki:mob/rooster_saddled.png");
    private static final ResourceLocation chickenTexture = new ResourceLocation("textures/entity/chicken.png");
    public float field_70886_e;
    public float destPos;
    public float field_70884_g;
    public float field_70888_h;
    public float field_70889_i = 1.0f;

    public ChickenPet(World par1World, EntityPlayer owner, ItemStack is) {
        super(par1World, 4, owner, is);
        this.getNavigator().setCanSwim(true);
    }

    public ChickenPet(World par1World) {
        super(par1World, 2, null, null);
        this.getNavigator().setCanSwim(true);
    }

    @Override
    public int getAttackDamage() {
        return 2 + MathHelper.floor_double((double)((double)this.getLevel() * 1.0 / 14.25));
    }

    @Override
    protected float getBaseHeight() {
        return 0.3f;
    }

    @Override
    protected float getBaseWidth() {
        return 0.2f;
    }

    @Override
    public String getDefaultName() {
        return net.minecraft.util.StatCollector.translateToLocal("entity.riftflux.pet.chicken.default_name");
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public ModelBase getModel() {
        return this.getLevel() < 50 ? this.getModel(2) : this.getModel(3);
    }

    @Override
    public float getMountedSpeed() {
        return 0.0f;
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
        return this.getLevel() < 50 ? chickenTexture : (!this.isSaddled() ? this.normal : this.saddled);
    }

    @Override
    protected float jumpHeight() {
        return 0.2f;
    }

    @Override
    public int regenDelay() {
        return 30;
    }

    @Override
    public double getHealthIncreaseForLeveling() {
        return 15.0 + (double)MathHelper.floor_double((double)((double)this.getLevel() * 1.0)) / 2.35;
    }

    @Override
    public double getSpeedIncreaseForLeveling() {
        return 0.3 + (double)this.getLevel() * 1.0 / 400.0;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        this.field_70888_h = this.field_70886_e;
        this.field_70884_g = this.destPos;
        this.destPos = (float)((double)this.destPos + (double)(this.onGround ? -1 : 4) * 0.3);
        if (this.destPos < 0.0f) {
            this.destPos = 0.0f;
        }
        if (this.destPos > 1.0f) {
            this.destPos = 1.0f;
        }
        if (!this.onGround && this.field_70889_i < 1.0f) {
            this.field_70889_i = 1.0f;
        }
        this.field_70889_i = (float)((double)this.field_70889_i * 0.9);
        if (!this.onGround && this.motionY < 0.0) {
            this.motionY *= 0.6;
        }
        this.fallDistance = 0.0f;
        if (this.ridingEntity != null) {
            this.ridingEntity.fallDistance = 0.0f;
        }
        this.field_70886_e += this.field_70889_i * 2.0f;
        if (this.getLevel() <= 200) {
            this.petSize = 0.5f + (float)this.getLevel() / 200.0f * 2.0f;
        } else {
            this.setLevel(200);
            this.petSize = 2.0f;
        }
    }
}

