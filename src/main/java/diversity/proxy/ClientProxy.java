/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.client.registry.RenderingRegistry
 *  cpw.mods.fml.common.registry.VillagerRegistry
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.entity.Render
 *  net.minecraft.client.resources.I18n
 *  net.minecraft.client.resources.IResource
 *  net.minecraft.item.Item
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.client.IItemRenderer
 *  net.minecraftforge.client.MinecraftForgeClient
 *  net.minecraftforge.common.MinecraftForge
 */
package diversity.proxy;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.registry.VillagerRegistry;
import diversity.client.render.entity.RenderApache;
import diversity.client.render.entity.RenderAztec;
import diversity.client.render.entity.RenderDarkSpider;
import diversity.client.render.entity.RenderDart;
import diversity.client.render.entity.RenderDwarf;
import diversity.client.render.entity.RenderEgyptian;
import diversity.client.render.entity.RenderInuit;
import diversity.client.render.entity.RenderLakeside;
import diversity.client.render.entity.RenderMummy;
import diversity.client.render.entity.RenderSettled;
import diversity.client.render.entity.RenderTibetan;
import diversity.client.render.entity.RenderTzitzimime;
import diversity.client.render.entity.RenderWarriorSkeleton;
import diversity.client.render.entity.RenderWorshipper;
import diversity.client.render.entity.RenderYeti;
import diversity.client.render.entity.RenderZulu;
import diversity.client.render.item.RenderBlowgun;
import diversity.client.render.item.RenderSpear;
import diversity.entity.EntityApache;
import diversity.entity.EntityAztec;
import diversity.entity.EntityDarkSpider;
import diversity.entity.EntityDart;
import diversity.entity.EntityDwarf;
import diversity.entity.EntityEgyptian;
import diversity.entity.EntityInuit;
import diversity.entity.EntityLakeside;
import diversity.entity.EntityMummy;
import diversity.entity.EntitySettled;
import diversity.entity.EntityTibetan;
import diversity.entity.EntityTzitzimime;
import diversity.entity.EntityWarriorSkeleton;
import diversity.entity.EntityWorshipper;
import diversity.entity.EntityYeti;
import diversity.entity.EntityZulu;
import diversity.item.ItemBlowgun;
import diversity.item.ItemSpear;
import diversity.proxy.ClientHandler;
import diversity.proxy.ServerProxy;
import diversity.suppliers.EnumEntity;
import diversity.suppliers.EnumItem;
import diversity.suppliers.EnumTribe;
import diversity.suppliers.EnumVillager;
import diversity.utils.ResourceTools;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.HashMap;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IResource;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy
extends ServerProxy {
    @Override
    public void registerHandler() {
        this.handler = new ClientHandler();
        MinecraftForge.TERRAIN_GEN_BUS.register((Object)this.handler);
        MinecraftForge.EVENT_BUS.register((Object)this.handler);
    }

    @Override
    public void registerRenderers() {
        RenderingRegistry.registerEntityRenderingHandler(EntityApache.class, (Render)new RenderApache());
        RenderingRegistry.registerEntityRenderingHandler(EntityAztec.class, (Render)new RenderAztec());
        RenderingRegistry.registerEntityRenderingHandler(EntityInuit.class, (Render)new RenderInuit());
        RenderingRegistry.registerEntityRenderingHandler(EntityZulu.class, (Render)new RenderZulu());
        RenderingRegistry.registerEntityRenderingHandler(EntityTibetan.class, (Render)new RenderTibetan());
        RenderingRegistry.registerEntityRenderingHandler(EntityEgyptian.class, (Render)new RenderEgyptian());
        RenderingRegistry.registerEntityRenderingHandler(EntityLakeside.class, (Render)new RenderLakeside());
        RenderingRegistry.registerEntityRenderingHandler(EntitySettled.class, (Render)new RenderSettled());
        RenderingRegistry.registerEntityRenderingHandler(EntityMummy.class, (Render)new RenderMummy());
        RenderingRegistry.registerEntityRenderingHandler(EntityTzitzimime.class, (Render)new RenderTzitzimime());
        RenderingRegistry.registerEntityRenderingHandler(EntityWarriorSkeleton.class, (Render)new RenderWarriorSkeleton());
        RenderingRegistry.registerEntityRenderingHandler(EntityDart.class, (Render)new RenderDart());
        RenderingRegistry.registerEntityRenderingHandler(EntityWorshipper.class, (Render)new RenderWorshipper());
        RenderingRegistry.registerEntityRenderingHandler(EntityDarkSpider.class, (Render)new RenderDarkSpider());
        RenderingRegistry.registerEntityRenderingHandler(EntityYeti.class, (Render)new RenderYeti());
        RenderingRegistry.registerEntityRenderingHandler(EntityDwarf.class, (Render)new RenderDwarf());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public Integer[] searchEggColor(EnumEntity entity) {
        int principalColor = 0;
        int secondColor = 0xFFFFFF;
        ResourceLocation resource = ResourceTools.getResource(entity.entityClass);
        if (resource == null) {
            return new Integer[]{principalColor, secondColor};
        }
        InputStream inputstream = null;
        HashMap<Integer, Integer> map = new HashMap<Integer, Integer>();
        try {
            IResource iresource = Minecraft.getMinecraft().getResourceManager().getResource(resource);
            inputstream = iresource.getInputStream();
            BufferedImage bufferedimage = ImageIO.read(inputstream);
            for (int x = 0; x < bufferedimage.getWidth(); ++x) {
                for (int y = 0; y < bufferedimage.getHeight(); ++y) {
                    int color = bufferedimage.getRGB(x, y);
                    if ((color >> 24 & 0xFF) == 0) continue;
                    if (map.containsKey(color)) {
                        map.put(color, (Integer)map.get(color) + 1);
                        continue;
                    }
                    map.put(color, 1);
                }
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        finally {
            if (inputstream != null) {
                try {
                    inputstream.close();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        Collection values = map.values();
        int principalCount = 0;
        int secondCount = 0;
        for (Integer color : map.keySet()) {
            int thisone;
            int principal;
            if ((Integer)map.get(color) > principalCount) {
                principalCount = (Integer)map.get(color);
                principalColor = color;
            }
            if ((Integer)map.get(color) < secondCount || (Integer)map.get(color) == principalCount || Math.abs((principal = principalColor >> 16 & 255 + (principalColor >> 8) & 255 + principalColor & 0xFF) - (thisone = color >> 16 & 255 + (color >> 8) & 255 + color & 0xFF)) <= 150) continue;
            secondCount = (Integer)map.get(color);
            secondColor = color;
        }
        return new Integer[]{principalColor, secondColor};
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public Integer[] searchEggColor(EnumTribe tribe) {
        int principalColor = 0;
        int secondColor = 0xFFFFFF;
        InputStream inputstream = null;
        HashMap<Integer, Integer> map = new HashMap<Integer, Integer>();
        for (EnumVillager villager : tribe.villagers) {
            ResourceLocation resource = VillagerRegistry.getVillagerSkin((int)villager.profession, null);
            if (resource == null) continue;
            try {
                IResource iresource = Minecraft.getMinecraft().getResourceManager().getResource(resource);
                inputstream = iresource.getInputStream();
                BufferedImage bufferedimage = ImageIO.read(inputstream);
                for (int x = 0; x < bufferedimage.getWidth(); ++x) {
                    for (int y = 0; y < bufferedimage.getHeight(); ++y) {
                        int color = bufferedimage.getRGB(x, y);
                        if ((color >> 24 & 0xFF) == 0) continue;
                        if (map.containsKey(color)) {
                            map.put(color, (Integer)map.get(color) + 1);
                            continue;
                        }
                        map.put(color, 1);
                    }
                }
            }
            catch (IOException e) {
                e.printStackTrace();
            }
            finally {
                if (inputstream == null) continue;
                try {
                    inputstream.close();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        Collection values = map.values();
        int principalCount = 0;
        int secondCount = 0;
        for (Integer color : map.keySet()) {
            int thisone;
            int principal;
            if ((Integer)map.get(color) > principalCount) {
                principalCount = (Integer)map.get(color);
                principalColor = color;
            }
            if ((Integer)map.get(color) < secondCount || (Integer)map.get(color) == principalCount || Math.abs((principal = principalColor >> 16 & 255 + (principalColor >> 8) & 255 + principalColor & 0xFF) - (thisone = color >> 16 & 255 + (color >> 8) & 255 + color & 0xFF)) <= 150) continue;
            secondCount = (Integer)map.get(color);
            secondColor = color;
        }
        return new Integer[]{principalColor, secondColor};
    }

    @Override
    public void registerItemRenderer(EnumItem item) {
        if (item.item instanceof ItemBlowgun) {
            MinecraftForgeClient.registerItemRenderer(item.item, new RenderBlowgun());
        } else if (item.item instanceof ItemSpear) {
            MinecraftForgeClient.registerItemRenderer(item.item, new RenderSpear());
        }
    }

    @Override
    public void registerVillagerSkin(EnumVillager villager) {
        ResourceLocation resource = new ResourceLocation("diversity", villager.resourcePath);
        VillagerRegistry.instance().registerVillagerSkin(villager.profession, resource);
    }

    @Override
    public void registerEntityResource(EnumEntity entity) {
        ResourceTools.register(entity.entityClass, entity.resourcePath);
    }

    @Override
    public String getI18format(EnumVillager villager) {
        return I18n.format((String)("entity.diversity." + villager.tribe.name().toLowerCase() + '.' + villager.villagerName + ".name"), (Object[])new Object[0]);
    }
}
