package invmod.common.nexus;

import com.voidsrift.riftflux.ModConfig;
import invmod.common.mod_Invasion;
import invmod.common.entity.EntityIMLiving;
import invmod.common.entity.EntityIMZombie;
import invmod.common.util.RandomSelectionPool;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.entity.EntityList;
import net.minecraft.util.EnumChatFormatting;

public class IMWaveSpawner implements ISpawnerAccess {
	private final int MAX_SPAWN_TRIES = 20;
	private final int NORMAL_SPAWN_HEIGHT = 30;
	private final int MIN_SPAWN_POINTS_TO_KEEP = 15;
	private final int MIN_SPAWN_POINTS_TO_KEEP_BELOW_HEIGHT_CUTOFF = 20;
	private final int HEIGHT_CUTOFF = 35;
	private final float SPAWN_POINT_CULL_RATE = 0.3F;
	private SpawnPointContainer spawnPointContainer;
	private INexusAccess nexus;
	private MobBuilder mobBuilder;
	private Random rand;
	private Wave currentWave;
	private boolean active;
	private boolean waveComplete;
	private boolean spawnMode;
	private boolean debugMode;
	private int spawnRadius;
	private int currentWaveNumber;
	private int successfulSpawns;
	private long elapsed;
	private List<SpawnPoint> preparingSpawnPoints;
	private EntityIMZombie preparingProbe;
	private int preparingX;
	private int preparingY;
	private int preparingZ;
	private int preparingVertical;
	private int preparingRadiusOffset;
	private int preparingSymmetry;
	private boolean spawnPointsPrepared;

	public IMWaveSpawner(INexusAccess tileEntityNexus, int radius) {
		this.nexus = tileEntityNexus;
		this.active = false;
		this.waveComplete = false;
		this.spawnMode = true;
		this.debugMode = false;
		this.spawnRadius = radius;
		this.currentWaveNumber = 1;
		this.elapsed = 0L;
		this.successfulSpawns = 0;
		this.rand = new Random();
		this.spawnPointContainer = new SpawnPointContainer();
		this.mobBuilder = new MobBuilder();
	}

	public long getElapsedTime() {
		return this.elapsed;
	}

	public void setRadius(int radius) {
		if (radius > 8 && radius != this.spawnRadius) {
			this.spawnRadius = radius;
			invalidateSpawnPoints();
		}
	}

	public void beginNextWave(int waveNumber) throws WaveSpawnerException {
		Wave wave = IMWaveBuilder.generateMainInvasionWave(waveNumber);
		int firstEligibleWave = Integer.MAX_VALUE;
		boolean hasDemonEye = false;
		int demonEyeStartWave = ModConfig.invasionDemonEyeStartWave;
		int voidEyeStartWave = ModConfig.invasionDemonEyeT2StartWave;
		float demonEyeWeight = Math.max(0.0F, ModConfig.invasionDemonEyeT1RarityWeight);
		float voidEyeWeight = Math.max(0.0F, ModConfig.invasionDemonEyeT2RarityWeight);
		if ((demonEyeStartWave > 0 && waveNumber >= demonEyeStartWave && demonEyeWeight > 0.0F)
				|| (voidEyeStartWave > 0 && waveNumber >= voidEyeStartWave && voidEyeWeight > 0.0F)) {
			if (demonEyeStartWave > 0 && waveNumber >= demonEyeStartWave && demonEyeWeight > 0.0F) {
				firstEligibleWave = Math.min(firstEligibleWave, demonEyeStartWave);
				hasDemonEye = true;
			}
			if (voidEyeStartWave > 0 && waveNumber >= voidEyeStartWave && voidEyeWeight > 0.0F) {
				firstEligibleWave = Math.min(firstEligibleWave, voidEyeStartWave);
				hasDemonEye = true;
			}
		}
		if (hasDemonEye) {
			RandomSelectionPool<IEntityIMPattern> demonEyes = new RandomSelectionPool<IEntityIMPattern>();
			if (demonEyeStartWave > 0 && waveNumber >= demonEyeStartWave && demonEyeWeight > 0.0F) {
				demonEyes.addEntry(IMWaveBuilder.getPattern("demon_eye_t1"), demonEyeWeight);
			}
			if (voidEyeStartWave > 0 && waveNumber >= voidEyeStartWave && voidEyeWeight > 0.0F) {
				demonEyes.addEntry(IMWaveBuilder.getPattern("demon_eye_t2"), voidEyeWeight);
			}
			int demonEyeCount = Math.min(10, 2 + (waveNumber - firstEligibleWave) / 2);
			int spawnStart = Math.min(5000, Math.max(0, wave.getWaveTotalTime() - 1000));
			wave.addEntry(new WaveEntry(
					spawnStart,
					wave.getWaveTotalTime(),
					demonEyeCount,
					2000,
					demonEyes
			));
		}
		beginNextWave(wave);
	}

