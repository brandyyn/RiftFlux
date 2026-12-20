package com.voidsrift.riftflux.mixin.late.redstonepaste;

import java.lang.reflect.Field;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Caches RedstonePasteMod's paste block/item references once and short-circuits
 * RedstonePasteHighlighter.HighlightHandler on every DrawBlockHighlightEvent when the player is
 * neither holding a RedstonePaste item nor targeting a RedstonePaste block, avoiding per-frame
 * Item.getItemFromBlock registry lookups and timer math.
 */
@Pseudo
@Mixin(targets = "fyber.redstonepastemod.client.RedstonePasteHighlighter", remap = false)
public abstract class MixinRedstonePasteHighlighter_FastSkip {

    @Shadow(remap = false)
    private long lastSystemTime;

    @Shadow(remap = false)
    private static long getSystemTime() {
        throw new AssertionError();
    }

    @Unique
    private static boolean riftflux$resolved;

    @Unique
    private static boolean riftflux$valid;

    @Unique
    private static Block riftflux$pasteBlock;

    @Unique
    private static Item riftflux$pasteItem;

    @Unique
    private static Item riftflux$stickyRepeater;

    @Unique
    private static Item riftflux$stickyComparator;

    @Unique
    private boolean riftflux$wasSkipped;

    @Unique
    private static void riftflux$ensureResolved() {
        if (riftflux$resolved) {
            return;
        }
        try {
            Class<?> modCls = Class.forName("fyber.redstonepastemod.RedstonePasteMod");
            Field instField = modCls.getField("instance");
            Object inst = instField.get(null);
            if (inst == null) {
                return;
            }
            Block pasteBlock = (Block) modCls.getField("blockRedstonePaste").get(inst);
            if (pasteBlock == null) {
                return;
            }
            Item pasteItem = Item.getItemFromBlock(pasteBlock);
            Item repeater = (Item) modCls.getField("itemStickyRepeater").get(inst);
            Item comparator = (Item) modCls.getField("itemStickyComparator").get(inst);
            riftflux$pasteBlock = pasteBlock;
            riftflux$pasteItem = pasteItem;
            riftflux$stickyRepeater = repeater;
            riftflux$stickyComparator = comparator;
            riftflux$valid = true;
            riftflux$resolved = true;
        } catch (Throwable ignored) {
            riftflux$valid = false;
            riftflux$resolved = true;
        }
    }

    @Inject(
            method = "HighlightHandler(Lnet/minecraftforge/client/event/DrawBlockHighlightEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$fastSkipHighlight(DrawBlockHighlightEvent event, CallbackInfo ci) {
        if (event == null) {
            return;
        }
        EntityPlayer player = event.player;
        MovingObjectPosition target = event.target;
        if (player == null || target == null || target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            this.riftflux$wasSkipped = true;
            ci.cancel();
            return;
        }
        if (!riftflux$resolved) {
            riftflux$ensureResolved();
        }
        if (!riftflux$valid) {
            return;
        }
        ItemStack stack = event.currentItem;
        if (stack != null) {
            Item held = stack.getItem();
            if (held == riftflux$pasteItem
                    || held == riftflux$stickyRepeater
                    || held == riftflux$stickyComparator) {
                if (this.riftflux$wasSkipped) {
                    this.lastSystemTime = getSystemTime();
                    this.riftflux$wasSkipped = false;
                }
                return;
            }
        }
        if (player.worldObj != null
                && player.worldObj.getBlock(target.blockX, target.blockY, target.blockZ) == riftflux$pasteBlock) {
            if (this.riftflux$wasSkipped) {
                this.lastSystemTime = getSystemTime();
                this.riftflux$wasSkipped = false;
            }
            return;
        }
        this.riftflux$wasSkipped = true;
        ci.cancel();
    }
}
