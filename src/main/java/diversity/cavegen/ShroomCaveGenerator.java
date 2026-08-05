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

public class ShroomCaveGenerator
implements ICaveGenerator {
    private final int minRadius;
    private final int maxRadius;
    private final int radiusRandomer;

    public ShroomCaveGenerator(int minRadius, int maxRadius, int radiusRandomer) {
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
        int coloneY = initY - 3;
        int coloneRadius = this.maxRadius;
        double teta = Math.toRadians(90.0);
        for (tempTeta = 1.5707963267948966; tempTeta <= 7.853981633974483; tempTeta += teta) {
            coloneX = initX + (int)(Math.cos(tempTeta) * (double)this.maxRadius * 2.5) + random.nextInt(3) - 1;
            coloneZ = initZ + (int)(Math.sin(tempTeta) * (double)this.maxRadius * 2.5) + random.nextInt(3) - 1;
            list.add(new Point(coloneX, coloneY + random.nextInt(3) - 1, coloneZ, coloneRadius));
        }
        coloneY = initY + this.maxRadius / 4 - 3;
        coloneRadius = this.maxRadius / 2 + 1;
        teta = Math.toRadians(35.0);
        for (tempTeta = 0.0; tempTeta < Math.PI * 2; tempTeta += teta) {
            coloneX = initX + (int)(Math.cos(tempTeta) * (double)this.maxRadius / 2.2) + random.nextInt(3) - 1;
            coloneZ = initZ + (int)(Math.sin(tempTeta) * (double)this.maxRadius / 2.2) + random.nextInt(3) - 1;
            list.add(new Point(coloneX, coloneY + random.nextInt(3) - 1, coloneZ, coloneRadius));
        }
        coloneY = initY;
        for (tempTeta = 0.0; tempTeta < Math.PI * 2; tempTeta += teta) {
            coloneX = initX + (int)(Math.cos(tempTeta) * (double)this.maxRadius * 1.7) + random.nextInt(3) - 1;
            coloneZ = initZ + (int)(Math.sin(tempTeta) * (double)this.maxRadius * 1.7) + random.nextInt(3) - 1;
            list.add(new Point(coloneX, coloneY + random.nextInt(7) - 1, coloneZ, coloneRadius));
        }
        coloneY = initY - this.maxRadius / 4 + 2 - 1;
        teta = Math.toRadians(45.0);
        double tetaColone = Math.toRadians(35.275759);
        for (double tempTeta2 = 0.0; tempTeta2 < Math.PI * 2; tempTeta2 += teta) {
            if (random.nextInt(10) == 0) continue;
            int coloneX2 = initX + (int)(Math.cos(tempTeta2) * (double)this.maxRadius * 2.7) + random.nextInt(3) - 1;
            int coloneZ2 = initZ + (int)(Math.sin(tempTeta2) * (double)this.maxRadius * 2.7) + random.nextInt(3) - 1;
            for (double tempTetaColone = 0.0; tempTetaColone < Math.PI * 2; tempTetaColone += tetaColone) {
                int tempColoneX = coloneX2 + (int)(Math.cos(tempTetaColone) * (double)coloneRadius * 1.7) + random.nextInt(3) - 1;
                int tempColoneZ = coloneZ2 + (int)(Math.sin(tempTetaColone) * (double)coloneRadius * 1.7) + random.nextInt(3) - 1;
                if (random.nextInt(10) == 0) continue;
                list.add(new Point(tempColoneX, coloneY + random.nextInt(7) - 4, tempColoneZ, coloneRadius));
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
            if (sphereCenter.get(0).equals(center)) {
                for (tempY = maxY; tempY >= minY / 2; --tempY) {
                    for (tempX = minX; tempX <= maxX; ++tempX) {
                        for (tempZ = minZ; tempZ <= maxZ; ++tempZ) {
                            if (!(square(tempX) + square(tempY * 2) + square(tempZ) < square(radius))) continue;
                            blocks.put(x + tempX, y + tempY, z + tempZ, EnumCubeType.AIR);
                        }
                    }
                }
                continue;
            }
            if (center.radius == this.maxRadius / 2 + 1) {
                for (double tempY2 = (double)maxY * 1.5; tempY2 >= (double)minY; tempY2 -= 1.0) {
                    for (int tempX2 = minX; tempX2 <= maxX; ++tempX2) {
                        for (int tempZ2 = minZ; tempZ2 <= maxZ; ++tempZ2) {
                            if (!(tempY2 < 0.0 && square(tempX2 / 2) + square(tempY2) + square(tempZ2) < square(radius))
                                    && !(square(tempX2 / 2) + square(tempY2 / 1.5) + square(tempZ2) < square(radius))) continue;
                            blocks.put(x + tempX2, y + (int)tempY2, z + tempZ2, EnumCubeType.AIR);
                        }
                    }
                }
                continue;
            }
            for (tempY = maxY; tempY >= minY; --tempY) {
                for (tempX = minX; tempX <= maxX; ++tempX) {
                    for (tempZ = minZ; tempZ <= maxZ; ++tempZ) {
                        if (!(square(tempX) + square(tempY) + square(tempZ) < square(radius))) continue;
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
                                blocks.put(x, y, z, EnumCubeType.UNDERGROUND);
                                continue;
                            }
                            blocks.put(x, y, z, EnumCubeType.GROUND);
                            continue;
                        }
                        if (!(!blocks.containsKey(x, y + 1, z) || !blocks.get(x, y + 1, z).equals((Object)EnumCubeType.GROUND) && !blocks.get(x, y + 1, z).equals((Object)EnumCubeType.UNDERGROUND) || blocks.containsKey(x, y + 3, z) && blocks.get(x, y + 2, z).equals((Object)EnumCubeType.UNDERGROUND) && blocks.get(x, y + 2, z).equals((Object)EnumCubeType.GROUND))) {
                            blocks.put(x, y, z, EnumCubeType.UNDERGROUND);
                            continue;
                        }
                        if (y <= waterLevel) {
                            blocks.put(x, y, z, EnumCubeType.UNDERGROUND);
                            continue;
                        }
                        blocks.put(x, y, z, EnumCubeType.WALL);
                        continue;
                    }
                    if (!blocks.containsKey(x, y - 1, z)) {
                        if (y < waterLevel) {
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
