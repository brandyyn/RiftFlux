package gravestone.renderer.item;

import com.voidsrift.riftflux.client.pets.PetPreviewRenderHelper;
import com.voidsrift.riftflux.pets.GhostPetState;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import gravestone.core.GSItem;
import gravestone.item.corpse.CorpseHelper;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class ItemGSCorpseRenderer implements IItemRenderer {
   private static final Map<NBTTagCompound, CorpsePreview> PREVIEWS =
         new WeakHashMap<NBTTagCompound, CorpsePreview>();

   @SubscribeEvent
   public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
      PREVIEWS.clear();
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return item != null && item.getItem() == GSItem.corpse;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return true;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      Minecraft minecraft = Minecraft.getMinecraft();
      if (minecraft.theWorld == null) {
         return;
      }

      NBTTagCompound corpseData = item.getTagCompound();
      CorpsePreview preview = PREVIEWS.get(corpseData);
      if (preview == null || preview.world != minecraft.theWorld) {
         preview = createPreview(item, minecraft.theWorld);
         PREVIEWS.put(corpseData, preview);
      }
      if (preview.entity == null || RenderManager.instance.getEntityRenderObject(preview.entity) == null) {
         return;
      }

      EntityLivingBase entity = preview.entity;
      if (minecraft.thePlayer != null) {
         entity.setPosition(minecraft.thePlayer.posX, minecraft.thePlayer.posY, minecraft.thePlayer.posZ);
      }

      float scale = PetPreviewRenderHelper.getNormalizedWorldScale(entity);
      GL11.glPushMatrix();
      GL11.glScalef(scale, scale, scale);
      GL11.glTranslatef(0.0F, -entity.height * 0.5F, 0.0F);
      RenderManager.instance.renderEntityWithPosYaw(entity, 0.0D, 0.0D, 0.0D, 0.0F, 0.0F);
      GL11.glPopMatrix();
   }

   private static CorpsePreview createPreview(ItemStack corpse, World world) {
      if (!corpse.hasTagCompound()) {
         EntityWolf wolf = new EntityWolf(world);
         wolf.getEntityData().setBoolean(GhostPetState.ENTITY_DATA_TAG, true);
         return preparePreview(world, wolf);
      }

      NBTTagCompound saved = CorpseHelper.getSavedEntityData(corpse);
      Entity entity = saved == null
            ? null
            : EntityList.createEntityFromNBT((NBTTagCompound)saved.copy(), world);
      if (!(entity instanceof EntityLivingBase)) {
         return new CorpsePreview(world, null);
      }

      return preparePreview(world, (EntityLivingBase)entity);
   }

   private static CorpsePreview preparePreview(World world, EntityLivingBase living) {
      living.isDead = false;
      living.deathTime = 0;
      living.hurtTime = 0;
      living.fallDistance = 0.0F;
      living.setHealth(living.getMaxHealth());
      return new CorpsePreview(world, living);
   }

   private static final class CorpsePreview {
      private final World world;
      private final EntityLivingBase entity;

      private CorpsePreview(World world, EntityLivingBase entity) {
         this.world = world;
         this.entity = entity;
      }
   }
}
