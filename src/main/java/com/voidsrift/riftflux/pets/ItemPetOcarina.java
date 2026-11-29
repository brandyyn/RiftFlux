package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.Constants;
import com.voidsrift.riftflux.avatar.appa.EntityBison;
import com.voidsrift.riftflux.net.MsgPetRosterSync;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemPetOcarina extends Item {
    public static final String TAG_OCARINA_ID_MOST = "RiftFluxOcarinaIdMost";
    public static final String TAG_OCARINA_ID_LEAST = "RiftFluxOcarinaIdLeast";
    public static final String TAG_PET_MOST = "RiftFluxLinkedPetMost";
    public static final String TAG_PET_LEAST = "RiftFluxLinkedPetLeast";
    public static final String TAG_PET_NAME = "RiftFluxLinkedPetName";
    private static final int ACTION_SUMMON = 1;
    private static final int ACTION_HOME = 2;
    private static final int USE_TICKS = 30;
    /** Hold for 30 ticks, then finish naturally instead of remaining in a stale use state. */
    private static final int MAX_USE_DURATION = USE_TICKS + 1;
    private static final String[] VARIANT_NAMES = {
            "ocarina", "white_ocarina", "orange_ocarina", "magenta_ocarina", "light_blue_ocarina",
            "yellow_ocarina", "lime_ocarina", "pink_ocarina", "gray_ocarina", "light_gray_ocarina",
            "cyan_ocarina", "purple_ocarina", "blue_ocarina", "brown_ocarina", "green_ocarina",
            "red_ocarina", "black_ocarina"
    };
    private static final EnumChatFormatting[] VARIANT_COLORS = {
            EnumChatFormatting.WHITE,
            EnumChatFormatting.WHITE,
            EnumChatFormatting.GOLD,
            EnumChatFormatting.LIGHT_PURPLE,
            EnumChatFormatting.AQUA,
            EnumChatFormatting.YELLOW,
            EnumChatFormatting.GREEN,
            EnumChatFormatting.LIGHT_PURPLE,
            EnumChatFormatting.DARK_GRAY,
            EnumChatFormatting.GRAY,
            EnumChatFormatting.DARK_AQUA,
            EnumChatFormatting.DARK_PURPLE,
            EnumChatFormatting.BLUE,
            EnumChatFormatting.GOLD,
            EnumChatFormatting.DARK_GREEN,
            EnumChatFormatting.RED,
            EnumChatFormatting.DARK_RED
    };
    private final IIcon[] icons = new IIcon[VARIANT_NAMES.length];
    /** Server-only transient action state; never serialize input state into the held item. */
    private static final Map<EntityPlayer, PendingUse> PENDING_USES =
            new WeakHashMap<EntityPlayer, PendingUse>();

    public ItemPetOcarina() {
        this.setUnlocalizedName("riftflux.ocarina");
        this.setMaxStackSize(1);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        for (int i = 0; i < VARIANT_NAMES.length; ++i) {
            this.icons[i] = register.registerIcon(Constants.MODID + ":pets/" + VARIANT_NAMES[i]);
        }
        this.itemIcon = this.icons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icons[clampVariant(damage)];
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item.riftflux." + VARIANT_NAMES[clampVariant(stack == null ? 0 : stack.getItemDamage())];
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        String base = StatCollector.translateToLocal(this.getUnlocalizedName(stack) + ".name");
        String petName = getLinkedPetName(stack);
        String displayName = petName.isEmpty() ? base : base + " - " + petName;
        int variant = clampVariant(stack == null ? 0 : stack.getItemDamage());
        return VARIANT_COLORS[variant] + displayName + EnumChatFormatting.RESET;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < VARIANT_NAMES.length; ++i) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public void onCreated(ItemStack stack, World world, EntityPlayer player) {
        ensureIdentity(stack);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (getLinkedPetUuid(stack) == null) {
            if (!world.isRemote) {
                player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.this_s_is_not_linked_to_a_pet", new net.minecraft.util.ChatComponentTranslation(getBondItemNameKey())));
            }
            return stack;
        }
        beginUse(stack, world, player, ACTION_SUMMON);
        return stack;
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target) {
        return handlePetInteraction(stack, player, target);
    }

    public boolean handlePetInteraction(ItemStack stack, EntityPlayer player, EntityLivingBase target) {
        if (player == null || target == null || player.worldObj == null) {
            return false;
        }
        UUID linkedPet = getLinkedPetUuid(stack);
        if (player.isSneaking()) {
            if (linkedPet != null
                    && linkedPet.equals(target.getUniqueID())
                    && PetRosterService.isOwnedBy(target, player)) {
                beginUse(stack, player.worldObj, player, ACTION_HOME);
                return true;
            }
            if (!player.worldObj.isRemote) {
                bind(stack, player, target);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean onItemUse(
            ItemStack stack,
            EntityPlayer player,
            World world,
            int x,
            int y,
            int z,
            int side,
            float hitX,
            float hitY,
            float hitZ
    ) {
        if (!player.isSneaking()) {
            return false;
        }
        if (!world.isRemote) {
            handleHomeConfirmation(stack, player, world, x, y, z);
        }
        return true;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return MAX_USE_DURATION;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.bow;
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
        if (player.worldObj.isRemote) {
            return;
        }
        if (count != MAX_USE_DURATION - USE_TICKS) {
            return;
        }
        PendingUse pending = PENDING_USES.remove(player);
        if (!(player instanceof EntityPlayerMP) || pending == null || pending.petUuid == null) {
            player.clearItemInUse();
            return;
        }
        UUID petUuid = pending.petUuid;
        PetRosterData data = PetRosterData.get(player.worldObj);
        PetRosterEntry entry = data == null ? null : data.get(petUuid);
        PetRosterService.TeleportResult result = PetRosterService.TeleportResult.FAILED;
        if (pending.action == ACTION_SUMMON) {
            result = PetRosterService.summon((EntityPlayerMP) player, entry);
        } else if (pending.action == ACTION_HOME) {
            result = PetRosterService.sendHome((EntityPlayerMP) player, entry);
        }
        if (result == PetRosterService.TeleportResult.FAILED) {
            player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.unable_to_teleport_s", getLinkedPetName(stack)));
        } else if (result == PetRosterService.TeleportResult.COOLDOWN) {
            player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.teleport_cooldown_active_for_ss", PetRosterService.getTeleportCooldownRemainingSeconds(player, entry)));
        }
        if ((result == PetRosterService.TeleportResult.SUCCESS
                || result == PetRosterService.TeleportResult.COOLDOWN)
                && RFNetwork.CH != null) {
            RFNetwork.CH.sendTo(MsgPetRosterSync.forPlayer((EntityPlayerMP) player), (EntityPlayerMP) player);
        }
        player.clearItemInUse();
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int timeLeft) {
        PENDING_USES.remove(player);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack, int pass) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        UUID linked = getLinkedPetUuid(stack);
        if (linked != null) {
            tooltip.add(EnumChatFormatting.AQUA + getLinkedPetName(stack));
        }
        tooltip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.scrouch_right_click_pet_to_bond", EnumChatFormatting.GRAY));
        if (linked != null) {
            tooltip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.shold_right_click_call_pet", EnumChatFormatting.GRAY));
            tooltip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.scrouch_and_hold_right_click_pet_send_home", EnumChatFormatting.GRAY));
            tooltip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.ssneak_right_click_block_twice_set_home", EnumChatFormatting.GRAY));
        }
    }

    public static UUID getLinkedPetUuid(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemPetOcarina) || !stack.hasTagCompound()) {
            return null;
        }
        NBTTagCompound tag = stack.getTagCompound();
        return tag.hasKey(TAG_PET_MOST) && tag.hasKey(TAG_PET_LEAST)
                ? new UUID(tag.getLong(TAG_PET_MOST), tag.getLong(TAG_PET_LEAST))
                : null;
    }

    public static boolean playerHasOcarinaFor(EntityPlayer player, UUID petUuid) {
        if (player == null || petUuid == null || player.inventory == null) {
            return false;
        }
        for (ItemStack stack : player.inventory.mainInventory) {
            if (petUuid.equals(getLinkedPetUuid(stack))) {
                return true;
            }
        }
        return false;
    }

    public static boolean playerHasTeleportItemFor(EntityPlayer player, PetRosterEntry entry) {
        if (player == null || entry == null || entry.petUuid == null || player.inventory == null) {
            return false;
        }
        boolean appa = PetRosterService.isAppa(entry);
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack == null || !entry.petUuid.equals(getLinkedPetUuid(stack))) {
                continue;
            }
            if (appa == (stack.getItem() instanceof com.voidsrift.riftflux.avatar.appa.ItemAppaWhistle)) {
                return true;
            }
        }
        return false;
    }

    public static void updateLinkedPetName(EntityPlayer player, UUID petUuid, String name) {
        if (player == null || player.inventory == null || petUuid == null || name == null) {
            return;
        }
        for (ItemStack stack : player.inventory.mainInventory) {
            if (petUuid.equals(getLinkedPetUuid(stack))) {
                getOrCreateTag(stack).setString(TAG_PET_NAME, name);
            }
        }
    }

    protected boolean canBondTo(EntityLivingBase target) {
        return !(target instanceof EntityBison);
    }

    /** Lang key of this item's name inside chat sentences; "<key>.title" is the sentence-start form. */
    protected String getBondItemNameKey() {
        return "text.riftflux.bond_item.ocarina";
    }

    private void bind(ItemStack stack, EntityPlayer player, EntityLivingBase target) {
        if (!PetRosterService.isOwnedBy(target, player) || !PetRosterService.isOwnedPet(target)) {
            player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.you_can_only_link_your_own_tamed_pet"));
            return;
        }
        if (!canBondTo(target)) {
            player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.appa_can_only_bond_with_an_appa_whistle"));
            return;
        }
        PetRosterEntry entry = PetRosterService.track(target);
        if (entry == null) {
            return;
        }
        ensureIdentity(stack);
        NBTTagCompound tag = getOrCreateTag(stack);
        tag.setLong(TAG_PET_MOST, entry.petUuid.getMostSignificantBits());
        tag.setLong(TAG_PET_LEAST, entry.petUuid.getLeastSignificantBits());
        tag.setString(TAG_PET_NAME, entry.name);
        player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.s_linked_to_s", new net.minecraft.util.ChatComponentTranslation(getBondItemNameKey() + ".title"), entry.name));
        player.swingItem();
    }

    private static void beginUse(ItemStack stack, World world, EntityPlayer player, int action) {
        if (player == null || player.isUsingItem()) {
            return;
        }
        if (!world.isRemote) {
            PendingUse pending = PENDING_USES.get(player);
            long now = world.getTotalWorldTime();
            if (pending != null && now <= pending.expiresAt) {
                return;
            }
            UUID petUuid = getLinkedPetUuid(stack);
            if (petUuid == null) {
                return;
            }
            PENDING_USES.put(player, new PendingUse(action, petUuid, now + MAX_USE_DURATION + 5L));
            world.playSoundAtEntity(player, Constants.MODID + ":ocarina", 0.7F, 1.0F);
        }
        player.setItemInUse(stack, MAX_USE_DURATION);
    }

    public static void playTeleportSound(EntityPlayer player) {
        if (player != null && player.worldObj != null && !player.worldObj.isRemote) {
            player.worldObj.playSoundAtEntity(player, Constants.MODID + ":ocarina", 0.7F, 1.0F);
        }
    }

    private void handleHomeConfirmation(ItemStack stack, EntityPlayer player, World world, int x, int y, int z) {
        UUID petUuid = getLinkedPetUuid(stack);
        if (petUuid == null) {
            player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.this_s_is_not_linked_to_a_pet", new net.minecraft.util.ChatComponentTranslation(getBondItemNameKey())));
            return;
        }
        PetRosterData data = PetRosterData.get(world);
        PetRosterEntry entry = data == null ? null : data.get(petUuid);
        if (entry == null || !PetRosterService.owns(player, entry)) {
            player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.linked_pet_is_not_in_your_roster"));
            return;
        }
        NBTTagCompound pending = player.getEntityData();
        long now = world.getTotalWorldTime();
        boolean same = pending.getLong("RiftFluxHomePetMost") == petUuid.getMostSignificantBits()
                && pending.getLong("RiftFluxHomePetLeast") == petUuid.getLeastSignificantBits()
                && pending.getInteger("RiftFluxHomeDimension") == player.dimension
                && pending.getInteger("RiftFluxHomeX") == x
                && pending.getInteger("RiftFluxHomeY") == y
                && pending.getInteger("RiftFluxHomeZ") == z
                && pending.getLong("RiftFluxHomeExpires") >= now;
        if (same) {
            PetRosterService.setHome(player, entry, player.dimension, x, y, z);
            clearPendingHome(pending);
            player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.s_s_home_has_been_set", entry.name));
            player.swingItem();
            return;
        }
        pending.setLong("RiftFluxHomePetMost", petUuid.getMostSignificantBits());
        pending.setLong("RiftFluxHomePetLeast", petUuid.getLeastSignificantBits());
        pending.setInteger("RiftFluxHomeDimension", player.dimension);
        pending.setInteger("RiftFluxHomeX", x);
        pending.setInteger("RiftFluxHomeY", y);
        pending.setInteger("RiftFluxHomeZ", z);
        pending.setLong("RiftFluxHomeExpires", now + Math.max(1, ModConfig.petHomeConfirmationSeconds) * 20L);
        player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.are_you_sure_you_want_to_set_this_as_s_s_home_sn", entry.name));
    }

    private static void clearPendingHome(NBTTagCompound tag) {
        tag.removeTag("RiftFluxHomePetMost");
        tag.removeTag("RiftFluxHomePetLeast");
        tag.removeTag("RiftFluxHomeDimension");
        tag.removeTag("RiftFluxHomeX");
        tag.removeTag("RiftFluxHomeY");
        tag.removeTag("RiftFluxHomeZ");
        tag.removeTag("RiftFluxHomeExpires");
    }

    private static void ensureIdentity(ItemStack stack) {
        NBTTagCompound tag = getOrCreateTag(stack);
        if (!tag.hasKey(TAG_OCARINA_ID_MOST) || !tag.hasKey(TAG_OCARINA_ID_LEAST)) {
            UUID uuid = UUID.randomUUID();
            tag.setLong(TAG_OCARINA_ID_MOST, uuid.getMostSignificantBits());
            tag.setLong(TAG_OCARINA_ID_LEAST, uuid.getLeastSignificantBits());
        }
    }

    private static NBTTagCompound getOrCreateTag(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        return stack.getTagCompound();
    }

    protected static String getLinkedPetName(ItemStack stack) {
        return stack != null && stack.hasTagCompound() ? stack.getTagCompound().getString(TAG_PET_NAME) : "";
    }

    private static final class PendingUse {
        private final int action;
        private final UUID petUuid;
        private final long expiresAt;

        private PendingUse(int action, UUID petUuid, long expiresAt) {
            this.action = action;
            this.petUuid = petUuid;
            this.expiresAt = expiresAt;
        }
    }

    private static int clampVariant(int damage) {
        return Math.max(0, Math.min(VARIANT_NAMES.length - 1, damage));
    }
}
