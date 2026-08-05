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

public class YetiDenGenerator
implements ICaveGenerator {
    private final int minRadius;
    private final int maxRadius;
    private final int radiusRandomer;
    public YetiDenGenerator(int minRadius, int maxRadius, int radiusRandomer) {
        this.minRadius = minRadius;
        this.maxRadius = maxRadius;
        this.radiusRandomer = radiusRandomer;
    }

    @Override
    public List<Point> getControlPoints(Random random, int initX, int initY, int initZ) {
        ArrayList<Point> list = new ArrayList<Point>();
        list.add(new Point(initX, initY, initZ, this.maxRadius - 1));
        int tempX = 0;
        int tempY = 0;
        int tempZ = 0;
        double teta = Math.PI * 2 * (double)random.nextFloat();
        for (int counter = 10; counter > 0; --counter) {
            tempX = (int)((double)tempX + ((double)(this.maxRadius - 2) * Math.cos(teta += Math.PI * (double)(0.0f - random.nextFloat() / 2.0f)) - (double)random.nextInt(2)));
            tempZ = (int)((double)tempZ + ((double)(this.maxRadius - 2) * Math.sin(teta) - (double)random.nextInt(2)));
            list.add(new Point(initX + tempX, initY + (tempY += 2), initZ + tempZ, this.maxRadius - 2));
        }
        return list;
    }

    @Override
    public Table3d getCavePoints(List<Point> sphereCenter, Random random) {
        Table3d blocks = new Table3d();
        for (Point center : sphereCenter) {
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
            for (int tempY = maxY; tempY >= minY; --tempY) {
                for (int tempX = minX; tempX <= maxX; ++tempX) {
                    for (int tempZ = minZ; tempZ <= maxZ; ++tempZ) {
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
                            blocks.put(x, y, z, EnumCubeType.GROUND);
                            continue;
                        }
                        if (!(!blocks.containsKey(x, y + 1, z) || !blocks.get(x, y + 1, z).equals((Object)EnumCubeType.GROUND) && !blocks.get(x, y + 1, z).equals((Object)EnumCubeType.UNDERGROUND) || blocks.containsKey(x, y + 3, z) && blocks.get(x, y + 2, z).equals((Object)EnumCubeType.UNDERGROUND) && blocks.get(x, y + 2, z).equals((Object)EnumCubeType.GROUND))) {
                            blocks.put(x, y, z, EnumCubeType.UNDERGROUND);
                            continue;
                        }
                        blocks.put(x, y, z, EnumCubeType.WALL);
                        continue;
                    }
                    if (blocks.containsKey(x, y - 1, z)) continue;
                    if (y < waterLevel) {
                        blocks.put(x, y, z, EnumCubeType.UNDERGROUND);
                        continue;
                    }
                    blocks.put(x, y, z, EnumCubeType.GROUND);
                }
            }
        }
    }

    private static double square(double value) {
        return value * value;
    }
}
