package de.rinonline.korinrpg.Helper.Network;

import cpw.mods.fml.relauncher.Side;
import de.rinonline.korinrpg.Helper.NBT.RINPlayer2;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;

/**
 * Stamina state for the owning client: six numbers and a flag written as raw bytes (41 bytes). It used
 * to carry an NBT compound, which PacketBuffer always GZIP-compresses, built and compressed on every send.
 */
public class SyncNewPlayerPropsMessage
extends AbstractMessage.AbstractClientMessage<SyncNewPlayerPropsMessage> {
    private double sprintime;
    private double retime;
    private boolean overcharged;
    private double overchargetime;
    private double maxSprintingtime;
    private double staminaRegen;

    public SyncNewPlayerPropsMessage() {
    }

    public SyncNewPlayerPropsMessage(EntityPlayer player) {
        RINPlayer2 props = RINPlayer2.get(player);
        this.sprintime = props.getSprintime();
        this.retime = props.getRetime();
        this.overcharged = props.isOvercharged();
        this.overchargetime = props.getOverchargetime();
        this.maxSprintingtime = props.getMaxSprintingtime();
        this.staminaRegen = props.getStaminaRegen();
    }

    @Override
    protected void read(PacketBuffer buffer) throws IOException {
        this.sprintime = buffer.readDouble();
        this.retime = buffer.readDouble();
        this.overcharged = buffer.readBoolean();
        this.overchargetime = buffer.readDouble();
        this.maxSprintingtime = buffer.readDouble();
        this.staminaRegen = buffer.readDouble();
    }

    @Override
    protected void write(PacketBuffer buffer) throws IOException {
        buffer.writeDouble(this.sprintime);
        buffer.writeDouble(this.retime);
        buffer.writeBoolean(this.overcharged);
        buffer.writeDouble(this.overchargetime);
        buffer.writeDouble(this.maxSprintingtime);
        buffer.writeDouble(this.staminaRegen);
    }

    @Override
    public void process(EntityPlayer player, Side side) {
        RINPlayer2 props = RINPlayer2.get(player);
        if (props != null) {
            props.applySync(this.sprintime, this.retime, this.overcharged, this.overchargetime,
                    this.maxSprintingtime, this.staminaRegen);
        }
    }
}
