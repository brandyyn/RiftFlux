package gravestone.renderer.tileentity;

import com.google.common.collect.ImmutableMap;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gravestone.block.enums.EnumMemorials;
import gravestone.block.GraveStoneMaterialHelper;
import gravestone.models.block.ModelMemorial;
import gravestone.models.block.memorials.ModelAngelStatueMemorial;
import gravestone.models.block.memorials.ModelBurningStake;
import gravestone.models.block.memorials.ModelCatStatueMemorial;
import gravestone.models.block.memorials.ModelCreeperStatueMemorial;
import gravestone.models.block.memorials.ModelDogStatueMemorial;
import gravestone.models.block.memorials.ModelGibbet;
import gravestone.models.block.memorials.ModelMemorialCross;
import gravestone.models.block.memorials.ModelMemorialObelisk;
import gravestone.models.block.memorials.ModelSteveStatueMemorial;
import gravestone.models.block.memorials.ModelStocks;
import gravestone.models.block.memorials.ModelVillagerMemorial;
import gravestone.tileentity.TileEntityGSMemorial;
import gravestone.core.Resources;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import java.util.Map;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@SideOnly(Side.CLIENT)
public class TileEntityGSMemorialRenderer extends TileEntityGSRenderer {
   public static ModelMemorial cross = new ModelMemorialCross();
   public static ModelMemorial obelisk = new ModelMemorialObelisk();
   public static ModelMemorial steveStatue = new ModelSteveStatueMemorial();
   public static ModelMemorial villagerStatue = new ModelVillagerMemorial();
   public static ModelMemorial angelStatue = new ModelAngelStatueMemorial();
   public static ModelMemorial dogStatue = new ModelDogStatueMemorial();
   public static ModelMemorial catStatue = new ModelCatStatueMemorial();
   public static ModelMemorial creeperStatue = new ModelCreeperStatueMemorial();
   public static ModelMemorial gibbet = new ModelGibbet();
   public static ModelMemorial stocks = new ModelStocks();
   public static ModelMemorial burningStake = new ModelBurningStake();
   private final Map<EnumMemorials, ModelMemorial> MODELS_MAP = ImmutableMap.<EnumMemorials, ModelMemorial>builder().put(EnumMemorials.STONE_CROSS, cross).put(EnumMemorials.QUARTZ_OBELISK, obelisk).put(EnumMemorials.STONE_STEVE_STATUE, steveStatue).put(EnumMemorials.STONE_VILLAGER_STATUE, villagerStatue).put(EnumMemorials.STONE_ANGEL_STATUE, angelStatue).put(EnumMemorials.STONE_DOG_STATUE, dogStatue).put(EnumMemorials.STONE_CAT_STATUE, catStatue).put(EnumMemorials.STONE_CREEPER_STATUE, creeperStatue).put(EnumMemorials.WOODEN_CROSS, cross).put(EnumMemorials.SANDSTONE_CROSS, cross).put(EnumMemorials.MOSSY_CROSS, cross).put(EnumMemorials.IRON_CROSS, cross).put(EnumMemorials.GOLDEN_CROSS, cross).put(EnumMemorials.DIAMOND_CROSS, cross).put(EnumMemorials.EMERALD_CROSS, cross).put(EnumMemorials.LAPIS_CROSS, cross).put(EnumMemorials.REDSTONE_CROSS, cross).put(EnumMemorials.OBSIDIAN_CROSS, cross).put(EnumMemorials.QUARTZ_CROSS, cross).put(EnumMemorials.ICE_CROSS, cross).put(EnumMemorials.WOODEN_OBELISK, obelisk).put(EnumMemorials.SANDSTONE_OBELISK, obelisk).put(EnumMemorials.STONE_OBELISK, obelisk).put(EnumMemorials.MOSSY_OBELISK, obelisk).put(EnumMemorials.IRON_OBELISK, obelisk).put(EnumMemorials.GOLDEN_OBELISK, obelisk).put(EnumMemorials.DIAMOND_OBELISK, obelisk).put(EnumMemorials.EMERALD_OBELISK, obelisk).put(EnumMemorials.LAPIS_OBELISK, obelisk).put(EnumMemorials.REDSTONE_OBELISK, obelisk).put(EnumMemorials.OBSIDIAN_OBELISK, obelisk).put(EnumMemorials.ICE_OBELISK, obelisk).put(EnumMemorials.WOODEN_STEVE_STATUE, steveStatue).put(EnumMemorials.SANDSTONE_STEVE_STATUE, steveStatue).put(EnumMemorials.MOSSY_STEVE_STATUE, steveStatue).put(EnumMemorials.IRON_STEVE_STATUE, steveStatue).put(EnumMemorials.GOLDEN_STEVE_STATUE, steveStatue).put(EnumMemorials.DIAMOND_STEVE_STATUE, steveStatue).put(EnumMemorials.EMERALD_STEVE_STATUE, steveStatue).put(EnumMemorials.LAPIS_STEVE_STATUE, steveStatue).put(EnumMemorials.REDSTONE_STEVE_STATUE, steveStatue).put(EnumMemorials.OBSIDIAN_STEVE_STATUE, steveStatue).put(EnumMemorials.QUARTZ_STEVE_STATUE, steveStatue).put(EnumMemorials.ICE_STEVE_STATUE, steveStatue).put(EnumMemorials.WOODEN_VILLAGER_STATUE, villagerStatue).put(EnumMemorials.SANDSTONE_VILLAGER_STATUE, villagerStatue).put(EnumMemorials.MOSSY_VILLAGER_STATUE, villagerStatue).put(EnumMemorials.IRON_VILLAGER_STATUE, villagerStatue).put(EnumMemorials.GOLDEN_VILLAGER_STATUE, villagerStatue).put(EnumMemorials.DIAMOND_VILLAGER_STATUE, villagerStatue).put(EnumMemorials.EMERALD_VILLAGER_STATUE, villagerStatue).put(EnumMemorials.LAPIS_VILLAGER_STATUE, villagerStatue).put(EnumMemorials.REDSTONE_VILLAGER_STATUE, villagerStatue).put(EnumMemorials.OBSIDIAN_VILLAGER_STATUE, villagerStatue).put(EnumMemorials.QUARTZ_VILLAGER_STATUE, villagerStatue).put(EnumMemorials.ICE_VILLAGER_STATUE, villagerStatue).put(EnumMemorials.WOODEN_ANGEL_STATUE, angelStatue).put(EnumMemorials.SANDSTONE_ANGEL_STATUE, angelStatue).put(EnumMemorials.MOSSY_ANGEL_STATUE, angelStatue).put(EnumMemorials.IRON_ANGEL_STATUE, angelStatue).put(EnumMemorials.GOLDEN_ANGEL_STATUE, angelStatue).put(EnumMemorials.DIAMOND_ANGEL_STATUE, angelStatue).put(EnumMemorials.EMERALD_ANGEL_STATUE, angelStatue).put(EnumMemorials.LAPIS_ANGEL_STATUE, angelStatue).put(EnumMemorials.REDSTONE_ANGEL_STATUE, angelStatue).put(EnumMemorials.OBSIDIAN_ANGEL_STATUE, angelStatue).put(EnumMemorials.QUARTZ_ANGEL_STATUE, angelStatue).put(EnumMemorials.ICE_ANGEL_STATUE, angelStatue).put(EnumMemorials.WOODEN_DOG_STATUE, dogStatue).put(EnumMemorials.SANDSTONE_DOG_STATUE, dogStatue).put(EnumMemorials.MOSSY_DOG_STATUE, dogStatue).put(EnumMemorials.IRON_DOG_STATUE, dogStatue).put(EnumMemorials.GOLDEN_DOG_STATUE, dogStatue).put(EnumMemorials.DIAMOND_DOG_STATUE, dogStatue).put(EnumMemorials.EMERALD_DOG_STATUE, dogStatue).put(EnumMemorials.LAPIS_DOG_STATUE, dogStatue).put(EnumMemorials.REDSTONE_DOG_STATUE, dogStatue).put(EnumMemorials.OBSIDIAN_DOG_STATUE, dogStatue).put(EnumMemorials.QUARTZ_DOG_STATUE, dogStatue).put(EnumMemorials.ICE_DOG_STATUE, dogStatue).put(EnumMemorials.WOODEN_CAT_STATUE, catStatue).put(EnumMemorials.SANDSTONE_CAT_STATUE, catStatue).put(EnumMemorials.MOSSY_CAT_STATUE, catStatue).put(EnumMemorials.IRON_CAT_STATUE, catStatue).put(EnumMemorials.GOLDEN_CAT_STATUE, catStatue).put(EnumMemorials.DIAMOND_CAT_STATUE, catStatue).put(EnumMemorials.EMERALD_CAT_STATUE, catStatue).put(EnumMemorials.LAPIS_CAT_STATUE, catStatue).put(EnumMemorials.REDSTONE_CAT_STATUE, catStatue).put(EnumMemorials.OBSIDIAN_CAT_STATUE, catStatue).put(EnumMemorials.QUARTZ_CAT_STATUE, catStatue).put(EnumMemorials.ICE_CAT_STATUE, catStatue).put(EnumMemorials.WOODEN_CREEPER_STATUE, creeperStatue).put(EnumMemorials.SANDSTONE_CREEPER_STATUE, creeperStatue).put(EnumMemorials.MOSSY_CREEPER_STATUE, creeperStatue).put(EnumMemorials.IRON_CREEPER_STATUE, creeperStatue).put(EnumMemorials.GOLDEN_CREEPER_STATUE, creeperStatue).put(EnumMemorials.DIAMOND_CREEPER_STATUE, creeperStatue).put(EnumMemorials.EMERALD_CREEPER_STATUE, creeperStatue).put(EnumMemorials.LAPIS_CREEPER_STATUE, creeperStatue).put(EnumMemorials.REDSTONE_CREEPER_STATUE, creeperStatue).put(EnumMemorials.OBSIDIAN_CREEPER_STATUE, creeperStatue).put(EnumMemorials.QUARTZ_CREEPER_STATUE, creeperStatue).put(EnumMemorials.ICE_CREEPER_STATUE, creeperStatue).put(EnumMemorials.GIBBET, gibbet).put(EnumMemorials.STOCKS, stocks).put(EnumMemorials.BURNING_STAKE, burningStake).build();
   public static TileEntityGSMemorialRenderer instance;
   private static boolean materialTextureActive;

