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

public class JungleValleyGenerator
implements ICaveGenerator {
    private final int minRadius;
    private final int maxRadius;
    private final int radiusRandomer;

    public JungleValleyGenerator(int minRadius, int maxRadius, int radiusRandomer) {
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
        float randX = random.nextFloat() + 0.5f;
        float randZ = 2.0f - randX;
        int coloneY = initY - 9;
        int coloneRadius = this.maxRadius / 2;
        double teta = Math.toRadians(28.95502438);
        for (tempTeta = 0.0; tempTeta < Math.PI * 2; tempTeta += teta) {
            coloneX = initX + (int)(Math.cos(tempTeta) * (double)this.maxRadius * 1.3 * (double)randX) + random.nextInt(3) - 1;
            coloneZ = initZ + (int)(Math.sin(tempTeta) * (double)this.maxRadius * 1.3 * (double)randZ) + random.nextInt(3) - 1;
            list.add(new Point(coloneX, coloneY + random.nextInt(3) - 1, coloneZ, coloneRadius));
        }
        coloneY -= 5;
        coloneRadius = this.maxRadius;
        teta = Math.toRadians(25.0);
        for (tempTeta = 0.0; tempTeta < Math.PI * 2; tempTeta += teta) {
            coloneX = initX + (int)(Math.cos(tempTeta) * (double)this.maxRadius * 2.0 * (double)randX) + random.nextInt(3) - 1;
            coloneZ = initZ + (int)(Math.sin(tempTeta) * (double)this.maxRadius * 2.0 * (double)randZ) + random.nextInt(3) - 1;
            list.add(new Point(coloneX, coloneY + random.nextInt(3) - 1, coloneZ, coloneRadius));
        }
        coloneY -= 3;
        coloneRadius = this.maxRadius / 2 - 1;
        teta = Math.toRadians(20.0);
        for (tempTeta = 0.0; tempTeta < Math.PI * 2; tempTeta += teta) {
            coloneX = initX + (int)(Math.cos(tempTeta) * (double)this.maxRadius * 3.0 * (double)randX) + random.nextInt(3) - 1;
            coloneZ = initZ + (int)(Math.sin(tempTeta) * (double)this.maxRadius * 3.0 * (double)randZ) + random.nextInt(3) - 1;
            list.add(new Point(coloneX, coloneY + random.nextInt(3) - 1, coloneZ, coloneRadius));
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
            if (center.radius == this.maxRadius / 2 - 1) {
                for (tempY = maxY; tempY >= minY; --tempY) {
                    for (tempX = minX * 2; tempX <= maxX * 2; ++tempX) {
                        for (tempZ = minZ * 2; tempZ <= maxZ * 2; ++tempZ) {
                            if (!(square(tempX / 2) + square(tempY) + square(tempZ / 2) < square(radius))) continue;
                            blocks.put(x + tempX, y + tempY, z + tempZ, EnumCubeType.AIR);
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
