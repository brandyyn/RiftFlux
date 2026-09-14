package net.mcft.copy.betterstorage.config.setting;

import net.mcft.copy.betterstorage.config.Config;
import com.voidsrift.riftflux.util.RegistryIdGuard;
import net.minecraft.enchantment.Enchantment;

public class EnchantmentIdSetting extends IntegerSetting {
	
	public EnchantmentIdSetting(Config config, String fullName, Integer defaultId, String langKey) {
		super(config, fullName, defaultId, langKey);
		// EndlessIDs expands the enchantment registry to 32768 entries (0-32767).
		// The live registry is still checked when an enchantment is registered.
		setValidRange(0, 32767);
		setComment("Vanilla/Forge supports enchantment IDs 0-255; IDs above 255 require EndlessIDs or an equivalent ID-extension mod. EndlessIDs supports IDs 0-32767.");
		setHasComment(true);
		setRequiresMcRestart(true);
	}
	
	public int getFreeId() {
		Enchantment[] enchantments = Enchantment.enchantmentsList;
		int capacity = enchantments.length;
		if (capacity == 0)
			throw RegistryIdGuard.conflict("No enchantment IDs are available for BetterStorage " + fullName + ".");
		int id = value;
		if (id < 0 || id >= capacity)
			throw RegistryIdGuard.conflict("Invalid enchantment ID for BetterStorage " + fullName + ": " + id
					+ " is outside the live registry (0-" + (capacity - 1) + "). Set the configured ID to a valid value.");
		if (enchantments[id] != null) {
			throw RegistryIdGuard.conflict("Enchantment ID conflict for BetterStorage " + fullName
					+ ": id " + id + " is already occupied by "
					+ enchantments[id].getClass().getName() + ". Enchantment table size: "
					+ capacity + ". Set the configured ID to a free value.");
		}
		return value;
	}
	
}
