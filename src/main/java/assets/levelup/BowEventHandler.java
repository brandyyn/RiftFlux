/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.EventPriority
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.item.EnumAction
 *  net.minecraftforge.event.entity.EntityJoinWorldEvent
 *  net.minecraftforge.event.entity.player.PlayerUseItemEvent$Start
 */
package assets.levelup;

import assets.levelup.PlayerExtendedProperties;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.combat.RangedAttackHelper;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;

public final class BowEventHandler {
    public static final BowEventHandler INSTANCE = new BowEventHandler();

    private BowEventHandler() {
    }

    @SubscribeEvent(priority=EventPriority.LOW)
    public void onSpawn(EntityJoinWorldEvent event) {
        EntityPlayer shooter = RangedAttackHelper.getPlayerShooter(event.entity);
        if (shooter != null) {
            int archer = BowEventHandler.getArcherSkill(shooter);
            if (archer != 0) {
                double multiplier = 1.0D
                        + (double)archer
                        * (double)ModConfig.levelUpArcheryProjectileSpeedPercentPerPoint
                        / 100.0D;
                event.entity.motionX *= multiplier;
                event.entity.motionY *= multiplier;
                event.entity.motionZ *= multiplier;
            }
        }
    }

    @SubscribeEvent(priority=EventPriority.LOW)
    public void onBowUse(PlayerUseItemEvent.Start event) {
        int archer;
        if (event.item != null
                && event.item.getMaxStackSize() == 1
                && event.item.getItemUseAction() == EnumAction.bow
                && (archer = BowEventHandler.getArcherSkill(event.entityPlayer)) != 0) {
            int ticks = LevelUpTuning.steps(archer, ModConfig.levelUpArcheryDrawSpeedPointsPerTick);
            if (event.duration > ticks) {
                event.duration -= ticks;
            }
        }
    }

    public static int getArcherSkill(EntityPlayer player) {
        return PlayerExtendedProperties.getSkillFromIndex(player, 5);
    }
}
