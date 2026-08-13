package com.voidsrift.riftflux.combat;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import com.voidsrift.riftflux.util.StickUtil;

import com.voidsrift.riftflux.ModConfig;

@EventBusSubscriber(side = cpw.mods.fml.relauncher.Side.CLIENT)
public final class StickTooltipHandler {

    private StickTooltipHandler() {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.itemStack;
        if (stack == null) return;

        if (!StickUtil.isStick(stack)) return;
        if (!ModConfig.enableStickDamageBonus) return;

        float bonus = ModConfig.stickDamageBonus;
        if (bonus <= 0) return;

        event.toolTip.add(
                EnumChatFormatting.GRAY + "+" +
                        (bonus % 1 == 0 ? Integer.toString((int) bonus) : Float.toString(bonus)) +
                        " Attack Damage"
        );
    }
}
