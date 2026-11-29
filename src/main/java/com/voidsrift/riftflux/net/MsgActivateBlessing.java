package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.blessings.BlessingHelper;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;

public class MsgActivateBlessing implements IMessage {
    private int x;
    private int y;
    private int z;

    public MsgActivateBlessing() {
    }

    public MsgActivateBlessing(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
    }

    public static class Handler implements IMessageHandler<MsgActivateBlessing, IMessage> {
        @Override
        public IMessage onMessage(MsgActivateBlessing msg, MessageContext ctx) {
            if (ctx == null || ctx.getServerHandler() == null) {
                return null;
            }
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null) {
                return null;
            }
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    activate(player);
                }
            });
            return null;
        }

        private void activate(EntityPlayerMP player) {
            if (!ModConfig.blessingsEnabled) {
                return;
            }
            String blessing = BlessingHelper.getBlessing(player);
            if (blessing == null) {
                return;
            }

            BlessingHelper.ensureBlessingState(player);
            boolean active = BlessingHelper.isActive(player);
            int cooldown = BlessingHelper.getCooldown(player);

            if (cooldown > 0) {
                int seconds = cooldown / 20;
                player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.blessing_is_on_cooldown_ss", seconds));
                return;
            }

            if ("Berserker".equals(blessing)) {
                if (!active) {
                    int counter = BlessingHelper.getCounter(player);
                    if (counter > 0) {
                        BlessingHelper.setTimer(player, 0);
                        BlessingHelper.setActive(player, true);
                        player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.you_enter_berserk_mode"));
                    } else {
                        player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.you_have_no_berserk_counters"));
                    }
                } else {
                    BlessingHelper.setActive(player, false);
                    BlessingHelper.setCooldown(player, 1200);
                    BlessingHelper.setTimer(player, 0);
                    player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.you_calm_down"));
                }
                return;
            }

            if ("Mechanic".equals(blessing)) {
                player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.no_selected_trap"));
                return;
            }

            player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.your_blessing_has_no_active_ability"));
        }
    }
}
