/*
 * Decompiled with CFR 0.152.
 */
package diversity.cavegen;

import diversity.utils.Point;
import diversity.utils.Table3d;
import java.util.List;
import java.util.Random;

public interface ICaveGenerator {
    public List<Point> getControlPoints(Random var1, int var2, int var3, int var4);

    public Table3d getCavePoints(List<Point> var1, Random var2);

    public void generateBlockType(Random var1, Table3d var2, int var3);
}

