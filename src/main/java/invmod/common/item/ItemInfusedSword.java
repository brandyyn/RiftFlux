package invmod.common.item;

import com.google.common.collect.Multimap;
import com.voidsrift.riftflux.ModConfig;
import invmod.common.mod_Invasion;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class ItemInfusedSword extends ItemSword
{
  private static final String RECHARGE_HITS_TAG = "RiftFluxVoidSchismRechargeHits";
  private static final int RECHARGE_HITS = 40;

  public ItemInfusedSword()
  {
    super(ToolMaterial.EMERALD);
    this.setMaxDamage(Math.max(0, ModConfig.invasionVoidSchismDurability));
    this.setCreativeTab(mod_Invasion.tabInvmod);
    this.setUnlocalizedName("infusedSword");
    this.setMaxStackSize(1);
  }

  @SideOnly(Side.CLIENT)
  public void registerIcons(IIconRegister par1IconRegister)
  {
    this.itemIcon = par1IconRegister.registerIcon("invmod:" + getUnlocalizedName().substring(5));
  }
  @Override
  public boolean hitEntity(ItemStack itemstack, EntityLivingBase entityliving, EntityLivingBase entityliving1)
  {
    int rechargeHits = getRechargeHits(itemstack);
    if (rechargeHits > 0) {
      setRechargeHits(itemstack, rechargeHits - 1);
    }
    itemstack.damageItem(1, entityliving1);
    return true;
  }

  @Override
  public Multimap getItemAttributeModifiers()
  {
    Multimap multimap = super.getItemAttributeModifiers();
    String attackName = SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName();
    multimap.removeAll(attackName);
    multimap.put(
        attackName,
        new AttributeModifier(field_111210_e, "Weapon modifier", ModConfig.invasionVoidSchismDamage, 0)
    );
    return multimap;
  }
  
  // get break speed
  //should be getStrVsBlock
  @Override
  public float func_150893_a(ItemStack par1ItemStack, Block par2Block)
  {
    if (par2Block == Blocks.web)
    {
      return 15.0F;
    }

    Material material = par2Block.getMaterial();
    return (material != Material.plants) && (material != Material.vine) && (material != Material.coral) && (material != Material.leaves) && (material != Material.sponge)&& (material != Material.cactus) ? 1.0F : 1.5F;
  }

  @Override
  public EnumAction getItemUseAction(ItemStack par1ItemStack)
  {
    return EnumAction.none;
  }
  @Override
  public int getMaxItemUseDuration(ItemStack par1ItemStack)
  {
    return 0;
  }
  
  @Override
  public ItemStack onItemRightClick(ItemStack itemstack, World world, EntityPlayer entityplayer)
  {
    if (getRechargeHits(itemstack) == 0)
    {
    	//if player isSneaking then refill hunger else refill health
    	if(entityplayer.isSneaking())
    	{
    		entityplayer.getFoodStats().addStats(6, 0.5f);
    		world.playSoundAtEntity(entityplayer, "random.burp", 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);
    	}else{
    	  entityplayer.heal(6.0F);
    	  
    	  //spawn heart particles around the player
    	  if(!world.isRemote) {
			WorldServer worldserver = (WorldServer) entityplayer.worldObj;
			worldserver.func_147487_a("heart", entityplayer.posX + 1.5D, entityplayer.posY + entityplayer.eyeHeight, entityplayer.posZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
			worldserver.func_147487_a("heart", entityplayer.posX - 1.5D, entityplayer.posY + entityplayer.eyeHeight, entityplayer.posZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
			worldserver.func_147487_a("heart", entityplayer.posX, entityplayer.posY + entityplayer.eyeHeight, entityplayer.posZ + 1.5D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		    worldserver.func_147487_a("heart", entityplayer.posX, entityplayer.posY + entityplayer.eyeHeight, entityplayer.posZ - 1.5D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
      	  }
      
    	}
    	
	  setRechargeHits(itemstack, RECHARGE_HITS);
    }

    return itemstack;
  }

  //check which blocks the item can destroy
  //should be canharvestBlock I think
  @Override
  public boolean func_150897_b(Block block)
  {
    return block == Blocks.web;
  }
  
  @Override
  public boolean onBlockDestroyed(ItemStack par1ItemStack, World par2World, Block block, int par4, int par5, int par6, EntityLivingBase par7EntityLivingBase)
  {
    if (block.getBlockHardness(par2World, par4, par5, par6) != 0.0F) {
      par1ItemStack.damageItem(2, par7EntityLivingBase);
    }
    return true;
  }

  private int getRechargeHits(ItemStack stack)
  {
    return stack.hasTagCompound() ? Math.max(0, stack.getTagCompound().getInteger(RECHARGE_HITS_TAG)) : 0;
  }

  private void setRechargeHits(ItemStack stack, int hits)
  {
    if (!stack.hasTagCompound()) {
      stack.setTagCompound(new NBTTagCompound());
    }
    stack.getTagCompound().setInteger(RECHARGE_HITS_TAG, Math.max(0, hits));
  }
}
