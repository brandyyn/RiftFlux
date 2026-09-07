/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.registry.EntityRegistry
 *  cpw.mods.fml.common.registry.GameRegistry
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.Item$ToolMaterial
 *  net.minecraft.item.ItemBucket
 */
package diversity.suppliers;

import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import diversity.Diversity;
import diversity.entity.EntityDart;
import diversity.item.ItemBlowgun;
import diversity.item.ItemDiversitySpawnEgg;
import diversity.item.ItemSpear;
import diversity.suppliers.EnumBlock;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBucket;
import net.minecraft.entity.EntityList;

public enum EnumItem {
    blowgun(new ItemBlowgun().setUnlocalizedName("blowgun").setCreativeTab(CreativeTabs.tabCombat).setTextureName("diversity:blowgun")),
    dart(new Item().setUnlocalizedName("dart").setCreativeTab(CreativeTabs.tabCombat).setTextureName("diversity:dart"), EntityDart.class),
    diversity_spawn_egg(new ItemDiversitySpawnEgg()),
    iron_spear(new ItemSpear(Item.ToolMaterial.IRON).setUnlocalizedName("iron_spear").setTextureName("diversity:iron_spear")),
    wooden_spear(new ItemSpear(Item.ToolMaterial.WOOD).setUnlocalizedName("wooden_spear").setTextureName("diversity:wooden_spear")),
    stone_spear(new ItemSpear(Item.ToolMaterial.STONE).setUnlocalizedName("stone_spear").setTextureName("diversity:stone_spear")),
    diamond_spear(new ItemSpear(Item.ToolMaterial.EMERALD).setUnlocalizedName("diamond_spear").setTextureName("diversity:diamond_spear")),
    golden_spear(new ItemSpear(Item.ToolMaterial.GOLD).setUnlocalizedName("golden_spear").setTextureName("diversity:golden_spear")),
    phos_water_bucket(new ItemBucket(EnumBlock.phos_water.block).setUnlocalizedName("phos_water_bucket").setContainerItem(Items.bucket).setTextureName("diversity:phos_water_bucket")),
    poison_water_bucket(new ItemBucket(EnumBlock.poison_water.block).setUnlocalizedName("poison_water_bucket").setContainerItem(Items.bucket).setTextureName("diversity:poison_water_bucket"));

    public Item item;
    public final Class entityClass;

    private EnumItem(Item item) {
        this(item, null);
    }

    private EnumItem(Item item, Class entityClass) {
        this.item = item;
        this.entityClass = entityClass;
    }

    public static void register() {
        for (EnumItem item : EnumItem.values()) {
            GameRegistry.registerItem((Item)item.item, (String)item.name());
            if (item.entityClass != null) {
                RiftFluxEntityRegistry.registerModEntity(
                        item.entityClass,
                        "diversity." + item.name(),
                        Diversity.instance,
                        64,
                        1,
                        true
                );
                EntityList.stringToClassMapping.put("diversity." + item.name(), item.entityClass);
            }
            Diversity.proxy.registerItemRenderer(item);
        }
    }
}
