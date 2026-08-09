/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.Minecraft
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.World
 */
package rpgInventory.richUtil;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class Targetting {
    @SideOnly(value=Side.CLIENT)
    public static EntityLivingBase isTargetingLivingEntity(double parDistance) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityLivingBase viewEntity = mc.renderViewEntity;
        World worldObj = viewEntity.worldObj;
        EntityLivingBase Return = null;
        if (viewEntity != null) {
            MovingObjectPosition objectMouseOver = viewEntity.rayTrace(parDistance, 0.5f);
            Vec3 playerPosition = viewEntity.getPosition(1.0f);
            double farDist = parDistance;
            if (objectMouseOver != null) {
                farDist = objectMouseOver.hitVec.distanceTo(playerPosition);
            }
            double closest = farDist;
            Vec3 dirVec = viewEntity.getLookVec();
            Vec3 lookFarCoord = playerPosition.addVector(dirVec.xCoord * parDistance, dirVec.yCoord * parDistance, dirVec.zCoord * parDistance);
            List<EntityLivingBase> targettedEntities = worldObj.getEntitiesWithinAABB(EntityLivingBase.class, viewEntity.boundingBox.addCoord(dirVec.xCoord * parDistance, dirVec.yCoord * parDistance, dirVec.zCoord * parDistance).expand(0.1, 0.1, 0.1));
            targettedEntities.remove(viewEntity);
            for (EntityLivingBase targettedEntity : targettedEntities) {
                if (targettedEntity == null) continue;
                double precheck = viewEntity.getDistanceToEntity((Entity)targettedEntity);
                MovingObjectPosition mopElIntercept = targettedEntity.boundingBox.calculateIntercept(playerPosition, lookFarCoord);
                if (mopElIntercept == null || !(precheck < closest)) continue;
                Return = targettedEntity;
                closest = precheck;
            }
        }
        if (Return != null && Return instanceof EntityLivingBase) {
            return Return;
        }
        return null;
    }
}
