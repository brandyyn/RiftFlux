package terraWorld.terraArts.Network.Proxy;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.registry.VillagerRegistry;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import terraWorld.terraArts.Client.GUI.GuiCombinery;
import terraWorld.terraArts.Common.Entity.EntityFallingStar;
import terraWorld.terraArts.Common.Inventory.ContainerCombinery;
import terraWorld.terraArts.Common.Registry.BlockRegistry;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;
import terraWorld.terraArts.Common.Tile.TileEntityTACombiner;
import terraWorld.terraArts.Utils.TAClientTickHandler;
import terraWorld.terraArts.Utils.TAUtils;

public class ClientProxy extends CommonProxy {
    private static boolean initialized;

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id != com.voidsrift.riftflux.terraarts.TerraArtsContent.BLOCK_GUI_ID) return null;
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityTAChest) return new GuiChest(player.inventory, (TileEntityTAChest) tile);
        if (tile instanceof TileEntityTACombiner) return new GuiCombinery(new ContainerCombinery(player.inventory, tile), tile);
        return null;
    }

    public static void spawnFlightFeedback(EntityPlayer player) {
        double feetY = feetY(player);
        if (TAUtils.usesRocketFlight(player)) {
            boolean soft = TAUtils.usesSoftRocketFlight(player);
            if (ModConfig.terraArtsRocketParticles && (player.ticksExisted & 1) == 0) {
                player.worldObj.spawnParticle(soft ? "reddust" : "flame",
                        player.posX, feetY + 0.05D, player.posZ,
                        0.0D, soft ? 0.8D : -0.05D, soft ? 1.0D : 0.0D);
            }
            if (player.ticksExisted % 6 == 0) {
                player.worldObj.playSound(player.posX, feetY, player.posZ,
                        soft ? "dig.snow" : "game.tnt.primed", 0.25F,
                        soft ? 0.6F : 1.35F + player.worldObj.rand.nextFloat() * 0.25F, false);
            }
        } else if (TAUtils.usesWings(player) && player.worldObj.rand.nextFloat() < 0.2F) {
            player.worldObj.playSound(player.posX, feetY, player.posZ,
                    "dig.snow", 0.35F, 0.5F, false);
        }
    }

    public static void spawnHermesFeedback(EntityPlayer player) {
        if (!TAUtils.isHermesCharged(player)) return;
        double feetY = feetY(player);
        player.worldObj.spawnParticle("reddust", player.posX, feetY + 0.05D, player.posZ,
                0.0D, 1.0D, 1.0D);
        if (player.ticksExisted % 4 == 0) {
            player.worldObj.playSound(player.posX, feetY, player.posZ,
                    "dig.cloth", 0.35F, 2.0F, false);
        }
    }

    public static void spawnDoubleJumpFeedback(EntityPlayer player, int style) {
        if (style == 0) return;
        double feetY = feetY(player);
        for (int i = 0; i < 8; i++) {
            if (style == 1) {
                player.worldObj.spawnParticle("reddust",
                        player.posX + TAUtils.randomSigned(player.worldObj.rand) * 0.1D,
                        feetY + 0.05D + player.worldObj.rand.nextDouble() * 0.5D,
                        player.posZ + TAUtils.randomSigned(player.worldObj.rand) * 0.1D,
                        1.0D, 1.0D, 0.0D);
            } else if (style == 2) {
                player.worldObj.spawnParticle("spell", player.posX,
                        feetY + 0.05D + player.worldObj.rand.nextDouble() * 0.5D, player.posZ,
                        TAUtils.randomSigned(player.worldObj.rand) * 0.05D, 0.0D,
                        TAUtils.randomSigned(player.worldObj.rand) * 0.05D);
            } else {
                player.worldObj.spawnParticle("instantSpell", player.posX, feetY + 0.05D, player.posZ,
                        TAUtils.randomSigned(player.worldObj.rand), 0.0D,
                        TAUtils.randomSigned(player.worldObj.rand));
            }
        }
        player.worldObj.playSound(player.posX, feetY, player.posZ,
                "dig.cloth", 0.7F, 1.0F + player.worldObj.rand.nextFloat(), false);
    }

    /** All foot-mounted TerraArts feedback uses the live collision-box base. */
    private static double feetY(EntityPlayer player) {
        return player.boundingBox == null ? player.posY : player.boundingBox.minY;
    }

    public static final class TerraArtsClient {
        private TerraArtsClient() { }

        public static void init() {
            if (initialized || !ModConfig.enableTerraArtsModule) return;
            initialized = true;
            FMLCommonHandler.instance().bus().register(new TAClientTickHandler());
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new terraWorld.terraArts.Client.LavaProtectionHud());
            RenderingRegistry.registerEntityRenderingHandler(EntityFallingStar.class, new RenderSnowball(Items.nether_star));
            VillagerRegistry.instance().registerVillagerSkin(
                    com.voidsrift.riftflux.terraarts.TerraArtsGoblinTinkererContent.PROFESSION_ID,
                    new net.minecraft.util.ResourceLocation("terraarts", "textures/entity/YE3TE2y.png")
            );
            terraWorld.terraArts.Client.Render.TerraArtsRenderBootstrap.init(BlockRegistry.chests);
        }
    }

}
