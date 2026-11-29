package net.nmccoy.legendgear.legacy;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.nmccoy.legendgear.entity.EntitySpellEffect;

public class CommonProxy {
    public static final String XP_PNG = "legendgear:textures/xporb.png";
    public static final String STAR_PNG = "legendgear:textures/star.png";
    public static final String BEAM_PNG = "legendgear:textures/beam.png";
    public static final String CHAOS_PNG = "legendgear:textures/chaosrainbow2.png";
    public static final String RED_HEADBAND_PNG = "legendgear:textures/models/armor/red_headband.png";
    public static final String BLUE_HEADBAND_PNG = "legendgear:textures/models/armor/blue_headband.png";
    public static final String GREEN_HEADBAND_PNG = "legendgear:textures/models/armor/green_headband.png";
    public static final String WINDBOOTS_PNG = "legendgear:textures/models/armor/windboots.png";
    public static final String BLOCK_PNG = "legendgear:textures/blocks/blocks.png";
    public static final String ITEMS_PNG = "legendgear:textures/items/items.png";
    public static int renderPass;
    public static int jarRenderID;
    public static int pedestalRenderID;
    public static int starstoneRenderID;

    public void registerRenderers() {
    }

    public void registerSounds() {
    }

    public void addRuneParticle(World world, double x, double y, double z, double vx, double vy, double vz, float scale) {
    }

    public void addScrambleParticle(World world, double x, double y, double z, double vx, double vy, double vz, float scale) {
    }

    public void addFlareParticle(World world, double x, double y, double z, double vx, double vy, double vz, float scale) {
    }

    public void addSparkleParticle(World world, double x, double y, double z, double vx, double vy, double vz, float scale, int rgb) {
    }

    public void addSparkleParticle(World world, double x, double y, double z, double vx, double vy, double vz, float scale) {
    }

    public void decorateSpell(EntitySpellEffect spell) {
    }

    public EntityPlayer getClientPlayer() {
        return null;
    }

    public boolean isClientJumpPressed(EntityPlayer player) {
        return false;
    }
}
