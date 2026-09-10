package com.voidsrift.riftflux.client.worldtooltips;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.PostProcessRenderer;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;

@SideOnly(Side.CLIENT)
public final class WorldTooltipRenderHandler {
    private static final double ENTITY_Y_OFFSET = 0.15D;
    private static final double DISTANCE_EPSILON = 1.0E-4D;

    private WorldTooltip cachedTooltip;
    private WorldTooltip deferredTooltip;
    private float deferredPartialTicks;
    private EntityItem fallbackHoveredItem;
    private World fallbackSearchWorld;
    private EntityLivingBase fallbackSearchViewer;
    private double fallbackSearchPosX;
    private double fallbackSearchPosY;
    private double fallbackSearchPosZ;
    private float fallbackSearchYaw;
    private float fallbackSearchPitch;
    private int fallbackSearchCooldown;
    private boolean fallbackSearchExpanded;
    private double fallbackSearchMaxDistance;
    private double fallbackSearchPadding;
    private double fallbackSearchHorizontalExpand;
    private double fallbackSearchVerticalExpand;

    public void beginDeferredRenderFrame() {
        deferredTooltip = null;
    }

    public void renderDeferred() {
        if (deferredTooltip != null) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null) {
                deferredTooltip.render(mc, deferredPartialTicks);
            }
            deferredTooltip = null;
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!ModConfig.enableWorldTooltips) {
            clearCachedTooltip();
            resetFallbackSearch();
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.renderViewEntity == null) {
            clearCachedTooltip();
            resetFallbackSearch();
            return;
        }
        getOrCreateTooltip(getHoveredItem(mc, 1.0F));
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (!ModConfig.enableWorldTooltips) {
            clearCachedTooltip();
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.fontRenderer == null || mc.renderViewEntity == null) {
            clearCachedTooltip();
            return;
        }

        WorldTooltip tooltip = cachedTooltip;
        if (tooltip == null || !tooltip.isRenderable()) {
            return;
        }

        if (PostProcessRenderer.shouldDeferBloomExcludedWorldOverlays()) {
            deferredTooltip = tooltip;
            deferredPartialTicks = event.partialTicks;
        } else {
            tooltip.render(mc, event.partialTicks);
        }
    }

    private WorldTooltip getOrCreateTooltip(EntityItem hoveredItem) {
        if (hoveredItem == null || hoveredItem.getEntityItem() == null || hoveredItem.getEntityItem().getItem() == null) {
            clearCachedTooltip();
            return null;
        }

        if (cachedTooltip == null || !cachedTooltip.isStillValid(hoveredItem)) {
            cachedTooltip = new WorldTooltip(hoveredItem);
            if (!cachedTooltip.isRenderable()) {
                clearCachedTooltip();
                return null;
            }
        }

        return cachedTooltip;
    }

    private void clearCachedTooltip() {
        cachedTooltip = null;
    }

    private EntityItem getHoveredItem(Minecraft mc, float partialTicks) {
        if (!(mc.renderViewEntity instanceof EntityLivingBase)) {
            return null;
        }

        EntityLivingBase viewer = (EntityLivingBase) mc.renderViewEntity;
        if (viewer.boundingBox == null) {
            return null;
        }

        // Vanilla already performed the crosshair ray trace for this frame. Reuse
        // that result before doing any RiftFlux-specific spatial search.
        EntityItem vanillaItem = getVanillaHoveredItem(mc, viewer);
        if (vanillaItem != null) {
            return vanillaItem;
        }

        boolean expandedSearch = ModConfig.worldTooltipsExpandedSearch;
        double maxDistance = ModConfig.worldTooltipsMaxDistance;
        double horizontalExpand = expandedSearch
                ? Math.max(0.0D, ModConfig.worldTooltipsHoverRadiusHorizontal)
                : 0.0D;
        double verticalExpand = expandedSearch
                ? Math.max(0.0D, ModConfig.worldTooltipsHoverRadiusVertical)
                : 0.0D;
        double queryPadding = ModConfig.worldTooltipsQueryPadding;
        if (isFallbackSearchPoseUnchanged(viewer, mc.theWorld)
                && isFallbackSearchConfigurationUnchanged(
                expandedSearch,
                maxDistance,
                queryPadding,
                horizontalExpand,
                verticalExpand
        ) && fallbackSearchCooldown > 0) {
            fallbackSearchCooldown--;
            return isValidFallbackItem(fallbackHoveredItem) ? fallbackHoveredItem : null;
        }

        rememberFallbackSearchState(
                viewer,
                mc.theWorld,
                expandedSearch,
                maxDistance,
                queryPadding,
                horizontalExpand,
                verticalExpand
        );
        fallbackSearchCooldown = 2;

        mc.mcProfiler.startSection("riftfluxWorldTooltips");
        try {
            Vec3 pickerOrigin = viewer.getPosition(partialTicks);
            Vec3 look = viewer.getLook(partialTicks);
            Vec3 reach = pickerOrigin.addVector(look.xCoord * maxDistance, look.yCoord * maxDistance, look.zCoord * maxDistance);
            List entityList = mc.theWorld.getEntitiesWithinAABB(
                    EntityItem.class,
                    viewer.boundingBox
                            .addCoord(look.xCoord * maxDistance, look.yCoord * maxDistance, look.zCoord * maxDistance)
                            .expand(
                                    queryPadding,
                                    queryPadding,
                                    queryPadding
                            )
            );

            double closestDistance = 0.0D;
            EntityItem closestItem = null;
            Vec3 closestHit = null;

            for (int i = 0; i < entityList.size(); i++) {
                Object candidateObject = entityList.get(i);
                if (!(candidateObject instanceof EntityItem)) {
                    continue;
                }

                EntityItem entity = (EntityItem) candidateObject;
                if (entity.isDead || entity.boundingBox == null || entity.getEntityItem() == null) {
                    continue;
                }

                AxisAlignedBB box = entity.boundingBox.copy();
                if (expandedSearch) {
                    box = box.offset(0.0D, ENTITY_Y_OFFSET, 0.0D)
                            .expand(horizontalExpand, verticalExpand, horizontalExpand);
                }
                MovingObjectPosition intercept = box.calculateIntercept(pickerOrigin, reach);

                if (box.isVecInside(pickerOrigin)) {
                    closestItem = entity;
                    closestDistance = 0.0D;
                    closestHit = getBoxCenter(box);
                    break;
                }

                if (intercept == null) {
                    continue;
                }

                double hitDistance = pickerOrigin.distanceTo(intercept.hitVec);
                if (hitDistance < closestDistance || closestDistance == 0.0D) {
                    closestItem = entity;
                    closestDistance = hitDistance;
                    closestHit = intercept.hitVec;
                }
            }

            if (closestItem == null || closestHit == null) {
                fallbackHoveredItem = null;
                return null;
            }

            if (isOccluded(mc, viewer, partialTicks, closestHit)) {
                fallbackHoveredItem = null;
                return null;
            }
            fallbackHoveredItem = closestItem;
            return closestItem;
        } finally {
            mc.mcProfiler.endSection();
        }
    }

    private boolean isFallbackSearchPoseUnchanged(EntityLivingBase viewer, World world) {
        return fallbackSearchWorld == world
                && fallbackSearchViewer == viewer
                && fallbackSearchPosX == viewer.posX
                && fallbackSearchPosY == viewer.posY
                && fallbackSearchPosZ == viewer.posZ
                && fallbackSearchYaw == viewer.rotationYaw
                && fallbackSearchPitch == viewer.rotationPitch;
    }

    private boolean isFallbackSearchConfigurationUnchanged(
            boolean expandedSearch,
            double maxDistance,
            double queryPadding,
            double horizontalExpand,
            double verticalExpand
    ) {
        return fallbackSearchExpanded == expandedSearch
                && fallbackSearchMaxDistance == maxDistance
                && fallbackSearchPadding == queryPadding
                && fallbackSearchHorizontalExpand == horizontalExpand
                && fallbackSearchVerticalExpand == verticalExpand;
    }

    private void rememberFallbackSearchState(
            EntityLivingBase viewer,
            World world,
            boolean expandedSearch,
            double maxDistance,
            double queryPadding,
            double horizontalExpand,
            double verticalExpand
    ) {
        fallbackSearchViewer = viewer;
        fallbackSearchWorld = world;
        fallbackSearchPosX = viewer.posX;
        fallbackSearchPosY = viewer.posY;
        fallbackSearchPosZ = viewer.posZ;
        fallbackSearchYaw = viewer.rotationYaw;
        fallbackSearchPitch = viewer.rotationPitch;
        fallbackSearchExpanded = expandedSearch;
        fallbackSearchMaxDistance = maxDistance;
        fallbackSearchPadding = queryPadding;
        fallbackSearchHorizontalExpand = horizontalExpand;
        fallbackSearchVerticalExpand = verticalExpand;
    }

    private static boolean isValidFallbackItem(EntityItem item) {
        return item != null
                && !item.isDead
                && item.getEntityItem() != null
                && item.getEntityItem().getItem() != null;
    }

    private void resetFallbackSearch() {
        fallbackHoveredItem = null;
        fallbackSearchWorld = null;
        fallbackSearchViewer = null;
        fallbackSearchCooldown = 0;
    }

    private static EntityItem getVanillaHoveredItem(Minecraft mc, EntityLivingBase viewer) {
        MovingObjectPosition objectMouseOver = mc.objectMouseOver;
        if (objectMouseOver == null || !(objectMouseOver.entityHit instanceof EntityItem)) {
            return null;
        }

        EntityItem item = (EntityItem) objectMouseOver.entityHit;
        if (item.isDead || item.getEntityItem() == null || item.getEntityItem().getItem() == null) {
            return null;
        }

        double maxDistance = Math.max(0.0D, ModConfig.worldTooltipsMaxDistance);
        return viewer.getDistanceSqToEntity(item) <= maxDistance * maxDistance ? item : null;
    }

    private static boolean isOccluded(Minecraft mc, EntityLivingBase viewer, float partialTicks, Vec3 target) {
        Vec3 eyePosition = getEyePosition(viewer, partialTicks);
        double targetDistance = eyePosition.distanceTo(target);
        if (targetDistance <= DISTANCE_EPSILON) {
            return false;
        }

        MovingObjectPosition blockHit = mc.theWorld.func_147447_a(eyePosition, target, false, true, false);
        return blockHit != null
                && blockHit.hitVec != null
                && eyePosition.distanceTo(blockHit.hitVec) + DISTANCE_EPSILON < targetDistance;
    }

    private static Vec3 getEyePosition(EntityLivingBase viewer, float partialTicks) {
        double x = viewer.prevPosX + (viewer.posX - viewer.prevPosX) * partialTicks;
        double y = viewer.prevPosY + (viewer.posY - viewer.prevPosY) * partialTicks + viewer.getEyeHeight();
        double z = viewer.prevPosZ + (viewer.posZ - viewer.prevPosZ) * partialTicks;
        return Vec3.createVectorHelper(x, y, z);
    }

    private static Vec3 getBoxCenter(AxisAlignedBB box) {
        return Vec3.createVectorHelper(
                (box.minX + box.maxX) * 0.5D,
                (box.minY + box.maxY) * 0.5D,
                (box.minZ + box.maxZ) * 0.5D
        );
    }
}
