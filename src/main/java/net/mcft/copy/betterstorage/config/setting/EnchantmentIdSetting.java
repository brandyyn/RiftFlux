package net.mcft.copy.betterstorage.config.setting;

import net.mcft.copy.betterstorage.BetterStorage;
import net.mcft.copy.betterstorage.config.Config;
import net.minecraft.enchantment.Enchantment;

public class EnchantmentIdSetting extends IntegerSetting {
	
	public EnchantmentIdSetting(Config config, String fullName, Integer defaultId, String langKey) {
		super(config, fullName, defaultId, langKey);
		// EndlessIDs expands the enchantment registry to 32768 entries (0-32767).
		// The live registry is still checked when an enchantment is registered.
		setValidRange(0, 32767);
		setHasComment(false);
		setRequiresMcRestart(true);
	}
	
	public int getFreeId() {
		Enchantment[] enchantments = Enchantment.enchantmentsList;
		int capacity = enchantments.length;
		if (capacity == 0)
			throw new RuntimeException("No enchantment IDs are available.");
		int id = value;
		if (id < 0 || id >= capacity)
			throw new RuntimeException("Configured enchantment ID " + id
					+ " for " + fullName + " is outside the live registry (0-" + (capacity - 1) + ").");
		for (int checked = 0; checked < capacity; checked++) {
			if (enchantments[id] == null)
				break;
			id++;
			if (id == capacity)
				id = 0;
		}
		if (enchantments[id] != null)
			throw new RuntimeException("No free enchantment ID found in the live registry.");
		if (id != value)
			BetterStorage.log.info(String.format("Enchantment ID %s for %s already used, using next free id %s instead.",
			                                     value, fullName, id));
		return value = id;
	}
	
}
