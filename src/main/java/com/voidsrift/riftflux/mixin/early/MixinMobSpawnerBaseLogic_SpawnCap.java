package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.spawner.MobSpawnerCapConfig;
import com.voidsrift.riftflux.spawner.MobSpawnerCapState;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobSpawnerBaseLogic.class)
public abstract class MixinMobSpawnerBaseLogic_SpawnCap implements MobSpawnerCapState {
    @Unique
    private static final String RIFTFLUX_SPAWNED_MOBS_KEY = "RiftFluxSpawnedMobs";
    @Unique
    private static final String RIFTFLUX_SPAWN_CAP_KEY = "RiftFluxSpawnCap";

    @Unique
    private int riftflux$spawnedMobCount;
    @Unique
    private int riftflux$syncedSpawnCap;
    @Unique
    private Entity riftflux$currentPrimaryEntity;
    @Unique
    private boolean riftflux$rejectCurrentSpawnUnit;
    @Unique
    private boolean riftflux$stateChanged;
    @Unique
    private boolean riftflux$depleted;

    @Shadow
    public int spawnDelay;

    @Shadow
    public abstract World getSpawnerWorld();

    @Shadow
    public abstract int getSpawnerX();

    @Shadow
    public abstract int getSpawnerY();

    @Shadow
    public abstract int getSpawnerZ();

    @Shadow
    public abstract String getEntityNameToSpawn();

    @Inject(method = "updateSpawner", at = @At("HEAD"), cancellable = true)
    private void riftflux$removeAlreadyDepletedSpawner(CallbackInfo callbackInfo) {
        World world = this.getSpawnerWorld();
        // The count only matters when the spawner is about to spawn; skip the tile entity and config lookups on
        // every other tick.
        if (world == null || world.isRemote || this.spawnDelay > 0) {
            return;
        }
        TileEntityMobSpawner owner = this.riftflux$getOwningBlockSpawner(world);
        if (owner == null || world.isRemote) {
            return;
        }

        int cap = this.riftflux$refreshCap();
        if (cap > 0 && this.riftflux$spawnedMobCount >= cap) {
            this.riftflux$removeSpawner(world);
            callbackInfo.cancel();
        }
    }

    @Inject(method = "updateSpawner", at = @At("RETURN"))
    private void riftflux$finishSpawnerUpdate(CallbackInfo callbackInfo) {
        // Nothing to save or remove unless this tick spawned something.
        if (!this.riftflux$stateChanged && !this.riftflux$depleted) {
            return;
        }
        World world = this.getSpawnerWorld();
        TileEntityMobSpawner owner = this.riftflux$getOwningBlockSpawner(world);
        if (owner == null || world.isRemote) {
            this.riftflux$stateChanged = false;
            this.riftflux$depleted = false;
            return;
        }

        int cap = this.riftflux$refreshCap();
        if (this.riftflux$depleted || cap > 0 && this.riftflux$spawnedMobCount >= cap) {
            this.riftflux$removeSpawner(world);
        } else if (this.riftflux$stateChanged) {
            owner.markDirty();
            world.markBlockForUpdate(this.getSpawnerX(), this.getSpawnerY(), this.getSpawnerZ());
        }
        this.riftflux$stateChanged = false;
        this.riftflux$depleted = false;
    }

    @Inject(method = "func_98265_a", at = @At("HEAD"))
    private void riftflux$beginSpawnUnit(Entity entity, CallbackInfoReturnable<Entity> callbackInfo) {
        this.riftflux$currentPrimaryEntity = entity;
        this.riftflux$rejectCurrentSpawnUnit = false;
    }

