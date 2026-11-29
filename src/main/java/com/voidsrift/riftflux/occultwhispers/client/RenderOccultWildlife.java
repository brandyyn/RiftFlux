package com.voidsrift.riftflux.occultwhispers.client;

import com.voidsrift.riftflux.occultwhispers.OccultBrownie;
import com.voidsrift.riftflux.occultwhispers.OccultBoggart;
import com.voidsrift.riftflux.occultwhispers.OccultCorpse;
import com.voidsrift.riftflux.occultwhispers.OccultDamnedSoul;
import com.voidsrift.riftflux.occultwhispers.OccultDeathOmen;
import com.voidsrift.riftflux.occultwhispers.OccultDemonMob;
import com.voidsrift.riftflux.occultwhispers.OccultDjinn;
import com.voidsrift.riftflux.occultwhispers.OccultElementalField;
import com.voidsrift.riftflux.occultwhispers.OccultFish;
import com.voidsrift.riftflux.occultwhispers.OccultFireFamiliar;
import com.voidsrift.riftflux.occultwhispers.OccultFaePlant;
import com.voidsrift.riftflux.occultwhispers.OccultFomorian;
import com.voidsrift.riftflux.occultwhispers.OccultFrostField;
import com.voidsrift.riftflux.occultwhispers.OccultGhost;
import com.voidsrift.riftflux.occultwhispers.OccultGhostStag;
import com.voidsrift.riftflux.occultwhispers.OccultGhostGate;
import com.voidsrift.riftflux.occultwhispers.OccultHealingBolt;
import com.voidsrift.riftflux.occultwhispers.OccultHadesLich;
import com.voidsrift.riftflux.occultwhispers.OccultGnatSwarm;
import com.voidsrift.riftflux.occultwhispers.OccultAutomaton;
import com.voidsrift.riftflux.occultwhispers.OccultGiantSatan;
import com.voidsrift.riftflux.occultwhispers.OccultHellDuke;
import com.voidsrift.riftflux.occultwhispers.OccultImp;
import com.voidsrift.riftflux.occultwhispers.OccultKraken;
import com.voidsrift.riftflux.occultwhispers.OccultLegacyCreatures;
import com.voidsrift.riftflux.occultwhispers.OccultLizard;
import com.voidsrift.riftflux.occultwhispers.OccultOwl;
import com.voidsrift.riftflux.occultwhispers.OccultRainCloud;
import com.voidsrift.riftflux.occultwhispers.OccultRaisedDead;
import com.voidsrift.riftflux.occultwhispers.OccultSatanBoss;
import com.voidsrift.riftflux.occultwhispers.OccultSamhainBoss;
import com.voidsrift.riftflux.occultwhispers.OccultSacredGuardian;
import com.voidsrift.riftflux.occultwhispers.OccultShark;
import com.voidsrift.riftflux.occultwhispers.OccultShadowOrb;
import com.voidsrift.riftflux.occultwhispers.OccultSolarDecoy;
import com.voidsrift.riftflux.occultwhispers.OccultSolarLure;
import com.voidsrift.riftflux.occultwhispers.OccultSnowGuard;
import com.voidsrift.riftflux.occultwhispers.OccultSnare;
import com.voidsrift.riftflux.occultwhispers.OccultSoulWell;
import com.voidsrift.riftflux.occultwhispers.OccultUrnField;
import com.voidsrift.riftflux.occultwhispers.OccultWarrior;
import com.voidsrift.riftflux.occultwhispers.OccultWaterField;
import com.voidsrift.riftflux.occultwhispers.OccultWorkshopShot;
import com.voidsrift.riftflux.occultwhispers.OccultWildFae;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelHorse;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelSkeleton;
import net.minecraft.client.model.ModelSnowMan;
import net.minecraft.client.model.ModelVillager;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public final class RenderOccultWildlife {
    private RenderOccultWildlife() {}

    public static void register() {
        RenderingRegistry.registerEntityRenderingHandler(OccultLizard.class,
                new ScaledRenderer(new ModelLizard(), "lizard", 0.15F, 0.3F));
        RenderingRegistry.registerEntityRenderingHandler(OccultFish.class, new FishRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultShark.class, new SharkRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultBrownie.class,
                new ScaledRenderer(new ModelFairy(), "brownie", 0.0F, 0.8F));
        RenderingRegistry.registerEntityRenderingHandler(OccultFomorian.class,
                new ScaledRenderer(new ModelEntityFomorian(), "fomorian", 2.0F, 2.4F));
        RenderingRegistry.registerEntityRenderingHandler(OccultSnare.class,
                new ScaledRenderer(new ModelSnareroots(), "snareroots", 0.0F, 1.0F));
        RenderingRegistry.registerEntityRenderingHandler(OccultOwl.class, new OwlRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultSoulWell.class, new ParticleFieldRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultRainCloud.class, new ParticleFieldRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultFrostField.class, new ParticleFieldRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultUrnField.class, new ParticleFieldRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultWaterField.class, new WaterFieldRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultImp.class, new ImpRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultHellDuke.class,
                new ScaledRenderer(new HellDukeModel1(), "hell_duke", 0.0F, 1.5F));
        RenderingRegistry.registerEntityRenderingHandler(OccultShadowOrb.class, new ShadowOrbRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultCorpse.class, new CorpseRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultRaisedDead.class, new RaisedDeadRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultDamnedSoul.class,
                new ScaledRenderer(new ModelZombie(), "damned_soul", 0.35F, 1));
        RenderingRegistry.registerEntityRenderingHandler(OccultGiantSatan.class,
                new ScaledRenderer(new ModelBigSatan(), "giant_satan", 0.0F, 4));
        RenderingRegistry.registerEntityRenderingHandler(OccultSatanBoss.class, new SatanBossRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultGhost.class,
                new ScaledRenderer(new ModelZombie(), "vengeful_ghost", 0.0F, 1));
        RenderingRegistry.registerEntityRenderingHandler(OccultGhostGate.class, new ParticleFieldRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultElementalField.class, new ParticleFieldRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultFireFamiliar.class, new ParticleFieldRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultSolarDecoy.class, new RenderLiving(new ModelBiped(), 0.4F) {
            private final ResourceLocation texture = new ResourceLocation("textures/entity/steve.png");
            @Override protected ResourceLocation getEntityTexture(Entity entity) { return texture; }
        });
        RenderingRegistry.registerEntityRenderingHandler(OccultSolarLure.class, new ParticleFieldRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultGnatSwarm.class, new ParticleFieldRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultFaePlant.class,
                new RenderSnowball(Item.getItemFromBlock(Blocks.brown_mushroom)));
        RenderingRegistry.registerEntityRenderingHandler(OccultAutomaton.Spider.class,
                new ScaledRenderer(new ModelSteamSpider(), "steam_spider", 0.5F, 1));
        RenderingRegistry.registerEntityRenderingHandler(OccultAutomaton.Guardian.class,
                new ScaledRenderer(new ModelSteamMan(), "steam_man", 0.55F, 1));
        RenderingRegistry.registerEntityRenderingHandler(OccultWorkshopShot.class, new WorkshopShotRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultHealingBolt.class, new RenderSnowball(Items.ghast_tear));
        RenderingRegistry.registerEntityRenderingHandler(OccultSamhainBoss.Aillen.class,
                new SamhainRenderer(new ModelAillen(), true));
        RenderingRegistry.registerEntityRenderingHandler(OccultSamhainBoss.Dullahan.class,
                new SamhainRenderer(new ModelDullahan(), false));
        RenderingRegistry.registerEntityRenderingHandler(OccultSamhainBoss.Mount.class, new RenderLiving(new ModelHorse(), 0.7F) {
            private final ResourceLocation horse = new ResourceLocation("textures/entity/horse/horse_black.png");
            @Override protected ResourceLocation getEntityTexture(Entity entity) { return horse; }
        });
        RenderingRegistry.registerEntityRenderingHandler(OccultWildFae.Spriggan.class,
                new ScaledRenderer(new Modelspriggan(), "spriggan", 0.4F, 1));
        RenderingRegistry.registerEntityRenderingHandler(OccultWildFae.Warlock.class,
                new ScaledRenderer(new ModelVillager(0), "warlock", 0.5F, 1));
        RenderingRegistry.registerEntityRenderingHandler(OccultBoggart.class, new BoggartRenderer());
        RenderingRegistry.registerEntityRenderingHandler(OccultDjinn.class,
                new ScaledRenderer(new FriendlyDjinn(), "friendly_djinn", 0.35F, 1));
        RenderingRegistry.registerEntityRenderingHandler(OccultLegacyCreatures.Titan.class,
                new ScaledRenderer(new ModelEntityTitan(), "titan", 0.65F, 1.45F));
        RenderingRegistry.registerEntityRenderingHandler(OccultLegacyCreatures.Underghost.class,
                new ScaledRenderer(new ModelZombie(), "underghost", 0.2F, 1));
        RenderingRegistry.registerEntityRenderingHandler(OccultLegacyCreatures.Berserker.class,
                new ScaledRenderer(new ModelZombie(), "vengeful_ghost", 0.35F, 1));
        RenderingRegistry.registerEntityRenderingHandler(OccultHadesLich.class, new RenderLiving(new FireLichModel(), 0.45F) {
            private final ResourceLocation[] skins = {texture("fire_lich"), texture("ice_lich"), texture("death_lich")};
            @Override protected ResourceLocation getEntityTexture(Entity entity) { return skins[((OccultHadesLich) entity).kind()]; }
        });
        RenderingRegistry.registerEntityRenderingHandler(OccultSnowGuard.class, new RenderLiving(new ModelSnowMan(), 0.5F) {
            private final ResourceLocation skin = new ResourceLocation("textures/entity/snowman.png");
            @Override protected ResourceLocation getEntityTexture(Entity entity) { return skin; }
        });
        RenderingRegistry.registerEntityRenderingHandler(OccultGhostStag.class, new RenderLiving(new ModelGhoststag(), 0) {
            private final ResourceLocation stag = texture("ghost_stag");
            @Override protected ResourceLocation getEntityTexture(Entity entity) { return stag; }
            @Override public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float ticks) {
                if (!((OccultGhostStag) entity).isDormant()) super.doRender(entity, x, y, z, yaw, ticks);
            }
        });
        RenderingRegistry.registerEntityRenderingHandler(OccultSacredGuardian.class, new RenderLiving(new Modelangel(), 0.4F) {
            private final ModelBase angel = mainModel;
            private final ModelBase sacredHost = new ModelBiped();
            private final ResourceLocation angelTexture = texture("guardian_angel");
            private final ResourceLocation hostTexture = texture("sacred_host");
            @Override protected ResourceLocation getEntityTexture(Entity entity) {
                return ((OccultSacredGuardian) entity).isSacredHost() ? hostTexture : angelTexture;
            }
            @Override public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
                mainModel = ((OccultSacredGuardian) entity).isSacredHost() ? sacredHost : angel;
                super.doRender(entity, x, y, z, yaw, partialTicks);
            }
            @Override protected void preRenderCallback(EntityLivingBase entity, float ticks) {
                if (((OccultSacredGuardian) entity).isSacredHost()) GL11.glScalef(1.4F, 1.4F, 1.4F);
            }
        });
        RenderingRegistry.registerEntityRenderingHandler(OccultWarrior.class, new RenderLiving(new ModelZombie(), 0.4F) {
            private final ResourceLocation warrior = texture("war_soldier");
            private final ResourceLocation archer = texture("war_archer");
            @Override protected ResourceLocation getEntityTexture(Entity entity) {
                return ((OccultWarrior) entity).isArcher() ? archer : warrior;
            }
        });
        RenderingRegistry.registerEntityRenderingHandler(OccultDemonMob.class, new RenderLiving(new ModelDemon(), 0.4F) {
            private final ResourceLocation solid = texture("demon");
            private final ResourceLocation spirit = texture("demon_spirit");
            @Override protected ResourceLocation getEntityTexture(Entity entity) {
                return ((OccultDemonMob) entity).isSpirit() ? spirit : solid;
            }
        });
        RenderingRegistry.registerEntityRenderingHandler(OccultKraken.class, new RenderLiving(new KrakenModel1(), 0.0F) {
            private final ResourceLocation kraken = texture("kraken");
            @Override protected ResourceLocation getEntityTexture(Entity entity) { return kraken; }
            @Override protected void preRenderCallback(EntityLivingBase entity, float ticks) {
                GL11.glScalef(2.4F, 2.4F, 2.4F);
                GL11.glTranslatef(0, 1.5F, 0);
            }
        });
        RenderingRegistry.registerEntityRenderingHandler(OccultDeathOmen.class, new DeathOmenRenderer());
    }

    private static final class DeathOmenRenderer extends Render {
        private final ModelHorseskull model = new ModelHorseskull();
        private final ResourceLocation skull = texture("horse_skull");
        @Override protected ResourceLocation getEntityTexture(Entity entity) { return skull; }
        @Override public void doRender(Entity entity, double x, double y, double z, float yaw, float ticks) {
            bindEntityTexture(entity);
            GL11.glPushMatrix();
            GL11.glTranslated(x, y + 1.15 + Math.sin((entity.ticksExisted + ticks) * 0.16) * 0.08, z);
            GL11.glRotatef(3 * (entity.ticksExisted + ticks), 0, 1, 0);
            GL11.glScalef(1, -1, 1);
            model.render(entity, 0, 0, 0, 0, 0, 0.0625F);
            GL11.glPopMatrix();
        }
    }

    private static final class BoggartRenderer extends RenderLiving {
        private final ModelBase boggart;
        private final ModelBase horse = new ModelHorseOWCopy();
        private final ResourceLocation skin = texture("boggart");
        private final ResourceLocation coat = new ResourceLocation("textures/entity/horse/horse_white.png");

        BoggartRenderer() { super(new ModelEntityBoggart(), 0.35F); boggart = mainModel; }

        @Override protected ResourceLocation getEntityTexture(Entity entity) {
            return ((OccultBoggart) entity).isHorse() ? coat : skin;
        }

        @Override
        public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
            mainModel = ((OccultBoggart) entity).isHorse() ? horse : boggart;
            super.doRender(entity, x, y, z, yaw, partialTicks);
        }
    }

    private static final class SamhainRenderer extends RenderLiving {
        private final ResourceLocation skin;
        private final ResourceLocation breathing;

        SamhainRenderer(ModelBase model, boolean aillen) {
            super(model, aillen ? 0.7F : 0.45F);
            skin = texture(aillen ? "aillen" : "dullahan");
            breathing = aillen ? texture("aillen_open") : skin;
        }

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return entity instanceof OccultSamhainBoss.Aillen && ((OccultSamhainBoss.Aillen) entity).breathesFire()
                    ? breathing : skin;
        }

        @Override
        public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
            BossStatus.setBossStatus((OccultSamhainBoss) entity, false);
            super.doRender(entity, x, y, z, yaw, partialTicks);
        }
    }

    private static final class SatanBossRenderer extends RenderLiving {
        private static final ResourceLocation HUMAN = new ResourceLocation("textures/entity/steve.png");
        private static final ResourceLocation ASCENDED = texture("satan_ascended");
        private final ModelBase human;
        private final ModelBase finalForm = new ModelFinalSatan();

        SatanBossRenderer() {
            super(new ModelBiped(), 0.4F);
            human = mainModel;
        }

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return ((OccultSatanBoss) entity).hasAscended() ? ASCENDED : HUMAN;
        }

        @Override
        public void doRender(EntityLivingBase entity, double x, double y, double z, float yaw, float partialTicks) {
            OccultSatanBoss boss = (OccultSatanBoss) entity;
            mainModel = boss.hasAscended() ? finalForm : human;
            BossStatus.setBossStatus(boss, false);
            super.doRender(entity, x, y, z, yaw, partialTicks);
        }

        @Override
        protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
            if (((OccultSatanBoss) entity).hasAscended()) GL11.glScalef(2, 2, 2);
        }
    }

    private static final class CorpseRenderer extends Render {
        private static final ResourceLocation TEXTURE = texture("corpse");
        private final CorpseModel model = new CorpseModel();

        @Override protected ResourceLocation getEntityTexture(Entity corpse) { return TEXTURE; }

        @Override
        public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
            bindEntityTexture(entity);
            GL11.glPushMatrix();
            GL11.glTranslated(x, y + 1.5, z);
            GL11.glRotatef(180 - yaw, 0, 1, 0);
            GL11.glScalef(-1, -1, 1);
            model.render(entity, 0, 0, 0, 0, 0, 0.0625F);
            GL11.glPopMatrix();
        }
    }

    private static final class RaisedDeadRenderer extends RenderLiving {
        private static final ResourceLocation ZOMBIE = new ResourceLocation("textures/entity/zombie/zombie.png");
        private static final ResourceLocation SKELETON = new ResourceLocation("textures/entity/skeleton/skeleton.png");
        private final ModelBase zombie;
        private final ModelBase skeleton = new ModelSkeleton();

        RaisedDeadRenderer() {
            super(new ModelZombie(), 0.35F);
            zombie = mainModel;
        }

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return ((OccultRaisedDead) entity).isBoneFlayer() ? SKELETON : ZOMBIE;
        }

        @Override
        public void doRender(EntityLivingBase entity, double x, double y, double z, float yaw, float partialTicks) {
            mainModel = ((OccultRaisedDead) entity).isBoneFlayer() ? skeleton : zombie;
            super.doRender(entity, x, y, z, yaw, partialTicks);
        }
    }

    private static final class ShadowOrbRenderer extends Render {
        private static final ResourceLocation TEXTURE = texture("shadow_orb");
        private final ModelRenderer cube;

        ShadowOrbRenderer() {
            ModelBase model = new ModelBase() {};
            model.textureWidth = 64;
            model.textureHeight = 32;
            cube = new ModelRenderer(model, 0, 0);
            cube.addBox(-4, -4, -4, 8, 8, 8);
        }

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return TEXTURE;
        }

        @Override
        public void doRender(Entity entity, double x, double y, double z, float yaw, float ticks) {
            bindEntityTexture(entity);
            GL11.glPushMatrix();
            GL11.glTranslated(x, y, z);
            GL11.glRotatef((entity.ticksExisted + ticks) * 16, 1, 1, 0);
            cube.render(0.0625F);
            GL11.glPopMatrix();
        }
    }

    private static final class ScaledRenderer extends RenderLiving {
        private final ResourceLocation texture;
        private final float scale;

        ScaledRenderer(ModelBase model, String name, float shadow, float scale) {
            super(model, shadow);
            texture = texture(name);
            this.scale = scale;
        }

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return texture;
        }

        @Override
        protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
            GL11.glScalef(scale, scale, scale);
        }
    }

    private static final class FishRenderer extends RenderLiving {
        private static final ResourceLocation[] TEXTURES = {
                texture("bluegill"), texture("salmon"), texture("clownfish"), texture("pufferfish")
        };

        FishRenderer() {
            super(new FishAIModel(), 0.15F);
        }

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return TEXTURES[((OccultFish) entity).getVariant()];
        }
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("riftflux", "textures/entity/occultwhispers/" + name + ".png");
    }

    private static final class ImpRenderer extends RenderLiving {
        private static final ResourceLocation[] TEXTURES = {
                texture("Imp"), texture("frog"), new ResourceLocation("textures/entity/cat/black.png"), texture("lizard")
        };
        private static final float[] SCALES = {0.6F, 0.5F, 0.8F, 0.3F};
        private final ModelBase[] forms;

        ImpRenderer() {
            super(new ModelOccultImp(), 0.2F);
            forms = new ModelBase[]{mainModel, new ModelFrog(), new ModelImpCat(), new ModelLizard()};
        }

        @Override
        public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
            mainModel = forms[((OccultImp) entity).form()];
            super.doRender(entity, x, y, z, yaw, partialTicks);
        }

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return TEXTURES[((OccultImp) entity).form()];
        }

        @Override
        protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
            float scale = SCALES[((OccultImp) entity).form()];
            GL11.glScalef(scale, scale, scale);
        }
    }

    private static final class WorkshopShotRenderer extends Render {
        private final RenderSnowball[] sprites = {
            sprite("crossbow_bolt"), sprite("hookshot_hook"), sprite("bolas"), sprite("grenade")
        };

        private static RenderSnowball sprite(String item) {
            return new RenderSnowball(GameRegistry.findItem("riftflux", "occultwhispers_" + item));
        }

        @Override
        public void setRenderManager(RenderManager manager) {
            super.setRenderManager(manager);
            for (RenderSnowball sprite : sprites) sprite.setRenderManager(manager);
        }

        @Override
        public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
            RenderSnowball sprite = sprites[((OccultWorkshopShot) entity).kind()];
            sprite.doRender(entity, x, y, z, yaw, partialTicks);
        }

        @Override protected ResourceLocation getEntityTexture(Entity entity) { return null; }
    }

    private static final class ParticleFieldRenderer extends Render {
        @Override
        public void doRender(Entity entity, double x, double y, double z, float yaw, float tick) {
            // The server sends one shared particle burst for each pulse.
        }

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return null;
        }
    }

    private static final class WaterFieldRenderer extends Render {
        private static final ResourceLocation JAWS_TEXTURE = texture("jaws");
        private final ModelOccultJaws model = new ModelOccultJaws();

        @Override
        public void doRender(Entity entity, double x, double y, double z, float yaw, float tick) {
            int bite = ((OccultWaterField) entity).jawsTicksLeft();
            if (bite == 0) {
                return;
            }
            GL11.glPushMatrix();
            try {
                bindTexture(JAWS_TEXTURE);
                GL11.glTranslated(x, y, z);
                GL11.glScalef(-1.4F, -1.4F, 1.4F);
                GL11.glTranslatef(0, -1.5078F, 0);
                model.setBitePhase(bite);
                model.render(entity, 0, 0, 0, 0, 0, 0.0625F);
            } finally {
                GL11.glPopMatrix();
            }
        }

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return JAWS_TEXTURE;
        }
    }

    private static final class OwlRenderer extends RenderLiving {
        private static final ResourceLocation TEXTURE = texture("owl");

        OwlRenderer() {
            super(new ModelOccultOwl(), 0.3F);
        }

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return TEXTURE;
        }

        @Override
        protected float handleRotationFloat(EntityLivingBase entity, float partialTick) {
            return ((OccultOwl) entity).wingRotation(partialTick);
        }
    }

    private static final class SharkRenderer extends RenderLiving {
        private static final ResourceLocation TEXTURE = texture("shark");

        SharkRenderer() {
            super(new SharkModel1(), 0.0F);
        }

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return TEXTURE;
        }
    }
}
