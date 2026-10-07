package com.voidsrift.riftflux.vortex.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import com.voidsrift.riftflux.vortex.item.ItemRucksack;
import com.voidsrift.riftflux.vortex.item.ModItems;

/**
 * Client-side sync for rucksackGuiId on the equipped rucksack stack.
 */
public class PacketRucksackSync implements IMessage, IMessageHandler<PacketRucksackSync, IMessage> {

    private int dim;
    private int playerId;
    private int rucksackGuiId;

    public PacketRucksackSync() {
    }

    public PacketRucksackSync(EntityPlayer player, int rucksackGuiId) {
        this.dim = player.worldObj.provider.dimensionId;
        this.playerId = player.getEntityId();
        this.rucksackGuiId = rucksackGuiId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.dim = buf.readInt();
        this.playerId = buf.readInt();
        this.rucksackGuiId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.dim);
        buf.writeInt(this.playerId);
        buf.writeInt(this.rucksackGuiId);
    }

    @Override
    public IMessage onMessage(final PacketRucksackSync message, final MessageContext ctx) {
        Minecraft.getMinecraft().func_152344_a(new Runnable() {
            @Override
            public void run() {
                // A client packet must update the client world. DimensionManager
                // can return the integrated server's world on this same process.
                World w = Minecraft.getMinecraft().theWorld;
                if (w == null || w.provider.dimensionId != message.dim) return;

                Entity e = w.getEntityByID(message.playerId);
                if (!(e instanceof EntityPlayer)) return;

                EntityPlayer p = (EntityPlayer) e;
                ItemStack armor = ItemRucksack.getEquippedRucksack(p);
                if (armor == null || armor.getItem() != ModItems.rucksack) return;

                NBTTagCompound tag = armor.getTagCompound();
                if (tag == null) {
                    tag = new NBTTagCompound();
                    armor.setTagCompound(tag);
                }
                tag.setInteger("rucksackGuiId", message.rucksackGuiId);
                makamys.satchels.Satchels.onEquipmentChanged(p);
            }
        });

        return null;
    }
}
