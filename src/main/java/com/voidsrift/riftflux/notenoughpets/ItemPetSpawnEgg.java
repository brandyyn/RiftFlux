package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Spawn eggs for every cat breed, wolf colour / dog breed and the brown mooshroom. They spawn the vanilla ocelot,
 * wolf and mooshroom with the chosen look, so the animals are the same as naturally spawned ones.
 * Meta: cat breed id, {@link #DOG_BASE} + dog id, or {@link #BROWN_MOOSHROOM}. Metas are saved in item stacks, so
 * the bases never move.
 */
public class ItemPetSpawnEgg extends Item {
    public static final int DOG_BASE = 32;
    public static final int BROWN_MOOSHROOM = 64;
    // Vanilla egg colours of the ocelot, wolf and mooshroom.
    private static final int CAT_PRIMARY = 0xEFDE7D, CAT_SECONDARY = 0x564434;
    private static final int DOG_PRIMARY = 0xD7D3D3, DOG_SECONDARY = 0xCEAF96;
    private static final int COW_PRIMARY = 0x7A5230, COW_SECONDARY = 0xB7B7B7;

    public ItemPetSpawnEgg() {
        setHasSubtypes(true);
        setMaxStackSize(64);
        setCreativeTab(CreativeTabs.tabMisc);
        setTextureName("minecraft:spawn_egg");
        setUnlocalizedName("riftflux.pet_spawn_egg");
    }

    private static PetBreeds.Cat cat(int meta) {
        return meta < DOG_BASE ? PetBreeds.Cat.byId(meta) : null;
    }

    private static PetBreeds.Dog dog(int meta) {
        return meta >= DOG_BASE && meta < BROWN_MOOSHROOM ? PetBreeds.Dog.byId(meta - DOG_BASE) : null;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        int meta = stack.getItemDamage();
        PetBreeds.Cat cat = cat(meta);
        PetBreeds.Dog dog = dog(meta);
        String animal;
        if (cat != null) {
            animal = StatCollector.translateToLocal("riftflux.pets.cat." + cat.configName);
        } else if (dog != null) {
            animal = StatCollector.translateToLocal((dog.wolf ? "riftflux.pets.wolf." : "riftflux.pets.dog.") + dog.configName);
        } else {
            animal = StatCollector.translateToLocal("riftflux.pets.brown_mooshroom");
        }
        return StatCollector.translateToLocalFormatted("item.riftflux.pet_spawn_egg.name", animal);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        if (ModConfig.nepCatBreeds) {
            for (PetBreeds.Cat cat : PetBreeds.Cat.VALUES) list.add(new ItemStack(item, 1, cat.ordinal()));
        }
        if (ModConfig.nepDogBreeds) {
            for (PetBreeds.Dog dog : PetBreeds.Dog.VALUES) list.add(new ItemStack(item, 1, DOG_BASE + dog.ordinal()));
        }
        if (ModConfig.nepBrownMooshrooms) list.add(new ItemStack(item, 1, BROWN_MOOSHROOM));
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
            float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;
        int meta = stack.getItemDamage();
        PetBreeds.Cat cat = cat(meta);
        PetBreeds.Dog dog = dog(meta);
        EntityLiving living;
        if (cat != null && ModConfig.nepCatBreeds) {
            living = new EntityOcelot(world);
        } else if (dog != null && ModConfig.nepDogBreeds) {
            living = new EntityWolf(world);
        } else if (meta == BROWN_MOOSHROOM && ModConfig.nepBrownMooshrooms) {
            living = new EntityMooshroom(world);
        } else {
            return false;
        }
        ForgeDirection direction = ForgeDirection.getOrientation(side);
        living.setLocationAndAngles(x + direction.offsetX + 0.5D, y + direction.offsetY, z + direction.offsetZ + 0.5D,
                world.rand.nextFloat() * 360.0F, 0.0F);
        living.onSpawnWithEgg(null);
        // Applied after onSpawnWithEgg so the random natural pick does not replace the chosen look.
        if (cat != null) {
            ((EntityOcelot) living).setTameSkin(cat.ordinal());
        } else if (dog != null) {
            WolfBreed.set((EntityWolf) living, dog.ordinal());
        } else {
            ((MooshroomVariant) living).riftflux$setMooshroomType(MooshroomVariant.BROWN);
        }
        if (stack.hasDisplayName()) living.setCustomNameTag(stack.getDisplayName());
        world.spawnEntityInWorld(living);
        living.playLivingSound();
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
        int meta = stack.getItemDamage();
        if (meta < DOG_BASE) return pass == 0 ? CAT_PRIMARY : CAT_SECONDARY;
        if (meta < BROWN_MOOSHROOM) return pass == 0 ? DOG_PRIMARY : DOG_SECONDARY;
        return pass == 0 ? COW_PRIMARY : COW_SECONDARY;
    }
}
