package com.voidsrift.riftflux.morecreeps.client;

import com.voidsrift.riftflux.morecreeps.client.particle.*;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import com.voidsrift.riftflux.morecreeps.CreepsPlayerData;
import com.voidsrift.riftflux.morecreeps.client.gui.GuiSneakySal;
import com.voidsrift.riftflux.morecreeps.client.gui.GuiTamableEntity;
import com.voidsrift.riftflux.morecreeps.client.gui.GuiTamableEntityName;
import com.voidsrift.riftflux.morecreeps.client.gui.GuiTamableEntityTraining;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import com.voidsrift.riftflux.morecreeps.entity.EntityExtinguisherSmoke;
import com.voidsrift.riftflux.morecreeps.entity.EntitySneakySal;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageSetJumping;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSound;
import net.minecraft.client.particle.EntityBreakingFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Client-only effects and screen hooks for the More Creeps port (1.12.2 {@code ClientProxy},
 * {@code ClientCreepsUtil} and the client halves of the network handlers). Common code reaches this class only
 * through {@code CreepsSide} or from client-bound packet handlers, so dedicated servers never load it.
 */
@SideOnly(Side.CLIENT)
public final class CreepsClientEffects {
    private CreepsClientEffects() {
    }

    // ------------------------------------------------------------------------------------------------
    // Jump key
    // ------------------------------------------------------------------------------------------------

    /** The local jump key; other players' keys are unknown on this client. */
    public static boolean isJumpKeyDown(EntityPlayer player) {
        Minecraft mc = Minecraft.getMinecraft();
        return player == mc.thePlayer && mc.gameSettings.keyBindJump.getIsKeyPressed();
    }

    public static boolean isSprintKeyDown(EntityPlayer player) {
        Minecraft mc = Minecraft.getMinecraft();
        return player == mc.thePlayer && mc.gameSettings.keyBindSprint.getIsKeyPressed();
    }

