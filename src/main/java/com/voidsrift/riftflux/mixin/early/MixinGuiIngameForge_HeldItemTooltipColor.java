package com.voidsrift.riftflux.mixin.early;

import net.minecraft.client.Minecraft;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.GuiIngameForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = GuiIngameForge.class, remap = false)
public abstract class MixinGuiIngameForge_HeldItemTooltipColor {
    @ModifyVariable(method = "renderToolHightlight", at = @At(value = "STORE"), ordinal = 0)
    private String riftflux$colorHeldItemName(String name) {
        Minecraft minecraft = Minecraft.getMinecraft();
        ItemStack heldItem = minecraft == null || minecraft.thePlayer == null
                ? null
                : minecraft.thePlayer.getHeldItem();
        if (heldItem == null) {
            return name;
        }

        EnumRarity rarity = heldItem.getRarity();
        return rarity == null || rarity.rarityColor == null
                ? name
                : rarity.rarityColor + name;
    }
}
