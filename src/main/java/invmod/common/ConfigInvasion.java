package invmod.common;

import com.voidsrift.riftflux.ModConfig;
import it.unimi.dsi.fastutil.ints.Int2FloatMap;

/** Preserves the original API while persisting only to riftflux.cfg. */
public class ConfigInvasion extends Config {
  public void saveConfig(Int2FloatMap strengthOverrides, boolean debug) {
    ModConfig.config.save();
  }
}
