package com.voidsrift.riftflux.minecart.item;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.expanded.IBaubleExpanded;
import com.voidsrift.riftflux.minecart.CartBaubles;
import com.voidsrift.riftflux.minecart.entity.EntitySummonedCart;
import com.voidsrift.riftflux.mixinhooks.ISummonedCart;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockRailBase;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemMinecart;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * The Wooden and Mechanical Minecart items. Used on a rail they place their cart like any minecart (it breaks back
 * into the item, keeping its pattern and shader); worn in the Cart Bauble slot they decide which cart an empty-hand
 * click on a rail summons. Being {@link ItemMinecart}s, they get cart tooltips and carry cart looks like other carts.
 */
public abstract class ItemSummonableCart extends ItemMinecart implements IBauble, IBaubleExpanded {
    protected ItemSummonableCart(String name) {
        super(0);
        setUnlocalizedName("riftflux." + name);
        setTextureName("riftflux:minecart/" + name);
        setMaxStackSize(1);
        setCreativeTab(CreativeTabs.tabTransport);
        // ItemMinecart registers a dispenser behaviour that places a vanilla cart; these just drop instead.
        BlockDispenser.dispenseBehaviorRegistry.putObject(this, new BehaviorDefaultDispenseItem());
    }

    /** A new cart of this kind; the caller decides whether it is summoned and spawns it. */
    public abstract EntitySummonedCart createCart(World world, double x, double y, double z);

    public abstract Class<? extends EntitySummonedCart> cartClass();

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
            float hitX, float hitY, float hitZ) {
        if (!BlockRailBase.func_150051_a(world.getBlock(x, y, z))) {
            return false;
        }
        if (!world.isRemote) {
            EntitySummonedCart cart = createCart(world, x + 0.5D, y + 0.5D, z + 0.5D);
            ((ISummonedCart) cart).riftflux$setSummoned(false);
            if (stack.hasDisplayName()) {
                cart.setMinecartName(stack.getDisplayName());
            }
            world.spawnEntityInWorld(cart);
        }
        --stack.stackSize;
        return true;
    }

    @Override
    public String[] getBaubleTypes(ItemStack stack) {
        return CartBaubles.slotTypes();
    }

    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        return null;
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase wearer) {
    }

    @Override
    public void onEquipped(ItemStack stack, EntityLivingBase wearer) {
    }

    @Override
    public void onUnequipped(ItemStack stack, EntityLivingBase wearer) {
        CartBaubles.onCartUnequipped(wearer);
    }

    @Override
    public boolean canEquip(ItemStack stack, EntityLivingBase wearer) {
        return true;
    }

    @Override
    public boolean canUnequip(ItemStack stack, EntityLivingBase wearer) {
        return true;
    }
}