    /**
     * Reports jump and sprint key changes of the local player to the server (1.12.2
     * {@code MoreCreepsAndWeirdos.playerTick}); vanilla sends no sprint state while riding.
     */
    public static void updateJumpState(EntityPlayer player) {
        if (player != Minecraft.getMinecraft().thePlayer) {
            return;
        }

        boolean jumping = isJumpKeyDown(player);
        boolean sprinting = isSprintKeyDown(player);
        CreepsPlayerData data = CreepsPlayerData.get(player);
        if (jumping != data.getJumping() || sprinting != data.getSprinting()) {
            CreepsNetwork.CHANNEL.sendToServer(new MessageSetJumping(jumping, sprinting));
            data.setJumping(jumping);
            data.setSprinting(sprinting);
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Particles
    // ------------------------------------------------------------------------------------------------

    private static void addEffect(EntityFX effect) {
        Minecraft.getMinecraft().effectRenderer.addEffect(effect);
    }

    public static void pee(EntityCreepBase entity) {
        double d = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180.0F);
        double d1 = MathHelper.cos((entity.rotationYaw * (float) Math.PI) / 180.0F);
        double y = (entity.posY + 0.75D) - (double) ((1.0F - entity.getModelSize()) * 0.8F);
        for (int i = 0; i < 25; i++) {
            addEffect(new FxPee(entity.worldObj, entity.posX + d * 0.2D, y, entity.posZ + d1 * 0.2D, 0.0D, 0.0D, 0.0D, d, d1));
        }
    }

    public static void foam(EntityPlayer entity) {
        // 1.12.2 called vec3.scale(0.5) and discarded the result, so the unscaled look vector is what shipped.
        Vec3 look = entity.getLookVec();
        double r = Math.sqrt(look.xCoord * look.xCoord + look.yCoord * look.yCoord + look.zCoord * look.zCoord);
        double theta = entity.rotationPitch * 3.1415927F / 180.0F;
        double phi = entity.rotationYaw * 3.1415927F / 180.0F;
        double d = r * (double) (-MathHelper.sin((float) phi)) * (double) MathHelper.cos((float) theta);
        double d1 = r * (double) (-MathHelper.sin((float) theta));
        double d2 = r * (double) MathHelper.cos((float) phi) * (double) MathHelper.cos((float) theta);

        // 1.12.2 posY is the feet height, which is boundingBox.minY for the 1.7.10 client player.
        double x = entity.posX + entity.motionX + look.xCoord;
        double y = entity.boundingBox.minY + entity.motionY + look.yCoord + 1.75D;
        double z = entity.posZ + entity.motionZ + look.zCoord;
        for (int i = 0; i < 5; ++i) {
            FxFoam foam = new FxFoam(entity.worldObj, x, y, z, 1.2D, 1.2D, 1.2D, d, d1, d2);
            foam.multipleParticleScaleBy(0.5F);
            foam.multiplyVelocity(0.5F);
            addEffect(foam);
        }
    }

    /** 1.12.2 {@code ClientProxy.foame}. */
    public static void foam(EntityExtinguisherSmoke entity) {
        double theta = entity.rotationPitch * 3.1415927F / 180.0F;
        double phi = entity.rotationYaw * 3.1415927F / 180.0F;
        double d = (double) (-MathHelper.sin((float) phi)) * (double) MathHelper.cos((float) theta);
        double d1 = -MathHelper.sin((float) theta);
        double d2 = (double) MathHelper.cos((float) phi) * (double) MathHelper.cos((float) theta);

        d += Math.floor(Math.random() * 1.4D - 0.3D);
        d1 += Math.floor(Math.random() * 1.4D - 0.3D);
        d2 += Math.floor(Math.random() * 1.4D - 0.3D);

        for (int i = 0; i < 5; ++i) {
            FxFoam foam = new FxFoam(entity.worldObj, entity.posX, entity.posY, entity.posZ, 1.2D, 1.2D, 1.2D, d, d1, d2);
            foam.multipleParticleScaleBy(0.75F);
            foam.multiplyVelocity(0.5F);
            addEffect(foam);
        }
    }

    /** Item crumb particle used by eating creatures (1.12.2 {@code ClientCreepsUtil.spawnEatingParticle}). */
    public static void spawnItemCrackParticle(World world, double x, double y, double z,
                                              double vx, double vy, double vz, float size, Item item) {
        if (Minecraft.getMinecraft().isGamePaused()) {
            return;
        }
        EntityBreakingFX particle = new EntityBreakingFX(world, x, y, z, vx, vy, vz, item, 0);
        particle.multipleParticleScaleBy(size);
        addEffect(particle);
    }

    /** Tinted item crumb particle (1.12.2 {@code ClientCreepsUtil.spawnEatingParticleRGB}). */
    public static void spawnItemCrackParticleRGB(World world, double x, double y, double z,
                                                 double vx, double vy, double vz, float size,
                                                 float r, float g, float b, Item item) {
        if (Minecraft.getMinecraft().isGamePaused()) {
            return;
        }
        EntityBreakingFX particle = new EntityBreakingFX(world, x, y, z, vx, vy, vz, item, 0);
        particle.multipleParticleScaleBy(size);
        particle.setRBGColorF(r, g, b);
        addEffect(particle);
    }

    /** Blood spray used by {@code MessageSendBloodEffect}. */
    public static void spawnBlood(Entity entity) {
        // 1.12.2 used posY + 1 with posY at the feet; boundingBox.minY is the feet for every client entity.
        double y = entity.boundingBox.minY + 1.0D;
        for (int i = 0; i < 10; i++) {
            addEffect(new FxBlood(entity.worldObj, entity.posX, y, entity.posZ, 0.255F));
        }
    }

    public static void spawnBlood(int entityId) {
        Entity entity = getEntity(entityId);
        if (entity != null) {
            spawnBlood(entity);
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Sounds and player state
    // ------------------------------------------------------------------------------------------------

    /** Plays {@code sound} for the local player only, as 1.12.2 {@code Minecraft.player.playSound} did. */
    public static void playSoundAtPlayer(String sound, float volume, float pitch) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player != null) {
            player.playSound(sound, volume, pitch);
        }
    }

    /** Plays a sound with no position, like a UI sound, so it is heard in full wherever the player ends up. */
    public static void playSoundUnpositioned(String sound, float volume, float pitch) {
        Minecraft.getMinecraft().getSoundHandler().playSound(new UnpositionedSound(new ResourceLocation(sound), volume, pitch));
    }

    private static final class UnpositionedSound extends PositionedSound {
        UnpositionedSound(ResourceLocation location, float volume, float pitch) {
            super(location);
            this.volume = volume;
            this.field_147663_c = pitch;
            this.field_147666_i = ISound.AttenuationType.NONE;
        }
    }

    public static void setLawyerFine(int fine) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player != null) {
            CreepsPlayerData.get(player).setFine(fine);
        }
    }

    /** Client half of {@code MessageDismountEntity}: the server made a creep riding the local player get off. */
    public static void dismountFromLocalPlayer(int entityId) {
        Entity entity = getEntity(entityId);
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (entity instanceof EntityCreepBase && player != null && ((EntityCreepBase) entity).isRidingStackOf(player)) {
            ((EntityCreepBase) entity).dismountRidingEntity();
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Screens (constructed only here so common code never references GUI classes)
    // ------------------------------------------------------------------------------------------------

    public static void openGuiTamableEntity(int entityId) {
        Entity entity = getEntity(entityId);
        if (entity instanceof EntityCreepBaseOwnable) {
            Minecraft.getMinecraft().displayGuiScreen(new GuiTamableEntity((EntityCreepBaseOwnable) entity));
        }
    }

    public static void openGuiTamableEntityTraining(int entityId) {
        Entity entity = getEntity(entityId);
        if (entity instanceof EntityCreepBaseOwnable) {
            Minecraft.getMinecraft().displayGuiScreen(new GuiTamableEntityTraining((EntityCreepBaseOwnable) entity));
        }
    }

    public static void openGuiTamableEntityName(int entityId) {
        Entity entity = getEntity(entityId);
        if (entity instanceof EntityCreepBase) {
            Minecraft.getMinecraft().displayGuiScreen(new GuiTamableEntityName((EntityCreepBase) entity));
        }
    }

    public static void openGuiSneakySal(int entityId) {
        Entity entity = getEntity(entityId);
        if (entity instanceof EntitySneakySal) {
            playSoundAtPlayer(CreepsSounds.salGreetingSound, 1.0F, 1.0F);
            Minecraft.getMinecraft().displayGuiScreen(new GuiSneakySal((EntitySneakySal) entity));
        }
    }

    // ------------------------------------------------------------------------------------------------
    // 1.2.5 particle effects (CreepsEffects)
    // ------------------------------------------------------------------------------------------------

    /** Spawns a {@link CreepsEffects} burst in the given client world. Skipped while the game is paused. */
    public static void spawnEffect(World world, CreepsEffects.Effect effect, double x, double y, double z,
                                   double vx, double vy, double vz, int part, float scale,
                                   int count, float spread, float jitter) {
        Minecraft mc = Minecraft.getMinecraft();
        if (world == null || mc.isGamePaused() || mc.gameSettings.particleSetting == 2) {
            return;
        }
        java.util.Random rand = world.rand;
        for (int i = 0; i < count; i++) {
            double px = x + (spread > 0.0F ? (rand.nextDouble() * 2.0D - 1.0D) * spread : 0.0D);
            double py = y + (spread > 0.0F ? (rand.nextDouble() * 2.0D - 1.0D) * spread : 0.0D);
            double pz = z + (spread > 0.0F ? (rand.nextDouble() * 2.0D - 1.0D) * spread : 0.0D);
            EntityFX fx = createEffect(world, effect, px, py, pz, part, scale);
            if (fx == null) {
                continue;
            }
            // Added to the particle's own random start motion, as 1.2.5 did ("fx.motionX += heading * speed").
            fx.motionX += vx + (jitter > 0.0F ? rand.nextGaussian() * jitter : 0.0D);
            fx.motionY += vy + (jitter > 0.0F ? rand.nextGaussian() * jitter : 0.0D);
            fx.motionZ += vz + (jitter > 0.0F ? rand.nextGaussian() * jitter : 0.0D);
            mc.effectRenderer.addEffect(fx);
        }
    }

    /** Packet entry point: spawns into the current client world. */
    public static void spawnEffectInClientWorld(CreepsEffects.Effect effect, double x, double y, double z,
                                                double vx, double vy, double vz, int part, float scale,
                                                int count, float spread, float jitter) {
        spawnEffect(Minecraft.getMinecraft().theWorld, effect, x, y, z, vx, vy, vz, part, scale, count, spread, jitter);
    }

    private static EntityFX createEffect(World world, CreepsEffects.Effect effect, double x, double y, double z, int part, float scale) {
        switch (effect) {
            case ATOMS:
                return new FxAtoms(world, x, y, z, part, scale);
            case BLOOD:
                return new FxBlood(world, x, y, z, part, scale);
            case BUBBLEGUM:
                return new FxBubblegum(world, x, y, z, part, scale);
            case BUBBLES:
                return new FxBubbles(world, x, y, z, part, scale);
            case CONFETTI:
                return new FxConfetti(world, x, y, z, part, scale);
            case DIRT:
                return new FxDirt(world, x, y, z, part, scale);
            case FOAM:
                return new FxFoam(world, x, y, z, part, scale);
            case PEE:
                return new FxPee(world, x, y, z, part, scale);
            case SMOKE:
                return new FxSmoke(world, x, y, z, part, scale);
            case SPIT:
                return new FxSpit(world, x, y, z, part, scale);
            default:
                return null;
        }
    }

    private static Entity getEntity(int entityId) {
        World world = Minecraft.getMinecraft().theWorld;
        return world == null ? null : world.getEntityByID(entityId);
    }
}
