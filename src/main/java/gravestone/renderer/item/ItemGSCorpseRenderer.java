package gravestone.renderer.item;

import com.voidsrift.riftflux.client.pets.GhostPetRenderer;
import com.voidsrift.riftflux.client.pets.PetPreviewRenderHelper;
import com.voidsrift.riftflux.pets.GhostPetState;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import gravestone.core.GSItem;
import gravestone.item.corpse.CorpseHelper;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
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
import org.lwjgl.opengl.GL13;

public class ItemGSCorpseRenderer implements IItemRenderer {
   private static final Map<NBTTagCompound, CorpsePreview> PREVIEWS =
         new WeakHashMap<NBTTagCompound, CorpsePreview>();

   @SubscribeEvent
   public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
      PREVIEWS.clear();
   }

   @SubscribeEvent
   public void onWorldUnload(net.minecraftforge.event.world.WorldEvent.Unload event) {
      // A corpse stack can survive dimension changes, keeping its weak NBT key
      // alive. Release the preview entities and their old world immediately.
      if (event.world.isRemote) PREVIEWS.clear();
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
      setPreviewRotation(entity, type == ItemRenderType.EQUIPPED_FIRST_PERSON ? 180.0F : 0.0F);

      float scale = PetPreviewRenderHelper.getNormalizedWorldScale(entity);
      int previousActiveTexture = gravestone.renderer.GraveRenderState.integer(GL13.GL_ACTIVE_TEXTURE);
      int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
      int previousTexture = gravestone.renderer.GraveRenderState.integer(GL11.GL_TEXTURE_BINDING_2D);
      int previousMatrixMode = gravestone.renderer.GraveRenderState.integer(GL11.GL_MATRIX_MODE);
      float previousBrightnessX = OpenGlHelper.lastBrightnessX;
      float previousBrightnessY = OpenGlHelper.lastBrightnessY;
      GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
      int previousDefaultTexture = gravestone.renderer.GraveRenderState.integer(GL11.GL_TEXTURE_BINDING_2D);
      GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
      GL11.glMatrixMode(GL11.GL_MODELVIEW);
      GL11.glPushMatrix();
      GhostPetRenderer.beginDepthWritingPreview();
      try {
         GL11.glEnable(GL11.GL_DEPTH_TEST);
         GL11.glDepthFunc(GL11.GL_LEQUAL);
         GL11.glDepthMask(true);
         if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
            GL11.glTranslatef(0.0F, 0.75F, 0.0F);
         }
         GL11.glScalef(scale, scale, scale);
         GL11.glTranslatef(0.0F, -entity.height * 0.5F, 0.0F);
         PetPreviewRenderHelper.PreviewState previewState = PetPreviewRenderHelper.beginRender(entity);
         try {
            RenderManager.instance.renderEntityWithPosYaw(entity, 0.0D, 0.0D, 0.0D, 0.0F, 0.0F);
         } finally {
            previewState.restore();
         }
      } finally {
         GhostPetRenderer.endDepthWritingPreview();
         OpenGlHelper.setLightmapTextureCoords(
               OpenGlHelper.lightmapTexUnit, previousBrightnessX, previousBrightnessY);
         GL11.glMatrixMode(GL11.GL_MODELVIEW);
         GL11.glPopMatrix();
         GL11.glPopAttrib();
         GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
         GlTextureStateCompat.restore(previousDefaultTexture);
         GlTextureStateCompat.activate(previousActiveTexture);
         GlTextureStateCompat.restore(previousTexture);
         GlTextureStateCompat.activateClient(previousClientActiveTexture);
         GL11.glMatrixMode(previousMatrixMode);
      }
   }

   private static void setPreviewRotation(EntityLivingBase entity, float yaw) {
      entity.prevRenderYawOffset = yaw;
      entity.renderYawOffset = yaw;
      entity.prevRotationYawHead = yaw;
      entity.rotationYawHead = yaw;
      entity.prevRotationYaw = yaw;
      entity.rotationYaw = yaw;
      entity.prevRotationPitch = 0.0F;
      entity.rotationPitch = 0.0F;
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
