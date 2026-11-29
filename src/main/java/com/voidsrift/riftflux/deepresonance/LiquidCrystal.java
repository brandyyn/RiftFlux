package com.voidsrift.riftflux.deepresonance;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/**
 * Resonating liquid crystal (RCL). Its four characteristics (0..1) live in the fluid stack tag and mix by volume when
 * two stacks merge.
 */
public final class LiquidCrystal {
    public static final String QUALITY = "quality";
    public static final String PURITY = "purity";
    public static final String STRENGTH = "strength";
    public static final String EFFICIENCY = "efficiency";

    public static Fluid fluid;

    private LiquidCrystal() {
    }

    static void register() {
        fluid = new Fluid("riftflux_liquid_crystal").setLuminosity(8).setUnlocalizedName("riftflux.deepresonance.liquid_crystal");
        if (!FluidRegistry.registerFluid(fluid)) {
            fluid = FluidRegistry.getFluid("riftflux_liquid_crystal");
        }
    }

    public static boolean is(FluidStack stack) {
        return stack != null && fluid != null && stack.getFluid() == fluid;
    }

    public static FluidStack make(int amount, float quality, float purity, float strength, float efficiency) {
        FluidStack stack = new FluidStack(fluid, amount);
        stack.tag = new NBTTagCompound();
        stack.tag.setFloat(QUALITY, quality);
        stack.tag.setFloat(PURITY, purity);
        stack.tag.setFloat(STRENGTH, strength);
        stack.tag.setFloat(EFFICIENCY, efficiency);
        return stack;
    }

    public static float get(FluidStack stack, String key) {
        return stack == null || stack.tag == null ? 0.0F : stack.tag.getFloat(key);
    }

    /** Mixes {@code added} (amount {@code addedAmount}) into {@code target}, which already holds {@code targetAmount}. */
    public static void mixInto(FluidStack target, int targetAmount, FluidStack added, int addedAmount) {
        if (target.tag == null) {
            target.tag = new NBTTagCompound();
        }
        int total = targetAmount + addedAmount;
        float f = total <= 0 ? 0.0F : addedAmount / (float) total;
        mix(target, added, QUALITY, f);
        mix(target, added, PURITY, f);
        mix(target, added, STRENGTH, f);
        mix(target, added, EFFICIENCY, f);
    }

    private static void mix(FluidStack target, FluidStack added, String key, float f) {
        target.tag.setFloat(key, (1.0F - f) * target.tag.getFloat(key) + f * get(added, key));
    }
}