	public void beginNextWave(Wave wave) throws WaveSpawnerException {
		if (!this.active) {
			generateSpawnPoints();
		} else if (this.debugMode) {
			mod_Invasion.log("Successful spawns of last wave: " + this.successfulSpawns);
		}

		wave.resetWave();
		this.waveComplete = false;
		this.active = true;
		this.currentWave = wave;
		this.elapsed = 0L;
		this.successfulSpawns = 0;

		if (this.debugMode)
			mod_Invasion.log("Defined mobs this wave: " + getTotalDefinedMobsThisWave());
	}

	public void spawn(int elapsedMillis) throws WaveSpawnerException {
		this.elapsed += elapsedMillis;
		if ((this.waveComplete) || (!this.active)) {
			return;
		}

		if (this.spawnPointContainer.getNumberOfSpawnPoints(SpawnType.HUMANOID) < 10) {
			invalidateSpawnPoints();
			generateSpawnPoints();
			if (this.spawnPointContainer.getNumberOfSpawnPoints(SpawnType.HUMANOID) < 10) {
				throw new WaveSpawnerException("Not enough spawn points for type " + SpawnType.HUMANOID);
			}
		}
		this.currentWave.doNextSpawns(elapsedMillis, this);
		if (this.currentWave.isComplete())
			this.waveComplete = true;
	}

	public int resumeFromState(Wave wave, long elapsedTime, int radius) throws WaveSpawnerException {
		this.spawnRadius = radius;
		stop();
		beginNextWave(wave);

		setSpawnMode(false);
		int numberOfSpawns = 0;
		for (; this.elapsed < elapsedTime; this.elapsed += 100L) {
			numberOfSpawns += this.currentWave.doNextSpawns(100, this);
		}
		setSpawnMode(true);
		return numberOfSpawns;
	}

	public void resumeFromState(int waveNumber, long elapsedTime, int radius) throws WaveSpawnerException {
		this.spawnRadius = radius;
		stop();
		beginNextWave(waveNumber);

		setSpawnMode(false);
		for (; this.elapsed < elapsedTime; this.elapsed += 100L) {
			this.currentWave.doNextSpawns(100, this);
		}
		setSpawnMode(true);
	}

	public void stop() {
		this.active = false;
	}

	public boolean isActive() {
		return this.active;
	}

	public boolean isReady() {
		if ((!this.active) && (this.nexus != null) && (this.nexus.getWorld() != null)) {
			return true;
		}

		return false;
	}

	public void prepareSpawnPoints(int budget) {
		if (!ModConfig.invasionIncrementalSpawnPointPreparation
				|| budget <= 0 || this.active || this.spawnPointsPrepared
				|| this.nexus == null || this.nexus.getWorld() == null) {
			return;
		}
		advanceSpawnPointPreparation(budget);
	}

	private void advanceSpawnPointPreparation(int budget) {
		if (this.preparingSpawnPoints == null
				|| this.preparingX != this.nexus.getXCoord()
				|| this.preparingY != this.nexus.getYCoord()
				|| this.preparingZ != this.nexus.getZCoord()) {
			beginPreparingSpawnPoints();
		}

		int maxRadiusOffset = (int)(this.spawnRadius * 0.7D + 1.0D);
		while (budget > 0 && this.preparingVertical < 128) {
			if (this.preparingY + this.preparingVertical > 252) {
				advancePreparingVertical();
				continue;
			}
			int i = this.preparingRadiusOffset;
			int j = (int)Math.round(this.spawnRadius * Math.cos(Math.asin(i / this.spawnRadius)));
			int x;
			int z;
			switch (this.preparingSymmetry) {
				case 0: x = this.preparingX + i; z = this.preparingZ + j; break;
				case 1: x = this.preparingX + j; z = this.preparingZ + i; break;
				case 2: x = this.preparingX + i; z = this.preparingZ - j; break;
				case 3: x = this.preparingX + j; z = this.preparingZ - i; break;
				case 4: x = this.preparingX - i; z = this.preparingZ + j; break;
				case 5: x = this.preparingX - j; z = this.preparingZ + i; break;
				case 6: x = this.preparingX - i; z = this.preparingZ - j; break;
				default: x = this.preparingX - j; z = this.preparingZ - i; break;
			}
			addValidSpawn(this.preparingProbe, this.preparingSpawnPoints, x,
					this.preparingY + this.preparingVertical, z);
			budget--;
			if (++this.preparingSymmetry >= 8) {
				this.preparingSymmetry = 0;
				if (++this.preparingRadiusOffset > maxRadiusOffset) {
					advancePreparingVertical();
				}
			}
		}
		if (this.preparingVertical >= 128) {
			finishPreparingSpawnPoints();
		}
	}

