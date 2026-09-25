package com.voidsrift.riftflux.util;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

/** The shared RiftFlux configuration with corruption checks before Forge loads it. */
public final class RiftFluxConfiguration extends Configuration {
    private static final ThreadLocal<String> CONSTRUCTOR_LOAD = new ThreadLocal<String>();

    public RiftFluxConfiguration(File file) {
        super(prepareBeforeConstruction(file));
    }

    private static File prepareBeforeConstruction(File file) {
        RiftFluxConfigSafety.prepare(file);
        if (file != null) {
            CONSTRUCTOR_LOAD.set(file.getAbsolutePath());
        }
        return file;
    }

    @Override
    public void load() {
        File file = getConfigFile();
        String constructorLoad = CONSTRUCTOR_LOAD.get();
        if (constructorLoad != null && file != null && constructorLoad.equals(file.getAbsolutePath())) {
            CONSTRUCTOR_LOAD.remove();
        } else {
            RiftFluxConfigSafety.prepare(file);
        }
        super.load();
    }

    @Override
    public void save() {
        if (getConfigFile() != null && "riftflux.cfg".equalsIgnoreCase(getConfigFile().getName()) && !isChild) {
            RiftFluxConfigSafety.save(this);
            return;
        }
        super.save();
    }

}
