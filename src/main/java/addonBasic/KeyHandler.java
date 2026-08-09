/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityClientPlayerMP
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.Vec3
 */
package addonBasic;

import addonBasic.RpgBaseAddon;
import addonBasic.packets.PacketArcher;
import addonBasic.packets.PacketBerserker;
import addonBasic.packets.PacketMageHeal;
import addonBasic.packets.PacketMageVortex;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import rpgInventory.handlers.ServerTickHandler;
import rpgInventory.utils.ISpecialAbility;
import rpgInventory.utils.RpgUtility;

public class KeyHandler
implements ISpecialAbility {
    public EntityLivingBase isTargetingEntity(EntityPlayer player, float distance) {
        Minecraft mc = Minecraft.getMinecraft();
        Entity Return = null;
        float par1 = 1.0f;
        try {
            if (mc.renderViewEntity != null && mc.theWorld != null) {
                double var2 = distance;
                mc.objectMouseOver = mc.renderViewEntity.rayTrace((double)distance, 1.0f);
                double var4 = var2;
                Vec3 var6 = mc.renderViewEntity.getPosition(1.0f);
                if (mc.objectMouseOver != null) {
                    var4 = mc.objectMouseOver.hitVec.distanceTo(var6);
                }
                Vec3 var7 = mc.renderViewEntity.getLook(par1);
                Vec3 var8 = var6.addVector(var7.xCoord * var2, var7.yCoord * var2, var7.zCoord * var2);
                float var9 = 1.0f;
                List var10 = mc.theWorld.getEntitiesWithinAABBExcludingEntity((Entity)mc.renderViewEntity, mc.renderViewEntity.boundingBox.addCoord(var7.xCoord * var2, var7.yCoord * var2, var7.zCoord * var2).expand((double)var9, (double)var9, (double)var9));
                double var11 = var4;
                for (int var13 = 0; var13 < var10.size(); ++var13) {
                    double var18;
                    Entity var14 = (Entity)var10.get(var13);
                    if (!var14.canBeCollidedWith()) continue;
                    float var15 = var14.getCollisionBorderSize();
                    AxisAlignedBB var16 = var14.boundingBox.expand((double)var15, (double)var15, (double)var15);
                    MovingObjectPosition var17 = var16.calculateIntercept(var6, var8);
                    if (var16.isVecInside(var6)) {
                        if (0.0 < var11 || var11 == 0.0) {
                            Return = var14;
                            var11 = 0.0;
                        }
                    } else if (var17 != null && ((var18 = var6.distanceTo(var17.hitVec)) < var11 || var11 == 0.0)) {
                        Return = var14;
                        var11 = var18;
                    }
                    if (Return == null || !(Return instanceof EntityLivingBase)) continue;
                    return (EntityLivingBase)Return;
                }
            }
        }
        catch (Throwable e) {
            // empty catch block
        }
        return null;
    }

    @Override
    public void specialAbility(ItemStack item) {
        EntityLivingBase target;
        EntityClientPlayerMP p = Minecraft.getMinecraft().thePlayer;
        if (item.getItem() == RpgBaseAddon.hammer) {
            RpgBaseAddon.SNW.sendToServer((IMessage)new PacketBerserker());
            Integer cooldown = ServerTickHandler.globalCooldownMap.get(p.getDisplayName());
            if (cooldown == null || cooldown <= 0) {
                RpgUtility.spawnParticle((EntityPlayer)p, 6, "smoke", 5, 1);
                RpgUtility.spawnParticle((EntityPlayer)p, 8, "largeexplode", 6, 1);
            }
        }
        if (item.getItem() == RpgBaseAddon.soulSphere) {
            RpgBaseAddon.SNW.sendToServer((IMessage)new PacketMageVortex());
        }
        if (item.getItem() == RpgBaseAddon.lunarStaff) {
            RpgBaseAddon.SNW.sendToServer((IMessage)new PacketMageHeal());
        }
        if (item.getItem() == RpgBaseAddon.elfbow && (target = this.isTargetingEntity((EntityPlayer)Minecraft.getMinecraft().thePlayer, 40.0f)) != null) {
            RpgBaseAddon.SNW.sendToServer((IMessage)new PacketArcher(target.posX, target.posY, target.posZ));
        }
    }
}
