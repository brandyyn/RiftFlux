package net.nmccoy.legendgear.legacy.items;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.PlaySoundAtEntityEvent;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.entities.EntityEnderMedallion;
import net.nmccoy.legendgear.legacy.events.ForgeEventHooksHandler;

public class ItemEnderMedallion extends ItemMedallion {
    public ItemEnderMedallion() {
        this.setUnlocalizedName("itemMedallionEnder");
    }

    @SubscribeEvent
    public void enderGaze(PlaySoundAtEntityEvent pse) {
        if (!(pse.entity instanceof EntityPlayer) || !"mob.endermen.stare".equals(pse.name) || pse.entity.worldObj.isRemote) {
            return;
        }

        EntityPlayer ep = (EntityPlayer) pse.entity;
        ItemStack stack = ForgeEventHooksHandler.findDamaged(ep, LegendGear.enderMedallion);
        if (stack == null) {
            return;
        }

        stack.setItemDamage(Math.max(0, stack.getItemDamage() - 5));
        if (stack.getItemDamage() == 0) {
            ep.worldObj.playSoundAtEntity(ep, "legendgear:truncatedfullcharge", 0.2f, 1.0f);
        } else {
            ep.worldObj.playSoundAtEntity(ep, "legendgear:partialcharge", 0.2f, 1.0f);
        }
    }

    @Override
    public ItemStack onEaten(ItemStack par1ItemStack, World par2World, EntityPlayer par3EntityPlayer) {
        if (!par3EntityPlayer.capabilities.isCreativeMode) {
            --par1ItemStack.stackSize;
        }
        par2World.playSoundAtEntity(par3EntityPlayer, "random.bow", 0.5f, 0.4f / (itemRand.nextFloat() * 0.4f + 0.8f));
        if (!par2World.isRemote) {
            par2World.spawnEntityInWorld(new EntityEnderMedallion(par2World, par3EntityPlayer));
        }
        return par1ItemStack;
    }
}
