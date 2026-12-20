package com.voidsrift.riftflux.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

/**
 * Per-frame cache for ActiveRenderInfo.getBlockAtEntityViewpoint(World, EntityLivingBase, float).
 * Scoped strictly to EntityRenderer.renderWorld so no World or Entity references persist past a frame.
 */
public final class ActiveRenderInfoViewpointCache {
    private static boolean frameOpen;
    private static boolean valid;
    private static World cachedWorld;
    private static EntityLivingBase cachedEntity;
    private static float cachedPartialTicks;
    private static double cachedPosX;
    private static double cachedPosY;
    private static double cachedPosZ;
    private static float cachedPitch;
    private static float cachedYaw;
    private static int cachedThirdPerson;
    private static Block cachedBlock;

    private ActiveRenderInfoViewpointCache() {
    }

    public static void beginFrame() {
        frameOpen = true;
        valid = false;
        cachedWorld = null;
        cachedEntity = null;
        cachedBlock = null;
    }

    public static void endFrame() {
        frameOpen = false;
        valid = false;
        cachedWorld = null;
        cachedEntity = null;
        cachedBlock = null;
    }

    public static boolean isFrameOpen() {
        return frameOpen;
    }

    public static boolean matches(World world, EntityLivingBase entity, float partialTicks) {
        if (!frameOpen || !valid || world != cachedWorld || entity != cachedEntity
                || Float.floatToRawIntBits(partialTicks) != Float.floatToRawIntBits(cachedPartialTicks)
                || entity == null) {
            return false;
        }
        Minecraft mc = Minecraft.getMinecraft();
        int thirdPerson = (mc != null && mc.gameSettings != null) ? mc.gameSettings.thirdPersonView : -1;
        return thirdPerson == cachedThirdPerson
                && entity.posX == cachedPosX
                && entity.posY == cachedPosY
                && entity.posZ == cachedPosZ
                && entity.rotationPitch == cachedPitch
                && entity.rotationYaw == cachedYaw;
    }

    public static Block getCachedBlock() {
        return cachedBlock;
    }

    public static void store(World world, EntityLivingBase entity, float partialTicks, Block block) {
        if (!frameOpen || world == null || entity == null) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        cachedWorld = world;
        cachedEntity = entity;
        cachedPartialTicks = partialTicks;
        cachedPosX = entity.posX;
        cachedPosY = entity.posY;
        cachedPosZ = entity.posZ;
        cachedPitch = entity.rotationPitch;
        cachedYaw = entity.rotationYaw;
        cachedThirdPerson = (mc != null && mc.gameSettings != null) ? mc.gameSettings.thirdPersonView : -1;
        cachedBlock = block;
        valid = true;
    }
}
