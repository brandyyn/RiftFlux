package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

final class OccultSteamGear {
    private static final int JET_INTERVAL = 5;

    private OccultSteamGear() {}

    static Item register(Item plate) {
        Item steamthrower = new Sprayer(false);
        Item flamethrower = new Sprayer(true);
        GameRegistry.registerItem(steamthrower, "occultwhispers_steamthrower");
        GameRegistry.registerItem(flamethrower, "occultwhispers_flamethrower");
        GameRegistry.addRecipe(new ItemStack(flamethrower), "DDD", "ISF", "IBI",
                'I', plate, 'S', steamthrower, 'F', Items.flint_and_steel, 'B', Blocks.stone_button, 'D', Items.diamond);
        Block forge = new WorkshopForge(plate, OccultWorkshopTools.register(plate, steamthrower));
        GameRegistry.registerBlock(forge, WorkshopItem.class, "occultwhispers_workshop_forge");
        GameRegistry.addRecipe(new ItemStack(forge), "LLL", "III", "III", 'I', plate, 'L', Items.leather);
        return flamethrower;
    }

    private static final class Sprayer extends Item {
        private static final String STEAM = "SteamUnits";
        private final boolean flame;
        private final String description;

        Sprayer(boolean flame) {
            this.flame = flame;
            String id = flame ? "flamethrower" : "steamthrower";
            description = "tooltip.riftflux.occultwhispers." + id;
            setUnlocalizedName("riftflux.occultwhispers." + id);
            setTextureName("riftflux:occultwhispers/" + id);
            setCreativeTab(CreativeTabs.tabTools);
            setMaxStackSize(1);
            setFull3D();
        }

        static int stored(ItemStack stack) {
            return stack.hasTagCompound() ? Math.max(0, Math.min(600, stack.getTagCompound().getInteger(STEAM))) : 0;
        }

        private static void setStored(ItemStack stack, int value) {
            if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
            stack.getTagCompound().setInteger(STEAM, value);
        }

        @Override
        public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
            if (!(entity instanceof EntityPlayer) || entity.worldObj.isRemote || !entity.isSneaking()
                    || stored(stack) != 0) return false;
            EntityPlayer player = (EntityPlayer) entity;
            if (!loadCapsule(player)) return false;
            setStored(stack, 600);
            return true;
        }

