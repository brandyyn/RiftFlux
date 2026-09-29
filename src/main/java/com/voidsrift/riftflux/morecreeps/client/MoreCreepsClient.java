package com.voidsrift.riftflux.morecreeps.client;

import com.voidsrift.riftflux.morecreeps.client.render.*;
import com.voidsrift.riftflux.morecreeps.entity.*;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderEntity;
import net.minecraft.client.renderer.entity.RenderFireball;
import net.minecraft.entity.Entity;
import net.minecraftforge.common.MinecraftForge;

/** Client registration for the More Creeps module (1.12.2 {@code ClientProxy}). */
@SideOnly(Side.CLIENT)
public final class MoreCreepsClient {
    private MoreCreepsClient() {
    }

    public static void init() {
        registerRenderers();

        MoreCreepsClientEvents events = new MoreCreepsClientEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);

        // Items: projectile sprites and the once-per-click Gun.
        MinecraftForge.EVENT_BUS.register(new CreepsProjectileIcons());
        CreepsItemInputHandler input = new CreepsItemInputHandler();
        MinecraftForge.EVENT_BUS.register(input);
        FMLCommonHandler.instance().bus().register(input);
        FMLCommonHandler.instance().bus().register(new CreepsCameraShake());
    }

    private static void registerRenderers() {
        render(EntityGuineaPig.class, new RenderGuineaPig());
        render(EntityTombstone.class, new RenderTombstone());
        render(EntityTrophy.class, new RenderTrophy());
        render(EntityBabyMummy.class, new RenderBabyMummy());
        render(EntityBlackSoul.class, new RenderBlackSoul());
        render(EntityMummy.class, new RenderMummy());
        render(EntityGooGoat.class, new RenderGooGoat());
        render(EntityKid.class, new RenderKid());
        render(EntityLolliman.class, new RenderLolliman());
        render(EntityPyramidGuardian.class, new RenderPyramidGuardian());
        render(EntityEvilCreature.class, new RenderEvilCreature());
        render(EntityCastleGuard.class, new RenderCastleGuard());
        render(EntityCastleCritter.class, new RenderCastleCritter());
        render(EntityCastleKing.class, new RenderCastleKing());
        render(EntityG.class, new RenderG());
        render(EntityRobotTed.class, new RenderRobotTed());
        render(EntityRobotTodd.class, new RenderRobotTodd());
        render(EntityLawyerFromHell.class, new RenderLawyerFromHell());
        render(EntityMoney.class, new RenderCreepsItem(CreepsItems.money));
        render(EntityBigBaby.class, new RenderBigBaby());
        render(EntityShrink.class, new RenderCreepsItem(CreepsProjectileIcons.Sprite.SHRINK));
        render(EntitySchlump.class, new RenderSchlump());
        render(EntityThief.class, new RenderThief());
        render(EntityFloob.class, new RenderFloob());
        render(EntityRay.class, new RenderCreepsItem(CreepsProjectileIcons.Sprite.RAY));
        render(EntityFloobShip.class, new RenderFloobShip());
        render(EntityHorseHead.class, new RenderHorseHead());
        render(EntityHotdog.class, new RenderHotdog());
        render(EntityDigBug.class, new RenderDigBug());
        render(EntityBubbleScum.class, new RenderBubbleScum());
        render(EntitySneakySal.class, new RenderSneakySal());
        render(EntityRatMan.class, new RenderRatMan());
        render(EntityPrisoner.class, new RenderPrisoner());
        render(EntityBullet.class, new RenderCreepsItem(CreepsProjectileIcons.Sprite.BULLET));
        render(EntitySnowDevil.class, new RenderSnowDevil());
        render(EntityEvilChicken.class, new RenderEvilChicken());
        render(EntityEvilPig.class, new RenderEvilPig());
        render(EntityDogHouse.class, new RenderDogHouse());
        render(EntityBlorp.class, new RenderBlorp());
        render(EntityCamel.class, new RenderCamel());
        render(EntityZebra.class, new RenderZebra());
        render(EntityRocketGiraffe.class, new RenderRocketGiraffe());
        render(EntityEvilScientist.class, new RenderEvilScientist());
        render(EntityFrisbee.class, new RenderCreepsItem(CreepsItems.frisbee));
        render(EntityManDog.class, new RenderManDog());
        render(EntityCaveman.class, new RenderCaveman());
        render(EntityEvilLight.class, new RenderEvilLight());
        // 1.2.5 registered no renderer for rockets: they drew as the default small white box inside their smoke trail.
        render(EntityRocket.class, new RenderEntity());
        render(EntityEvilEgg.class, new RenderCreepsItem(CreepsItems.evilEgg));
        render(EntityGooDonut.class, new RenderCreepsItem(CreepsItems.gooDonut));
        render(EntityHunchback.class, new RenderHunchback());
        render(EntityHunchbackSkeleton.class, new RenderHunchbackSkeleton());
        render(EntityBum.class, new RenderBum());
        render(EntityEvilSnowman.class, new RenderEvilSnowman());
        render(EntityPreacher.class, new RenderPreacher());
        render(EntityGrowbotGregg.class, new RenderGrowbotGregg());
        render(EntityGrow.class, new RenderCreepsItem(CreepsProjectileIcons.Sprite.SHRINK));
        render(EntityCamelJockey.class, new RenderCamelJockey());
        render(EntityInvisibleMan.class, new RenderInvisibleMan());
        render(EntityPonyGirl.class, new RenderPonyGirl());
        render(EntityPony.class, new RenderPony());
        render(EntityPonyCloud.class, new RenderPonyCloud());
        render(EntityRockMonster.class, new RenderRockMonster());
        render(EntityDesertLizard.class, new RenderDesertLizard());
        render(EntityHippo.class, new RenderHippo());
        render(EntityArmyGuy.class, new RenderArmyGuy());
        render(EntityArmyGuyArm.class, new RenderArmyGuyArm());
        render(EntityAtom.class, new RenderAtom());
        render(EntityBomb.class, new RenderCreepsItem(CreepsItems.bomb));
        render(EntityDiscoMole.class, new RenderDiscoMole());
        render(EntityNonSwimmer.class, new RenderNonSwimmer());
        render(EntityTowel.class, new RenderTowel());
        render(EntityOldLady.class, new RenderOldLady());
        render(EntitySlotMachine.class, new RenderSlotMachine());
        render(EntityRagingBull.class, new RenderRagingBull());
        render(EntityDesertLizardFireball.class, new RenderFireball(0.5F));
        render(EntityExtinguisherSmoke.class, new RenderCreepsItem(CreepsProjectileIcons.Sprite.SMOKE));
    }

    private static void render(Class<? extends Entity> entityClass, Render renderer) {
        RenderingRegistry.registerEntityRenderingHandler(entityClass, renderer);
    }
}
