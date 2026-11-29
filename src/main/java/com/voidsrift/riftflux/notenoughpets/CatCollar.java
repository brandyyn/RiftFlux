package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.net.RFNetwork;
import net.minecraft.block.BlockColored;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.WorldServer;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Dyeable cat collar (NotEnoughPets), added to the vanilla ocelot by MixinEntityOcelot_CatBreeds. The colour is a
 * wool colour index like the wolf's collar, saved in NBT and sent by {@link MsgPetAppearance}.
 */
public interface CatCollar {
    /** Red, the wolf's default collar colour. */
    int DEFAULT_COLOR = 14;
    String NBT_KEY = "RiftFluxCollarColor";
    /** Ore dictionary dye names in dye-metadata order (black is 0); the wool colour is 15 minus the index. */
    String[] DYE_ORES = {"dyeBlack", "dyeRed", "dyeGreen", "dyeBrown", "dyeBlue", "dyePurple", "dyeCyan",
            "dyeLightGray", "dyeGray", "dyePink", "dyeLime", "dyeYellow", "dyeLightBlue", "dyeMagenta", "dyeOrange",
            "dyeWhite"};

    int riftflux$getCollarColor();

    void riftflux$setCollarColor(int color);

    /** Wool colour of a dye (vanilla or ore dictionary), or -1 when {@code stack} is not a dye. */
    static int dyeColor(ItemStack stack) {
        if (stack == null) return -1;
        if (stack.getItem() == Items.dye) return BlockColored.func_150032_b(stack.getItemDamage());
        for (int oreId : OreDictionary.getOreIDs(stack)) {
            String name = OreDictionary.getOreName(oreId);
            for (int i = 0; i < DYE_ORES.length; i++) {
                if (DYE_ORES[i].equals(name)) return 15 - i;
            }
        }
        return -1;
    }

    /** Server: sets the collar colour and tells clients already tracking the cat. */
    static void set(EntityOcelot cat, int color) {
        ((CatCollar) cat).riftflux$setCollarColor(color);
        if (cat.worldObj instanceof WorldServer) {
            ((WorldServer) cat.worldObj).getEntityTracker().func_151247_a(cat,
                    RFNetwork.CH.getPacketFrom(new MsgPetAppearance(cat.getEntityId(), MsgPetAppearance.CAT_COLLAR, color)));
        }
    }
}
