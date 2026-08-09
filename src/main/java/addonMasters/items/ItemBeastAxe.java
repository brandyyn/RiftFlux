/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.FMLCommonHandler
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.block.Block
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.Minecraft
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.monster.EntityCaveSpider
 *  net.minecraft.entity.monster.EntitySpider
 *  net.minecraft.entity.passive.EntityChicken
 *  net.minecraft.entity.passive.EntityCow
 *  net.minecraft.entity.passive.EntityPig
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item$ToolMaterial
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 */
package addonMasters.items;

import addonMasters.RpgMastersAddon;
import addonMasters.packets.PacketCrystal;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.item.ItemRpgSword;
import rpgInventory.richUtil.Targetting;

public class ItemBeastAxe
extends ItemRpgSword {
    private List<Class> pettypes = Arrays.asList(EntityPig.class, EntityCow.class, EntitySpider.class, EntityCaveSpider.class, EntityChicken.class);
    private int charmTime;
    private int particleTime;
    private Random rng = new Random(1051414L);

    public ItemBeastAxe(Item.ToolMaterial mat) {
        super(mat);
    }

    public boolean canHarvestBlock(Block par2Block) {
        return par2Block != null && (par2Block.getMaterial() == Material.wood || par2Block.getMaterial() == Material.plants || par2Block.getMaterial() == Material.vine);
    }

    public boolean onBlockDestroyed(ItemStack par1ItemStack, World par2World, Block b, int par4, int par5, int par6, EntityLivingBase par7EntityLiving) {
        par1ItemStack.damageItem(1, par7EntityLiving);
        return true;
    }

    public void onPlayerStoppedUsing(ItemStack par1ItemStack, World par2World, EntityPlayer par3EntityPlayer, int par4) {
        this.particleTime = 0;
        this.charmTime = 0;
        super.onPlayerStoppedUsing(par1ItemStack, par2World, par3EntityPlayer, par4);
    }

    public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
        if (RpgInventoryMod.playerHasClass(player, RpgMastersAddon.CLASSBEASTMASTER)) {
            World world;
            World world2 = world = player != null ? player.worldObj : null;
            if (world != null && world.isRemote && FMLCommonHandler.instance().getEffectiveSide().isClient()) {
                Minecraft.getMinecraft();
                this.rng = new Random(this.rng.nextLong() + System.currentTimeMillis());
                EntityLivingBase el = Targetting.isTargetingLivingEntity(4.0);
                if (el != null && this.pettypes.contains(el.getClass())) {
                    ++this.charmTime;
                    ++this.particleTime;
                } else {
                    this.charmTime = 0;
                    this.particleTime = 0;
                }
                if (this.particleTime >= 7) {
                    this.particleTime = 0;
                    RpgInventoryMod.proxy.spawnParticle(world, el, this.rng);
                }
                if (this.charmTime >= 100) {
                    this.charmTime = 0;
                    float num = this.rng.nextFloat();
                    if (num > 0.8f) {
                        RpgInventoryMod.proxy.spawnCharmParticle(world, el, this.rng, true);
                        RpgMastersAddon.SNW.sendToServer((IMessage)new PacketCrystal(el.getEntityId()));
                    } else {
                        RpgInventoryMod.proxy.spawnCharmParticle(world, el, this.rng, false);
                        RpgMastersAddon.SNW.sendToServer((IMessage)new PacketCrystal(0));
                    }
                }
            }
        }
        super.onUsingTick(stack, player, count);
    }
}
