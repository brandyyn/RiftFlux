package com.voidsrift.riftflux.fairylights.connection;

import com.voidsrift.riftflux.fairylights.FairyLights;
import com.voidsrift.riftflux.fairylights.item.ItemConnection;
import com.voidsrift.riftflux.fairylights.tileentity.connection.Connection;
import net.minecraft.util.MathHelper;

public enum ConnectionType {
    FAIRY_LIGHTS() {
        @Override
        public ConnectionLogic createLogic(Connection connection) {
            return new ConnectionLogicFairyLights(connection);
        }

        @Override
        public ItemConnection getItem() {
            return FairyLights.fairyLights;
        }

        @Override
        public boolean isConnectionThis(Connection connection) {
            return connection.getLogic() instanceof ConnectionLogicFairyLights;
        }
    },
    GARLAND() {
        @Override
        public ConnectionLogic createLogic(Connection connection) {
            return new ConnectionLogicGarland(connection);
        }

        @Override
        public ItemConnection getItem() {
            return FairyLights.garland;
        }

        @Override
        public boolean isConnectionThis(Connection connection) {
            return connection.getLogic() instanceof ConnectionLogicGarland;
        }
    },
    TINSEL() {
        @Override
        public ConnectionLogic createLogic(Connection connection) {
            return new ConnectionLogicTinsel(connection);
        }

        @Override
        public ItemConnection getItem() {
            return FairyLights.tinsel;
        }

        @Override
        public boolean isConnectionThis(Connection connection) {
            return connection.getLogic() instanceof ConnectionLogicTinsel;
        }
    };

    private static final ConnectionType[] VALUES = values();

    public abstract ConnectionLogic createLogic(Connection connection);

    public abstract ItemConnection getItem();

    public abstract boolean isConnectionThis(Connection connection);

    public static ConnectionType[] all() {
        return VALUES;
    }

    public static ConnectionType from(int ordinal) {
        return VALUES[MathHelper.clamp_int(ordinal, 0, VALUES.length - 1)];
    }
}
