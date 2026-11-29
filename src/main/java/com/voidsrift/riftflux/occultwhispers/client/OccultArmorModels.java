package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;

public final class OccultArmorModels {
    private static final ModelBiped HOOD = new ModelDeerskull(0.3F);
    private static final ModelBiped ROBE = new ModelBarbarianRobe(0.3F);

    private OccultArmorModels() {}

    public static ModelBiped get(EntityLivingBase wearer, boolean hood) {
        ModelBiped model = hood ? HOOD : ROBE;
        model.bipedHead.showModel = hood;
        model.bipedHeadwear.showModel = false;
        model.bipedBody.showModel = !hood;
        model.bipedRightArm.showModel = !hood;
        model.bipedLeftArm.showModel = !hood;
        model.bipedRightLeg.showModel = false;
        model.bipedLeftLeg.showModel = false;
        model.isSneak = wearer.isSneaking();
        model.isRiding = wearer.isRiding();
        model.isChild = wearer.isChild();
        ItemStack item = wearer.getHeldItem();
        model.heldItemRight = item == null ? 0 : 1;
        model.aimedBow = false;
        if (item != null && wearer instanceof EntityPlayer && ((EntityPlayer) wearer).getItemInUseCount() > 0) {
            EnumAction action = item.getItemUseAction();
            if (action == EnumAction.bow) model.aimedBow = true;
            else if (action == EnumAction.block) model.heldItemRight = 3;
        }
        return model;
    }
}
