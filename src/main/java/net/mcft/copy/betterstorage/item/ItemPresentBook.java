package net.mcft.copy.betterstorage.item;

import java.util.List;

import net.mcft.copy.betterstorage.misc.ChristmasEventHandler;
import net.mcft.copy.betterstorage.misc.Constants;
import net.mcft.copy.betterstorage.utils.MiscUtils;
import net.mcft.copy.betterstorage.utils.NbtUtils;
import net.mcft.copy.betterstorage.utils.StackUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemEditableBook;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemPresentBook extends ItemEditableBook {
	
	public ItemPresentBook() {
		setMaxStackSize(1);
		setCreativeTab(null);
		
		String name = MiscUtils.getName(this);
		setUnlocalizedName(Constants.modId + "." + name);
		setTextureName(Constants.modId + ":" + name);
		GameRegistry.registerItem(this, name, Constants.modId);
	}
	
	@Override
	@SideOnly(Side.CLIENT)
	public boolean hasEffect(ItemStack stack) { return true; }
	
	@Override
	public EnumRarity getRarity(ItemStack stack) { return EnumRarity.rare; }
	
	@Override
	public String getItemStackDisplayName(ItemStack stack) {
		return StatCollector.translateToLocalFormatted("item.betterstorage.presentBook.title", StackUtils.get(stack, 9001, "year"));
	}
	
	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advancedTooltips) {
		list.add(EnumChatFormatting.DARK_GRAY + "" + EnumChatFormatting.ITALIC + net.minecraft.util.StatCollector.translateToLocal("text.riftflux.an_instructionary_tale"));
		list.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.present_book_for", StackUtils.get(stack, "[undefined]", "name")));
	}
	
	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote || !ChristmasEventHandler.isBeforeChristmas() ||
		    (StackUtils.get(stack, 9001, "year") != ChristmasEventHandler.getYear()))
			return stack;
		
		int days = (24 - ChristmasEventHandler.getDay());
		
		String b = EnumChatFormatting.BOLD.toString();
		
		String red = EnumChatFormatting.RED.toString();
		String blue = EnumChatFormatting.BLUE.toString();
		String black = EnumChatFormatting.BLACK.toString();
		String darkRed = EnumChatFormatting.DARK_RED.toString();
		String darkGray = EnumChatFormatting.DARK_GRAY.toString();
		
		// Lang files cannot hold newlines, so each page is assembled from one key per line.
		NBTTagList pages = NbtUtils.createList(
				lines("book.betterstorage.present.p1.title", "book.betterstorage.present.p1.byline", "",
						StatCollector.translateToLocalFormatted("book.betterstorage.present.p1.dear", StackUtils.get(stack, "[undefined]", "name")),
						StatCollector.translateToLocalFormatted((days != 1) ? "book.betterstorage.present.p1.countdown" : "book.betterstorage.present.p1.countdown_one", days),
						"", "book.betterstorage.present.p1.question"),
				lines("book.betterstorage.present.p2.title", "book.betterstorage.present.p2.rule",
						"book.betterstorage.present.p2.intro", "", "book.betterstorage.present.p2.hold"),
				lines("book.betterstorage.present.p3.title", "", "book.betterstorage.present.p3.how",
						"book.betterstorage.present.p3.step_box", "book.betterstorage.present.p3.step_wool",
						"book.betterstorage.present.p3.wool_choice", "", "book.betterstorage.present.p3.recipe", "",
						red+b + " #" +    blue+b + "#" + red+b + "# " +          "#" +    blue+b + "#" +  red+b + "#",
						" #" + darkRed+b + "O" + red+b + "# " + blue+b + "#" + darkRed+b + "O" + blue+b + "#  " + darkGray+b + "#" + black + StatCollector.translateToLocal("book.betterstorage.present.p3.wool_legend"),
						red+b + " #" +    blue+b + "#" + red+b + "# " +          "#" +    blue+b + "#" +  red+b + "#  " +  darkRed+b + "O" + black + StatCollector.translateToLocal("book.betterstorage.present.p3.box_legend")),
				lines("book.betterstorage.present.p4.title", "", "book.betterstorage.present.p4.chaos",
						"book.betterstorage.present.p4.name_tags", "", "book.betterstorage.present.p4.remove_tags"),
				lines("book.betterstorage.present.p5.title", "", "book.betterstorage.present.p5.keep",
						"book.betterstorage.present.p5.christmas", "", "book.betterstorage.present.p5.own_book")
			);
		
		showBookScreen(player, pages);
		return stack;
	}
	
	@SideOnly(Side.CLIENT)
	/** Joins lines into one page; each entry is a lang key, a pre-built line, or "" for a blank line. */
	private static String lines(String... keysOrLines) {
		StringBuilder page = new StringBuilder();
		for (int index = 0; index < keysOrLines.length; index++) {
			if (index > 0) page.append('\n');
			String entry = keysOrLines[index];
			page.append(StatCollector.canTranslate(entry) ? StatCollector.translateToLocal(entry) : entry);
		}
		return page.toString();
	}
	
	public static void showBookScreen(EntityPlayer player, NBTTagList pages) {
		ItemStack stack = new ItemStack(Items.written_book);
		StackUtils.set(stack, pages, "pages");
		Minecraft.getMinecraft().displayGuiScreen(new GuiScreenBook(player, stack, false));
	}
	
}
