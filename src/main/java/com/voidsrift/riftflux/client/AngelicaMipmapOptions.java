package com.voidsrift.riftflux.client;

import com.google.common.collect.ImmutableList;
import me.jellysquid.mods.sodium.client.gui.options.Option;
import me.jellysquid.mods.sodium.client.gui.options.OptionGroup;
import me.jellysquid.mods.sodium.client.gui.options.OptionPage;
import net.minecraft.client.resources.I18n;

/** Shared filtering for Angelica's Sodium and optional NotFine option pages. */
public final class AngelicaMipmapOptions {
    private AngelicaMipmapOptions() {}

    public static OptionPage removeMipmapControl(OptionPage page) {
        String mipmapName = I18n.format("options.mipmapLevels");
        ImmutableList.Builder<OptionGroup> groups = ImmutableList.builder();
        for (OptionGroup group : page.getGroups()) {
            OptionGroup.Builder filtered = OptionGroup.createBuilder();
            int retained = 0;
            for (Option<?> option : group.getOptions()) {
                if (!mipmapName.equals(option.getName())) {
                    filtered.add(option);
                    retained++;
                }
            }
            if (retained > 0) {
                groups.add(filtered.build());
            }
        }
        return new OptionPage(page.getName(), groups.build());
    }
}
