package makamys.satchels.item;

import java.util.List;
import java.util.function.Predicate;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.expanded.IBaubleExpanded;
import codechicken.lib.inventory.InventorySimple;
import codechicken.lib.inventory.InventoryUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import makamys.satchels.EntityPropertiesSatchels;
import makamys.satchels.GuiHandler;
import makamys.satchels.Satchels;
import makamys.satchels.ConfigSatchels;
import makamys.satchels.compat.BaublesCompat;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.resources.I18n;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import makamys.satchels.Packets.MessageOpenContainer;
import makamys.satchels.inventory.ContainerChestGeneric;
import makamys.satchels.inventory.SlotCustom;
import makamys.satchels.inventory.SlotDisabled;

public class ItemPouch extends ItemEquippable implements IBaubleExpanded, IBauble {
    
    public static final Predicate<ItemStack> acceptedContentsPredicate = (stack) -> stack != null && stack.getItem() instanceof ItemPouchUpgrade;
    
    public static IIcon emptyIcon;
    private IIcon overlayIcon;
    
    public ItemPouch() {
        setMaxStackSize(1);
        setUnlocalizedName(Satchels.MODID + "." + "pouch");
        setCreativeTab(CreativeTabs.tabTools);
        setTextureName("pouch");
    }
    
   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
       super.itemIcon = iconRegister.registerIcon("satchels:pouch");
       overlayIcon = iconRegister.registerIcon("satchels:pouch_overlay");
       emptyIcon = iconRegister.registerIcon("satchels:empty_equipment_slot_pouch");
   }

   @SideOnly(Side.CLIENT)
   public boolean requiresMultipleRenderPasses() {
       return true;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
       return pass == 0 ? itemIcon : overlayIcon;
   }

   @Override
   protected int getDefaultColor() {
       return ConfigSatchels.pouchBgColorRgb;
   }
   
   public static IInventory getInventory(ItemStack stack, World world) {
       if(stack == null || !(stack.getItem() instanceof ItemPouch)) {
           return null;
       }
       return new InventoryPouch(stack, world);
   }
   
   public static int getSlotCount(ItemStack stack) {
       if(stack == null || !(stack.getItem() instanceof ItemPouch)) {
           return 0;
       }
       if(!ConfigSatchels.enablePouchUpgrades) {
           return EntityPropertiesSatchels.POUCH_INITIAL_SLOTS;
       }
       int slots = EntityPropertiesSatchels.POUCH_INITIAL_SLOTS;
       if (stack.getTagCompound() != null) {
           // Use the established decoder without constructing a named inventory.
           // Equipped counts are refreshed on changes rather than in render/tick paths.
           ItemStack[] upgrades = new ItemStack[EntityPropertiesSatchels.POUCH_MAX_SLOTS
                   - EntityPropertiesSatchels.POUCH_INITIAL_SLOTS];
           InventoryUtils.readItemStacksFromTag(upgrades, stack.getTagCompound().getTagList("Inventory", 10));
           for (ItemStack upgrade : upgrades) {
               if (upgrade != null && upgrade.getItem() instanceof ItemPouchUpgrade) slots++;
           }
       }
       return slots;
   }
   
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
       if(player.isSneaking()) {
           if(player.worldObj.isRemote) {
               Satchels.networkWrapper.sendToServer(new MessageOpenContainer(GuiHandler.ID_POUCH));
           }
           return stack;
       } else {
           return super.onItemRightClick(stack, world, player);
       }
    }
   
   public static class InventoryPouch extends InventorySimple {
       
       private ItemStack stack;
       private World world;
       
       public InventoryPouch(ItemStack stack, World world) {
           super(EntityPropertiesSatchels.POUCH_MAX_SLOTS - EntityPropertiesSatchels.POUCH_INITIAL_SLOTS, stack.getDisplayName());
           this.stack = stack;
           this.world = world;
           
           NBTTagList tag = stack.stackTagCompound != null ? stack.stackTagCompound.getTagList("Inventory", 10) : null;
           if(tag != null) {
               InventoryUtils.readItemStacksFromTag(items, tag);
           }
       }
       
        @Override
        public void markDirty() {
            if(world != null && !world.isRemote) {
                stack.setTagInfo("Inventory", InventoryUtils.writeItemStacksToTag(items));
            }
        }

        @Override
        public void closeInventory() {
            markDirty();
        }

        @Override
        public boolean isUseableByPlayer(EntityPlayer player) {
            return !player.isDead && stack.stackSize > 0 && player.getHeldItem() == stack;
        }
        
        @Override
        public int getInventoryStackLimit() {
            return 1;
        }
        
        @Override
        public boolean isItemValidForSlot(int i, ItemStack itemstack) {
            return ConfigSatchels.enablePouchUpgrades
                    && itemstack != null
                    && itemstack.getItem() instanceof ItemPouchUpgrade;
        }
   }

    @Override
    public void getTooltips(List<String> linesNormal, List<String> linesDetails, ItemTooltipEvent event) {
        int slots = ItemPouch.getSlotCount(event.itemStack);
        linesNormal.add((slots > EntityPropertiesSatchels.POUCH_INITIAL_SLOTS ? "" + EnumChatFormatting.YELLOW : "") + I18n.format("tooltip.satchels.pouch.slotCount", slots));
        
        linesDetails.add(I18n.format("tooltip.satchels.pouch.sneakUseHint"));
        
        super.getTooltips(linesNormal, linesDetails, event);
    }
    
   public static ContainerChestGeneric constructUpgradesContainer(IInventory inv1, IInventory inv2) {
        ContainerChestGeneric container = new ContainerChestGeneric(inv1, inv2) {
            @Override
            protected Slot constructSlot(IInventory inventory, int slotIndex, int displayX, int displayY) {
                return new SlotCustom(inventory, slotIndex, displayX, displayY)
                    .setBackgroundIconR(ItemPouchUpgrade.backgroundIcon);
            }
        };
        
        EntityPlayer player = ((InventoryPlayer)inv1).player;
        
        for(int i = 0; i < container.inventorySlots.size(); i++) {
            Slot slot = (Slot)container.inventorySlots.get(i);
            if(slot.inventory == player.inventory && slot.getSlotIndex() == player.inventory.currentItem) {
                container.inventorySlots.set(i, new SlotDisabled((Slot)container.inventorySlots.get(i), true));
            }
        }
        
        return container;
    }

   @Override
   public String[] getBaubleTypes(ItemStack stack) {
       return BaublesCompat.getTypes(BaublesCompat.ITEM_POUCH, BaublesCompat.TYPE_POUCH);
   }

   @Override
   public BaubleType getBaubleType(ItemStack stack) {
       return BaubleType.UNIVERSAL;
   }

   @Override
   public void onWornTick(ItemStack stack, EntityLivingBase player) {
   }

   @Override
   public void onEquipped(ItemStack stack, EntityLivingBase player) {
       if(player instanceof EntityPlayer) {
           player.worldObj.playSoundEffect(player.posX, player.posY, player.posZ,
                   "satchels:item.armor.equip_leather", 1f, 1f);
       }
   }

   @Override
   public void onUnequipped(ItemStack stack, EntityLivingBase player) {
       if (player instanceof EntityPlayer) {
           player.worldObj.playSoundEffect(player.posX, player.posY, player.posZ,
                   "satchels:item.armor.equip_leather", 1f, 1f);
       }
   }

   @Override
   public boolean canEquip(ItemStack stack, EntityLivingBase player) {
       return true;
   }

   @Override
   public boolean canUnequip(ItemStack stack, EntityLivingBase player) {
       return true;
   }

   @Override
   public void onPlayerLoad(ItemStack stack, EntityLivingBase player) {
   }
}
