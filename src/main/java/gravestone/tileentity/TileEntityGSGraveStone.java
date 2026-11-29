package gravestone.tileentity;

import gravestone.block.GraveStoneHelper;
import gravestone.block.enums.EnumGraves;
import gravestone.config.GraveStoneConfig;
import gravestone.core.TimeHelper;
import gravestone.core.event.GSRenderEventHandler;
import gravestone.core.event.GSTickEventHandler;
import gravestone.core.logger.GSLogger;
import gravestone.inventory.GraveInventory;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class TileEntityGSGraveStone extends TileEntityGSGrave {
   // Cached frustum bounds: the inherited implementation looks the block up and allocates a
   // collision box for every tile entity every frame.
   private net.minecraft.util.AxisAlignedBB renderBounds;

   @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
   @Override
   public net.minecraft.util.AxisAlignedBB getRenderBoundingBox() {
      if (this.renderBounds == null || this.renderBounds.minX != this.xCoord + (-0.5D)
            || this.renderBounds.minY != this.yCoord || this.renderBounds.minZ != this.zCoord + (-0.5D)) {
         this.renderBounds = net.minecraft.util.AxisAlignedBB.getBoundingBox(
               this.xCoord + (-0.5D), this.yCoord, this.zCoord + (-0.5D),
               this.xCoord + (1.5D), this.yCoord + (2.0D), this.zCoord + (1.5D));
      }
      return this.renderBounds;
   }

   /** Membership flags for GraveSpawnScheduler and the client fog list: O(1) "already tracked" checks instead of a
    *  List.contains per grave load (quadratic with many graves). Transient: the lists are rebuilt on load. */
   public boolean spawnScheduled;
   public boolean fogTracked;

   protected GSGraveStoneSpawn gsSpawn;
   protected ItemStack sword = null;
   private ItemStack preparedRenderSword;
   protected ItemStack flower = null;
   private boolean playerPlaced = false;
   private boolean ferretStatue = false;
   private boolean preserveDirtBelow;
   private long lastMobSpawnNight = Long.MIN_VALUE;
   @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
   private net.minecraft.entity.item.EntityItem swordRenderEntity;
   public static final int FOG_RANGE = 30;

   public TileEntityGSGraveStone() {
      this.gsSpawn = new GSGraveStoneSpawn(this);
      this.inventory = new GraveInventory(this);
   }

   public TileEntityGSGraveStone(World world) {
      this.worldObj = world;
      this.gsSpawn = new GSGraveStoneSpawn(this);
      this.inventory = new GraveInventory(this);
   }

   @Override
   public void setEnchanted(boolean isEnchanted) {
      if (this.isEnchanted != isEnchanted) preparedRenderSword = null;
      super.setEnchanted(isEnchanted);
      if (isEnchanted && GraveStoneConfig.randomizeEnchantedGravestoneGlintColors && !this.hasCustomGlint()) {
         Random random = this.worldObj == null ? new Random() : this.worldObj.rand;
         this.setCustomGlint(random.nextInt(16));
      }
   }

   public void updateEntity() {
      // Grave spawners have no client update logic.
      if (!this.worldObj.isRemote) {
         this.gsSpawn.updateEntity();
      }
   }

   @Override
   public boolean canUpdate() {
      return !GraveStoneConfig.optimizeGraveSpawning && (this.worldObj == null || !this.worldObj.isRemote);
   }

   public void updateScheduledSpawn() {
      this.gsSpawn.updateScheduled();
   }

   @Override
   public void setGraveType(byte graveType) {
      if (this.graveType == graveType) return;
      super.setGraveType(graveType);
      if (GraveStoneConfig.optimizeGraveSpawning && this.worldObj != null && !this.worldObj.isRemote) {
         if (this.playerPlaced || !this.getGraveType().canSpawnMobs()) {
            gravestone.core.event.GraveSpawnScheduler.untrack(this);
         } else {
            gravestone.core.event.GraveSpawnScheduler.track(this);
         }
      }
   }

   @Override
   public void validate() {
      super.validate();
      if (this.worldObj != null && this.worldObj.isRemote) {
         GSRenderEventHandler.trackGrave(this);
      } else if (GraveStoneConfig.optimizeGraveSpawning) {
         gravestone.core.event.GraveSpawnScheduler.track(this);
      }
   }

   public static boolean isFogTime(World world) {
      if (world.isRaining()) {
         return false;
      } else {
         long dayTime = TimeHelper.getDayTime(world);
         return dayTime > 12000L && dayTime < 24000L;
      }
   }

   public boolean receiveClientEvent(int par1, int par2) {
      if (par1 == 1 && this.worldObj.isRemote) {
         this.gsSpawn.setMinDelay();
      }

      return true;
   }

   public void readFromNBT(NBTTagCompound nbtTag) {
      preparedRenderSword = null;
      super.readFromNBT(nbtTag);
      this.readType(nbtTag);
      this.inventory.readItems(nbtTag);
      this.gSDeathText.readText(nbtTag);
      if (nbtTag.hasKey("Age")) {
         this.age = nbtTag.getInteger("Age");
      }

      this.playerPlaced = nbtTag.getBoolean("PlayerPlaced");
      this.ferretStatue = nbtTag.getBoolean("FerretStatue");
      this.preserveDirtBelow = nbtTag.getBoolean("PreserveDirtBelow");
      if (nbtTag.hasKey("LastMobSpawnNight")) {
         this.lastMobSpawnNight = nbtTag.getLong("LastMobSpawnNight");
      }

      this.readSwordInfo(nbtTag);
      this.readFlowerInfo(nbtTag);
      if (GraveStoneConfig.optimizeGraveSpawning && this.worldObj != null && !this.worldObj.isRemote) {
         if (this.playerPlaced || !this.getGraveType().canSpawnMobs()) gravestone.core.event.GraveSpawnScheduler.untrack(this);
         else gravestone.core.event.GraveSpawnScheduler.track(this);
      }
   }

   public void writeToNBT(NBTTagCompound nbtTag) {
      super.writeToNBT(nbtTag);
      this.saveType(nbtTag);
      this.inventory.saveItems(nbtTag);
      this.gSDeathText.saveText(nbtTag);
      nbtTag.setInteger("Age", this.age);
      nbtTag.setBoolean("PlayerPlaced", this.playerPlaced);
      nbtTag.setBoolean("FerretStatue", this.ferretStatue);
      nbtTag.setBoolean("PreserveDirtBelow", this.preserveDirtBelow);
      if (this.lastMobSpawnNight != Long.MIN_VALUE) {
         nbtTag.setLong("LastMobSpawnNight", this.lastMobSpawnNight);
      }
      this.writeSwordInfo(nbtTag);
      this.writeFlowerInfo(nbtTag);
   }

   private void readSwordInfo(NBTTagCompound nbtTag) {
      if ((this.graveType <= 4 || this.graveType >= 10) && !nbtTag.hasKey("SwordGrave")) {
         if (nbtTag.hasKey("Sword")) {
            this.sword = GraveStoneHelper.loadSwordInfo(nbtTag);
         }
      } else {
         this.convertSword(nbtTag);
      }

   }

   private void writeSwordInfo(NBTTagCompound nbtTag) {
      if (this.sword != null) {
         NBTTagCompound swordNBT = new NBTTagCompound();
         this.sword.writeToNBT(swordNBT);
         nbtTag.setTag("Sword", swordNBT);
      }

   }

   private void readFlowerInfo(NBTTagCompound nbtTag) {
      if (nbtTag.hasKey("Flower")) {
         this.flower = ItemStack.loadItemStackFromNBT(nbtTag.getCompoundTag("Flower"));
      }

   }

   private void writeFlowerInfo(NBTTagCompound nbtTag) {
      if (this.flower != null) {
         NBTTagCompound flowerNBT = new NBTTagCompound();
         this.flower.writeToNBT(flowerNBT);
         nbtTag.setTag("Flower", flowerNBT);
      }

   }

   public ItemStack getSword() {
      return this.sword;
   }

   @Override
   public void setCustomGlint(int customGlint) {
      if (this.customGlint != customGlint || !this.isEnchanted) preparedRenderSword = null;
      super.setCustomGlint(customGlint);
   }

   @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
   public ItemStack getPreparedRenderSword() {
      if (preparedRenderSword == null && sword != null) {
         preparedRenderSword = sword;
         if (hasCustomGlint() || isEnchanted() && !sword.isItemEnchanted()) {
            preparedRenderSword = sword.copy();
            if (!preparedRenderSword.hasTagCompound()) preparedRenderSword.setTagCompound(new NBTTagCompound());
            preparedRenderSword.getTagCompound().setTag("ench", new net.minecraft.nbt.NBTTagList());
            if (hasCustomGlint()) {
               preparedRenderSword.getTagCompound().setInteger(
                     com.voidsrift.riftflux.vortex.lib.helper.EnchantHelper.CUSTOM_GLINT_TAG, getCustomGlint());
            }
         }
      }
      return preparedRenderSword;
   }

   @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
   public net.minecraft.entity.item.EntityItem getSwordRenderEntity(World world, ItemStack stack) {
      // Inventory preview tiles live in singleton renderers and must not retain a world.
      if (this.worldObj == null) {
         net.minecraft.entity.item.EntityItem preview = new net.minecraft.entity.item.EntityItem(world, 0.0D, 0.0D, 0.0D, stack);
         preview.hoverStart = 0.0F;
         return preview;
      }
      if (swordRenderEntity == null || swordRenderEntity.worldObj != world) {
         swordRenderEntity = new net.minecraft.entity.item.EntityItem(world, 0.0D, 0.0D, 0.0D, stack);
         swordRenderEntity.hoverStart = 0.0F;
      } else if (swordRenderEntity.getEntityItem() != stack) {
         swordRenderEntity.setEntityItemStack(stack);
      }
      return swordRenderEntity;
   }

   @Override
   public void invalidate() {
      super.invalidate();
      releaseRenderEntity();
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      releaseRenderEntity();
   }

   private void releaseRenderEntity() {
      if (GraveStoneConfig.optimizeGraveSpawning) {
         gravestone.core.event.GraveSpawnScheduler.untrack(this);
      }
      if (this.worldObj != null && this.worldObj.isRemote) {
         GSRenderEventHandler.untrackGrave(this);
         this.swordRenderEntity = null;
      }
   }

   public void setSword(ItemStack sword) {
      preparedRenderSword = null;
      this.sword = sword;
      ++this.renderMeshVersion;
   }

   public void dropSword() {
      if (this.sword != null) {
         GraveInventory var10000 = this.inventory;
         GraveInventory.dropItem(this.sword, this.worldObj, this.xCoord, this.yCoord, this.zCoord);
      }

   }

   public boolean isSwordGrave() {
      return this.sword != null;
   }

   public ItemStack getFlower() {
      return this.flower;
   }

   public void setFlower(ItemStack flower) {
      this.flower = flower;
      ++this.renderMeshVersion;
   }

   public void dropFlower() {
      if (this.flower != null) {
         GraveInventory var10000 = this.inventory;
         GraveInventory.dropItem(this.flower, this.worldObj, this.xCoord, this.yCoord, this.zCoord);
      }

   }

   public boolean hasFlower() {
      return this.flower != null;
   }

   public EnumGraves getGraveType() {
      return EnumGraves.getByID(this.graveType);
   }

   public boolean isPlayerPlaced() {
      return this.playerPlaced;
   }

   public void setPlayerPlaced(boolean playerPlaced) {
      this.playerPlaced = playerPlaced;
      if (GraveStoneConfig.optimizeGraveSpawning) {
         if (playerPlaced) gravestone.core.event.GraveSpawnScheduler.untrack(this);
         else gravestone.core.event.GraveSpawnScheduler.track(this);
      }
      this.markDirty();
   }

   public boolean isFerretStatue() {
      return this.ferretStatue;
   }

   public void setFerretStatue(boolean ferretStatue) {
      this.ferretStatue = ferretStatue;
      ++this.renderMeshVersion;
      this.markDirty();
   }

   public boolean shouldPreserveDirtBelow() {
      return this.preserveDirtBelow;
   }

   public void setPreserveDirtBelow(boolean preserveDirtBelow) {
      this.preserveDirtBelow = preserveDirtBelow;
      this.markDirty();
   }

   public boolean hasSpawnedMobThisNight() {
      return this.worldObj != null && this.lastMobSpawnNight == this.worldObj.getWorldTime() / 24000L;
   }

   public void markMobSpawnedThisNight() {
      this.lastMobSpawnNight = this.worldObj.getWorldTime() / 24000L;
      this.markDirty();
   }

   public boolean isEmpty() {
      return this.inventory.isEmpty();
   }

   private void convertSword(NBTTagCompound nbtTag) {
      GSLogger.logInfo("Start converting sword gravestone!");

      try {
         byte swordType = nbtTag.getByte("SwordType");
         if (swordType == 0) {
            swordType = (byte)(this.graveType - 4);
         }

         Item sword;
         switch(swordType) {
         case 2:
            sword = Items.stone_sword;
            break;
         case 3:
            sword = Items.iron_sword;
            break;
         case 4:
            sword = Items.golden_sword;
            break;
         case 5:
            sword = Items.diamond_sword;
            break;
         default:
            sword = Items.wooden_sword;
         }

         GSLogger.logInfo("Sword type - " + nbtTag.getByte("SwordType") + ". Will be converted to " + sword.getUnlocalizedName());
         int damage = 0;
         if (nbtTag.hasKey("SwordDamage")) {
            damage = nbtTag.getInteger("SwordDamage");
            GSLogger.logInfo("Sword damage - " + damage);
         }

         ItemStack stack = new ItemStack(sword, 1, damage);
         if (nbtTag.hasKey("SwordName")) {
            stack.setStackDisplayName(nbtTag.getString("SwordName"));
            GSLogger.logInfo("Sword name - " + nbtTag.getString("SwordName"));
         }

         if (nbtTag.hasKey("SwordNBT")) {
            stack.setTagCompound(nbtTag.getCompoundTag("SwordNBT"));
         }

         this.sword = stack;
      } catch (Exception var6) {
         GSLogger.logError("Something went wrong!!!");
         var6.printStackTrace();
      }

      GSLogger.logInfo("Gravestone converting complete!");
   }

   public void setGraveContent(Random random, boolean isPetGrave, boolean allLoot) {
      super.setGraveContent(random, isPetGrave, allLoot);
      this.setRandomFlower(random);
   }

   public void setRandomFlower(Random random) {
      if (random.nextInt(4) == 0) {
         java.util.List<ItemStack> flowers = GraveStoneHelper.getRegisteredGraveFlowers();
         if (flowers.isEmpty()) {
            return;
         }
         ItemStack flower = flowers.get(random.nextInt(flowers.size())).copy();
         if (GraveStoneHelper.canFlowerBePlaced(this.worldObj, this.xCoord, this.yCoord, this.zCoord, flower, this)) {
            this.setFlower(flower);
         }
      }

   }
}