    @Redirect(
            method = "func_98265_a",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"
            )
    )
    private boolean riftflux$countSuccessfulSpawnerMob(World world, Entity entity) {
        TileEntityMobSpawner owner = this.riftflux$getOwningBlockSpawner(world);
        if (owner == null || world.isRemote) {
            return world.spawnEntityInWorld(entity);
        }
        if (this.riftflux$rejectCurrentSpawnUnit) {
            return false;
        }
        if (entity != this.riftflux$currentPrimaryEntity) {
            return world.spawnEntityInWorld(entity);
        }

        int cap = this.riftflux$refreshCap();
        if (cap > 0 && this.riftflux$spawnedMobCount >= cap) {
            this.riftflux$rejectCurrentSpawnUnit = true;
            this.riftflux$depleted = true;
            return false;
        }

        boolean added = world.spawnEntityInWorld(entity);
        if (added) {
            if (this.riftflux$spawnedMobCount < Integer.MAX_VALUE) {
                this.riftflux$spawnedMobCount++;
            }
            this.riftflux$stateChanged = true;
            owner.markDirty();
            if (cap > 0 && this.riftflux$spawnedMobCount >= cap) {
                this.riftflux$depleted = true;
            }
        }
        return added;
    }

    @Inject(method = "func_98265_a", at = @At("RETURN"))
    private void riftflux$finishSpawnUnit(Entity entity, CallbackInfoReturnable<Entity> callbackInfo) {
        this.riftflux$currentPrimaryEntity = null;
        this.riftflux$rejectCurrentSpawnUnit = false;
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void riftflux$readSpawnCapState(NBTTagCompound tag, CallbackInfo callbackInfo) {
        this.riftflux$spawnedMobCount = tag.hasKey(RIFTFLUX_SPAWNED_MOBS_KEY, 99)
                ? Math.max(0, tag.getInteger(RIFTFLUX_SPAWNED_MOBS_KEY))
                : 0;
        this.riftflux$syncedSpawnCap = tag.hasKey(RIFTFLUX_SPAWN_CAP_KEY, 99)
                ? Math.max(0, tag.getInteger(RIFTFLUX_SPAWN_CAP_KEY))
                : 0;
    }

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    private void riftflux$writeSpawnCapState(NBTTagCompound tag, CallbackInfo callbackInfo) {
        World world = this.getSpawnerWorld();
        if (this.riftflux$getOwningBlockSpawner(world) == null) {
            return;
        }
        if (!world.isRemote) {
            this.riftflux$syncedSpawnCap = MobSpawnerCapConfig.getCap(this.getEntityNameToSpawn());
        }
        tag.setInteger(RIFTFLUX_SPAWNED_MOBS_KEY, this.riftflux$spawnedMobCount);
        tag.setInteger(RIFTFLUX_SPAWN_CAP_KEY, this.riftflux$syncedSpawnCap);
    }

    @Override
    public int riftflux$getSpawnedMobCount() {
        return this.riftflux$spawnedMobCount;
    }

    @Override
    public int riftflux$getSyncedSpawnCap() {
        return this.riftflux$syncedSpawnCap;
    }

    @Unique
    private int riftflux$refreshCap() {
        int cap = MobSpawnerCapConfig.getCap(this.getEntityNameToSpawn());
        if (cap != this.riftflux$syncedSpawnCap) {
            this.riftflux$syncedSpawnCap = cap;
            this.riftflux$stateChanged = true;
        }
        return cap;
    }

    @Unique
    private TileEntityMobSpawner riftflux$getOwningBlockSpawner(World world) {
        if (world == null) {
            return null;
        }
        TileEntity tile = world.getTileEntity(this.getSpawnerX(), this.getSpawnerY(), this.getSpawnerZ());
        if (!(tile instanceof TileEntityMobSpawner)) {
            return null;
        }
        TileEntityMobSpawner spawner = (TileEntityMobSpawner) tile;
        return spawner.func_145881_a() == (Object) this ? spawner : null;
    }

    @Unique
    private void riftflux$removeSpawner(World world) {
        int x = this.getSpawnerX();
        int y = this.getSpawnerY();
        int z = this.getSpawnerZ();
        if (world instanceof WorldServer) {
            ((WorldServer) world).func_147487_a(
                    "cloud",
                    x + 0.5D,
                    y + 0.5D,
                    z + 0.5D,
                    24,
                    0.35D,
                    0.35D,
                    0.35D,
                    0.04D
            );
        }
        world.setBlockToAir(x, y, z);
    }
}
