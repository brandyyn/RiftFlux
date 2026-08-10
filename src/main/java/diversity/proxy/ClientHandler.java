/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  net.minecraft.block.Block
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.ActiveRenderInfo
 *  net.minecraft.enchantment.EnchantmentHelper
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.potion.Potion
 *  net.minecraft.util.MathHelper
 *  net.minecraft.world.World
 *  net.minecraftforge.client.event.EntityViewRenderEvent$FogColors
 */
package diversity.proxy;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import diversity.proxy.ServerHandler;
import diversity.suppliers.EnumBlock;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.EntityViewRenderEvent;

public class ClientHandler
extends ServerHandler {
    @SubscribeEvent
    public void OnFogEvent(EntityViewRenderEvent.FogColors event) {
        float f6;
        float f10;
        Block block = ActiveRenderInfo.getBlockAtEntityViewpoint((World)Minecraft.getMinecraft().theWorld, (EntityLivingBase)event.entity, (float)((float)event.renderPartialTicks));
        float red = event.red;
        float green = event.green;
        float blue = event.blue;
        if (block.equals(EnumBlock.phos_water.block)) {
            f10 = (float)EnchantmentHelper.getRespiration((EntityLivingBase)event.entity) * 0.2f;
            red = 0.16f + f10;
            green = 0.02f + f10;
            blue = 0.2f + f10;
        }
        if (block.equals(EnumBlock.poison_water.block)) {
            f10 = (float)EnchantmentHelper.getRespiration((EntityLivingBase)event.entity) * 0.2f;
            red = 0.02f + f10;
            green = 0.2f + f10;
            blue = 0.02f + f10;
        }
        double d0 = (event.entity.lastTickPosY + (event.entity.posY - event.entity.lastTickPosY) * event.renderPartialTicks) * Minecraft.getMinecraft().theWorld.provider.getVoidFogYFactor();
        if (event.entity.isPotionActive(Potion.blindness)) {
            int i = event.entity.getActivePotionEffect(Potion.blindness).getDuration();
            d0 = i < 20 ? (d0 *= (double)(1.0f - (float)i / 20.0f)) : 0.0;
        }
        if (d0 < 1.0) {
            if (d0 < 0.0) {
                d0 = 0.0;
            }
            d0 *= d0;
            red = (float)((double)red * d0);
            green = (float)((double)green * d0);
            blue = (float)((double)blue * d0);
        }
        if (event.entity.isPotionActive(Potion.nightVision)) {
            int i = Minecraft.getMinecraft().thePlayer.getActivePotionEffect(Potion.nightVision).getDuration();
            float f11 = i > 200 ? 1.0f : 0.7f + MathHelper.sin((float)(((float)i - (float)event.renderPartialTicks) * (float)Math.PI * 0.2f)) * 0.3f;
            f6 = 1.0f / red;
            if (f6 > 1.0f / green) {
                f6 = 1.0f / green;
            }
            if (f6 > 1.0f / blue) {
                f6 = 1.0f / blue;
            }
            red = red * (1.0f - f11) + red * f6 * f11;
            green = green * (1.0f - f11) + green * f6 * f11;
            blue = blue * (1.0f - f11) + blue * f6 * f11;
        }
        if (Minecraft.getMinecraft().gameSettings.anaglyph) {
            float f11 = (red * 30.0f + green * 59.0f + blue * 11.0f) / 100.0f;
            f6 = (red * 30.0f + green * 70.0f) / 100.0f;
            float f7 = (red * 30.0f + blue * 70.0f) / 100.0f;
            red = f11;
            green = f6;
            blue = f7;
        }
        event.red = red;
        event.green = green;
        event.blue = blue;
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayer player = event.player;
        if (player != minecraft.thePlayer
                || !minecraft.gameSettings.keyBindJump.getIsKeyPressed()
                || !isInsideBlueVine(player)) {
            return;
        }
        if (player.motionY < 0.2D) {
            player.motionY = 0.2D;
        }
        player.fallDistance = 0.0F;
    }

    private static boolean isInsideBlueVine(EntityPlayer player) {
        World world = player.worldObj;
        int x = MathHelper.floor_double(player.posX);
        int z = MathHelper.floor_double(player.posZ);
        int minY = MathHelper.floor_double(player.boundingBox.minY + 0.01D);
        int maxY = MathHelper.floor_double(player.boundingBox.maxY - 0.01D);
        for (int y = minY; y <= maxY; y++) {
            if (world.getBlock(x, y, z) == EnumBlock.blue_vine.block) {
                return true;
            }
        }
        return false;
    }
}
