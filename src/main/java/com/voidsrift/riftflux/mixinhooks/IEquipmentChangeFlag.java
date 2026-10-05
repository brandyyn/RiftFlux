package com.voidsrift.riftflux.mixinhooks;

/** Implemented on every living entity by the equipment check mixin; marks that a mob's equipment was just set. */
public interface IEquipmentChangeFlag {
    void riftflux$markEquipmentChanged();
}
