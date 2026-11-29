package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.CreepsPlayerData;
import com.voidsrift.riftflux.morecreeps.client.model.ModelLawyerFromHell;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.morecreeps.entity.EntityLawyerFromHell;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Draws the lawyer with its held item and, for living lawyers near the viewer, the client player's current
 * fine (mirrored into {@link CreepsPlayerData} by {@code MessageSetLawyerFine}).
 */
@SideOnly(Side.CLIENT)
public class RenderLawyerFromHell extends RenderCreep {
    private final ModelLawyerFromHell modelLawyer;

    /** The label only changes with the fine, so it is rebuilt then instead of every frame. */
    private int cachedFine = -1;
    private String cachedLabel = "";

    public RenderLawyerFromHell() {
        this(new ModelLawyerFromHell());
    }

    private RenderLawyerFromHell(ModelLawyerFromHell model) {
        super(model, 0.5F);
        modelLawyer = model;
        setNameTagModelHeight(2.0F);
    }

    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
        super.renderEquippedItems(entity, partialTicks);
        // 1.12.2 attached the item to the hidden ModelBiped arm; the visible lawyer arm keeps it in hand.
        CreepsHeldItemRenderer.renderHeldItem(renderManager, entity, modelLawyer.rightarm);
    }

    @Override
    protected void renderCreep(EntityCreepBase creep, double x, double y, double z, float yaw, float partialTicks) {
        super.renderCreep(creep, x, y, z, yaw, partialTicks);

        EntityLawyerFromHell lawyer = (EntityLawyerFromHell) creep;

        if (lawyer.getUndead() || renderManager.livingPlayer == null || lawyer.getDistanceSqToEntity(renderManager.livingPlayer) > 400.0D) {
            return;
        }

        EntityPlayer player = Minecraft.getMinecraft().thePlayer;

        if (player == null) {
            return;
        }

        CreepsPlayerData data = CreepsPlayerData.get(player);

        if (data == null) {
            return;
        }

        int fine = data.getFine();

        if (fine < 1) {
            return;
        }

        // Vanilla nametag placement; lifted one line when the vanilla name tag is also showing.
        double lift = func_110813_b(lawyer) ? 0.25D : 0.0D;
        func_147906_a(lawyer, getLabel(fine), x, y + getNameTagOffset(lawyer) + lift, z, 20);
    }

    private String getLabel(int fine) {
        if (fine != cachedFine) {
            cachedFine = fine;
            // 1.2.5 replaced the fine with "JAIL TIME!" once it reached $2500.
            cachedLabel = fine >= 2500 ? "\u00a7cJAIL TIME!" : "\u00a7cFINE: \u00a72$\u00a7f" + fine;
        }

        return cachedLabel;
    }
}
