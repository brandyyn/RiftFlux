package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.CaseInsensitiveString;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.UUID;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

/** Optional third-party ownership APIs are resolved once per configured class, never per tick. */
final class ConfiguredPetOwnership {
    private static final String[] GETTERS = {"getOwnerUUID", "getOwnerUuid", "getOwnerId", "getOwnerName", "getOwner"};
    private static final ClassValue<ConfiguredPetOwnership> RESOLVERS = new ClassValue<ConfiguredPetOwnership>() {
        @Override protected ConfiguredPetOwnership computeValue(Class<?> type) {
            Object id = EntityList.classToStringMapping.get(type);
            boolean configured = false;
            if (ModConfig.petRosterWhitelist != null) {
                for (String entry : ModConfig.petRosterWhitelist) {
                    if (entry != null && !entry.isEmpty()
                            && (CaseInsensitiveString.equals(entry, type.getName())
                            || (id instanceof String && CaseInsensitiveString.equals(entry, (String) id)))) {
                        configured = true;
                        break;
                    }
                }
            }
            if (configured) {
                for (String name : GETTERS) {
                    try {
                        Method method = type.getMethod(name);
                        if (java.lang.reflect.Modifier.isStatic(method.getModifiers())) continue;
                        Class<?> result = method.getReturnType();
                        if (result == UUID.class || result == String.class || EntityPlayer.class.isAssignableFrom(result)
                                || net.minecraft.entity.Entity.class == result
                                || EntityLivingBase.class == result) {
                            return new ConfiguredPetOwnership(MethodHandles.publicLookup().unreflect(method)
                                    .asType(MethodType.methodType(Object.class, Object.class)));
                        }
                    } catch (NoSuchMethodException absent) {
                        // Different mods expose different ownership APIs; an absent API does not grant ownership.
                    } catch (IllegalAccessException inaccessible) {
                        throw new IllegalStateException("Cannot access configured pet ownership: " + type.getName(), inaccessible);
                    }
                }
                cpw.mods.fml.common.FMLLog.warning("Pet Roster whitelist entity %s has no supported ownership getter", type.getName());
            }
            return new ConfiguredPetOwnership(null);
        }
    };
    private final MethodHandle getter;
    private ConfiguredPetOwnership(MethodHandle getter) { this.getter = getter; }

    static boolean supports(EntityLivingBase entity) {
        return entity != null && RESOLVERS.get(entity.getClass()).getter != null;
    }

    static UUID owner(EntityLivingBase entity) {
        MethodHandle getter = RESOLVERS.get(entity.getClass()).getter;
        if (getter == null) return null;
        Object value;
        try {
            value = (Object) getter.invokeExact((Object) entity);
        } catch (Throwable failure) {
            throw new IllegalStateException("Configured pet ownership getter failed: " + entity.getClass().getName(), failure);
        }
        if (value instanceof UUID) return (UUID) value;
        if (value instanceof EntityPlayer) return ((EntityPlayer) value).getUniqueID();
        return value instanceof String ? PetRosterService.resolveOwnerId(entity, (String) value) : null;
    }
}