        @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.bow; }
        @Override public int getMaxItemUseDuration(ItemStack stack) { return 72000; }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (stored(stack) > 0 || player.capabilities.isCreativeMode) {
                player.setItemInUse(stack, getMaxItemUseDuration(stack));
            } else if (!world.isRemote) {
                CultStatue.tell(player, "steam.sprayer_empty");
            }
            return stack;
        }

        @Override
        public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
            if (player.worldObj.isRemote || remaining % JET_INTERVAL != 1) return;
            int left = stored(stack);
            if (left == 0 && !player.capabilities.isCreativeMode) {
                player.stopUsingItem();
                return;
            }
            WorldServer world = (WorldServer) player.worldObj;
            // One visible pulse per quarter second replaces streams of mostly redundant projectiles.
            if (!player.capabilities.isCreativeMode) setStored(stack, Math.max(0, left - JET_INTERVAL));
            EntityLivingBase target = ChthonicKnife.lookedAt(world, player, flame ? 12 : 16);
            boolean repaired = !flame && target instanceof OccultAutomaton
                    && ((OccultAutomaton) target).repairWithSteam(player);
            if (!repaired && target != null
                    && target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(player, player), flame ? 1 : 2)) {
                target.setFire(flame ? 7 : 2);
            }
            Vec3 look = player.getLookVec();
            world.func_147487_a(flame ? "flame" : "explode", player.posX + look.xCoord * 0.8,
                    player.posY + player.getEyeHeight() + look.yCoord * 0.8, player.posZ + look.zCoord * 0.8,
                    5, 0.1, 0.1, 0.1, 0.04);
            if (remaining % 20 == 1) world.playSoundAtEntity(player, "random.fizz", 0.35F, 1);
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocalFormatted("tooltip.riftflux.occultwhispers.sprayer_reload", stored(stack)));
            lines.add(StatCollector.translateToLocal(description));
        }
    }

    static boolean loadCapsule(EntityPlayer player) {
        if (!player.capabilities.isCreativeMode) {
            for (int i = 0; i < player.inventory.mainInventory.length; i++) {
                ItemStack capsule = player.inventory.mainInventory[i];
                if (capsule == null || capsule.getItem() != OccultSteam.steamCapsule || capsule.getItemDamage() != 0) continue;
                player.inventory.decrStackSize(i, 1);
                OccultSteam.give(player, new ItemStack(OccultSteam.steamCapsule, 1, 600));
                player.worldObj.playSoundAtEntity(player, "tile.piston.out", 0.7F, 1);
                return true;
            }
            return false;
        }
        return true;
    }

    public static final class WorkshopItem extends ItemBlock {
        public WorkshopItem(Block block) { super(block); }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.workshop_forge"));
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.workshop_forge.parts"));
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.workshop_forge.selection"));
        }
    }

    private static final class WorkshopForge extends Block {
        private final Item[] components;
        private final OccultWorkshopTools.Blueprint[] blueprints;
        @SideOnly(Side.CLIENT)
        private IIcon topIcon;

        WorkshopForge(Item plate, OccultWorkshopTools.Blueprint[] blueprints) {
            super(Material.iron);
            components = new Item[]{plate, Items.redstone, OccultSteam.ironCapsule, Items.comparator, Items.leather,
                    Items.gunpowder, Items.coal, Items.snowball, Items.spider_eye};
            this.blueprints = blueprints;
            setHardness(4.0F);
            setBlockName("riftflux.occultwhispers.workshop_forge");
            setBlockTextureName("riftflux:occultwhispers/forge_side");
            setStepSound(soundTypeMetal);
            setCreativeTab(CreativeTabs.tabDecorations);
        }

        @Override @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister icons) {
            super.registerBlockIcons(icons);
            topIcon = icons.registerIcon("riftflux:occultwhispers/forge_top");
        }

        @Override @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            return side < 2 ? topIcon : blockIcon;
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                int side, float hitX, float hitY, float hitZ) {
            if (world.isRemote) return true;
            ItemStack held = player.getHeldItem();
            if (held == null || !(held.getItem() instanceof ForgeHammer)) {
                CultStatue.tell(player, "steam.forge_requirements");
                return true;
            }
            NBTTagCompound tag = held.getTagCompound();
            int selected = tag == null ? 0 : Math.floorMod(tag.getInteger("WorkshopRecipe"), blueprints.length);
            if (player.isSneaking()) {
                selected = (selected + 1) % blueprints.length;
                OccultWorkshopTools.tag(held).setInteger("WorkshopRecipe", selected);
                describe(player, blueprints[selected]);
                return true;
            }
            if (!world.canMineBlock(player, x, y, z) || !player.canPlayerEdit(x, y, z, side, held)) return true;
            OccultWorkshopTools.Blueprint craft = blueprints[selected];
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            if (!"hephaestus".equals(data.cult) || data.faith < craft.knowledge) {
                describe(player, craft);
                return true;
            }
            int[] stock = new int[components.length];
            for (ItemStack stack : player.inventory.mainInventory) {
                if (stack == null || stack.hasTagCompound() || stack.getItemDamage() != 0) continue;
                for (int i = 0; i < components.length; i++) {
                    if (stack.getItem() == components[i]) stock[i] += stack.stackSize;
                }
            }
            for (int i = 0; i < craft.parts.length; i++) {
                if (stock[i] < craft.parts[i]) {
                    describe(player, craft);
                    return true;
                }
            }
            if (!player.capabilities.isCreativeMode) {
                for (int i = 0; i < craft.parts.length; i++) {
                    int left = craft.parts[i];
                    for (int slot = 0; slot < player.inventory.mainInventory.length && left > 0; slot++) {
                        ItemStack stack = player.inventory.mainInventory[slot];
                        if (stack == null || stack.getItem() != components[i] || stack.hasTagCompound()
                                || stack.getItemDamage() != 0) continue;
                        int spent = Math.min(left, stack.stackSize);
                        player.inventory.decrStackSize(slot, spent);
                        left -= spent;
                    }
                }
            }
            OccultSteam.give(player, craft.result.copy());
            world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.anvil_use", 1, 1);
            return true;
        }

        private void describe(EntityPlayer player, OccultWorkshopTools.Blueprint craft) {
            net.minecraft.util.ChatComponentTranslation line = new net.minecraft.util.ChatComponentTranslation(
                    "chat.riftflux.occultwhispers.workshop.recipe", craft.result.getDisplayName(), craft.knowledge);
            for (int i = 0; i < craft.parts.length; i++) {
                if (craft.parts[i] != 0) line.appendSibling(new net.minecraft.util.ChatComponentTranslation(
                        "chat.riftflux.occultwhispers.workshop.part", craft.parts[i],
                        new ItemStack(components[i]).getDisplayName()));
            }
            player.addChatComponentMessage(line);
        }
    }
}
