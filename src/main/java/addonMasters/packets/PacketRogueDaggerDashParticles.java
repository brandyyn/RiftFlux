package addonMasters.packets;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.nmccoy.legendgear.legacy.entities.EntityGrindStar;

/** Starts the local Starbeam particle trail after a successful Rogue Dagger dash. */
public final class PacketRogueDaggerDashParticles implements IMessage {
    @Override
    public void fromBytes(ByteBuf buf) {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    public static final class Handler implements IMessageHandler<PacketRogueDaggerDashParticles, IMessage> {
        @Override
        public IMessage onMessage(PacketRogueDaggerDashParticles message, MessageContext context) {
            final Minecraft minecraft = Minecraft.getMinecraft();
            minecraft.func_152344_a(new Runnable() {
                @Override
                public void run() {
                    EntityPlayer player = minecraft.thePlayer;
                    if (player == null || minecraft.theWorld == null) {
                        return;
                    }
                    player.getEntityData().setBoolean(EntityGrindStar.STARBEAM_LAUNCH_PARTICLES, true);
                    player.getEntityData().setInteger(
                            EntityGrindStar.STARBEAM_LAUNCH_PARTICLE_START, player.ticksExisted);
                }
            });
            return null;
        }
    }
}
