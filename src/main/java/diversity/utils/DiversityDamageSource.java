/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.EntityDamageSourceIndirect
 */
package diversity.utils;

import diversity.entity.EntityDart;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;

public class DiversityDamageSource {
    public static DamageSource causeDartDamage(EntityDart p_76353_0_, Entity p_76353_1_) {
        return new EntityDamageSourceIndirect("dart", (Entity)p_76353_0_, p_76353_1_).setProjectile();
    }
}

