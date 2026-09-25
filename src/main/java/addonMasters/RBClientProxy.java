/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.client.registry.RenderingRegistry
 *  cpw.mods.fml.common.FMLCommonHandler
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelChicken
 *  net.minecraft.client.model.ModelCow
 *  net.minecraft.client.model.ModelPig
 *  net.minecraft.client.renderer.entity.Render
 *  net.minecraft.client.renderer.entity.RenderSnowball
 *  net.minecraft.client.renderer.entity.RenderXPOrb
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraftforge.client.IItemRenderer
 *  net.minecraftforge.client.MinecraftForgeClient
 *  net.minecraftforge.common.MinecraftForge
 */
package addonMasters;

import addonMasters.RBCommonProxy;
import addonMasters.RpgMastersAddon;
import addonMasters.SoundManager;
import addonMasters.WeaponAbility;
import addonMasters.entity.EntityPetXP;
import addonMasters.entity.EntityTeleportStone;
import addonMasters.entity.models.ModelBoar;
import addonMasters.entity.models.ModelBull;
import addonMasters.entity.models.ModelRooster;
import addonMasters.entity.models.ModelRpgSpider;
import addonMasters.entity.models.ModelSpiderDub;
import addonMasters.entity.pet.BoarPet;
import addonMasters.entity.pet.BullPet;
import addonMasters.entity.pet.ChickenPet;
import addonMasters.entity.pet.SpiderPet;
import addonMasters.entity.renderers.RenderPet;
import addonMasters.models.LionHead;
import addonMasters.models.DaggerShield;
import addonMasters.models.ModelBeastArmor;
import addonMasters.models.ModelRogueArmor;
import addonMasters.render.AxeRender;
import addonMasters.render.LionHeadRenderer;
import addonMasters.render.RenderDagger;
import addonMasters.render.RogueBashRenderer;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelChicken;
import net.minecraft.client.model.ModelCow;
import net.minecraft.client.model.ModelPig;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.client.renderer.entity.RenderXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;
import rpgInventory.config.RpgConfig;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.utils.RpgUtility;
import com.voidsrift.riftflux.client.pets.GuiPetRoster;

public class RBClientProxy
extends RBCommonProxy {
    private static final ModelRpgSpider spiderRpg = new ModelRpgSpider();
    private static final ModelSpiderDub spider = new ModelSpiderDub();
    private static final ModelRooster rooster = new ModelRooster();
    private static final ModelChicken chick = new ModelChicken();
    private static final ModelBull bull = new ModelBull();
    private static final ModelCow cow = new ModelCow();
    private static final ModelBoar boar = new ModelBoar();
    private static final ModelPig pig = new ModelPig();
    private static final ModelRogueArmor armorRogueChest = new ModelRogueArmor(1.0f);
    private static final ModelRogueArmor armorRogue = new ModelRogueArmor(0.5f);
    private static final ModelBeastArmor armorBeastChest = new ModelBeastArmor(1.0f);
    private static final ModelBeastArmor armorBeast = new ModelBeastArmor(0.5f);

    @Override
    public ModelBase getpetmodel(int i) {
        if (i == 0) {
            return spider;
        }
        if (i == 1) {
            return spiderRpg;
        }
        if (i == 2) {
            return chick;
        }
        if (i == 3) {
            return rooster;
        }
        if (i == 4) {
            return cow;
        }
        if (i == 5) {
            return bull;
        }
        if (i == 6) {
            return pig;
        }
        if (i == 7) {
            return boar;
        }
        return null;
    }

    @Override
    public ModelBiped getArmorModel(int id) {
        switch (id) {
            case 0: {
                return armorRogueChest;
            }
            case 1: {
                return armorRogue;
            }
            case 2: {
                return armorBeastChest;
            }
            case 3: {
                return armorBeast;
            }
        }
        return null;
    }

    @Override
    public void openGUI(EntityPlayer p1, PlayerRpgInventory inv) {
        Minecraft.getMinecraft().displayGuiScreen(new GuiPetRoster(Minecraft.getMinecraft().currentScreen));
    }

    @Override
    public void registerRendering() {
        FMLCommonHandler.instance().bus().register(new RogueDaggerClientInputHandler());
        if (RpgConfig.instance.render3D) {
            MinecraftForgeClient.registerItemRenderer((Item)RpgMastersAddon.beastAxe, (IItemRenderer)new AxeRender());
            MinecraftForgeClient.registerItemRenderer((Item)RpgMastersAddon.daggers, (IItemRenderer)new RenderDagger());
            MinecraftForgeClient.registerItemRenderer((Item)RpgMastersAddon.beastShield, (IItemRenderer)new LionHeadRenderer(new LionHead(), "subaraki:jewels/lion.png"));
            MinecraftForgeClient.registerItemRenderer((Item)RpgMastersAddon.rogueBash, (IItemRenderer)new RogueBashRenderer(new DaggerShield(), "subaraki:jewels/DaggerShield.png"));
        }
        RenderingRegistry.registerEntityRenderingHandler(BullPet.class, (Render)new RenderPet());
        RenderingRegistry.registerEntityRenderingHandler(SpiderPet.class, (Render)new RenderPet());
        RenderingRegistry.registerEntityRenderingHandler(BoarPet.class, (Render)new RenderPet());
        RenderingRegistry.registerEntityRenderingHandler(ChickenPet.class, (Render)new RenderPet());
        RenderingRegistry.registerEntityRenderingHandler(EntityPetXP.class, (Render)new RenderXPOrb());
        RenderingRegistry.registerEntityRenderingHandler(EntityTeleportStone.class, (Render)new RenderSnowball(Items.feather, 1));
        MinecraftForge.EVENT_BUS.register((Object)new SoundManager());
        WeaponAbility ability = new WeaponAbility();
        RpgUtility.registerSpecialAbility(RpgMastersAddon.beastAxe, ability);
        RpgUtility.registerSpecialAbility(RpgMastersAddon.daggers, ability);
    }
}
