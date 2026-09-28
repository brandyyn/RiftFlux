package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;

/**
 * Projectile sprites stitched into the item atlas without registering an item for each. The 1.2.5 mod drew its
 * bolts with icon-only items (RayRay, ShrinkShrink, Bullet); the port keeps the sprites and drops those items.
 */
@SideOnly(Side.CLIENT)
public final class CreepsProjectileIcons {
    public enum Sprite {
        /** Ray gun bolt (1.2.5 RayRay). */
        RAY("rayray"),
        /** Shrink and grow bolts (1.2.5 ShrinkShrink). */
        SHRINK("partshrink"),
        /** Gun bullet (1.2.5 Bullet item sprite). */
        BULLET("bullet"),
        /** Extinguisher foam. */
        SMOKE("smoke");

        private final String texture;
        private IIcon icon;

        Sprite(String texture) {
            this.texture = texture;
        }

        /** Null until the item atlas has been stitched. */
        public IIcon getIcon() {
            return icon;
        }
    }

    private static final Sprite[] SPRITES = Sprite.values();

    @SubscribeEvent
    public void onTextureStitch(TextureStitchEvent.Pre event) {
        // Map type 1 is the item atlas.
        if (event.map.getTextureType() != 1) {
            return;
        }
        for (Sprite sprite : SPRITES) {
            sprite.icon = event.map.registerIcon(MoreCreeps.prefix(sprite.texture));
        }
    }
}
