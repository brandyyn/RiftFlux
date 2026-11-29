package com.voidsrift.riftflux.minecart;

import com.voidsrift.riftflux.minecart.pattern.client.PatternTextures;
import com.voidsrift.riftflux.mixinhooks.ICartPattern;
import com.voidsrift.riftflux.mixinhooks.IGhostCart;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.item.ItemMinecart;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.IExtendedEntityProperties;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import java.util.List;

/**
 * A cart's looks (its pattern and paint, its ghost look, and its Immersive Engineering shader) carried on its item, so a cart broken
 * and placed again, or a Rail Roller picked up and put down, looks the same. Carts write them onto the cart item they
 * drop ({@code MixinEntity_CartLooksDrop}); placing that item puts them back on the new cart.
 */
public final class CartLooks {
    public static final String TAG = "RiftFluxCartLooks";
    /** Immersive Engineering's extended property on carts; read and written through the Forge interface only. */
    private static final String IE_SHADER_PROPERTY = "IEShaderCart";
    private static final String IE_SHADER = "IEShader";
    private static final String GHOST = "Ghost";

    /*
     * A cart item used on a block this tick: the cart that joins the world next to that block in the same tick is the
     * one it placed. Item placement gives no hook from item to entity that covers vanilla and Railcraft carts alike.
     * Plain values only, so nothing here keeps a world or player alive.
     */
    private static NBTTagCompound pendingLooks;
    private static long pendingTime;
    private static int pendingDimension;
    private static int pendingX;
    private static int pendingY;
    private static int pendingZ;

    /** The cart's looks as an item tag, or null when it has neither a pattern nor a shader. */
    public static NBTTagCompound capture(EntityMinecart cart) {
        NBTTagCompound looks = null;
        if (cart instanceof ICartPattern && ((ICartPattern) cart).riftflux$hasPattern()) {
            ICartPattern cartPattern = (ICartPattern) cart;
            looks = new NBTTagCompound();
            looks.setByte("Base", (byte) cartPattern.riftflux$getPaint());
            looks.setByte("PatternColor", (byte) cartPattern.riftflux$getPatternColor());
            if (cartPattern.riftflux$getPattern() != null) {
                looks.setString("Pattern", cartPattern.riftflux$getPattern());
            }
        }
        if (cart instanceof IGhostCart && ((IGhostCart) cart).riftflux$isGhost()) {
            if (looks == null) {
                looks = new NBTTagCompound();
            }
            looks.setInteger(GHOST, ((IGhostCart) cart).riftflux$getGhostColor());
        }
        IExtendedEntityProperties shader = cart.getExtendedProperties(IE_SHADER_PROPERTY);
        if (shader != null) {
            NBTTagCompound saved = new NBTTagCompound();
            shader.saveNBTData(saved);
            if (!saved.hasNoTags()) {
                if (looks == null) {
                    looks = new NBTTagCompound();
                }
                looks.setTag(IE_SHADER, saved);
            }
        }
        return looks;
    }

    /** Puts saved looks on a cart. Server side, before the cart is sent to players, so both sync as usual. */
    public static void apply(EntityMinecart cart, NBTTagCompound looks) {
        if (looks == null) {
            return;
        }
        if (cart instanceof ICartPattern && (looks.hasKey("Base") || looks.hasKey("Pattern"))) {
            ((ICartPattern) cart).riftflux$setPattern(looks.getByte("Base"), looks.getByte("PatternColor"), looks.getString("Pattern"));
        }
        if (looks.hasKey(GHOST) && cart instanceof IGhostCart) {
            ((IGhostCart) cart).riftflux$setGhost(true, looks.getInteger(GHOST));
        }
        if (looks.hasKey(IE_SHADER)) {
            IExtendedEntityProperties shader = cart.getExtendedProperties(IE_SHADER_PROPERTY);
            if (shader != null) {
                shader.loadNBTData(looks.getCompoundTag(IE_SHADER));
            }
        }
    }

    /** Writes looks onto an item, or clears them when the cart has none. */
    public static void store(ItemStack stack, NBTTagCompound looks) {
        NBTTagCompound tag = stack.getTagCompound();
        if (looks == null) {
            if (tag != null && tag.hasKey(TAG)) {
                tag.removeTag(TAG);
                if (tag.hasNoTags()) {
                    stack.setTagCompound(null);
                }
            }
            return;
        }
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        tag.setTag(TAG, looks);
    }

    public static NBTTagCompound read(ItemStack stack) {
        NBTTagCompound tag = stack == null ? null : stack.getTagCompound();
        return tag != null && tag.hasKey(TAG, 10) ? tag.getCompoundTag(TAG) : null;
    }

    /** Pattern and shader lines for a cart item's tooltip; nothing for items without saved looks. */
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void addTooltip(ItemStack stack, List tooltip) {
        NBTTagCompound looks = read(stack);
        if (looks == null) {
            return;
        }
        String pattern = looks.getString("Pattern");
        if (!pattern.isEmpty()) {
            tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("riftflux.minecart.tooltip.pattern",
                    PatternTextures.displayName(pattern)));
        }
        if (looks.hasKey(IE_SHADER)) {
            ItemStack shader = ItemStack.loadItemStackFromNBT(looks.getCompoundTag(IE_SHADER).getCompoundTag("shader"));
            if (shader != null) {
                // Shader items are already named "Shader: <name>".
                tooltip.add(EnumChatFormatting.GRAY + shader.getDisplayName());
            }
        }
    }

    /** Remembers the looks of a cart item about to be placed. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onPlace(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || event.world.isRemote) {
            return;
        }
        ItemStack held = event.entityPlayer.getCurrentEquippedItem();
        if (held == null || !(held.getItem() instanceof ItemMinecart)) {
            return;
        }
        NBTTagCompound looks = read(held);
        if (looks == null) {
            return;
        }
        pendingLooks = (NBTTagCompound) looks.copy();
        pendingTime = event.world.getTotalWorldTime();
        pendingDimension = event.world.provider.dimensionId;
        pendingX = event.x;
        pendingY = event.y;
        pendingZ = event.z;
    }

    @SubscribeEvent
    public void onCartJoin(EntityJoinWorldEvent event) {
        if (pendingLooks == null || !(event.entity instanceof EntityMinecart) || event.world.isRemote) {
            return;
        }
        NBTTagCompound looks = pendingLooks;
        pendingLooks = null;
        if (event.world.getTotalWorldTime() != pendingTime || event.world.provider.dimensionId != pendingDimension
                || event.entity.getDistanceSq(pendingX + 0.5D, pendingY + 0.5D, pendingZ + 0.5D) > 9.0D) {
            return;
        }
        apply((EntityMinecart) event.entity, looks);
    }
}