   public TileEntityGSMemorialRenderer() {
      instance = this;
   }

   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float f) {
      TileEntityGSMemorial tileEntity = (TileEntityGSMemorial)te;
      EnumMemorials memorialType = tileEntity.getMemorialType();
      int meta;
      if (tileEntity.getWorldObj() != null) {
         meta = tileEntity.getBlockMetadata();
      } else {
         meta = 0;
      }

      ModelMemorial model = this.MODELS_MAP.get(memorialType);
      ItemStack material = GraveStoneMaterialHelper.getMaterial(tileEntity);
      boolean builtInMaterial = GraveStoneMaterialHelper.isBuiltInMemorialMaterial(memorialType, material);
      ResourceLocation shapeTexture = memorialType.getTexture();
      boolean shapeTextureAvailable = GraveStoneMaterialTexture.isTextureAvailable(shapeTexture);
      IIcon materialIcon = material != null && supportsMaterialTexture(memorialType)
            && (!builtInMaterial || !shapeTextureAvailable) ? getMaterialIcon(tileEntity) : null;
         ResourceLocation materialTexture = materialIcon == null || builtInMaterial && shapeTextureAvailable
              ? null : GraveStoneMaterialTexture.getTexture(materialIcon,
                      getMaterialTextureWidth(model),
                      getMaterialTextureHeight(model));
      int previousActiveTexture = gravestone.renderer.GraveRenderState.integer(GL13.GL_ACTIVE_TEXTURE);
      int previousActiveTextureBinding = gravestone.renderer.GraveRenderState.integer(GL11.GL_TEXTURE_BINDING_2D);
      int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
      int previousMatrixMode = gravestone.renderer.GraveRenderState.integer(GL11.GL_MATRIX_MODE);
      GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
      int previousDefaultTexture = gravestone.renderer.GraveRenderState.integer(GL11.GL_TEXTURE_BINDING_2D);
      GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
      GL11.glMatrixMode(GL11.GL_MODELVIEW);
      GL11.glPushMatrix();
      try {
         if (materialTexture == null) {
            // Older Gravestone releases reference obelisk textures that were
            // never shipped.  Keep the model renderable until a material sprite
            // is available instead of binding a guaranteed missing resource.
            this.bindTextureByName(shapeTextureAvailable ? shapeTexture : Resources.MEMORIAL_QUARTZ_OBELISK);
         } else {
            this.bindTextureByName(materialTexture);
         }

         if (tileEntity.getWorldObj() != null) {
            GL11.glTranslatef((float)x + 0.5F, (float)y + 1.5F, (float)z + 0.5F);
            GL11.glScalef(1.0F, -1.0F, -1.0F);
         } else {
            switch(memorialType) {
         case WOODEN_CROSS:
         case SANDSTONE_CROSS:
         case STONE_CROSS:
         case MOSSY_CROSS:
         case IRON_CROSS:
         case GOLDEN_CROSS:
         case DIAMOND_CROSS:
         case EMERALD_CROSS:
         case LAPIS_CROSS:
         case REDSTONE_CROSS:
         case OBSIDIAN_CROSS:
         case QUARTZ_CROSS:
         case ICE_CROSS:
         case WOODEN_OBELISK:
         case SANDSTONE_OBELISK:
         case STONE_OBELISK:
         case MOSSY_OBELISK:
         case IRON_OBELISK:
         case GOLDEN_OBELISK:
         case DIAMOND_OBELISK:
         case EMERALD_OBELISK:
         case LAPIS_OBELISK:
         case REDSTONE_OBELISK:
         case OBSIDIAN_OBELISK:
         case QUARTZ_OBELISK:
         case ICE_OBELISK:
            GL11.glTranslatef((float)x + 0.5F, (float)y + 0.5F, (float)z + 0.5F);
            GL11.glScalef(0.4F, -0.4F, -0.4F);
            break;
         default:
            GL11.glTranslatef((float)x + 0.5F, (float)y + 0.8F, (float)z + 0.5F);
            GL11.glScalef(0.7F, -0.7F, -0.7F);
            }
         }

         switch(getMemorialDirection(meta)) {
      case 0:
         GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
         break;
      case 1:
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         break;
      case 2:
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         break;
      case 3:
         GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
      }

      materialTextureActive = materialTexture != null;
         model.setPedestalTexture(memorialType.getPedestalTexture());
         switch(memorialType) {
         case WOODEN_CREEPER_STATUE:
         case SANDSTONE_CREEPER_STATUE:
         case STONE_CREEPER_STATUE:
         case MOSSY_CREEPER_STATUE:
         case IRON_CREEPER_STATUE:
         case GOLDEN_CREEPER_STATUE:
         case DIAMOND_CREEPER_STATUE:
         case EMERALD_CREEPER_STATUE:
         case LAPIS_CREEPER_STATUE:
         case REDSTONE_CREEPER_STATUE:
         case OBSIDIAN_CREEPER_STATUE:
         case QUARTZ_CREEPER_STATUE:
         case ICE_CREEPER_STATUE:
            model.customRender(tileEntity.isEnchanted());
            break;
         case WOODEN_STEVE_STATUE:
         case SANDSTONE_STEVE_STATUE:
         case STONE_STEVE_STATUE:
         case MOSSY_STEVE_STATUE:
         case IRON_STEVE_STATUE:
         case GOLDEN_STEVE_STATUE:
         case DIAMOND_STEVE_STATUE:
         case EMERALD_STEVE_STATUE:
         case LAPIS_STEVE_STATUE:
         case REDSTONE_STEVE_STATUE:
         case OBSIDIAN_STEVE_STATUE:
         case QUARTZ_STEVE_STATUE:
         case ICE_STEVE_STATUE:
            model.customRender(memorialType, tileEntity.isEnchanted());
            break;
         case GIBBET:
         case STOCKS:
         case BURNING_STAKE:
            model.customRender(memorialType, tileEntity.getHangedMob(), tileEntity.getHangedVillagerProfession());
            break;
         default:
            if (tileEntity.isEnchanted()) {
               model.renderEnchanted();
            } else {
               model.renderAll();
            }
         }
      } finally {
         materialTextureActive = false;
         GL11.glPopMatrix();
         GL11.glPopAttrib();
         GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
         GlTextureStateCompat.restore(previousDefaultTexture);
         GlTextureStateCompat.activate(previousActiveTexture);
         GlTextureStateCompat.restore(previousActiveTextureBinding);
         GlTextureStateCompat.activateClient(previousClientActiveTexture);
         GL11.glMatrixMode(previousMatrixMode);
      }
   }

   public static boolean isMaterialTextureActive() {
      return materialTextureActive;
   }

   private static boolean supportsMaterialTexture(EnumMemorials type) {
      switch (type) {
      case GIBBET:
      case STOCKS:
      case BURNING_STAKE:
         return false;
      default:
         return true;
      }
   }

   private static IIcon getMaterialIcon(TileEntityGSMemorial tileEntity) {
      ItemStack material = GraveStoneMaterialHelper.getMaterial(tileEntity);
      return GraveStoneMaterialHelper.getMaterialIcon(material);
   }

   private static int getMaterialTextureWidth(ModelMemorial model) {
      // ModelMemorialCross builds its quads before calling setTextureSize(64,
      // 32), so those quads retain the model's native 256x128 UV sheet.
      // Always bake against the model base dimensions or custom material
      // pixels become four times too large on memorial crosses.
      return model.textureWidth;
   }

   private static int getMaterialTextureHeight(ModelMemorial model) {
      return model.textureHeight;
   }

   private static int getMemorialDirection(int meta) {
      switch(meta) {
      case 0:
         return 0;
      case 1:
         return 2;
      case 2:
         return 3;
      case 3:
         return 1;
      default:
         return 2;
      }
   }
}
