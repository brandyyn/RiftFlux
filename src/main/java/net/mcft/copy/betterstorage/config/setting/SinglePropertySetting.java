package net.mcft.copy.betterstorage.config.setting;

import net.mcft.copy.betterstorage.config.Config;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.common.config.Property.Type;
import cpw.mods.fml.client.config.ConfigGuiType;

public abstract class SinglePropertySetting<T> extends Setting<T> {
	
	private Property property;
	
	public SinglePropertySetting(Config config, String fullName, T defaultValue, ConfigGuiType type, String langKey) {
		super(config, fullName, defaultValue, type, langKey);
	}
	
	public SinglePropertySetting(Config config, String fullName, T defaultValue, ConfigGuiType type) {
		super(config, fullName, defaultValue, type);
	}
	
	protected Property getProperty(Configuration config) {
		if (property == null)
			property = config.get(this.config.getForgeCategory(category), name, String.valueOf(defaultValue), comment, getPropertyType());
		return property;
	}

	String getForgeComment() {
		return getProperty(config.forgeConfig).comment;
	}
	
	protected abstract Type getPropertyType();
	
}