	public boolean isWaveComplete() {
		return this.waveComplete;
	}

	public int getWaveDuration() {
		return this.currentWave.getWaveTotalTime();
	}

	public int getWaveRestTime() {
		return this.currentWave.getWaveBreakTime();
	}

	public int getSuccessfulSpawnsThisWave() {
		return this.successfulSpawns;
	}

	public int getTotalDefinedMobsThisWave() {
		return this.currentWave.getTotalMobAmount();
	}

	public void askForRespawn(EntityIMLiving entity) {
		if (this.spawnPointContainer.getNumberOfSpawnPoints(SpawnType.HUMANOID) > 10) {
			SpawnPoint spawnPoint = this.spawnPointContainer.getRandomSpawnPoint(SpawnType.HUMANOID);
			entity.setLocationAndAngles(spawnPoint.getXCoord(), spawnPoint.getYCoord(), spawnPoint.getZCoord(), 0.0F, 0.0F);
		}
	}

	public void sendSpawnAlert(String message, EnumChatFormatting color) {
		if (this.debugMode) {
			mod_Invasion.log(message);
		}
		mod_Invasion.sendMessageToPlayers(this.nexus.getBoundPlayers(), color, message);
	}

	public void noSpawnPointNotice() {
	}

	public void debugMode(boolean isOn) {
		this.debugMode = isOn;
	}

	public int getNumberOfPointsInRange(int minAngle, int maxAngle, SpawnType type) {
		return this.spawnPointContainer.getNumberOfSpawnPoints(type, minAngle, maxAngle);
	}

	public void setSpawnMode(boolean flag) {
		this.spawnMode = flag;
	}

	public void giveSpawnPoints(SpawnPointContainer spawnPointContainer) {
		this.spawnPointContainer = spawnPointContainer;
	}
	@Override
	public boolean attemptSpawn(EntityConstruct mobConstruct, int minAngle, int maxAngle) {
		if (this.nexus.getWorld() == null) {
			if (this.spawnMode) {
				return false;
			}
		}
		EntityIMLiving mob = this.mobBuilder.createMobFromConstruct(mobConstruct, this.nexus.getWorld(), this.nexus);
		if (mob == null) {
			mod_Invasion.log("Invalid entity construct");
			return false;
		}

		int spawnTries = getNumberOfPointsInRange(minAngle, maxAngle, SpawnType.HUMANOID);
		if (spawnTries > 20) {
			spawnTries = 20;
		}
		for (int j = 0; j < spawnTries; j++) {
			SpawnPoint spawnPoint;
			if (maxAngle - minAngle >= 360)
				spawnPoint = this.spawnPointContainer.getRandomSpawnPoint(SpawnType.HUMANOID);
			else {
				spawnPoint = this.spawnPointContainer.getRandomSpawnPoint(SpawnType.HUMANOID, minAngle, maxAngle);
			}
			if (spawnPoint == null) {
				return false;
			}
			if (!this.spawnMode) {
				this.successfulSpawns += 1;
				if (this.debugMode) {
					mod_Invasion.log("[Spawn] Time: " + this.currentWave.getTimeInWave() / 1000 + "  Type: " + mob.toString() + "  Coords: " + spawnPoint.getXCoord() + ", " + spawnPoint.getYCoord() + ", " + spawnPoint.getZCoord() + "  θ" + spawnPoint.getAngle() + "  Specified: " + minAngle + "," + maxAngle);
				}

				return true;
			}

			int spawnY = Math.min(252, spawnPoint.getYCoord() + mob.getPreferredSpawnHeightOffset());
			mob.setLocationAndAngles(spawnPoint.getXCoord(), spawnY, spawnPoint.getZCoord(), 0.0F, 0.0F);
			if (mob.getCanSpawnHere()) {
				this.successfulSpawns += 1;
				if (!this.nexus.getWorld().spawnEntityInWorld(mob)) {
					return false;
				}
				ConfiguredInvasionMobSpawner.spawnAlongside(mob, this.nexus, this.rand);
				if (this.debugMode) {
					mod_Invasion.log("[Spawn] Time: " + this.currentWave.getTimeInWave() / 1000 + "  Type: " + mob.toString() + "  Coords: " + mob.posX + ", " + mob.posY + ", " + mob.posZ + "  θ" + spawnPoint.getAngle() + "  Specified: " + minAngle + "," + maxAngle);
				}
				
				return true;
			}
		}
		mod_Invasion.log("Could not find valid spawn for '" + EntityList.getEntityString(mob) + "' after " + spawnTries + " tries");
		return false;
	}

