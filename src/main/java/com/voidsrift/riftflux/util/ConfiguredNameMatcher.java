package com.voidsrift.riftflux.util;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;

public final class ConfiguredNameMatcher {
    private static final Hash.Strategy<String> CASE_INSENSITIVE_STRATEGY = new Hash.Strategy<String>() {
        @Override
        public int hashCode(String value) {
            if (value == null) {
                return 0;
            }
            int hash = 0;
            for (int i = 0; i < value.length(); i++) {
                char c = Character.toLowerCase(Character.toUpperCase(value.charAt(i)));
                hash = 31 * hash + c;
            }
            return hash;
        }

        @Override
        public boolean equals(String left, String right) {
            return left == right || left != null && right != null && left.equalsIgnoreCase(right);
        }
    };

    private final boolean ignoreComments;
    private volatile Cache cache = new Cache(null, new ObjectOpenCustomHashSet<String>(CASE_INSENSITIVE_STRATEGY));

    public ConfiguredNameMatcher() {
        this(false);
    }

    public ConfiguredNameMatcher(boolean ignoreComments) {
        this.ignoreComments = ignoreComments;
    }

    public boolean matches(String candidate, String[] configuredNames) {
        if (candidate == null || configuredNames == null) {
            return false;
        }

        if (candidate.length() == 0) {
            return false;
        }
        if (candidate.charAt(0) <= ' ' || candidate.charAt(candidate.length() - 1) <= ' ') {
            candidate = candidate.trim();
            if (candidate.length() == 0) {
                return false;
            }
        }

        return getCache(configuredNames).names.contains(candidate);
    }

    public boolean isEmpty(String[] configuredNames) {
        return configuredNames == null || getCache(configuredNames).names.isEmpty();
    }

    private Cache getCache(String[] configuredNames) {
        Cache current = this.cache;
        return current.source == configuredNames ? current : rebuild(configuredNames);
    }

    private synchronized Cache rebuild(String[] configuredNames) {
        Cache current = this.cache;
        if (current.source == configuredNames) {
            return current;
        }

        ObjectOpenCustomHashSet<String> names = new ObjectOpenCustomHashSet<String>(CASE_INSENSITIVE_STRATEGY);
        for (int i = 0; i < configuredNames.length; i++) {
            String configuredName = configuredNames[i];
            if (configuredName != null) {
                configuredName = configuredName.trim();
                if (configuredName.length() != 0 && (!this.ignoreComments || configuredName.charAt(0) != '#')) {
                    names.add(configuredName);
                }
            }
        }
        current = new Cache(configuredNames, names);
        this.cache = current;
        return current;
    }

    private static final class Cache {
        private final String[] source;
        private final ObjectOpenCustomHashSet<String> names;

        private Cache(String[] source, ObjectOpenCustomHashSet<String> names) {
            this.source = source;
            this.names = names;
        }
    }
}
