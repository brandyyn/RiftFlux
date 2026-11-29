package net.mcft.copy.betterstorage.utils;


import net.minecraft.entity.Entity;
import net.minecraftforge.common.IExtendedEntityProperties;

public final class EntityUtils {
    private static final ClassValue<Identifier> IDENTIFIERS = new ClassValue<Identifier>() {
        @Override protected Identifier computeValue(Class<?> type) {
            try { return new Identifier((String) type.getField("identifier").get(null), null); }
            catch (ReflectiveOperationException e) { return new Identifier(null, e); }
        }
    };
    private static final class Identifier {
        final String value;
        final ReflectiveOperationException failure;
        Identifier(String value, ReflectiveOperationException failure) { this.value = value; this.failure = failure; }
    }

    private EntityUtils() {  }
	
	public static String getIdentifier(Class<? extends IExtendedEntityProperties> propertiesClass) {
        Identifier identifier = IDENTIFIERS.get(propertiesClass);
        if (identifier.failure != null) throw new Error(identifier.failure);
        return identifier.value;
	}
	
	public static <T extends IExtendedEntityProperties> T getProperties(Entity entity, Class<T> propertiesClass) {
		IExtendedEntityProperties properties = entity.getExtendedProperties(getIdentifier(propertiesClass));
		return (propertiesClass.isInstance(properties) ? (T)properties : null);
	}
	
	public static <T extends IExtendedEntityProperties> T createProperties(Entity entity, Class<T> propertiesClass) {
		try {
			T properties = com.voidsrift.riftflux.util.CachedConstructors.create(propertiesClass);
			entity.registerExtendedProperties(getIdentifier(propertiesClass), properties);
			return properties;
		} catch (Exception e) { throw new Error(e); }
	}
	
	public static <T extends IExtendedEntityProperties> T getOrCreateProperties(Entity entity, Class<T> propertiesClass) {
		T properties = getProperties(entity, propertiesClass);
		return ((properties != null) ? properties : createProperties(entity, propertiesClass));
	}
	
}
