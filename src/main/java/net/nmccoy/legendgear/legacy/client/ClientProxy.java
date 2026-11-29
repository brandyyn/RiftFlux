package net.nmccoy.legendgear.legacy.client;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.nmccoy.legendgear.legacy.CommonProxy;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.blocks.TileEntityPedestal;
import net.nmccoy.legendgear.legacy.blocks.TileEntitySkybeam;
import net.nmccoy.legendgear.legacy.entities.EntityArrowStorm;
import net.nmccoy.legendgear.legacy.entities.EntityBomb;
import net.nmccoy.legendgear.legacy.entities.EntityBombBlast;
import net.nmccoy.legendgear.legacy.entities.EntityEarthMedallion;
import net.nmccoy.legendgear.legacy.entities.EntityEnderBomb;
import net.nmccoy.legendgear.legacy.entities.EntityEnderMedallion;
import net.nmccoy.legendgear.legacy.entities.EntityFireMedallion;
import net.nmccoy.legendgear.legacy.entities.EntityFireblast;
import net.nmccoy.legendgear.legacy.entities.EntityGrindStar;
import net.nmccoy.legendgear.legacy.entities.EntityQuake;
import net.nmccoy.legendgear.legacy.entities.EntityShotHook;
import net.nmccoy.legendgear.legacy.entities.EntityWhirlwind;
import net.nmccoy.legendgear.legacy.entities.EntityWindMedallion;
import net.nmccoy.legendgear.legacy.render.EntityFireSwirlFX;
import net.nmccoy.legendgear.legacy.render.EntityMagicRuneFX;
import net.nmccoy.legendgear.legacy.render.EntityMagicScrambleFX;
import net.nmccoy.legendgear.legacy.render.EntitySparkleFX;
import net.nmccoy.legendgear.legacy.render.BombBagItemRenderer;
import net.nmccoy.legendgear.legacy.render.QuiverItemRenderer;
import net.nmccoy.legendgear.legacy.render.RenderBomb;
import net.nmccoy.legendgear.legacy.render.RenderEnderBomb;
import net.nmccoy.legendgear.legacy.render.RenderGrindStar;
import net.nmccoy.legendgear.legacy.render.RenderHookshot;
import net.nmccoy.legendgear.legacy.render.RenderJar;
import net.nmccoy.legendgear.legacy.render.RenderNothing;
import net.nmccoy.legendgear.legacy.render.RenderSwordPedestal;
import net.nmccoy.legendgear.legacy.render.TileEntityPedestalRender;
import net.nmccoy.legendgear.legacy.render.TileEntitySkybeamRender;

