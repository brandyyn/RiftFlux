package com.voidsrift.riftflux.mixin.early.vortex;

import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.item.ItemRucksack;
import com.voidsrift.riftflux.vortex.lib.container.InventoryRucksack;
import com.voidsrift.riftflux.vortex.lib.helper.ContainerHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class MixinItemStack_RucksackBreakDrop {
   private static final String TAG_DROPPED_ON_BREAK = "rf_rucksack_dropped";

   @Shadow
   public abstract Item getItem();

   @Shadow
   public abstract NBTTagCompound getTagCompound();

   @Shadow
   public abstract void setTagCompound(NBTTagCompound tag);

   // This call occurs only after vanilla's damage calculation confirms breakage,
   // including Unbreaking and creative-mode handling, before the carrier is consumed.
   @Inject(method = "damageItem", at = @At(value = "INVOKE",
         target = "Lnet/minecraft/entity/EntityLivingBase;renderBrokenItemStack(Lnet/minecraft/item/ItemStack;)V"))
   private void rf$dropRucksackContents(int amount, EntityLivingBase entity, CallbackInfo ci) {
      if (amount <= 0 || entity == null || entity.worldObj == null || entity.worldObj.isRemote) {
         return;
      }
      if (this.getItem() != ModItems.rucksack) {
         return;
      }
      if (!ItemRucksack.isDurabilityEnabled()) return;
      NBTTagCompound tag = this.getTagCompound();
      if (tag != null && tag.getBoolean(TAG_DROPPED_ON_BREAK)) {
         return;
      }
      ItemStack stack = (ItemStack) (Object) this;
      InventoryRucksack rucksack = ContainerHelper.getRucksackInventory(stack);
      // Mark the actual tag before callbacks; never restore a pre-extraction NBT copy.
      if (tag == null) {
         tag = this.getTagCompound();
      }
      tag.setBoolean(TAG_DROPPED_ON_BREAK, true);
      rucksack.dropContents(entity);
   }
}
