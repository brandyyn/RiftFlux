package net.nmccoy.legendgear.legacy.items;

import baubles.api.BaubleType;
import baubles.api.BaublesApi;
import baubles.api.IBauble;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.registry.IThrowableEntity;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.nmccoy.legendgear.LegendGearBaublesHelper;
import net.nmccoy.legendgear.legacy.LegendGear;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.List;

@Optional.Interface(iface = "baubles.api.IBauble", modid = "Baubles")
public class AeroAmulet extends Item implements IBauble {
    private static final String AERO_REFLECTED_TAG = "RiftFluxAeroReflected";
    private static final double REPEL_PARTICLE_RADIUS = 1.8D;

    private static final class LocatedAmulet {
        private final ItemStack stack;
        private final int inventorySlot;
        private final int baublesSlot;

        private LocatedAmulet(ItemStack stack, int inventorySlot, int baublesSlot) {
            this.stack = stack;
            this.inventorySlot = inventorySlot;
            this.baublesSlot = baublesSlot;
        }
    }

    public AeroAmulet() {
        this.setUnlocalizedName("aeroAmulet");
        this.setMaxDamage(50);
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabCombat);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = iconRegister.registerIcon("legendgear:aero_amulet");
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return true;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.block;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
        return stack;
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
        if (player != null && player.worldObj.isRemote && isActivelyUsingThisAmulet(stack, player)) {
            tickRepel(stack, player, count);
        }
    }

    public static void tickRepel(ItemStack stack, EntityPlayer player, int count) {
        if (stack == null || player == null || !(stack.getItem() instanceof AeroAmulet)) {
            return;
        }

        if (player.worldObj.isRemote) {
            for (int i = 0; i < 3; i++) {
                double azimuth = count * 0.3D + i * Math.PI * 2.0D / 3.0D;
                double radius = 2.0D;
                double elevation = Math.sin(count * 0.13D + i * Math.PI * 2.0D / 3.0D);
                double y = Math.sin(elevation) * radius + player.posY;
                double out = Math.cos(elevation);
                double x = Math.sin(azimuth) * out * radius + player.posX;
                double z = Math.cos(azimuth) * out * radius + player.posZ;
                LegendGear.proxy.addRuneParticle(player.worldObj, x, y, z, itemRand.nextGaussian() * 0.002D, itemRand.nextGaussian() * 0.002D, itemRand.nextGaussian() * 0.002D, 1.0F);
            }
            return;
        }

        AxisAlignedBB box = player.boundingBox.expand(3.25D, 3.25D, 3.25D);
        List arrows = player.worldObj.getEntitiesWithinAABB(EntityArrow.class, box);
        for (Object object : arrows) {
            EntityArrow arrow = (EntityArrow) object;
            if (arrow.isDead
                    || wasShotByPlayer(arrow, player)
                    || arrow.getEntityData().getBoolean(AERO_REFLECTED_TAG)) {
                continue;
            }

            if (reflectArrowInFlight(stack, player, arrow)) {
                cleanupBrokenAeroAmulets(player);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingAttack(LivingAttackEvent event) {
        if (event == null || !(event.entityLiving instanceof EntityPlayer) || event.source == null) {
            return;
        }

        Entity direct = event.source.getSourceOfDamage();
        if (!isArrowLikeProjectile(direct)) {
            return;
        }

        EntityPlayer player = (EntityPlayer) event.entityLiving;
        LocatedAmulet located = findImpactAeroAmulet(player);
        if (located == null || located.stack == null || direct.isDead || wasShotByPlayer(direct, player)) {
            return;
        }

        if (player.worldObj.isRemote) {
            spawnRepelBurst(player);
            return;
        }

        if (direct instanceof EntityArrow) {
            if (reflectArrowImpact(located.stack, player, (EntityArrow) direct)) {
                cleanupBrokenLocatedAmulet(player, located);
                cleanupBrokenAeroAmulets(player);
                event.setCanceled(true);
            }
            return;
        }

        if (reflectProjectile(located.stack, player, direct)) {
            cleanupBrokenLocatedAmulet(player, located);
            cleanupBrokenAeroAmulets(player);
            event.setCanceled(true);
        }
    }

    private static boolean reflectProjectile(ItemStack stack, EntityPlayer player, Entity projectile) {
        if (stack == null
                || player == null
                || projectile == null
                || projectile.isDead
                || projectile.getEntityData().getBoolean(AERO_REFLECTED_TAG)) {
            return false;
        }

        Vec3 incoming = resolveProjectileMotion(projectile, player);
        if (incoming == null || incoming.lengthVector() <= 0.001D) {
            return false;
        }

        double speed = Math.max(1.2D, incoming.lengthVector());
        Vec3 reflectedDirection = resolveReflectedDirection(projectile, player, incoming);
        if (reflectedDirection == null || reflectedDirection.lengthVector() <= 0.001D) {
            return false;
        }
        reflectedDirection = reflectedDirection.normalize();

        if (projectile.isBurning()) {
            projectile.extinguish();
        }

        resetProjectileAfterReflect(projectile);
        double offset = Math.max(0.9D, player.width + 0.3D);
        double targetY = player.posY + player.getEyeHeight() * 0.5D - projectile.height * 0.5D;
        projectile.setPosition(
                player.posX + reflectedDirection.xCoord * offset,
                targetY,
                player.posZ + reflectedDirection.zCoord * offset
        );
        projectile.prevPosX = projectile.posX;
        projectile.prevPosY = projectile.posY;
        projectile.prevPosZ = projectile.posZ;
        applyReflectedMotion(projectile, reflectedDirection, speed);
        setProjectileShooter(projectile, player);
        projectile.getEntityData().setBoolean(AERO_REFLECTED_TAG, true);
        double power = getProjectileDamage(projectile);
        stack.damageItem(Math.max(1, (int) Math.ceil(power)), player);
        setProjectileDamage(projectile, power * 1.5D);
        setProjectileCritical(projectile, true);
        projectile.isAirBorne = true;
        projectile.velocityChanged = true;
        spawnRepelBurst(player);
        player.worldObj.playSoundAtEntity(projectile, "legendgear:repel", 1.0F, 0.8F + itemRand.nextFloat() * 0.4F);
        return true;
    }

    private static boolean reflectArrowInFlight(ItemStack stack, EntityPlayer player, EntityArrow arrow) {
        if (stack == null
                || player == null
                || arrow == null
                || arrow.isDead
                || arrow.getEntityData().getBoolean(AERO_REFLECTED_TAG)) {
            return false;
        }

        Vec3 incoming = resolveProjectileMotion(arrow, player);
        if (incoming == null || incoming.lengthVector() <= 0.001D) {
            return false;
        }

        double speed = Math.max(1.35D, incoming.lengthVector());
        Vec3 reflectedDirection = resolveReflectedDirection(arrow, player, incoming);
        if (reflectedDirection == null || reflectedDirection.lengthVector() <= 0.001D) {
            return false;
        }
        reflectedDirection = reflectedDirection.normalize();

        double power = getProjectileDamage(arrow);
        resetProjectileAfterReflect(arrow);
        if (arrow.isBurning()) {
            arrow.extinguish();
        }
        placeArrowForReflection(arrow, player, reflectedDirection);
        arrow.prevPosX = arrow.posX;
        arrow.prevPosY = arrow.posY;
        arrow.prevPosZ = arrow.posZ;
        arrow.lastTickPosX = arrow.posX;
        arrow.lastTickPosY = arrow.posY;
        arrow.lastTickPosZ = arrow.posZ;
        arrow.setThrowableHeading(
                reflectedDirection.xCoord,
                reflectedDirection.yCoord,
                reflectedDirection.zCoord,
                (float) speed,
                0.0F
        );
        arrow.shootingEntity = player;
        arrow.setDamage(power * 1.5D);
        arrow.setIsCritical(true);
        arrow.canBePickedUp = 0;
        arrow.getEntityData().setBoolean(AERO_REFLECTED_TAG, true);
        stack.damageItem(Math.max(1, (int) Math.ceil(power)), player);
        arrow.isAirBorne = true;
        arrow.velocityChanged = true;
        player.worldObj.playSoundAtEntity(player, "legendgear:repel", 1.0F, 0.8F + itemRand.nextFloat() * 0.4F);
        return true;
    }

    private static boolean reflectArrowImpact(ItemStack stack, EntityPlayer player, EntityArrow arrow) {
        if (stack == null
                || player == null
                || arrow == null
                || arrow.isDead
                || arrow.getEntityData().getBoolean(AERO_REFLECTED_TAG)) {
            return false;
        }

        Vec3 incoming = resolveProjectileMotion(arrow, player);
        if (incoming == null || incoming.lengthVector() <= 0.001D) {
            return false;
        }

        double speed = Math.max(1.35D, incoming.lengthVector());
        Vec3 reflectedDirection = resolveReflectedDirection(arrow, player, incoming);
        if (reflectedDirection == null || reflectedDirection.lengthVector() <= 0.001D) {
            return false;
        }
        reflectedDirection = reflectedDirection.normalize();

        double power = getProjectileDamage(arrow);

        EntityArrow reflectedArrow = new EntityArrow(player.worldObj);
        placeArrowForReflection(reflectedArrow, player, reflectedDirection);
        reflectedArrow.prevPosX = reflectedArrow.posX;
        reflectedArrow.prevPosY = reflectedArrow.posY;
        reflectedArrow.prevPosZ = reflectedArrow.posZ;
        reflectedArrow.lastTickPosX = reflectedArrow.posX;
        reflectedArrow.lastTickPosY = reflectedArrow.posY;
        reflectedArrow.lastTickPosZ = reflectedArrow.posZ;
        reflectedArrow.setThrowableHeading(
                reflectedDirection.xCoord,
                reflectedDirection.yCoord,
                reflectedDirection.zCoord,
                (float) speed,
                0.0F
        );
        reflectedArrow.shootingEntity = player;
        reflectedArrow.setDamage(power * 1.5D);
        reflectedArrow.setIsCritical(true);
        reflectedArrow.canBePickedUp = 0;
        reflectedArrow.getEntityData().setBoolean(AERO_REFLECTED_TAG, true);
        stack.damageItem(Math.max(1, (int) Math.ceil(power)), player);
        player.worldObj.spawnEntityInWorld(reflectedArrow);
        arrow.setDead();
        player.worldObj.playSoundAtEntity(player, "legendgear:repel", 1.0F, 0.8F + itemRand.nextFloat() * 0.4F);
        return true;
    }

    private static void spawnRepelBurst(EntityPlayer player) {
        if (player == null || !player.worldObj.isRemote) {
            return;
        }

        for (int i = 0; i < 9; i++) {
            double angle = itemRand.nextDouble() * Math.PI * 2.0D;
            double radius = 0.65D + itemRand.nextDouble() * REPEL_PARTICLE_RADIUS * 0.5D;
            double x = player.posX + Math.cos(angle) * radius;
            double y = player.posY + 0.4D + itemRand.nextDouble() * 1.2D;
            double z = player.posZ + Math.sin(angle) * radius;
            LegendGear.proxy.addRuneParticle(
                    player.worldObj,
                    x,
                    y,
                    z,
                    itemRand.nextGaussian() * 0.01D,
                    itemRand.nextGaussian() * 0.01D,
                    itemRand.nextGaussian() * 0.01D,
                    1.0F
            );
        }
    }

    private static Vec3 resolveProjectileMotion(Entity projectile, EntityPlayer player) {
        Vec3 motion = Vec3.createVectorHelper(projectile.motionX, projectile.motionY, projectile.motionZ);
        if (motion.lengthVector() <= 0.05D) {
            motion = Vec3.createVectorHelper(
                    projectile.posX - projectile.lastTickPosX,
                    projectile.posY - projectile.lastTickPosY,
                    projectile.posZ - projectile.lastTickPosZ
            );
        }

        if (motion.lengthVector() <= 0.1D) {
            Vec3 away = Vec3.createVectorHelper(
                    projectile.posX - player.posX,
                    projectile.posY - (player.posY + player.getEyeHeight()),
                    projectile.posZ - player.posZ
            );
            motion = away.lengthVector() > 0.001D ? away : player.getLookVec();
        }

        return motion;
    }

    private static Vec3 resolveReflectedDirection(Entity projectile, EntityPlayer player, Vec3 incoming) {
        Entity shooter = getProjectileShooter(projectile);
        if (shooter != null && shooter != player && !shooter.isDead) {
            double targetY = shooter.posY + shooter.height * 0.5D;
            if (shooter instanceof EntityLivingBase) {
                targetY = shooter.posY + ((EntityLivingBase) shooter).getEyeHeight() * 0.8D;
            }

            Vec3 toShooter = Vec3.createVectorHelper(
                    shooter.posX - player.posX,
                    targetY - (player.posY + player.getEyeHeight() * 0.6D),
                    shooter.posZ - player.posZ
            );
            if (toShooter.lengthVector() > 0.001D) {
                return toShooter;
            }
        }

        return Vec3.createVectorHelper(-incoming.xCoord, -incoming.yCoord, -incoming.zCoord);
    }

    private static void placeArrowForReflection(EntityArrow arrow, EntityPlayer player, Vec3 direction) {
        double offset = Math.max(0.9D, player.width + 0.3D);
        arrow.setPosition(
                player.posX + direction.xCoord * offset,
                player.posY + player.getEyeHeight() * 0.5D,
                player.posZ + direction.zCoord * offset
        );
    }

    private static void applyReflectedMotion(Entity projectile, Vec3 direction, double speed) {
        if (projectile instanceof EntityArrow) {
            ((EntityArrow) projectile).setThrowableHeading(direction.xCoord, direction.yCoord, direction.zCoord, (float) speed, 0.0F);
            return;
        }

        try {
            Method method = projectile.getClass().getMethod(
                    "setThrowableHeading",
                    Double.TYPE,
                    Double.TYPE,
                    Double.TYPE,
                    Float.TYPE,
                    Float.TYPE
            );
            method.invoke(projectile, direction.xCoord, direction.yCoord, direction.zCoord, (float) speed, 0.0F);
            return;
        } catch (Exception ignored) {
        }

        projectile.motionX = direction.xCoord * speed;
        projectile.motionY = direction.yCoord * speed;
        projectile.motionZ = direction.zCoord * speed;
    }

    private static boolean isArrowLikeProjectile(Entity entity) {
        if (entity == null) {
            return false;
        }
        if (entity instanceof EntityArrow) {
            return true;
        }
        if (entity instanceof IProjectile) {
            return true;
        }

        String className = entity.getClass().getName().toLowerCase(Locale.ROOT);
        return className.contains("arrow") || className.contains("bolt");
    }

    private static boolean wasShotByPlayer(Entity projectile, EntityPlayer player) {
        Entity shooter = getProjectileShooter(projectile);
        if (shooter == player) {
            return true;
        }
        return false;
    }

    private static void setProjectileShooter(Entity projectile, EntityPlayer player) {
        if (projectile instanceof EntityArrow) {
            ((EntityArrow) projectile).shootingEntity = player;
            return;
        }
        if (projectile instanceof IThrowableEntity) {
            ((IThrowableEntity) projectile).setThrower(player);
            return;
        }

        setEntityField(projectile, "shootingEntity", player);
    }

    private static Entity getProjectileShooter(Entity projectile) {
        if (projectile instanceof EntityArrow) {
            return ((EntityArrow) projectile).shootingEntity;
        }
        if (projectile instanceof IThrowableEntity) {
            return ((IThrowableEntity) projectile).getThrower();
        }

        Entity shooter = getEntityField(projectile, "shootingEntity");
        if (shooter != null) {
            return shooter;
        }

        return getEntityField(projectile, "thrower");
    }

    private static double getProjectileDamage(Entity projectile) {
        if (projectile instanceof EntityArrow) {
            return ((EntityArrow) projectile).getDamage();
        }

        Object value = invokeNoArg(projectile, "getDamage");
        return value instanceof Number ? ((Number) value).doubleValue() : 1.0D;
    }

    private static void setProjectileDamage(Entity projectile, double damage) {
        if (projectile instanceof EntityArrow) {
            ((EntityArrow) projectile).setDamage(damage);
            return;
        }

        invokeDoubleArg(projectile, "setDamage", damage);
    }

    private static void setProjectileCritical(Entity projectile, boolean critical) {
        if (projectile instanceof EntityArrow) {
            ((EntityArrow) projectile).setIsCritical(critical);
            return;
        }

        try {
            Method method = projectile.getClass().getMethod("setIsCritical", Boolean.TYPE);
            method.invoke(projectile, critical);
        } catch (Exception ignored) {
        }
    }

    private static Entity getEntityField(Entity projectile, String fieldName) {
        try {
            Field field = findField(projectile.getClass(), fieldName);
            if (field == null) {
                return null;
            }
            Object value = field.get(projectile);
            return value instanceof Entity ? (Entity) value : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static void setEntityField(Entity projectile, String fieldName, Entity value) {
        try {
            Field field = findField(projectile.getClass(), fieldName);
            if (field == null) {
                return;
            }
            field.set(projectile, value);
        } catch (Exception ignored) {
        }
    }

    private static void setBooleanField(Entity projectile, String fieldName, boolean value) {
        try {
            Field field = findField(projectile.getClass(), fieldName);
            if (field != null) {
                field.setBoolean(projectile, value);
            }
        } catch (Exception ignored) {
        }
    }

    private static void setIntField(Entity projectile, String fieldName, int value) {
        try {
            Field field = findField(projectile.getClass(), fieldName);
            if (field != null) {
                field.setInt(projectile, value);
            }
        } catch (Exception ignored) {
        }
    }

    private static Field findField(Class<?> type, String fieldName) {
        Class<?> current = type;
        while (current != null) {
            try {
                Field field = current.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }

            try {
                Field field = current.getField(fieldName);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }

            current = current.getSuperclass();
        }
        return null;
    }

    private static Object invokeNoArg(Entity projectile, String methodName) {
        try {
            Method method = projectile.getClass().getMethod(methodName);
            return method.invoke(projectile);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static void invokeDoubleArg(Entity projectile, String methodName, double value) {
        try {
            Method method = projectile.getClass().getMethod(methodName, Double.TYPE);
            method.invoke(projectile, value);
        } catch (Exception ignored) {
        }
    }

    private static boolean isActivelyUsingThisAmulet(ItemStack stack, EntityPlayer player) {
        return stack != null && stack == getActiveAeroAmulet(player);
    }

    private static ItemStack getActiveAeroAmulet(EntityPlayer player) {
        if (player == null || player.getItemInUseCount() <= 0) {
            return null;
        }

        ItemStack active = player.getItemInUse();
        return active != null && active.getItem() instanceof AeroAmulet ? active : null;
    }

    private static LocatedAmulet findAvailableAeroAmulet(EntityPlayer player) {
        if (player == null) {
            return null;
        }

        ItemStack active = getActiveAeroAmulet(player);
        if (active != null) {
            return new LocatedAmulet(active, player.inventory.currentItem, -1);
        }

        if (LegendGear.amuletsUseBaublesSlot) {
            int baublesSlot = LegendGearBaublesHelper.findFirstMatchingSlot(player, LegendGear.aeroAmulet);
            if (baublesSlot >= 0) {
                ItemStack stack = LegendGearBaublesHelper.getStackInSlot(player, baublesSlot);
                if (stack != null) {
                    return new LocatedAmulet(stack, -1, baublesSlot);
                }
            }
        }

        return null;
    }

    private static LocatedAmulet findImpactAeroAmulet(EntityPlayer player) {
        if (player == null) {
            return null;
        }

        return findAvailableAeroAmulet(player);
    }

    private static void resetProjectileAfterReflect(Entity projectile) {
        if (projectile == null) {
            return;
        }

        setBooleanField(projectile, "inGround", false);
        setIntField(projectile, "ticksInGround", 0);
        setIntField(projectile, "ticksInAir", 0);
        setIntField(projectile, "arrowShake", 0);
    }

    private static void cleanupBrokenLocatedAmulet(EntityPlayer player, LocatedAmulet located) {
        if (player == null || located == null || located.stack == null || located.stack.stackSize > 0) {
            return;
        }

        if (located.inventorySlot >= 0) {
            player.inventory.setInventorySlotContents(located.inventorySlot, null);
            if (player.inventory.currentItem == located.inventorySlot && player.isUsingItem() && player.getItemInUse() == located.stack) {
                player.clearItemInUse();
            }
            player.inventory.markDirty();
            return;
        }

        if (located.baublesSlot >= 0) {
            try {
                IInventory baubles = BaublesApi.getBaubles(player);
                if (baubles != null && located.baublesSlot < baubles.getSizeInventory()) {
                    baubles.setInventorySlotContents(located.baublesSlot, null);
                    baubles.markDirty();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void cleanupBrokenAeroAmulets(EntityPlayer player) {
        if (player == null) {
            return;
        }

        for (int i = 0; i < player.inventory.mainInventory.length; i++) {
            ItemStack stack = player.inventory.mainInventory[i];
            if (stack != null && stack.getItem() == LegendGear.aeroAmulet && stack.stackSize <= 0) {
                player.inventory.setInventorySlotContents(i, null);
                if (player.inventory.currentItem == i && player.isUsingItem() && player.getItemInUse() == stack) {
                    player.clearItemInUse();
                }
            }
        }
        player.inventory.markDirty();

        if (!LegendGear.amuletsUseBaublesSlot) {
            return;
        }

        try {
            IInventory baubles = BaublesApi.getBaubles(player);
            if (baubles == null) {
                return;
            }
            for (int i = 0; i < baubles.getSizeInventory(); i++) {
                ItemStack stack = baubles.getStackInSlot(i);
                if (stack != null && stack.getItem() == LegendGear.aeroAmulet && stack.stackSize <= 0) {
                    baubles.setInventorySlotContents(i, null);
                }
            }
            baubles.markDirty();
        } catch (Throwable ignored) {
        }
    }

    @Override
    @Optional.Method(modid = "Baubles")
    public BaubleType getBaubleType(ItemStack itemstack) {
        return BaubleType.AMULET;
    }

    @Override
    @Optional.Method(modid = "Baubles")
    public void onWornTick(ItemStack itemstack, EntityLivingBase player) {
    }

    @Override
    @Optional.Method(modid = "Baubles")
    public void onEquipped(ItemStack itemstack, EntityLivingBase player) {
    }

    @Override
    @Optional.Method(modid = "Baubles")
    public void onUnequipped(ItemStack itemstack, EntityLivingBase player) {
    }

    @Override
    @Optional.Method(modid = "Baubles")
    public boolean canEquip(ItemStack itemstack, EntityLivingBase player) {
        return LegendGear.amuletsUseBaublesSlot;
    }

    @Override
    @Optional.Method(modid = "Baubles")
    public boolean canUnequip(ItemStack itemstack, EntityLivingBase player) {
        return true;
    }
}