public final class ClientProxy extends CommonProxy {
    @Override
    public void registerRenderers() {
        RenderingRegistry.registerEntityRenderingHandler(EntityEarthMedallion.class, (Render) new RenderSnowball(LegendGear.earthMedallion));
        RenderingRegistry.registerEntityRenderingHandler(EntityQuake.class, (Render) new RenderNothing());
        RenderingRegistry.registerEntityRenderingHandler(EntityWindMedallion.class, (Render) new RenderSnowball(LegendGear.windMedallion));
        RenderingRegistry.registerEntityRenderingHandler(EntityArrowStorm.class, (Render) new RenderNothing());
        RenderingRegistry.registerEntityRenderingHandler(EntityFireblast.class, (Render) new RenderNothing());
        RenderingRegistry.registerEntityRenderingHandler(EntityFireMedallion.class, (Render) new RenderSnowball(LegendGear.fireMedallion));
        RenderingRegistry.registerEntityRenderingHandler(EntityBomb.class, (Render) new RenderBomb());
        RenderingRegistry.registerEntityRenderingHandler(EntityBombBlast.class, (Render) new RenderNothing());
        RenderingRegistry.registerEntityRenderingHandler(EntityWhirlwind.class, (Render) new RenderNothing());
        RenderingRegistry.registerEntityRenderingHandler(EntityShotHook.class, (Render) new RenderHookshot());
        RenderingRegistry.registerEntityRenderingHandler(EntityGrindStar.class, (Render) new RenderGrindStar());
        RenderingRegistry.registerEntityRenderingHandler(EntityEnderMedallion.class, (Render) new RenderSnowball(LegendGear.enderMedallion));
        RenderingRegistry.registerEntityRenderingHandler(EntityEnderBomb.class, (Render) new RenderEnderBomb());
        MinecraftForgeClient.registerItemRenderer(LegendGear.bombBag, new BombBagItemRenderer());
        MinecraftForgeClient.registerItemRenderer(LegendGear.quiver, new QuiverItemRenderer());

        jarRenderID = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler((ISimpleBlockRenderingHandler) new RenderJar());
        pedestalRenderID = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler((ISimpleBlockRenderingHandler) new RenderSwordPedestal());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPedestal.class, (TileEntitySpecialRenderer) new TileEntityPedestalRender());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySkybeam.class, (TileEntitySpecialRenderer) new TileEntitySkybeamRender());
    }

    @Override
    public void addRuneParticle(World world, double x, double y, double z, double vx, double vy, double vz, float scale) {
        if (world.isRemote) {
            EntityMagicRuneFX particle = new EntityMagicRuneFX(world, x, y, z, vx, vy, vz, scale);
            FMLClientHandler.instance().getClient().effectRenderer.addEffect((EntityFX) particle);
        }
    }

    @Override
    public void addScrambleParticle(World world, double x, double y, double z, double vx, double vy, double vz, float scale) {
        if (world.isRemote) {
            EntityMagicScrambleFX particle = new EntityMagicScrambleFX(world, x, y, z, vx, vy, vz, scale);
            FMLClientHandler.instance().getClient().effectRenderer.addEffect((EntityFX) particle);
        }
    }

    @Override
    public void addFlareParticle(World world, double x, double y, double z, double vx, double vy, double vz, float scale) {
        if (world.isRemote) {
            EntityFireSwirlFX particle = new EntityFireSwirlFX(world, x, y, z, vx, vy, vz, scale);
            FMLClientHandler.instance().getClient().effectRenderer.addEffect((EntityFX) particle);
        }
    }

    @Override
    public void addSparkleParticle(World world, double x, double y, double z, double vx, double vy, double vz, float scale, int rgb) {
        if (world.isRemote) {
            EntitySparkleFX particle = new EntitySparkleFX(world, x, y, z, vx, vy, vz, scale);
            particle.setTint(rgb);
            FMLClientHandler.instance().getClient().effectRenderer.addEffect((EntityFX) particle);
        }
    }

    @Override
    public void addSparkleParticle(World world, double x, double y, double z, double vx, double vy, double vz, float scale) {
        if (world.isRemote) {
            EntitySparkleFX particle = new EntitySparkleFX(world, x, y, z, vx, vy, vz, scale);
            FMLClientHandler.instance().getClient().effectRenderer.addEffect((EntityFX) particle);
        }
    }

    @Override
    public void decorateSpell(net.nmccoy.legendgear.entity.EntitySpellEffect spell) {
        if (spell.worldObj.isRemote) {
            spell.worldObj.spawnEntityInWorld((Entity) new net.nmccoy.legendgear.entity.SpellDecorator(spell));
        }
    }

    @Override
    public EntityPlayer getClientPlayer() {
        return FMLClientHandler.instance().getClientPlayerEntity();
    }

    @Override
    public boolean isClientJumpPressed(EntityPlayer player) {
        EntityPlayer clientPlayer = this.getClientPlayer();
        if (clientPlayer == null || clientPlayer != player || !(clientPlayer instanceof EntityClientPlayerMP)) {
            return false;
        }

        EntityClientPlayerMP clientPlayerMP = (EntityClientPlayerMP) clientPlayer;
        return clientPlayerMP.movementInput != null && clientPlayerMP.movementInput.jump;
    }
}
