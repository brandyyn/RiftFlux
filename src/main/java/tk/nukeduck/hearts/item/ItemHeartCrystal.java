/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.block.Block
 *  net.minecraft.client.renderer.texture.IIconRegister
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.ai.attributes.AttributeModifier
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.EnumAction
 *  net.minecraft.item.ItemBlock
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 */
package tk.nukeduck.hearts.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import tk.nukeduck.hearts.HeartColorData;
import tk.nukeduck.hearts.HeartCrystal;
import tk.nukeduck.hearts.renderer.BakedHeartCrystalTextures;

public class ItemHeartCrystal
extends ItemBlock {
    public ItemHeartCrystal(Block block) {
        super(block);
        this.setHasSubtypes(true);
        this.setCreativeTab(CreativeTabs.tabMisc);
    }

    @SideOnly(value=Side.CLIENT)
    @Override
    public void registerIcons(IIconRegister par1IconRegister) {
        // ItemBlock's inherited icon path is not reliable for this legacy
        // block item. Keep an explicit item icon for inventory/held renders.
        this.itemIcon = par1IconRegister.registerIcon("hearts:heart_crystal");
    }

    @SideOnly(value=Side.CLIENT)
    @Override
    public IIcon getIconFromDamage(int damage) {
        Block block = Block.getBlockFromItem(this);
        return block != null ? block.getIcon(1, 0) : this.itemIcon;
    }

    @SideOnly(value=Side.CLIENT)
    @Override
    public IIcon getIconIndex(ItemStack stack) {
        IIcon baked = BakedHeartCrystalTextures.getBlockIcon(HeartColorData.getColor(stack));
        return baked != null ? baked : super.getIconIndex(stack);
    }

    @SideOnly(value=Side.CLIENT)
    @Override
    public IIcon getIcon(ItemStack stack, int pass) {
        IIcon baked = BakedHeartCrystalTextures.getBlockIcon(HeartColorData.getColor(stack));
        return baked != null ? baked : super.getIcon(stack, pass);
    }

    @SideOnly(value=Side.CLIENT)
    public boolean hasEffect(ItemStack par1ItemStack, int pass) {
        return HeartCrystal.config != null && HeartCrystal.config.isEnchantmentGlintEnabled();
    }

    @SideOnly(value=Side.CLIENT)
    public void getSubItems(net.minecraft.item.Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item, 1, HeartColorData.DEFAULT_ITEM_METADATA));
        for (int runeMetadata = 0; runeMetadata < GlintRuneColors.BLANK_RUNE_METADATA; ++runeMetadata) {
            ItemStack stack = new ItemStack(item, 1, HeartColorData.DEFAULT_ITEM_METADATA);
            HeartColorData.setColor(stack, HeartColorData.getHeartColorForRuneMetadata(runeMetadata));
            list.add(stack);
        }
    }

    @Override
    public int getMetadata(int damage) {
        return HeartColorData.DEFAULT_ITEM_METADATA;
    }

    @SideOnly(value=Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return HeartColorData.getRenderColor(HeartColorData.getColor(stack));
    }

    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        int color = HeartColorData.getColor(stack);
        --stack.stackSize;
        world.playSoundAtEntity((Entity)player, "random.burp", 0.5f, world.rand.nextFloat() * 0.1f + 0.9f);
        HeartCrystal.events.onEat(player, color);
        return stack;
    }

    public boolean hasSpace(EntityPlayer player) {
        AttributeModifier modifier = HeartCrystal.events.getBoost(player);
        double currentBonus = modifier == null ? 0.0 : modifier.getAmount();
        double maxBonus = (double)Math.max(0, HeartCrystal.config.getMaxHearts()) * 2.0;
        double perCrystalBonus = (double)Math.max(1, HeartCrystal.config.getHeartsPerCrystal()) * 2.0;
        return currentBonus + perCrystalBonus <= maxBonus + 1.0E-6;
    }

    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.canEat(true) && this.hasSpace(player)) {
            player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
        }
        return stack;
    }

    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.eat;
    }

    public int getMaxItemUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
        if (player.worldObj.isRemote && (count == 1 || count <= 25 && count % 4 == 0)) {
            riftflux.proxy.spawnColoredHeartEatParticles(
                    player.worldObj,
                    player,
                    stack,
                    count == 1 ? 16 : 5
            );
        }
    }
}
