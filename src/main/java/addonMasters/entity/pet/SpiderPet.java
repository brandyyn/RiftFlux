/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.world.World
 */
package addonMasters.entity.pet;

import addonMasters.entity.BeastMasterPet;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class SpiderPet
extends BeastMasterPet {
    private static final ResourceLocation spiderTexture = new ResourceLocation("textures/entity/spider/cave_spider.png");
    private static final ResourceLocation normal = new ResourceLocation("subaraki:mob/spider.png");
    private static final ResourceLocation saddled = new ResourceLocation("subaraki:mob/spider_saddled.png");

    public SpiderPet(World par1World) {
        super(par1World, 2, null, null);
        this.getNavigator().setAvoidsWater(true);
        this.getNavigator().setAvoidSun(true);
        this.getNavigator().setCanSwim(false);
    }

    public SpiderPet(World par1World, EntityPlayer owner, ItemStack is) {
        super(par1World, 2, owner, is);
        this.getNavigator().setAvoidsWater(true);
        this.getNavigator().setAvoidSun(true);
        this.getNavigator().setCanSwim(false);
    }

    protected void attackEntity(Entity par1Entity, float par2) {
        if (par1Entity instanceof EntityLiving) {
            EntityLiving el = (EntityLiving)par1Entity;
            el.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)((EntityPlayer)this.getOwner())), par2);
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity par1Entity) {
        if (super.attackEntityAsMob(par1Entity)) {
            if (par1Entity instanceof EntityLiving && this.getLevel() > 10 && this.rand.nextInt(10) == 0) {
                ((EntityLiving)par1Entity).addPotionEffect(new PotionEffect(Potion.poison.id, 200, this.getLevel() < 50 ? 1 : 2));
            }
            return true;
        }
        return false;
    }

    @Override
    public int getAttackDamage() {
        return 6 + MathHelper.floor_double((double)((double)this.getLevel() * 1.0 / 10.5263));
    }

    @Override
    protected float getBaseHeight() {
        return 0.45f;
    }

    @Override
    public float getBaseWidth() {
        return 0.8f;
    }

    @Override
    public String getDefaultName() {
        return net.minecraft.util.StatCollector.translateToLocal("entity.riftflux.pet.spider.default_name");
    }

    @Override
    public ModelBase getModel() {
        return this.getLevel() < 50 ? this.getModel(0) : this.getModel(1);
    }

    @Override
    public float getMountedSpeed() {
        return 0.6f;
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
        return this.getLevel() < 50 ? spiderTexture : (!this.isSaddled() ? normal : saddled);
    }

    @Override
    protected float jumpHeight() {
        return 0.3f;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.getLevel() <= 200) {
            this.petSize = 0.5f + (float)this.getLevel() / 200.0f * 1.5f;
        } else {
            this.setLevel(200);
            this.petSize = 2.0f;
        }
    }

    @Override
    public double getHealthIncreaseForLeveling() {
        return 25.0 + (double)MathHelper.floor_double((double)((double)this.getLevel() * 1.0 / 1.6));
    }

    @Override
    public double getSpeedIncreaseForLeveling() {
        return 0.2 + (double)this.getLevel() / 400.0;
    }

    @Override
    public int regenDelay() {
        return 50;
    }

    protected void updateAITick() {
        super.updateAITick();
    }
}

