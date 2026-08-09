package net.mcft.copy.betterstorage.content;

import net.mcft.copy.betterstorage.addon.Addon;
import net.mcft.copy.betterstorage.entity.EntityCluckington;
import net.mcft.copy.betterstorage.entity.EntityFrienderman;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;

public final class BetterStorageEntities {
	
	private BetterStorageEntities() {  }
	
	public static void register() {
		
		RiftFluxEntityRegistry.registerModEntity(EntityFrienderman.class, "Frienderman", com.voidsrift.riftflux.riftflux.instance, 64, 4, true);
		RiftFluxEntityRegistry.registerModEntity(EntityCluckington.class, "Cluckington", com.voidsrift.riftflux.riftflux.instance, 64, 4, true);
		
		Addon.registerEntitesAll();
		
	}
	
}
