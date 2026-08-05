package invmod.common.entity;

import com.voidsrift.riftflux.ModConfig;
import invmod.common.nexus.INexusAccess;
import net.minecraft.world.World;

public class EntityIMVoidEye extends EntityIMDemonEye {
	public EntityIMVoidEye(World world) {
		this(world, null);
	}

	public EntityIMVoidEye(World world, INexusAccess nexus) {
		super(world, nexus);
		setName("Void Eye");
	}

	@Override
	protected float getConfiguredHealth() {
		return Math.max(1.0F, ModConfig.invasionDemonEyeT2Health);
	}

	@Override
	protected int getConfiguredNexusDamage() {
		return ModConfig.invasionDemonEyeT2NexusDamage;
	}

	@Override
	protected String[] getConfiguredDropEntries() {
		return ModConfig.invasionDemonEyeT2DropEntries;
	}

	@Override
	public String getSpecies() {
		return "Void Eye";
	}

	@Override
	public int getTier() {
		return 2;
	}

	@Override
	public String toString() {
		return "IMVoidEye-T2";
	}
}
