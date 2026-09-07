package diversity.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import diversity.entity.EntityApache;
import diversity.entity.EntityAztec;
import diversity.entity.EntityDarkSpider;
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
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** RiftFlux-owned spawn eggs. Uses metadata instead of global EntityList IDs. */
public class ItemDiversitySpawnEgg extends Item {
    public ItemDiversitySpawnEgg() {
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setMaxStackSize(64);
        this.setCreativeTab(CreativeTabs.tabMisc);
        this.setTextureName("minecraft:spawn_egg");
        this.setUnlocalizedName("diversity_spawn_egg");
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item.riftflux.diversity_spawn_egg." + SpawnType.byMetadata(stack.getItemDamage()).name;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        SpawnType type = SpawnType.byMetadata(stack.getItemDamage());
        return StatCollector.translateToLocal(type.displayKey) + " Spawn Egg";
    }

    @Override
    public boolean onItemUse(
            ItemStack stack,
            EntityPlayer player,
            World world,
            int x,
            int y,
            int z,
            int side,
            float hitX,
            float hitY,
            float hitZ
    ) {
        if (world.isRemote) {
            return true;
        }

        ForgeDirection direction = ForgeDirection.getOrientation(side);
        EntityLiving entity = SpawnType.byMetadata(stack.getItemDamage()).create(world);
        entity.setLocationAndAngles(
                x + direction.offsetX + 0.5D,
                y + direction.offsetY + 0.2D,
                z + direction.offsetZ + 0.5D,
                world.rand.nextFloat() * 360.0F,
                0.0F
        );
        entity.onSpawnWithEgg(null);
        if (stack.hasDisplayName()) {
            entity.setCustomNameTag(stack.getDisplayName());
        }
        world.spawnEntityInWorld(entity);
        entity.playLivingSound();

        if (player == null || !player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        return Items.spawn_egg.getIconFromDamageForRenderPass(0, pass);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        SpawnType type = SpawnType.byMetadata(stack.getItemDamage());
        return pass == 0 ? type.primaryColor : type.secondaryColor;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (SpawnType type : SpawnType.values()) {
            list.add(new ItemStack(item, 1, type.metadata));
        }
    }

    private enum SpawnType {
        APACHE(0, "apache", "entity.diversity.apache.name", 0x8B6F47, 0xD2B48C) {
            EntityLiving create(World world) {
                return new EntityApache(world);
            }
        },
        AZTEC(1, "aztec", "entity.diversity.aztec.name", 0x6A4A3C, 0xD9A441) {
            EntityLiving create(World world) {
                return new EntityAztec(world);
            }
        },
        EGYPTIAN(2, "egyptian", "entity.diversity.egyptian.name", 0xD8B36A, 0x4B2E1F) {
            EntityLiving create(World world) {
                return new EntityEgyptian(world);
            }
        },
        INUIT(3, "inuit", "entity.diversity.inuit.name", 0xDDEAF2, 0x5B7695) {
            EntityLiving create(World world) {
                return new EntityInuit(world);
            }
        },
        LAKESIDE(4, "lakeside", "entity.diversity.lakeside.name", 0x4D8A6E, 0xD1B37A) {
            EntityLiving create(World world) {
                return new EntityLakeside(world);
            }
        },
        SETTLED(5, "settled", "entity.diversity.settled.name", 0x8C6B4A, 0xC8B08A) {
            EntityLiving create(World world) {
                return new EntitySettled(world);
            }
        },
        TIBETAN(6, "tibetan", "entity.diversity.tibetan.name", 0xC94A4A, 0xF0C45C) {
            EntityLiving create(World world) {
                return new EntityTibetan(world);
            }
        },
        ZULU(7, "zulu", "entity.diversity.zulu.name", 0x4A2B1A, 0x8B5A2B) {
            EntityLiving create(World world) {
                return new EntityZulu(world);
            }
        },
        DWARF(8, "dwarf", "entity.diversity.dwarf.name", 0x5A3E2B, 0xB87333) {
            EntityLiving create(World world) {
                return new EntityDwarf(world);
            }
        },
        MUMMY(9, "mummy", "entity.riftflux.mummy.name", 0xA69067, 0x5B4933) {
            EntityLiving create(World world) {
                return new EntityMummy(world);
            }
        },
        TZITZIMIME(10, "tzitzimime", "entity.riftflux.tzitzimime.name", 0x4A2A6B, 0xC9B3E6) {
            EntityLiving create(World world) {
                return new EntityTzitzimime(world);
            }
        },
        WARRIOR_SKELETON(11, "warrior_skeleton", "entity.riftflux.warrior_skeleton.name", 0x7A7A7A, 0x3B3B3B) {
            EntityLiving create(World world) {
                return new EntityWarriorSkeleton(world);
            }
        },
        WORSHIPPER(12, "worshipper", "entity.riftflux.worshipper.name", 0x452A5A, 0xC17DFF) {
            EntityLiving create(World world) {
                return new EntityWorshipper(world);
            }
        },
        DARKSPIDER(13, "darkspider", "entity.riftflux.darkspider.name", 0x202020, 0x6A3FA0) {
            EntityLiving create(World world) {
                return new EntityDarkSpider(world);
            }
        },
        YETI(14, "yeti", "entity.riftflux.yeti.name", 0xEAF8FF, 0x87BBD1) {
            EntityLiving create(World world) {
                return new EntityYeti(world);
            }
        };

        private final int metadata;
        private final String name;
        private final String displayKey;
        private final int primaryColor;
        private final int secondaryColor;

        SpawnType(int metadata, String name, String displayKey, int primaryColor, int secondaryColor) {
            this.metadata = metadata;
            this.name = name;
            this.displayKey = displayKey;
            this.primaryColor = primaryColor;
            this.secondaryColor = secondaryColor;
        }

        abstract EntityLiving create(World world);

        static SpawnType byMetadata(int metadata) {
            SpawnType[] values = values();
            if (metadata < 0 || metadata >= values.length) {
                return values[0];
            }
            return values[metadata];
        }
    }
}