	private void generateSpawnPoints() {
		if (this.nexus.getWorld() == null || this.spawnPointsPrepared) {
			return;
		}
		advanceSpawnPointPreparation(Integer.MAX_VALUE);
	}

	private void beginPreparingSpawnPoints() {
		this.preparingSpawnPoints = new ArrayList();
		this.preparingProbe = new EntityIMZombie(this.nexus.getWorld(), this.nexus);
		this.preparingX = this.nexus.getXCoord();
		this.preparingY = this.nexus.getYCoord();
		this.preparingZ = this.nexus.getZCoord();
		this.preparingVertical = 0;
		this.preparingRadiusOffset = 0;
		this.preparingSymmetry = 0;
	}

	private void advancePreparingVertical() {
		this.preparingVertical = this.preparingVertical > 0
				? this.preparingVertical * -1
				: this.preparingVertical * -1 + 1;
		this.preparingRadiusOffset = 0;
		this.preparingSymmetry = 0;
	}

	private void finishPreparingSpawnPoints() {
		List<SpawnPoint> spawnPoints = this.preparingSpawnPoints;
		int y = this.preparingY;
		if (spawnPoints.size() > 15) 
		{
			int i;
			int amountToRemove = (int) ((spawnPoints.size() - 15) * 0.3F);
			for (i = spawnPoints.size() - 1; i >= spawnPoints.size() - amountToRemove; i--) 
				{
				if (Math.abs(((SpawnPoint) spawnPoints.get(i)).getYCoord() - y) < 30) {
					break;
				}
			}
			for (; i >= 20; i--) 
			{
				SpawnPoint spawnPoint = (SpawnPoint) spawnPoints.get(i);
				if (spawnPoint.getYCoord() - y <= 35) {
					this.spawnPointContainer.addSpawnPointXZ(spawnPoint);
				}

			}
			for (; i >= 0; i--) {
				this.spawnPointContainer.addSpawnPointXZ((SpawnPoint) spawnPoints.get(i));
			}

		}

		mod_Invasion.log("Num. Spawn Points: " + Integer.toString(this.spawnPointContainer.getNumberOfSpawnPoints(SpawnType.HUMANOID)));
		this.preparingSpawnPoints = null;
		this.preparingProbe = null;
		this.spawnPointsPrepared = true;
	}

	private void invalidateSpawnPoints() {
		this.spawnPointContainer = new SpawnPointContainer();
		this.preparingSpawnPoints = null;
		this.preparingProbe = null;
		this.spawnPointsPrepared = false;
	}

	private void addValidSpawn(EntityIMLiving entity, List<SpawnPoint> spawnPoints, int x, int y, int z) {
		entity.setLocationAndAngles(x, y, z, 0.0F, 0.0F);
		if (entity.getCanSpawnHere()) {
			int angle = (int) (Math.atan2(this.nexus.getZCoord() - z, this.nexus.getXCoord() - x) * 180.0D / 3.141592653589793D);
			spawnPoints.add(new SpawnPoint(x, y, z, angle, SpawnType.HUMANOID));
		}
	}

	private void checkAddSpawn(EntityIMLiving entity, int x, int y, int z) {
		entity.setLocationAndAngles(x, y, z, 0.0F, 0.0F);
		if (entity.getCanSpawnHere()) {
			int angle = (int) (Math.atan2(this.nexus.getZCoord() - z, this.nexus.getXCoord() - x) * 180.0D / 3.141592653589793D);
			this.spawnPointContainer.addSpawnPointXZ(new SpawnPoint(x, y, z, angle, SpawnType.HUMANOID));
		}
	}
}
