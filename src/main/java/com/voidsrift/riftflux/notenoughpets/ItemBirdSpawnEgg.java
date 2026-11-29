package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Parrot (meta 0) and crow (meta 1) spawn eggs, kept out of the vanilla EntityList egg table like other RiftFlux eggs. */
public class ItemBirdSpawnEgg extends Item {
    public static final int PARROT = 0;
    public static final int CROW = 1;
    private static final int[] PRIMARY = {0x0DA70B, 0x1C1B24};
    private static final int[] SECONDARY = {0xFF0000, 0x4B4A5A};

    public ItemBirdSpawnEgg() {
        setHasSubtypes(true);
        setMaxStackSize(64);
        setCreativeTab(CreativeTabs.tabMisc);
        setTextureName("minecraft:spawn_egg");
        setUnlocalizedName("riftflux.bird_spawn_egg");
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return stack.getItemDamage() == CROW ? "item.riftflux.crow_spawn_egg" : "item.riftflux.parrot_spawn_egg";
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        if (ModConfig.nepParrots) list.add(new ItemStack(item, 1, PARROT));
        if (ModConfig.nepCrows) list.add(new ItemStack(item, 1, CROW));
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
            float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;
        int meta = stack.getItemDamage();
        if (meta == CROW ? !ModConfig.nepCrows : !ModConfig.nepParrots) return false;
        EntityRiftBird bird = meta == CROW ? new EntityCrow(world) : new EntityParrot(world);
        ForgeDirection direction = ForgeDirection.getOrientation(side);
        bird.setLocationAndAngles(x + direction.offsetX + 0.5D, y + direction.offsetY, z + direction.offsetZ + 0.5D,
                world.rand.nextFloat() * 360.0F, 0.0F);
        bird.onSpawnWithEgg(null);
        if (stack.hasDisplayName()) bird.setCustomNameTag(stack.getDisplayName());
        world.spawnEntityInWorld(bird);
        bird.playLivingSound();
        if (player == null || !player.capabilities.isCreativeMode) --stack.stackSize;
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        return Items.spawn_egg.getIconFromDamageForRenderPass(0, pass);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        int meta = stack.getItemDamage() == CROW ? CROW : PARROT;
        return pass == 0 ? PRIMARY[meta] : SECONDARY[meta];
    }
}
