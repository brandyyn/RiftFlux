package net.mcft.copy.betterstorage.network.packet;

import java.io.IOException;

import net.mcft.copy.betterstorage.network.AbstractPacket;
import net.mcft.copy.betterstorage.utils.PlayerUtils;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;

/** Opens a BetterStorage GUI on the client. */
public class PacketOpenGui extends AbstractPacket<PacketOpenGui> {
	
	public int windowId;
	public String name;
	public int columns;
	public int rows;
	public String title;
	public int color = -1;
	
	public PacketOpenGui() {  }
	public PacketOpenGui(int windowId, String name, int columns, int rows, String title) {
		this(windowId, name, columns, rows, title, -1);
	}
	public PacketOpenGui(int windowId, String name, int columns, int rows, String title, int color) {
		this.windowId = windowId;
		this.name = name;
		this.columns = columns;
		this.rows = rows;
		this.title = title;
		this.color = color;
	}
	
	@Override
	public void encode(PacketBuffer buffer) throws IOException {
		buffer.writeInt(windowId);
		buffer.writeStringToBuffer(name);
		buffer.writeByte(columns);
		buffer.writeByte(rows);
		buffer.writeStringToBuffer(title);
		buffer.writeInt(color);
	}
	
	@Override
	public void decode(PacketBuffer buffer) throws IOException {
		windowId = buffer.readInt();
		name     = buffer.readStringFromBuffer(256);
		columns  = buffer.readByte();
		rows     = buffer.readByte();
		title    = buffer.readStringFromBuffer(256);
		color    = buffer.readInt();
	}
	
	@Override
	public void handle(EntityPlayer player) {
		PlayerUtils.openGui(player, name, columns, rows, title, color);
		player.openContainer.windowId = windowId;
	}
	
}
