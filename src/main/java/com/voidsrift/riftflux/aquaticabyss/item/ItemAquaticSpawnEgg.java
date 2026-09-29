package com.voidsrift.riftflux.aquaticabyss.item;

import com.voidsrift.riftflux.aquaticabyss.AquaticAbyssContent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.List;

/**
 * One metadata-indexed spawn egg per Aquatic Abyss creature. Uses its own item instead of vanilla
 * {@code ItemMonsterPlacer} so no global entity IDs are consumed.
 */
public class ItemAquaticSpawnEgg extends Item {
    @SideOnly(Side.CLIENT)
    private IIcon overlayIcon;

    public ItemAquaticSpawnEgg() {
        setHasSubtypes(true);
        setUnlocalizedName(AquaticAbyssContent.MODID + ".spawn_egg");
        setTextureName("spawn_egg");
        setCreativeTab(AquaticAbyssContent.CREATIVE_TAB);
    }

    private static AquaticAbyssContent.CreatureEntry entry(ItemStack stack) {
        List<AquaticAbyssContent.CreatureEntry> entries = AquaticAbyssContent.getEntries();
        int meta = stack.getItemDamage();
        return meta >= 0 && meta < entries.size() ? entries.get(meta) : null;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        String base = StatCollector.translateToLocal("item.aquaticabyss.spawn_egg.name").trim();
        AquaticAbyssContent.CreatureEntry entry = entry(stack);
        if (entry == null) {
            return base;
        }
        return base + " " + StatCollector.translateToLocal("entity." + entry.getEntityListName() + ".name");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int renderPass) {
        AquaticAbyssContent.CreatureEntry entry = entry(stack);
        if (entry == null) {
            return 0xFFFFFF;
        }
        return renderPass == 0 ? entry.primaryColor : entry.secondaryColor;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
                             int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }

        boolean onFence = side == 1 && world.getBlock(x, y, z).getRenderType() == 11;
        x += Facing.offsetsXForSide[side];
        y += Facing.offsetsYForSide[side];
        z += Facing.offsetsZForSide[side];

        Entity entity = spawnCreature(world, stack, x + 0.5D, y + (onFence ? 0.5D : 0.0D), z + 0.5D);
        if (entity != null) {
            if (entity instanceof EntityLiving && stack.hasDisplayName()) {
                ((EntityLiving)entity).setCustomNameTag(stack.getDisplayName());
            }
            if (!player.capabilities.isCreativeMode) {
                stack.stackSize--;
            }
        }
        return true;
    }

    private static Entity spawnCreature(World world, ItemStack stack, double x, double y, double z) {
        AquaticAbyssContent.CreatureEntry entry = entry(stack);
        if (entry == null || !entry.enabled) {
            return null;
        }

        Entity entity = EntityList.createEntityByName(entry.getEntityListName(), world);
        if (!(entity instanceof EntityLiving)) {
            return null;
        }

        EntityLiving living = (EntityLiving)entity;
        living.setLocationAndAngles(x, y, z, MathHelper.wrapAngleTo180_float(world.rand.nextFloat() * 360.0F), 0.0F);
        living.rotationYawHead = living.rotationYaw;
        living.renderYawOffset = living.rotationYaw;
        living.onSpawnWithEgg(null);
        world.spawnEntityInWorld(living);
        living.playLivingSound();
        return living;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        return pass > 0 ? overlayIcon : super.getIconFromDamageForRenderPass(damage, pass);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        List<AquaticAbyssContent.CreatureEntry> entries = AquaticAbyssContent.getEntries();
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).enabled) {
                list.add(new ItemStack(item, 1, i));
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);
        overlayIcon = register.registerIcon(getIconString() + "_overlay");
    }
}
