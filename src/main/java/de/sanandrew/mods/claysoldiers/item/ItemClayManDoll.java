/*
 * Decompiled with CFR 0.152.
 */
package de.sanandrew.mods.claysoldiers.item;

import de.sanandrew.mods.claysoldiers.entity.EntityClayMan;
import de.sanandrew.mods.claysoldiers.util.IDisruptable;
import de.sanandrew.mods.claysoldiers.util.soldier.ClaymanTeam;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ItemClayManDoll
extends Item
implements IDisruptable {
    public ItemClayManDoll() {
        this.maxStackSize = 16;
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
    }

    public static EntityClayMan spawnClayMan(World world, String team, double x, double y, double z) {
        EntityClayMan jordan = new EntityClayMan(world, team);
        jordan.setLocationAndAngles(x, y, z, MathHelper.wrapAngleTo180_float(world.rand.nextFloat() * 360.0f), 0.0f);
        jordan.rotationYawHead = jordan.rotationYaw;
        jordan.renderYawOffset = jordan.rotationYaw;
        world.spawnEntityInWorld(jordan);
        jordan.playSound("step.gravel", 1.0f, 1.0f);
        return jordan;
    }

    public static ClaymanTeam getTeam(ItemStack stack) {
        if (stack != null) {
            NBTTagCompound itemNbt = stack.getTagCompound();
            if (itemNbt != null && itemNbt.hasKey("team")) {
                return ClaymanTeam.getTeam(itemNbt.getString("team"));
            }
            return ClaymanTeam.NULL_TEAM;
        }
        return ClaymanTeam.NULL_TEAM;
    }

    public static ItemStack setTeamForItem(String team, ItemStack stack) {
        NBTTagCompound nbt = new NBTTagCompound();
        if (stack.hasTagCompound()) {
            nbt = stack.getTagCompound();
        }
        nbt.setString("team", team);
        stack.setTagCompound(nbt);
        return stack;
    }

    @Override
    public IIcon getIconIndex(ItemStack stack) {
        return ItemClayManDoll.getTeam(stack).getIconInstance();
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int blockX, int blockY, int blockZ, int side, float offX, float offY, float offZ) {
        if (world.isRemote) {
            return true;
        }
        Block block = world.getBlock(blockX, blockY, blockZ);
        double entityOffY = 0.0;
        int maxSpawns = stack.stackSize;
        if (player.isSneaking()) {
            maxSpawns = 1;
        }
        if (side == 1 && block.getRenderType() == 11) {
            entityOffY = 0.5;
        }
        blockX += Facing.offsetsXForSide[side];
        blockY += Facing.offsetsYForSide[side];
        blockZ += Facing.offsetsZForSide[side];
        for (int i = 0; i < maxSpawns; ++i) {
            EntityClayMan dan = ItemClayManDoll.spawnClayMan(world, ItemClayManDoll.getTeam(stack).getTeamName(), (double)blockX + 0.5, (double)blockY + entityOffY, (double)blockZ + 0.5);
            if (dan == null) continue;
            if (stack.hasDisplayName()) {
                dan.setCustomNameTag(stack.getDisplayName());
            }
            if (player.capabilities.isCreativeMode) continue;
            dan.dollItem = stack.splitStack(1);
        }
        return true;
    }

    @Override
    public String getUnlocalizedName(ItemStack par1ItemStack) {
        ClaymanTeam team = ItemClayManDoll.getTeam(par1ItemStack);
        String name = unlocalizedNames.get(team);
        if (name == null) {
            name = super.getUnlocalizedName(par1ItemStack) + '.' + team.getTeamName().toLowerCase();
            unlocalizedNames.put(team, name);
        }
        return name;
    }

    /** Unlocalized names per team (a bounded registry), built once: asked for every frame a doll is drawn or hovered. */
    private final it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap<ClaymanTeam, String> unlocalizedNames =
            new it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap<ClaymanTeam, String>();

    @Override
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return ItemClayManDoll.getTeam(stack).getIconColor();
    }

    @Override
    public void getSubItems(Item itemInst, CreativeTabs creativeTab, List stacks) {
        for (String team : ClaymanTeam.getTeamNamesForDolls()) {
            ItemStack stack = new ItemStack(this, 1);
            ItemClayManDoll.setTeamForItem(team, stack);
            stacks.add(stack);
        }
    }

    @Override
    public void registerIcons(IIconRegister iconRegister) {
        ClaymanTeam.registerIcons(iconRegister);
    }

    public IIcon getIcon(ItemStack stack, int pass) {
        return ItemClayManDoll.getTeam(stack).getIconInstance();
    }

    @Override
    public void disrupt() {
    }
}

