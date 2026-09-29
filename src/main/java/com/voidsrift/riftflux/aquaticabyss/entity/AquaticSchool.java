package com.voidsrift.riftflux.aquaticabyss.entity;

import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** A group of water creatures following one leader (1.1.1 {@code School}). Server only. */
public class AquaticSchool {
    private int maxSchoolSize = 10;
    private float radius = 8.0F;
    private boolean openToCombine;
    private EntityWaterCreature leader;
    private final World worldObj;
    private final ArrayList<EntityWaterCreature> creatureList = new ArrayList<EntityWaterCreature>();

    public AquaticSchool(EntityWaterCreature creature) {
        this.openToCombine = creature.worldObj.rand.nextInt(4) == 0;
        this.worldObj = creature.worldObj;
        setLeader(creature);
    }

    public void setLeader(EntityWaterCreature creature) {
        leader = creature;
        addCreature(leader);
    }

    public void chooseRandomLeader() {
        setLeader(creatureList.get(worldObj.rand.nextInt(creatureList.size())));
    }

    public EntityWaterCreature getLeader() {
        return leader;
    }

    public void addCreature(EntityWaterCreature creature) {
        if (!creatureList.contains(creature)) {
            creatureList.add(creature);
        }
    }

    public boolean ridinSolo() {
        return creatureList.size() == 1;
    }

    public boolean containsCreature(EntityWaterCreature creature) {
        return creatureList.contains(creature);
    }

    public void removeCreature(EntityWaterCreature creature) {
        creatureList.remove(creature);
        if (creatureList.size() > 1 && getLeader() == creature) {
            chooseRandomLeader();
        }

        creature.initSchool();
        creature.school.setOpenToCombine(false);
        creature.followEntity = null;
        creature.targetVec = null;
    }

    public void setMaxSize(int size) {
        maxSchoolSize = size;
    }

    public int getMaxSize() {
        return maxSchoolSize;
    }

    public void setRadius(float r) {
        radius = r;
    }

    public float getRadius() {
        return radius;
    }

    public void setOpenToCombine(boolean flag) {
        openToCombine = flag;
    }

    public boolean getOpenToCombine() {
        return openToCombine;
    }

    public void updateSchool() {
        boolean combine = getOpenToCombine();
        if (!combine && worldObj.rand.nextInt(1500) == 0) {
            setOpenToCombine(true);
        } else if (combine && worldObj.rand.nextInt(1800) == 0) {
            setOpenToCombine(false);
        }

        if (getOpenToCombine()) {
            List<?> list = worldObj.getEntitiesWithinAABB(EntityWaterCreature.class, getLeader().boundingBox.expand(16.0D, 12.0D, 16.0D));
            for (int i = 0; i < list.size(); ++i) {
                EntityWaterCreature creature = (EntityWaterCreature)list.get(i);
                if (!containsCreature(creature) && creature.school != null && creature.canCombineWith(this)) {
                    int netSize = creatureList.size() + creature.school.creatureList.size();
                    if (creature.school.getOpenToCombine() && creature.getClass() == getLeader().getClass()
                            && netSize <= getMaxSize() && netSize <= creature.school.getMaxSize()) {
                        combineSchools(this, creature.school);
                    }
                }
            }
        }

        boolean nearLeader = false;
        List<?> leaderList = worldObj.getEntitiesWithinAABB(EntityWaterCreature.class, leader.boundingBox.expand(3.0D, 3.0D, 3.0D));
        for (int i = 0; i < leaderList.size(); ++i) {
            EntityWaterCreature creature = (EntityWaterCreature)leaderList.get(i);
            if (creature != leader && containsCreature(creature)) {
                nearLeader = true;
                break;
            }
        }

        for (int i = 0; i < creatureList.size(); ++i) {
            EntityWaterCreature creature = creatureList.get(i);
            if (!creature.isEntityAlive() || !creature.isInWater() || creature.getDistanceSqToEntity(leader) > 1024.0D
                    || creature.riddenByEntity != null) {
                removeCreature(creature);
                --i;
                continue;
            }
            if (creature == leader) {
                continue;
            }
            if (creature.getDistanceSqToEntity(leader) > radius * radius || !nearLeader) {
                creature.followEntity = leader;
                creature.targetVec = null;
                continue;
            }

            List<?> list = worldObj.getEntitiesWithinAABB(EntityWaterCreature.class, creature.boundingBox.expand(16.0D, 16.0D, 16.0D));
            EntityWaterCreature closestEntity = null;
            double distSq = 1024.0D;
            boolean hasNearby = false;
            for (int j = 0; j < list.size(); ++j) {
                EntityWaterCreature thing = (EntityWaterCreature)list.get(j);
                if (creature != thing && containsCreature(thing)) {
                    double d = creature.getDistanceSqToEntity(thing);
                    float w = (creature.width + thing.width) * 0.5F + 1.0F;
                    if (d < w * w) {
                        hasNearby = true;
                        break;
                    }
                    if (d < distSq * distSq) {
                        closestEntity = thing;
                        distSq = d;
                    }
                }
            }

            if (!hasNearby && closestEntity != null) {
                creature.followEntity = closestEntity;
                creature.targetVec = null;
            } else {
                creature.followEntity = null;
                if (leader.targetVec != null) {
                    if (creature.targetVec == null || worldObj.rand.nextInt(10) == 0) {
                        double dx = leader.targetVec.xCoord - leader.posX + (worldObj.rand.nextFloat() - 0.5F) * 1.1F;
                        double dy = leader.targetVec.yCoord - leader.posY + (worldObj.rand.nextFloat() - 0.5F) * 1.2F;
                        double dz = leader.targetVec.zCoord - leader.posZ + (worldObj.rand.nextFloat() - 0.5F) * 1.1F;
                        creature.targetVec = Vec3.createVectorHelper(creature.posX + dx, creature.posY + dy, creature.posZ + dz);
                    }
                } else {
                    creature.targetVec = null;
                    Vec3 vec = leader.getLookVec();
                    creature.getLookHelper().setLookPosition(creature.posX + vec.xCoord, creature.posY + vec.yCoord,
                            creature.posZ + vec.zCoord, 6.0F, 85.0F);
                }
            }
        }
    }

    public static AquaticSchool combineSchools(AquaticSchool school1, AquaticSchool school2) {
        if (school2.creatureList.size() > school1.creatureList.size()) {
            school1.setLeader(school2.getLeader());
        }
        if (school2.getMaxSize() < school1.getMaxSize()) {
            school1.setMaxSize(school2.getMaxSize());
        }
        if (school2.getRadius() < school1.getRadius()) {
            school1.setRadius(school2.getRadius());
        }

        for (EntityWaterCreature creature : school2.creatureList) {
            school1.addCreature(creature);
            creature.school = school1;
        }
        return school1;
    }
}
