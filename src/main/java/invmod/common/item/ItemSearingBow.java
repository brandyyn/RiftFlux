package invmod.common.item;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.combat.volley.VolleyArrow;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import invmod.common.mod_Invasion;
import invmod.common.entity.EntityFluxFissionArrow;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.ArrowNockEvent;

public class ItemSearingBow extends ItemBow
{

  @SideOnly(Side.CLIENT)
  private IIcon iconCharge1;

  @SideOnly(Side.CLIENT)
  private IIcon iconCharge2;

  @SideOnly(Side.CLIENT)
  private IIcon iconCharge3;

  
  public static final String[] bowPullIconNameArray = new String[] {"sbowc1", "sbowc2", "sbowc3"};
  @SideOnly(Side.CLIENT)
  private IIcon[] iconArray;
  
  public ItemSearingBow()
  {
    super();
    this.setUnlocalizedName("searingBow");
    this.setCreativeTab(mod_Invasion.tabInvmod);
    this.setMaxDamage(Math.max(0, ModConfig.invasionFluxFissionDurability));
  }

  @Override
  public void onPlayerStoppedUsing(ItemStack par1ItemStack, World par2World, EntityPlayer par3EntityPlayer, int par4)
  {
    int var6 = getMaxItemUseDuration(par1ItemStack) - par4;

    ArrowLooseEvent event = new ArrowLooseEvent(par3EntityPlayer, par1ItemStack, var6);
    MinecraftForge.EVENT_BUS.post(event);
    if (event.isCanceled())
    {
      return;
    }
    var6 = event.charge;

    boolean creative = par3EntityPlayer.capabilities.isCreativeMode;
    boolean hasInfinity = EnchantmentHelper.getEnchantmentLevel(Enchantment.infinity.effectId, par1ItemStack) > 0;
    if (creative || hasInfinity || par3EntityPlayer.inventory.hasItem(Items.arrow)
        || ModConfig.invasionFluxFissionSpecialArrowCost == 0)
    {
      float f = var6 / 20.0F;
      f = (f * f + f * 2.0F) / 3.0F;
      boolean overloaded = var6 >= Math.max(1, ModConfig.invasionFluxFissionSpecialChargeTicks);

      if (!overloaded && f < 0.1D)
      {
        return;
      }
      if (overloaded)
      {
        f = 1.0F;
      }
      else if (f > 1.0F)
      {
        f = 1.0F;
      }

      boolean ignoresEnchantments = overloaded && ModConfig.invasionFluxFissionSpecialIgnoresEnchantments;
      boolean infinity = !ignoresEnchantments && hasInfinity;
      boolean infiniteArrows = creative || infinity;
      int arrowCost = overloaded
          ? Math.max(0, ModConfig.invasionFluxFissionSpecialArrowCost)
          : 1;
      if (!infiniteArrows && countArrows(par3EntityPlayer) < arrowCost)
      {
        return;
      }

      int arrowCount = itemRand.nextFloat() * 100.0F < ModConfig.invasionFluxFissionBonusArrowChance
          ? Math.max(1, ModConfig.invasionFluxFissionBonusArrowCount)
          : Math.max(1, ModConfig.invasionFluxFissionArrowCount);
      byte bowEffect = overloaded ? selectOverloadedEffect() : EntityFluxFissionArrow.EFFECT_NONE;
      int power = ignoresEnchantments ? 0
          : EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, par1ItemStack);
      int punch = ignoresEnchantments ? 0
          : EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, par1ItemStack);
      boolean flame = !ignoresEnchantments
          && EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, par1ItemStack) > 0;

      for (int arrowIndex = 0; arrowIndex < arrowCount; ++arrowIndex)
      {
        EntityFluxFissionArrow arrow = new EntityFluxFissionArrow(
            par2World,
            par3EntityPlayer,
            f * 2.0F,
            bowEffect
        );
        ((VolleyArrow)(Object)arrow).riftFlux$setVolleyArrow(true);
        float spreadIndex = arrowIndex - (arrowCount - 1) * 0.5F;
        arrow.motionY += spreadIndex * 0.15D;
        arrow.posY += spreadIndex * 0.025D;

        if (!overloaded && f == 1.0F)
        {
          arrow.setIsCritical(true);
        }

        double damage = overloaded
            ? Math.max(0.0F, ModConfig.invasionFluxFissionOverloadedDamage)
            : Math.max(0.0F, ModConfig.invasionFluxFissionDamage);
        if (power > 0)
        {
          damage += power * 0.5D + 0.5D;
        }
        if (bowEffect == EntityFluxFissionArrow.EFFECT_BLAZING)
        {
          damage *= 2.0D;
        }
        else if (bowEffect == EntityFluxFissionArrow.EFFECT_CRYSTAL)
        {
          damage *= 2.25D;
        }
        arrow.setDamage(damage);

        if (punch > 0)
        {
          arrow.setKnockbackStrength(punch);
        }
        if (flame || bowEffect == EntityFluxFissionArrow.EFFECT_BLAZING)
        {
          arrow.setFire(100);
        }

        arrow.canBePickedUp = arrowIndex == 0 && !infiniteArrows && !overloaded ? 1 : 2;
        if (!par2World.isRemote)
        {
          par2World.spawnEntityInWorld(arrow);
        }
      }

      if (!infiniteArrows)
      {
        for (int i = 0; i < arrowCost; ++i)
        {
          par3EntityPlayer.inventory.consumeInventoryItem(Items.arrow);
        }
      }

      par1ItemStack.damageItem(1, par3EntityPlayer);
      par2World.playSoundAtEntity(par3EntityPlayer, "random.bow", 1.0F, 1.0F / (Item.itemRand.nextFloat() * 0.4F + 1.2F) + f * 0.5F);
    }
  }

  private int countArrows(EntityPlayer player)
  {
    int count = 0;
    for (ItemStack stack : player.inventory.mainInventory)
    {
      if (stack != null && stack.getItem() == Items.arrow)
      {
        count += stack.stackSize;
      }
    }
    return count;
  }

  private byte selectOverloadedEffect()
  {
    float blazing = Math.max(0.0F, ModConfig.invasionFluxFissionBlazingEffectChance);
    float ender = Math.max(0.0F, ModConfig.invasionFluxFissionEnderEffectChance);
    float frostbite = Math.max(0.0F, ModConfig.invasionFluxFissionFrostbiteEffectChance);
    float crystal = Math.max(0.0F, ModConfig.invasionFluxFissionCrystalEffectChance);
    float total = blazing + ender + frostbite + crystal;
    if (total <= 0.0F)
    {
      return EntityFluxFissionArrow.EFFECT_BLAZING;
    }

    float roll = itemRand.nextFloat() * total;
    if ((roll -= blazing) < 0.0F)
    {
      return EntityFluxFissionArrow.EFFECT_BLAZING;
    }
    if ((roll -= ender) < 0.0F)
    {
      return EntityFluxFissionArrow.EFFECT_ENDER;
    }
    if ((roll -= frostbite) < 0.0F)
    {
      return EntityFluxFissionArrow.EFFECT_FROSTBITE;
    }
    return EntityFluxFissionArrow.EFFECT_CRYSTAL;
  }

  @Override
  public EnumRarity getRarity(ItemStack stack)
  {
    return mod_Invasion.rarityGold;
  }

  @Override
  @SideOnly(Side.CLIENT)
  public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced)
  {
    tooltip.add(EnumChatFormatting.LIGHT_PURPLE + StatCollector.translateToLocal("item.searingBow.tooltip.1"));
    tooltip.add(EnumChatFormatting.LIGHT_PURPLE + StatCollector.translateToLocal("item.searingBow.tooltip.2"));
    tooltip.add(EnumChatFormatting.LIGHT_PURPLE + StatCollector.translateToLocal("item.searingBow.tooltip.3"));
    tooltip.add(EnumChatFormatting.DARK_RED.toString() + EnumChatFormatting.ITALIC
        + StatCollector.translateToLocal("item.searingBow.tooltip.4"));
  }


  @Override
  public ItemStack onEaten(ItemStack itemstack, World world, EntityPlayer entityplayer)
  {
    return itemstack;
  }
  @Override
  public int getMaxItemUseDuration(ItemStack itemstack)
  {
    return 72000;
  }
  @Override
  public EnumAction getItemUseAction(ItemStack itemstack)
  {
    return EnumAction.bow;
  }
  @Override
  public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer)
  {
    ArrowNockEvent event = new ArrowNockEvent(entityPlayer, itemStack);
    MinecraftForge.EVENT_BUS.post(event);
    if (event.isCanceled())
    {
      return event.result;
    }

    if (entityPlayer.capabilities.isCreativeMode
        || entityPlayer.inventory.hasItem(Items.arrow)
        || EnchantmentHelper.getEnchantmentLevel(Enchantment.infinity.effectId, itemStack) > 0
        || ModConfig.invasionFluxFissionSpecialArrowCost == 0)
    {
      entityPlayer.setItemInUse(itemStack, getMaxItemUseDuration(itemStack));
    }

    return itemStack;
  }
  
  
  @Override
  @SideOnly(Side.CLIENT)
  public void registerIcons(IIconRegister iconRegister)
  {
      this.itemIcon = iconRegister.registerIcon("invmod:" + getUnlocalizedName().substring(5));
      this.iconArray = new IIcon[(bowPullIconNameArray.length+1)];
      this.iconArray[0]=iconRegister.registerIcon("invmod:" + getUnlocalizedName().substring(5));
      for (int i = 1; i < this.iconArray.length; ++i)
      {
          this.iconArray[i] = iconRegister.registerIcon("invmod:" + bowPullIconNameArray[i-1]);
      }
  }
  @Override
  @SideOnly(Side.CLIENT)
  public IIcon getIcon(ItemStack stack, int renderPass, EntityPlayer player, ItemStack usingItem, int useRemaining)
  {
   if(player.getItemInUse() == null) return this.itemIcon;
      int Pulling = stack.getMaxItemUseDuration() - useRemaining;
      if (Pulling >= Math.max(1, ModConfig.invasionFluxFissionSpecialChargeTicks))
      {
       return iconArray[3];
      }
      else if (Pulling > 17)
      {
       return iconArray[2];
      }
      else if (Pulling > 0)
      {
       return iconArray[1];
      }              
      return iconArray[0];
}
  

  
}
