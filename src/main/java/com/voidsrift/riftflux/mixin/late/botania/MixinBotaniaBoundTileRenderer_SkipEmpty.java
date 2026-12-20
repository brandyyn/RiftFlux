package com.voidsrift.riftflux.mixin.late.botania;

import baubles.api.BaublesApi;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips Botania BoundTileRenderer's per-frame glPushMatrix/glPushAttrib(GL_LIGHTING_BIT), GL state toggles,
 * and Color.HSBtoRGB calculation when the player holds no ICoordBoundItem and carries no wireframe/in-world
 * renderable Botania items in inventory or Baubles. Caches the full inventory + Baubles scan per client
 * world tick so high-FPS rendering avoids scanning 40+ slots every frame.
 */
@Pseudo
@Mixin(targets = "vazkii.botania.client.core.handler.BoundTileRenderer", remap = false)
public abstract class MixinBotaniaBoundTileRenderer_SkipEmpty {
    @Unique
    private static boolean riftflux$typesResolved;
    @Unique
    private static Class<?> riftflux$coordBoundClass;
    @Unique
    private static Class<?> riftflux$wireframeProviderClass;
    @Unique
    private static Class<?> riftflux$inWorldRenderableClass;
    @Unique
    private static long riftflux$lastScanTick = Long.MIN_VALUE;
    @Unique
    private static int riftflux$lastPlayerId = Integer.MIN_VALUE;
    @Unique
    private static boolean riftflux$cachedHasInventoryItem;

    @Unique
    private static Class<?> riftflux$loadClass(String name) {
        try {
            return Class.forName(name);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Unique
    private static boolean riftflux$hasWireframeItem(ItemStack[] slots) {
        if (slots == null) {
            return false;
        }
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = slots[i];
            if (stack != null) {
                Item item = stack.getItem();
                if (item != null && (riftflux$wireframeProviderClass.isInstance(item)
                        || riftflux$inWorldRenderableClass.isInstance(item))) {
                    return true;
                }
            }
        }
        return false;
    }

    @Inject(method = "onWorldRenderLast", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$skipEmptyBoundTileRender(RenderWorldLastEvent event, CallbackInfo ci) {
        if (!riftflux$typesResolved) {
            riftflux$coordBoundClass = riftflux$loadClass("vazkii.botania.api.wand.ICoordBoundItem");
            riftflux$wireframeProviderClass = riftflux$loadClass("vazkii.botania.api.item.IWireframeCoordinateListProvider");
            riftflux$inWorldRenderableClass = riftflux$loadClass("vazkii.botania.api.item.IInWorldRenderable");
            riftflux$typesResolved = true;
        }
        if (riftflux$coordBoundClass == null || riftflux$wireframeProviderClass == null || riftflux$inWorldRenderableClass == null) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.thePlayer;
        World world = mc.theWorld;
        if (player == null || world == null) {
            ci.cancel();
            return;
        }
        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && held.getItem() != null && riftflux$coordBoundClass.isInstance(held.getItem())) {
            return;
        }
        long tick = world.getTotalWorldTime();
        int playerId = player.getEntityId();
        if (tick != riftflux$lastScanTick || playerId != riftflux$lastPlayerId) {
            riftflux$lastScanTick = tick;
            riftflux$lastPlayerId = playerId;
            boolean found = riftflux$hasWireframeItem(player.inventory.mainInventory)
                    || riftflux$hasWireframeItem(player.inventory.armorInventory);
            if (!found) {
                IInventory baubles = BaublesApi.getBaubles(player);
                if (baubles != null) {
                    int size = baubles.getSizeInventory();
                    for (int i = 0; i < size; i++) {
                        ItemStack stack = baubles.getStackInSlot(i);
                        if (stack != null) {
                            Item item = stack.getItem();
                            if (item != null && (riftflux$wireframeProviderClass.isInstance(item)
                                    || riftflux$inWorldRenderableClass.isInstance(item))) {
                                found = true;
                                break;
                            }
                        }
                    }
                }
            }
            riftflux$cachedHasInventoryItem = found;
        }
        if (!riftflux$cachedHasInventoryItem) {
            ci.cancel();
        }
    }
}
