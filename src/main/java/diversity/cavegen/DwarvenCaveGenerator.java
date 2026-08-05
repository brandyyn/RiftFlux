/*
 * Decompiled with CFR 0.152.
 */
package diversity.cavegen;

import diversity.cavegen.ICaveGenerator;
import diversity.utils.EnumCubeType;
import diversity.utils.Point;
import diversity.utils.Table3d;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DwarvenCaveGenerator
implements ICaveGenerator {
    private final int minRadius;
    private final int maxRadius;
    private final int radiusRandomer;

    public DwarvenCaveGenerator(int minRadius, int maxRadius, int radiusRandomer) {
        this.minRadius = minRadius;
        this.maxRadius = maxRadius;
        this.radiusRandomer = radiusRandomer;
    }

    @Override
    public List<Point> getControlPoints(Random random, int initX, int initY, int initZ) {
        int coloneZ;
        int coloneX;
        double tempTeta;
        ArrayList<Point> list = new ArrayList<Point>();
        list.add(new Point(initX, initY, initZ, this.maxRadius));
        int coloneY = initY - this.maxRadius + 5;
        int coloneRadius = this.maxRadius / 2;
        double teta = Math.toRadians(28.95502438);
        for (tempTeta = 0.0; tempTeta < Math.PI * 2; tempTeta += teta) {
            coloneX = initX + (int)(Math.cos(tempTeta) * (double)this.maxRadius) + random.nextInt(3) - 1;
            coloneZ = initZ + (int)(Math.sin(tempTeta) * (double)this.maxRadius) + random.nextInt(3) - 1;
            list.add(new Point(coloneX, coloneY + random.nextInt(3) - 1, coloneZ, coloneRadius));
        }
        coloneY -= coloneRadius;
        coloneRadius = this.maxRadius / 2 - 1;
        teta = Math.toRadians(23.07391806);
        for (tempTeta = 0.0; tempTeta < Math.PI * 2; tempTeta += teta) {
            coloneX = initX + (int)(Math.cos(tempTeta) * (double)this.maxRadius) + random.nextInt(3) - 1;
            coloneZ = initZ + (int)(Math.sin(tempTeta) * (double)this.maxRadius) + random.nextInt(3) - 1;
            list.add(new Point(coloneX, coloneY + random.nextInt(3) - 1, coloneZ, coloneRadius));
        }
        coloneY = initY - 2;
        coloneRadius = this.maxRadius / 2;
        teta = Math.toRadians(44.04862568);
        for (tempTeta = 0.0; tempTeta < Math.PI * 2; tempTeta += teta) {
            int tempColoneZ;
            int tempColoneX;
            double tempTetaColone;
            double tetaColone;
            int tempColoneRadius;
            if (random.nextInt(10) != 0) {
                coloneX = initX + (int)(Math.cos(tempTeta) * (double)this.maxRadius * 2.3) + random.nextInt(3) - 1;
                coloneZ = initZ + (int)(Math.sin(tempTeta) * (double)this.maxRadius * 2.3) + random.nextInt(3) - 1;
                tempColoneRadius = this.maxRadius / 3;
                tetaColone = Math.toRadians(35.275759);
                for (tempTetaColone = 0.0; tempTetaColone < Math.PI * 2; tempTetaColone += tetaColone) {
                    tempColoneX = coloneX + (int)(Math.cos(tempTetaColone) * (double)coloneRadius) + random.nextInt(3) - 1;
                    tempColoneZ = coloneZ + (int)(Math.sin(tempTetaColone) * (double)coloneRadius) + random.nextInt(3) - 1;
                    list.add(new Point(tempColoneX, coloneY + random.nextInt(3) - 1, tempColoneZ, tempColoneRadius));
                }
            }
            if (random.nextInt(7) != 0) continue;
            coloneX = initX + (int)(Math.cos(tempTeta) * (double)this.maxRadius * 3.0) + random.nextInt(3) - 1;
            coloneZ = initZ + (int)(Math.sin(tempTeta) * (double)this.maxRadius * 3.0) + random.nextInt(3) - 1;
            tempColoneRadius = this.maxRadius / 3;
            tetaColone = Math.toRadians(35.275759);
            for (tempTetaColone = Math.toRadians(17.6378795); tempTetaColone < Math.PI * 2 + Math.toRadians(17.6378795); tempTetaColone += tetaColone) {
                tempColoneX = coloneX + (int)(Math.cos(tempTetaColone) * (double)coloneRadius) + random.nextInt(3) - 1;
                tempColoneZ = coloneZ + (int)(Math.sin(tempTetaColone) * (double)coloneRadius) + random.nextInt(3) - 1;
                list.add(new Point(tempColoneX, coloneY + random.nextInt(3) - 1, tempColoneZ, tempColoneRadius));
            }
        }
        return list;
    }

    @Override
    public Table3d getCavePoints(List<Point> sphereCenter, Random random) {
        Table3d blocks = new Table3d();
        for (Point center : sphereCenter) {
            int tempZ;
            int tempX;
            int tempY;
            int x = center.x;
            int y = center.y;
            int z = center.z;
            int radius = center.radius;
            int minY = -radius;
            int maxY = radius;
            int minX = -radius - this.radiusRandomer / 2 + random.nextInt(this.radiusRandomer + 1);
            int maxX = radius - this.radiusRandomer / 2 + random.nextInt(this.radiusRandomer + 1);
            int minZ = -radius - this.radiusRandomer / 2 + random.nextInt(this.radiusRandomer + 1);
            int maxZ = radius - this.radiusRandomer / 2 + random.nextInt(this.radiusRandomer + 1);
            if (radius == this.maxRadius) {
                for (tempY = maxY; tempY >= minY; --tempY) {
                    for (tempX = minX * 2; tempX <= maxX * 2; ++tempX) {
                        for (tempZ = minZ * 2; tempZ <= maxZ * 2; ++tempZ) {
                            if (!(square(tempX / 2) + square(tempY) + square(tempZ / 2) < square(radius))
                                    || y + tempY < 30 && (y + tempY < 12
                                    || !(square(x + tempX - sphereCenter.get(0).x)
                                    + square(z + tempZ - sphereCenter.get(0).z)
                                    + square(y + tempY - sphereCenter.get(0).y)
                                    > square(sphereCenter.get(0).radius * 2 / 3))
                                    || !(square(x + tempX - sphereCenter.get(0).x)
                                    + square(z + tempZ - sphereCenter.get(0).z)
                                    > square(sphereCenter.get(0).radius * 2 / 3)))) continue;
                            blocks.put(x + tempX, y + tempY, z + tempZ, EnumCubeType.AIR);
                        }
                    }
                }
                continue;
            }
            if (radius == this.maxRadius / 2 || radius == this.maxRadius / 2 - 1) {
                for (tempY = maxY; tempY >= minY; --tempY) {
                    for (tempX = minX; tempX <= maxX; ++tempX) {
                        for (tempZ = minZ; tempZ <= maxZ; ++tempZ) {
                            if (!(square(tempX) + square(tempY) + square(tempZ) < square(radius))
                                    || y + tempY < 30 && (y + tempY < 12
                                    || !(square(x + tempX - sphereCenter.get(0).x)
                                    + square(z + tempZ - sphereCenter.get(0).z)
                                    + square(y + tempY - sphereCenter.get(0).y)
                                    > square(sphereCenter.get(0).radius / 2)))) continue;
                            blocks.put(x + tempX, y + tempY, z + tempZ, EnumCubeType.AIR);
                        }
                    }
                }
                continue;
            }
            if (radius != this.maxRadius / 3) continue;
            for (tempY = maxY * 2; tempY >= minY * 2; --tempY) {
                for (tempX = minX; tempX <= maxX; ++tempX) {
                    for (tempZ = minZ; tempZ <= maxZ; ++tempZ) {
                        if (!(square(tempX) + square(tempY / 2) + square(tempZ) < square(radius))) continue;
                        blocks.put(x + tempX, y + tempY, z + tempZ, EnumCubeType.AIR);
                    }
                }
            }
        }
        return blocks;
    }

    @Override
    public void generateBlockType(Random random, Table3d blocks, int waterLevel) {
        for (Integer y : blocks.descendingKeySet()) {
            for (Integer x : blocks.rowKeySet(y)) {
                for (Integer z : blocks.columnKeySet(y)) {
                    if (!blocks.containsKey(x, y, z)) continue;
                    if (!blocks.containsKey(x, y + 1, z) && blocks.containsKey(x + 1, y - 1, z) && blocks.containsKey(x - 1, y - 1, z) && blocks.containsKey(x, y - 1, z + 1) && blocks.containsKey(x, y - 1, z - 1)) {
                        blocks.put(x, y, z, EnumCubeType.ROOF);
                        continue;
                    }
                    if (!(blocks.containsKey(x + 1, y, z) && blocks.containsKey(x - 1, y, z) && blocks.containsKey(x, y, z + 1) && blocks.containsKey(x, y, z - 1))) {
                        if (blocks.containsKey(x, y + 1, z) && blocks.get(x, y + 1, z).equals((Object)EnumCubeType.ROOF) && blocks.containsKey(x + 1, y - 1, z) && blocks.containsKey(x - 1, y - 1, z) && blocks.containsKey(x, y - 1, z + 1) && blocks.containsKey(x, y - 1, z - 1)) {
                            blocks.put(x, y, z, EnumCubeType.ROOF);
                            continue;
                        }
                        if (blocks.containsKey(x, y + 1, z) && blocks.get(x, y + 1, z).equals((Object)EnumCubeType.AIR)) {
                            if (y < waterLevel) {
                                if (random.nextInt(15) == 0 && !blocks.containsKey(x, y - 1, z) && blocks.get(x, y + 1, z).equals((Object)EnumCubeType.WATER)) {
                                    blocks.put(x, y, z, EnumCubeType.ORE);
                                    continue;
                                }
                                blocks.put(x, y, z, EnumCubeType.UNDERGROUND);
                                continue;
                            }
                            blocks.put(x, y, z, EnumCubeType.GROUND);
                            continue;
                        }
                        if (!(!blocks.containsKey(x, y + 1, z) || !blocks.get(x, y + 1, z).equals((Object)EnumCubeType.GROUND) && !blocks.get(x, y + 1, z).equals((Object)EnumCubeType.UNDERGROUND) || blocks.containsKey(x, y + 3, z) && blocks.get(x, y + 2, z).equals((Object)EnumCubeType.UNDERGROUND) && blocks.get(x, y + 2, z).equals((Object)EnumCubeType.GROUND))) {
                            if (random.nextInt(15) == 0 && !blocks.containsKey(x, y - 1, z) && blocks.get(x, y + 1, z).equals((Object)EnumCubeType.WATER)) {
                                blocks.put(x, y, z, EnumCubeType.ORE);
                                continue;
                            }
                            blocks.put(x, y, z, EnumCubeType.UNDERGROUND);
                            continue;
                        }
                        if (y >= 15 && y <= 45 && random.nextInt((y - 15) / 5 + 4) == 0) {
                            blocks.put(x, y, z, EnumCubeType.ORE);
                            continue;
                        }
                        blocks.put(x, y, z, EnumCubeType.WALL);
                        continue;
                    }
                    if (!blocks.containsKey(x, y - 1, z)) {
                        if (y < waterLevel) {
                            if (random.nextInt(15) == 0 && !blocks.containsKey(x, y - 1, z) && blocks.get(x, y + 1, z).equals((Object)EnumCubeType.WATER)) {
                                blocks.put(x, y, z, EnumCubeType.ORE);
                                continue;
                            }
                            blocks.put(x, y, z, EnumCubeType.UNDERGROUND);
                            continue;
                        }
                        blocks.put(x, y, z, EnumCubeType.GROUND);
                        continue;
                    }
                    if (y > waterLevel) continue;
                    blocks.put(x, y, z, EnumCubeType.WATER);
                }
            }
        }
    }

    private static double square(double value) {
        return value * value;
    }
}
