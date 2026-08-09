/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.Item
 *  net.minecraftforge.client.IItemRenderer
 *  net.minecraftforge.client.MinecraftForgeClient
 */
package rpgVanillaShields;

import net.minecraft.item.Item;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import rpgVanillaShields.CommonProxy;
import rpgVanillaShields.RpgVanillaShields;
import rpgVanillaShields.VanillaShield;
import rpgVanillaShields.VanillaShieldRenderer;

public class ClientProxy
extends CommonProxy {
    @Override
    public void registerRenderers() {
        MinecraftForgeClient.registerItemRenderer((Item)RpgVanillaShields.shieldDiamond, (IItemRenderer)new VanillaShieldRenderer(new VanillaShield(), "subaraki:jewels/ShieldDiamond.png"));
        MinecraftForgeClient.registerItemRenderer((Item)RpgVanillaShields.shieldGold, (IItemRenderer)new VanillaShieldRenderer(new VanillaShield(), "subaraki:jewels/ShieldGold.png"));
        MinecraftForgeClient.registerItemRenderer((Item)RpgVanillaShields.shieldIron, (IItemRenderer)new VanillaShieldRenderer(new VanillaShield(), "subaraki:jewels/ShieldIron.png"));
        MinecraftForgeClient.registerItemRenderer((Item)RpgVanillaShields.shieldWood, (IItemRenderer)new VanillaShieldRenderer(new VanillaShield(), "subaraki:jewels/ShieldWood.png"));
    }
}

