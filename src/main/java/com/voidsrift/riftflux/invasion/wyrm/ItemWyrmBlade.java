package com.voidsrift.riftflux.invasion.wyrm;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MathHelper;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ItemWyrmBlade
extends ItemSword {
    private static final int SPAWN_COOLDOWN_TICKS = 20;
    private final Int2IntOpenHashMap swingCooldowns = new Int2IntOpenHashMap();
    private final float swordDamage;
    private final IntOpenHashSet justHitPlayer = new IntOpenHashSet();

    public ItemWyrmBlade(Item.ToolMaterial material) {
        super(material);
        this.setTextureName("riftflux:wish_upon_the_void");
        this.swordDamage = 30.0f;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        if (attacker instanceof EntityPlayer) {
            this.justHitPlayer.add(attacker.getEntityId());
        }
        return super.hitEntity(stack, target, attacker);
    }

    public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
        int cooldown;
        if (!(entity instanceof EntityPlayer)) {
            return false;
        }
        EntityPlayer player = (EntityPlayer)entity;
        if (player.worldObj.isRemote) {
            return false;
        }
        int id = player.getEntityId();
        if (this.justHitPlayer.remove(id)) {
            return false;
        }
        cooldown = this.swingCooldowns.get(id);
        if (cooldown > 0) {
            return false;
        }
        this.spawnMiniWorm(player);
        this.swingCooldowns.put(id, 20);
        return false;
    }

    private void spawnMiniWorm(EntityPlayer player) {
        int ticks;
        World world = player.worldObj;
        float yawRad = (float)Math.toRadians(player.rotationYaw);
        float pitchRad = (float)Math.toRadians(player.rotationPitch);
        double cosP = Math.cos(pitchRad);
        double lookDx = (double)(-MathHelper.sin(yawRad)) * cosP;
        double lookDy = -Math.sin(pitchRad);
        double lookDz = (double)MathHelper.cos(yawRad) * cosP;
        double eyeY = player.posY + (double)player.getEyeHeight();
        double spawnX = player.posX + lookDx * 0.5;
        double spawnY = eyeY + lookDy * 0.5;
        double spawnZ = player.posZ + lookDz * 0.5;
        EntityMiniWorm head = new EntityMiniWorm(world);
        head.initSegNumber(0);
        head.setShooter(player);
        head.horizAngle = Math.atan2(lookDz, lookDx);
        head.velocity = Vec3.createVectorHelper(lookDx * 0.7, lookDy * 0.7, lookDz * 0.7);
        head.contactDamage = this.swordDamage / 2.0f;
        head.setPosition(spawnX, spawnY, spawnZ);
        double vertDist = Math.max(0.0, spawnY - player.posY);
        double vertComp = Math.abs(lookDy * 0.7);
        head.launchTicks = ticks = vertComp > 0.001 ? (int)Math.min(60.0, Math.max(5.0, vertDist / vertComp)) : 10;
        world.spawnEntityInWorld(head);
        world.playSoundEffect(spawnX, spawnY, spawnZ, "mob.slime.attack", 0.8f, 1.2f + (float)(Math.random() * (double)0.2f));
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
        int cd;
        if (world.isRemote) {
            return;
        }
        if (!(entity instanceof EntityPlayer)) {
            return;
        }
        int id = entity.getEntityId();
        cd = this.swingCooldowns.get(id);
        if (cd > 1) {
            this.swingCooldowns.put(id, cd - 1);
        } else if (cd == 1) {
            this.swingCooldowns.remove(id);
        }
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return EnumChatFormatting.DARK_RED + super.getItemStackDisplayName(stack);
    }

    @SideOnly(Side.CLIENT)
    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add(EnumChatFormatting.GREEN
                + StatCollector.translateToLocal("item.wish_upon_the_void.tooltip"));
    }
}
