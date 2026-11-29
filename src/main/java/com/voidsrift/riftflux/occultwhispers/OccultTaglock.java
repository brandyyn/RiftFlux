package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.world.WorldEvent;

public final class OccultTaglock extends Item {
    private static final String MARKED = "RiftFluxOccultTaglock";
    private static final Map<World, Map<UUID, WeakReference<EntityLivingBase>>> MARKED_TARGETS = new WeakHashMap<>();

    private OccultTaglock() {
        setUnlocalizedName("riftflux.occultwhispers.taglock");
        setTextureName("riftflux:occultwhispers/taglock");
        setCreativeTab(CreativeTabs.tabTools);
        setMaxStackSize(16);
    }

    static void register() {
        OccultTaglock taglock = new OccultTaglock();
        GameRegistry.registerItem(taglock, "occultwhispers_taglock");
        MinecraftForge.EVENT_BUS.register(new Events(taglock));
    }

    static UUID targetId(ItemStack stack) {
        if (!(stack.getItem() instanceof OccultTaglock)) {
            return null;
        }
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.hasKey("TargetMost", 4) && tag.hasKey("TargetLeast", 4)
                ? new UUID(tag.getLong("TargetMost"), tag.getLong("TargetLeast")) : null;
    }

    static EntityLivingBase resolve(World world, UUID id) {
        if (id == null) {
            return null;
        }
        EntityPlayer player = OccultWhispersPlayerData.onlinePlayer(id);
        if (player != null) {
            return player.worldObj == world && player.isEntityAlive() ? player : null;
        }
        Map<UUID, WeakReference<EntityLivingBase>> targets = MARKED_TARGETS.get(world);
        WeakReference<EntityLivingBase> reference = targets == null ? null : targets.get(id);
        EntityLivingBase entity = reference == null ? null : reference.get();
        return entity != null && entity.isEntityAlive() && entity.worldObj == world
                && world.getEntityByID(entity.getEntityId()) == entity ? entity : null;
    }

    private static void remember(EntityLivingBase target) {
        if (!(target instanceof EntityPlayer)) {
            MARKED_TARGETS.computeIfAbsent(target.worldObj, world -> new WeakHashMap<>())
                    .put(target.getUniqueID(), new WeakReference<>(target));
        }
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int face, float hitX, float hitY, float hitZ) {
        Block iron = world.getBlock(x, y, z);
        if (iron != Blocks.iron_block && iron != Blocks.iron_bars && iron != Blocks.iron_door) {
            return false;
        }
        if (!world.isRemote) {
            EntityLivingBase entity = resolve(world, targetId(stack));
            if (entity instanceof OccultImp && ((OccultImp) entity).func_152114_e(player)) {
                ((OccultImp) entity).recall();
                CultStatue.tell(player, "imp.recalled");
            }
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.taglock"));
        NBTTagCompound tag = stack.getTagCompound();
        if (tag != null && tag.hasKey("TargetName", 8)) {
            lines.add(StatCollector.translateToLocalFormatted("tooltip.riftflux.occultwhispers.taglock_target",
                    tag.getString("TargetName")));
        }
    }

    public static final class Events {
        private final Item taglock;

        Events(Item taglock) {
            this.taglock = taglock;
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onShear(EntityInteractEvent event) {
            EntityPlayer player = event.entityPlayer;
            if (player.worldObj.isRemote || !player.isSneaking() || !(event.target instanceof EntityLivingBase)) {
                return;
            }
            ItemStack held = player.getHeldItem();
            if (held == null || held.getItem() != Items.shears || !event.target.isEntityAlive()) {
                return;
            }
            EntityLivingBase target = (EntityLivingBase) event.target;
            if (target instanceof EntityPlayer) {
                CultStatue.tell((EntityPlayer) target, "taglock.warning");
            }
            if (player.getRNG().nextInt(7) != 0) {
                return;
            }
            UUID id = target.getUniqueID();
            ItemStack sample = new ItemStack(taglock);
            NBTTagCompound tag = new NBTTagCompound();
            tag.setLong("TargetMost", id.getMostSignificantBits());
            tag.setLong("TargetLeast", id.getLeastSignificantBits());
            tag.setString("TargetName", target.getCommandSenderName());
            sample.setTagCompound(tag);
            if (!(target instanceof EntityPlayer)) {
                target.getEntityData().setBoolean(MARKED, true);
                remember(target);
            }
            if (!player.inventory.addItemStackToInventory(sample)) {
                player.dropPlayerItemWithRandomChoice(sample, false);
            }
            player.worldObj.playSoundAtEntity(target, "mob.sheep.shear", 1, 1);
            event.setCanceled(true);
        }

        @SubscribeEvent
        public void onTargetLoaded(EntityJoinWorldEvent event) {
            if (event.world.isRemote || !(event.entity instanceof EntityLivingBase) || event.entity instanceof EntityPlayer
                    || !(event.entity instanceof EntityCustomDataAccessor)) {
                return;
            }
            NBTTagCompound tag = ((EntityCustomDataAccessor) event.entity).riftflux$getCustomEntityDataOrNull();
            if (tag != null && tag.getBoolean(MARKED)) {
                remember((EntityLivingBase) event.entity);
            }
        }

        @SubscribeEvent
        public void onUnload(WorldEvent.Unload event) {
            if (!event.world.isRemote) {
                MARKED_TARGETS.remove(event.world);
            }
        }
    }
}
