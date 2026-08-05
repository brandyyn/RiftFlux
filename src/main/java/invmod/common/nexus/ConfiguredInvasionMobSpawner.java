package invmod.common.nexus;

import com.voidsrift.riftflux.ModConfig;
import invmod.common.entity.EntityIMLiving;
import invmod.common.mod_Invasion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public final class ConfiguredInvasionMobSpawner {
	private static final String LINKED_TAG = "RiftFluxInvasionMob";
	private static final String NEXUS_X_TAG = "RiftFluxInvasionNexusX";
	private static final String NEXUS_Y_TAG = "RiftFluxInvasionNexusY";
	private static final String NEXUS_Z_TAG = "RiftFluxInvasionNexusZ";

	private static String[] cachedEntries;
	private static int cachedEntriesHash;
	private static List<SpawnRule> cachedRules = new ArrayList<SpawnRule>();

	private ConfiguredInvasionMobSpawner() {
	}

	public static void spawnAlongside(Entity anchor, INexusAccess nexus, Random random) {
		if (anchor == null || nexus == null || nexus.getWorld() == null || nexus.getWorld().isRemote) {
			return;
		}

		for (SpawnRule rule : getRules()) {
			if (random.nextDouble() >= rule.chance) {
				continue;
			}
			int count = rule.minimumGroup;
			if (rule.maximumGroup > rule.minimumGroup) {
				count += random.nextInt(rule.maximumGroup - rule.minimumGroup + 1);
			}
			for (int i = 0; i < count; ++i) {
				spawn(rule.entityId, anchor, nexus, random);
			}
		}
	}

	public static boolean isLinkedToNexus(Entity entity, INexusAccess nexus) {
		if (entity == null || nexus == null) {
			return false;
		}
		NBTTagCompound data = entity.getEntityData();
		return data.getBoolean(LINKED_TAG)
				&& data.getInteger(NEXUS_X_TAG) == nexus.getXCoord()
				&& data.getInteger(NEXUS_Y_TAG) == nexus.getYCoord()
				&& data.getInteger(NEXUS_Z_TAG) == nexus.getZCoord();
	}

	private static void spawn(String entityId, Entity anchor, INexusAccess nexus, Random random) {
		World world = nexus.getWorld();
		Entity created = EntityList.createEntityByName(entityId, world);
		if (!(created instanceof EntityLiving)) {
			if (created != null) {
				created.setDead();
			}
			mod_Invasion.log("Additional invasion mob is not a living mob or is not registered: " + entityId);
			return;
		}

		EntityLiving mob = (EntityLiving) created;
		boolean positioned = false;
		for (int attempt = 0; attempt < 8; ++attempt) {
			double distance = attempt == 0 ? 0.75D : 0.75D + random.nextDouble() * 2.25D;
			double angle = random.nextDouble() * Math.PI * 2.0D;
			double x = anchor.posX + Math.cos(angle) * distance;
			double z = anchor.posZ + Math.sin(angle) * distance;
			mob.setLocationAndAngles(x, anchor.posY, z, random.nextFloat() * 360.0F, 0.0F);
			if (world.checkNoEntityCollision(mob.boundingBox)
					&& world.getCollidingBoundingBoxes(mob, mob.boundingBox).isEmpty()
					&& !world.isAnyLiquid(mob.boundingBox)) {
				positioned = true;
				break;
			}
		}
		if (!positioned) {
			mob.setDead();
			return;
		}

		mob.onSpawnWithEgg(null);
		mob.func_110163_bv();
		if (mob instanceof EntityIMLiving) {
			((EntityIMLiving) mob).acquiredByNexus(nexus);
		}
		NBTTagCompound data = mob.getEntityData();
		data.setBoolean(LINKED_TAG, true);
		data.setInteger(NEXUS_X_TAG, nexus.getXCoord());
		data.setInteger(NEXUS_Y_TAG, nexus.getYCoord());
		data.setInteger(NEXUS_Z_TAG, nexus.getZCoord());
		if (!world.spawnEntityInWorld(mob)) {
			mob.setDead();
		}
	}

	private static List<SpawnRule> getRules() {
		String[] entries = ModConfig.invasionAdditionalMobSpawns;
		int hash = Arrays.hashCode(entries);
		if (entries != cachedEntries || hash != cachedEntriesHash) {
			cachedEntries = entries;
			cachedEntriesHash = hash;
			cachedRules = parseRules(entries);
		}
		return cachedRules;
	}

	private static List<SpawnRule> parseRules(String[] entries) {
		List<SpawnRule> rules = new ArrayList<SpawnRule>();
		if (entries == null) {
			return rules;
		}
		for (String raw : entries) {
			if (raw == null || raw.trim().isEmpty() || raw.trim().startsWith("#")) {
				continue;
			}
			String[] parts = raw.trim().split("\\|", -1);
			if (parts.length < 2 || parts[0].trim().isEmpty()) {
				mod_Invasion.log("Invalid additional invasion mob entry: " + raw);
				continue;
			}
			try {
				double chanceValue = Double.parseDouble(parts[1].trim());
				double chance = chanceValue <= 1.0D ? chanceValue : chanceValue / 100.0D;
				chance = Math.max(0.0D, Math.min(1.0D, chance));
				int minimum = 1;
				int maximum = 1;
				if (parts.length > 2 && !parts[2].trim().isEmpty()) {
					String[] group = parts[2].trim().split("-", 2);
					minimum = Math.max(1, Integer.parseInt(group[0].trim()));
					maximum = group.length > 1
							? Math.max(minimum, Integer.parseInt(group[1].trim()))
							: minimum;
				}
				if (chance > 0.0D) {
					rules.add(new SpawnRule(parts[0].trim(), chance, minimum, maximum));
				}
			} catch (NumberFormatException e) {
				mod_Invasion.log("Invalid additional invasion mob entry: " + raw);
			}
		}
		return rules;
	}

	private static final class SpawnRule {
		private final String entityId;
		private final double chance;
		private final int minimumGroup;
		private final int maximumGroup;

		private SpawnRule(String entityId, double chance, int minimumGroup, int maximumGroup) {
			this.entityId = entityId;
			this.chance = chance;
			this.minimumGroup = minimumGroup;
			this.maximumGroup = maximumGroup;
		}
	}
}
