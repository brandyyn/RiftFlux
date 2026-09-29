package net.nmccoy.legendgear.legacy.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.entities.EntityBomb;

import java.util.List;

public class ItemBombBag extends Item {

    @SideOnly(Side.CLIENT)
    private IIcon[] digitIcons;
    @SideOnly(Side.CLIENT)
    private IIcon blankIcon;

    public ItemBombBag() {
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName("bombBag");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = iconRegister.registerIcon("legendgear:bomb_bag");
        this.blankIcon = iconRegister.registerIcon("legendgear:legacy/count_blank");
        this.digitIcons = new IIcon[10];
        for (int i = 0; i < this.digitIcons.length; i++) {
            this.digitIcons[i] = iconRegister.registerIcon("legendgear:legacy/count_" + i);
        }
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add(StatCollector.translateToLocal("tooltip.legendgear.bomb_bag"));
    }

    @Override
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    public boolean hasContainerItem() {
        return !LegendGear.enableCraftyLoading;
    }

    @Override
    public boolean doesContainerItemLeaveCraftingGrid(ItemStack stack) {
        return false;
    }

    @Override
    public ItemStack getContainerItem(ItemStack itemStack) {
        return new ItemStack(LegendGear.bombBag, 1, Math.max(itemStack.getItemDamage() - LegendGear.bombItem.getItemStackLimit(), 0));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        if (pass == 0) {
            return this.itemIcon;
        }
        if (pass == 1) {
            return this.digitIcons[damage % 10];
        }
        if (pass == 2) {
            return damage < 10 ? this.blankIcon : this.digitIcons[(damage / 10) % 10];
        }
        return damage < 100 ? this.blankIcon : this.digitIcons[(damage / 100) % 10];
    }

    @Override
    public int getColorFromItemStack(ItemStack stack, int pass) {
        if (pass == 1 && stack.getItemDamage() == 0) {
            return 0xAAAAAA;
        }
        if (pass > 0 && stack.getItemDamage() >= LegendGear.maxBombBagCapacity) {
            return 0xFFFF55;
        }
        return 0xFFFFFF;
    }

    @Override
    public int getRenderPasses(int metadata) {
        return 4;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (this.tryStoreLookedAtBomb(stack, world, player)) {
            return stack;
        }

        if (stack.getItemDamage() > 0) {
            if (!player.capabilities.isCreativeMode) {
                stack.setItemDamage(stack.getItemDamage() - 1);
            }

            world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));

            if (!world.isRemote) {
                EntityBomb bomb = new EntityBomb(world);
                bomb.fuse = EntityBomb.getConfiguredLongFuseTime();
                bomb.unblastable = bomb.fuse <= EntityBomb.SHORT_FUSE_TIME;
                bomb.prepareThrownFromBombBag(player);
                world.spawnEntityInWorld(bomb);
            }
            player.swingItem();
        }
        return stack;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void handleBombBagEntityInteract(EntityInteractEvent event) {
        if (event == null || event.entityPlayer == null || !(event.target instanceof EntityBomb)) {
            return;
        }

        ItemStack held = event.entityPlayer.getCurrentEquippedItem();
        if (held == null || held.getItem() != this) {
            return;
        }

        ((EntityBomb) event.target).tryStoreInBombBag(event.entityPlayer, held);
        event.setCanceled(true);
    }

    private boolean tryStoreLookedAtBomb(ItemStack stack, World world, EntityPlayer player) {
        EntityBomb bomb = this.findLookedAtBomb(world, player);
        if (bomb == null) {
            return false;
        }

        if (!world.isRemote) {
            bomb.tryStoreInBombBag(player, stack);
        }
        player.swingItem();
        return true;
    }

    private EntityBomb findLookedAtBomb(World world, EntityPlayer player) {
        if (world == null || player == null) {
            return null;
        }

        Vec3 eyes = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 look = player.getLookVec();
        if (look == null) {
            return null;
        }

        double reach = player.capabilities.isCreativeMode ? 5.0D : 4.5D;
        Vec3 end = eyes.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);
        AxisAlignedBB searchBox = player.boundingBox
                .addCoord(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach)
                .expand(1.75D, 1.75D, 1.75D);
        List bombs = world.getEntitiesWithinAABB(EntityBomb.class, searchBox);
        EntityBomb closest = null;
        double closestDistance = Double.MAX_VALUE;
        EntityBomb nearestInView = null;
        double nearestViewScore = Double.MAX_VALUE;

        for (Object object : bombs) {
            EntityBomb bomb = (EntityBomb) object;
            if (!bomb.canStoreInBombBag()) {
                continue;
            }

            Vec3 toBomb = Vec3.createVectorHelper(
                    bomb.posX - eyes.xCoord,
                    bomb.posY + bomb.height * 0.5D - eyes.yCoord,
                    bomb.posZ - eyes.zCoord
            );
            double distanceToBomb = toBomb.lengthVector();
            if (distanceToBomb <= 0.001D || distanceToBomb > reach + 1.0D) {
                continue;
            }
            double alongLook = look.dotProduct(toBomb);
            if (alongLook <= 0.0D) {
                continue;
            }
            double perpendicularSq = toBomb.lengthVector() * toBomb.lengthVector() - alongLook * alongLook;
            double maxMissDistance = Math.max(1.0D, bomb.width + 0.75D);
            if (perpendicularSq > maxMissDistance * maxMissDistance) {
                continue;
            }
            double alignment = alongLook / distanceToBomb;
            if (alignment < 0.35D) {
                continue;
            }
            double score = alongLook + perpendicularSq * 0.25D;
            if (score < nearestViewScore) {
                nearestViewScore = score;
                nearestInView = bomb;
            }

            AxisAlignedBB hitBox = bomb.boundingBox.expand(0.45D, 0.45D, 0.45D);
            MovingObjectPosition hit = hitBox.calculateIntercept(eyes, end);
            if (hit == null) {
                continue;
            }

            double distance = eyes.distanceTo(hit.hitVec);
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = bomb;
            }
        }

        return closest != null ? closest : nearestInView;
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity) {
        if (entity instanceof EntityBomb) {
            ((EntityBomb) entity).fizzle();
            return true;
        }
        return super.onLeftClickEntity(stack, player, entity);
    }
}
