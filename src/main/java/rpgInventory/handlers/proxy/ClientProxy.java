/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.client.FMLClientHandler
 *  cpw.mods.fml.common.FMLCommonHandler
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.gui.inventory.GuiContainerCreative
 *  net.minecraft.client.gui.inventory.GuiInventory
 *  net.minecraft.client.particle.EntityFX
 *  net.minecraft.client.particle.EntityHeartFX
 *  net.minecraft.client.particle.EntityLargeExplodeFX
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.world.World
 *  net.minecraftforge.common.MinecraftForge
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.util.glu.Sphere
 */
package rpgInventory.handlers.proxy;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.EntityHeartFX;
import net.minecraft.client.particle.EntityLargeExplodeFX;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Sphere;
import rpgInventory.handlers.ClientTickHandler;
import rpgInventory.handlers.RPGKeyHandler;
import rpgInventory.handlers.proxy.CommonProxy;
import rpgInventory.renderer.RenderRpgPlayer;

public class ClientProxy
extends CommonProxy {
    public static int sphereID;
    public static int sphereID2;
    public static boolean firstUpdate;

    @SideOnly(value=Side.CLIENT)
    public static void renderHandler() {
        MinecraftForge.EVENT_BUS.register((Object)new RenderRpgPlayer());
    }

    @Override
    public int getSphereID(boolean isFirstPerson) {
        return isFirstPerson ? sphereID2 : sphereID;
    }

    @Override
    public void load() {
        FMLCommonHandler.instance().bus().register((Object)new ClientTickHandler());
        FMLCommonHandler.instance().bus().register((Object)new RPGKeyHandler());
    }

    @Override
    public void openGUI(EntityPlayer p1, int id) {
        if (Minecraft.getMinecraft().playerController.isInCreativeMode()) {
            Minecraft.getMinecraft().displayGuiScreen((GuiScreen)new GuiContainerCreative(p1));
        } else {
            Minecraft.getMinecraft().displayGuiScreen((GuiScreen)new GuiInventory(p1));
        }
    }

    @Override
    public void registerLate() {
    }

    @Override
    public void registerRenderInformation() {
        Sphere sphere = new Sphere();
        sphere.setDrawStyle(100012);
        sphere.setNormals(100000);
        sphere.setOrientation(100020);
        sphere.setTextureFlag(true);
        sphereID = GL11.glGenLists((int)1);
        GL11.glNewList((int)sphereID, (int)4864);
        GL11.glTranslatef((float)0.5f, (float)0.5f, (float)0.5f);
        sphere.draw(0.5f, 12, 24);
        GL11.glEndList();
        Sphere sphereInside = new Sphere();
        sphereInside.setDrawStyle(100012);
        sphereInside.setNormals(100002);
        sphereInside.setOrientation(100021);
        sphereInside.setTextureFlag(true);
        sphereID2 = GL11.glGenLists((int)1);
        GL11.glNewList((int)sphereID2, (int)4864);
        GL11.glTranslatef((float)0.5f, (float)0.5f, (float)0.5f);
        sphereInside.draw(0.5f, 12, 24);
        GL11.glEndList();
    }

    @Override
    public void spawnCharmParticle(World world, EntityLivingBase el, Random rng, boolean success) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityLargeExplodeFX exfx = new EntityLargeExplodeFX(mc.renderEngine, world, el.posX, el.posY + 0.5, el.posZ, (double)rng.nextFloat(), (double)rng.nextFloat(), (double)rng.nextFloat());
        if (success) {
            exfx.setRBGColorF(0.0f, 1.0f, 0.0f);
        } else {
            exfx.setRBGColorF(1.0f, 0.0f, 0.0f);
        }
        mc.effectRenderer.addEffect((EntityFX)exfx);
    }

    @Override
    public void spawnParticle(World world, EntityLivingBase el, Random rng) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityHeartFX efx = new EntityHeartFX(world, el.posX, el.posY + 0.5 + (double)rng.nextFloat(), el.posZ, (double)rng.nextFloat(), (double)(rng.nextFloat() + 0.4f), (double)rng.nextFloat());
        mc.effectRenderer.addEffect((EntityFX)efx);
    }

    @Override
    public EntityPlayer getClientPlayer() {
        return FMLClientHandler.instance().getClientPlayerEntity();
    }

    static {
        firstUpdate = false;
    }
}

