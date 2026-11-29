package com.voidsrift.riftflux.compat.waila;

import com.voidsrift.riftflux.deepresonance.LiquidCrystal;
import com.voidsrift.riftflux.deepresonance.generator.GeneratorNetwork;
import com.voidsrift.riftflux.deepresonance.generator.TileGenerator;
import com.voidsrift.riftflux.deepresonance.tile.TileCrystal;
import com.voidsrift.riftflux.deepresonance.tile.TileTank;
import java.util.List;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;

/**
 * Deep Resonance WAILA lines: crystal stats and output, generator network energy, tank contents and liquid crystal
 * characteristics. The server sends the values with the WAILA NBT request (the original used its own packets).
 */
public class DeepResonanceWailaProvider implements IWailaDataProvider {
    private static final String TAG = "riftfluxDR";

    @Override
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return null;
    }

    @Override
    public List<String> getWailaHead(ItemStack stack, List<String> tip, IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return tip;
    }

    @Override
    public List<String> getWailaBody(ItemStack stack, List<String> tip, IWailaDataAccessor accessor, IWailaConfigHandler config) {
        NBTTagCompound root = accessor.getNBTData();
        if (root == null || !root.hasKey(TAG)) {
            return tip;
        }
        NBTTagCompound tag = root.getCompoundTag(TAG);
        TileEntity te = accessor.getTileEntity();
        if (te instanceof TileCrystal) {
            tip.add(EnumChatFormatting.GREEN + StatCollector.translateToLocalFormatted("riftflux.deepresonance.crystal.stats",
                    f(tag.getFloat("strength")), f(tag.getFloat("efficiency")), f(tag.getFloat("purity"))));
            tip.add(EnumChatFormatting.YELLOW + StatCollector.translateToLocalFormatted("riftflux.deepresonance.waila.crystal_power",
                    f(tag.getFloat("power")), tag.getInteger("rf")));
        } else if (te instanceof TileGenerator) {
            tip.add(EnumChatFormatting.GREEN + StatCollector.translateToLocalFormatted("riftflux.deepresonance.waila.generator",
                    tag.getInteger("energy"), tag.getInteger("max"), tag.getInteger("rf")));
        } else if (te instanceof TileTank) {
            String mode = "riftflux.deepresonance.waila.mode." + ((TileTank) te).getSideMode(accessor.getSide().ordinal());
            tip.add(StatCollector.translateToLocal(mode));
            if (tag.hasKey("fluid")) {
                tip.add(EnumChatFormatting.GREEN + StatCollector.translateToLocalFormatted("riftflux.deepresonance.waila.tank",
                        tag.getString("fluid"), tag.getInteger("amount"), tag.getInteger("capacity")));
            }
            if (tag.hasKey(LiquidCrystal.QUALITY)) {
                tip.add(EnumChatFormatting.YELLOW + StatCollector.translateToLocalFormatted("riftflux.deepresonance.waila.liquid",
                        f(tag.getFloat(LiquidCrystal.QUALITY) * 100), f(tag.getFloat(LiquidCrystal.PURITY) * 100),
                        f(tag.getFloat(LiquidCrystal.STRENGTH) * 100), f(tag.getFloat(LiquidCrystal.EFFICIENCY) * 100)));
            }
        }
        return tip;
    }

    @Override
    public List<String> getWailaTail(ItemStack stack, List<String> tip, IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return tip;
    }

    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity te, NBTTagCompound tag, World world, int x, int y, int z) {
        NBTTagCompound out = new NBTTagCompound();
        if (te instanceof TileCrystal) {
            TileCrystal crystal = (TileCrystal) te;
            out.setFloat("strength", crystal.getStrength());
            out.setFloat("efficiency", crystal.getEfficiency());
            out.setFloat("purity", crystal.getPurity());
            out.setFloat("power", crystal.getPower());
            out.setInteger("rf", crystal.getRfPerTick());
        } else if (te instanceof TileGenerator) {
            GeneratorNetwork.Network network = ((TileGenerator) te).getNetwork();
            if (network != null) {
                out.setInteger("energy", network.energy);
                out.setInteger("max", network.maxEnergy());
                out.setInteger("rf", network.lastRfPerTick);
            }
        } else if (te instanceof TileTank) {
            TileTank tank = (TileTank) te;
            FluidStack fluid = tank.getFluid();
            if (fluid != null) {
                out.setString("fluid", fluid.getLocalizedName());
                out.setInteger("amount", fluid.amount);
                out.setInteger("capacity", tank.getCapacity());
                if (LiquidCrystal.is(fluid)) {
                    out.setFloat(LiquidCrystal.QUALITY, LiquidCrystal.get(fluid, LiquidCrystal.QUALITY));
                    out.setFloat(LiquidCrystal.PURITY, LiquidCrystal.get(fluid, LiquidCrystal.PURITY));
                    out.setFloat(LiquidCrystal.STRENGTH, LiquidCrystal.get(fluid, LiquidCrystal.STRENGTH));
                    out.setFloat(LiquidCrystal.EFFICIENCY, LiquidCrystal.get(fluid, LiquidCrystal.EFFICIENCY));
                }
            }
        } else {
            return tag;
        }
        NBTTagCompound result = tag == null ? new NBTTagCompound() : tag;
        result.setTag(TAG, out);
        return result;
    }

    private static String f(float value) {
        return String.format("%.1f", value);
    }
}
