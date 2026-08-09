/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.client.registry.ClientRegistry
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.gameevent.InputEvent$KeyInputEvent
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.Vec3
 */
package rpgInventory.handlers;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import rpgInventory.RpgInventoryMod;
import rpgInventory.handlers.packets.PacketOpenRpgInventory;
import rpgInventory.utils.ISpecialAbility;
import rpgInventory.utils.RpgUtility;

public class RPGKeyHandler
implements ISpecialAbility {
    protected static KeyBinding keyInventory = new KeyBinding("RPG Inventory Key", 19, "Rpg Inventory");
    protected static KeyBinding keySpecial = new KeyBinding("RPG Special Ability", 33, "Rpg Inventory");

    public RPGKeyHandler() {
        ClientRegistry.registerKeyBinding((KeyBinding)keyInventory);
        ClientRegistry.registerKeyBinding((KeyBinding)keySpecial);
    }

    public EntityLivingBase isTargetingEntity(EntityPlayer player, float distance) {
        Minecraft mc = Minecraft.getMinecraft();
        Entity Return = null;
        float par1 = 1.0f;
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
        return null;
    }

    @SideOnly(value=Side.CLIENT)
    @SubscribeEvent
    public void keys(InputEvent.KeyInputEvent evt) {
        Minecraft mc = Minecraft.getMinecraft();
        GuiScreen guiscreen = mc.currentScreen;
        if (keySpecial.isPressed()) {
            ItemStack item = mc.thePlayer.getCurrentEquippedItem();
            if (guiscreen == null && item != null) {
                Item heldItem = item.getItem();
                ISpecialAbility ability = RpgUtility.allAbilities.get(heldItem);
                if (ability != null && RpgUtility.canSpecial(mc.thePlayer, heldItem)) {
                    ability.specialAbility(item);
                }
            }
        }
        if (keyInventory.isPressed()) {
            RpgInventoryMod.SNW.sendToServer((IMessage)new PacketOpenRpgInventory());
        }
    }

    @Override
    public void specialAbility(ItemStack item) {
    }
}
