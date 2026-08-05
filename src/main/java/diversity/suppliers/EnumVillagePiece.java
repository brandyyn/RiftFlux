/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.registry.VillagerRegistry$IVillageCreationHandler
 *  net.minecraft.world.gen.structure.MapGenStructureIO
 *  net.minecraft.world.gen.structure.StructureVillagePieces$PieceWeight
 *  net.minecraft.world.gen.structure.StructureVillagePieces$Start
 */
package diversity.suppliers;

import cpw.mods.fml.common.registry.VillagerRegistry;
import diversity.suppliers.EnumVillage;
import diversity.suppliers.IEnumPiece;
import diversity.village.VillageApache;
import diversity.village.VillageAztec;
import diversity.village.VillageEgyptian;
import diversity.village.VillageInuit;
import diversity.village.VillageLakeside;
import diversity.village.VillageSettled;
import diversity.village.VillageTibetan;
import diversity.village.VillageTools;
import diversity.village.VillageZulu;
import java.util.List;
import java.util.Random;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureVillagePieces;

public enum EnumVillagePiece implements IEnumPiece,
VillagerRegistry.IVillageCreationHandler
{
    APACHE_HOUSE1(EnumVillage.APACHE, 10, 3, VillageApache.House1.class),
    APACHE_HOUSE2(EnumVillage.APACHE, 10, 3, VillageApache.House2.class),
    APACHE_CHIEFTENT(EnumVillage.APACHE, 6, 1, VillageApache.ChiefTent.class),
    APACHE_LIVESTOCK(EnumVillage.APACHE, 6, 1, VillageApache.Livestock.class),
    APACHE_SHAMANTENT(EnumVillage.APACHE, 6, 1, VillageApache.ShamanTent.class),
    AZTEC_HOUSE1(EnumVillage.AZTEC, 15, 3, VillageAztec.House1.class),
    AZTEC_HOUSE2(EnumVillage.AZTEC, 15, 3, VillageAztec.House2.class),
    AZTEC_TEMPLE(EnumVillage.AZTEC, 10, 1, VillageAztec.Temple.class),
    AZTEC_PALACE(EnumVillage.AZTEC, 10, 1, VillageAztec.Palace.class),
    AZTEC_LIVESTOCK(EnumVillage.AZTEC, 5, 2, VillageAztec.Livestock.class),
    AZTEC_FIELD(EnumVillage.AZTEC, 5, 2, VillageAztec.Field.class),
    INUIT_IGLOO1(EnumVillage.INUIT, 25, 3, VillageInuit.Igloo1.class),
    INUIT_IGLOO2(EnumVillage.INUIT, 15, 3, VillageInuit.Igloo2.class),
    INUIT_CHIEFIGLOO(EnumVillage.INUIT, 6, 1, VillageInuit.ChiefIgloo.class),
    INUIT_KENNEL(EnumVillage.INUIT, 10, 1, VillageInuit.Kennel.class),
    SETTLED_CHURCH(EnumVillage.SETTLED, 51, 1, VillageSettled.Church.class),
    SETTLED_FIELD1(EnumVillage.SETTLED, 3, 2, VillageSettled.Field1.class),
    SETTLED_FIELD2(EnumVillage.SETTLED, 3, 2, VillageSettled.Field2.class),
    SETTLED_BUTCHERY(EnumVillage.SETTLED, 15, 2, VillageSettled.Butchery.class),
    SETTLED_LIBRARY(EnumVillage.SETTLED, 20, 1, VillageSettled.Library.class),
    SETTLED_FORGE(EnumVillage.SETTLED, 15, 1, VillageSettled.Forge.class),
    SETTLED_HOUSE3(EnumVillage.SETTLED, 8, 4, VillageSettled.House3.class),
    SETTLED_HOUSE4GARDEN(EnumVillage.SETTLED, 4, 3, VillageSettled.House4Garden.class),
    ZULU_HOUSE1(EnumVillage.ZULU, 15, 3, VillageZulu.House1.class),
    ZULU_HOUSE2(EnumVillage.ZULU, 15, 3, VillageZulu.House2.class),
    ZULU_HOUSE3(EnumVillage.ZULU, 10, 1, VillageZulu.House3.class),
    ZULU_HOUSE4(EnumVillage.ZULU, 10, 1, VillageZulu.House4.class),
    ZULU_LIVESTOCK(EnumVillage.ZULU, 12, 2, VillageZulu.Livestock.class),
    TIBETAN_MAINHOUSE(EnumVillage.TIBETAN, 15, 1, VillageTibetan.MainHouse.class),
    TIBETAN_HOUSE1(EnumVillage.TIBETAN, 25, 3, VillageTibetan.House1.class),
    TIBETAN_HOUSE2(EnumVillage.TIBETAN, 20, 2, VillageTibetan.House2.class),
    TIBETAN_FIELD(EnumVillage.TIBETAN, 10, 2, VillageTibetan.Field.class),
    EGYPTIAN_HOUSE1(EnumVillage.EGYPTIAN, 12, 3, VillageEgyptian.House1.class),
    EGYPTIAN_HOUSE2(EnumVillage.EGYPTIAN, 17, 2, VillageEgyptian.House2.class),
    EGYPTIAN_HOUSE3(EnumVillage.EGYPTIAN, 12, 2, VillageEgyptian.House3.class),
    EGYPTIAN_TOWER(EnumVillage.EGYPTIAN, 20, 4, VillageEgyptian.Tower.class),
    EGYPTIAN_FIELD(EnumVillage.EGYPTIAN, 4, 2, VillageEgyptian.Field.class),
    EGYPTIAN_TEMPLE(EnumVillage.EGYPTIAN, 18, 1, VillageEgyptian.Temple.class),
    EGYPTIAN_PALACE(EnumVillage.EGYPTIAN, 51, 1, VillageEgyptian.Palace.class),
    EGYPTIAN_FIELD2(EnumVillage.EGYPTIAN, 4, 2, VillageEgyptian.Field2.class),
    LAKESIDE_HOUSE1(EnumVillage.LAKESIDE, 20, 4, VillageLakeside.House1.class),
    LAKESIDE_HOUSE2(EnumVillage.LAKESIDE, 20, 1, VillageLakeside.House2.class),
    LAKESIDE_TOWER(EnumVillage.LAKESIDE, 6, 2, VillageLakeside.Tower.class),
    LAKESIDE_BREEDING(EnumVillage.LAKESIDE, 4, 1, VillageLakeside.Breeding.class),
    LAKESIDE_FIELD(EnumVillage.LAKESIDE, 3, 2, VillageLakeside.Field.class);

    public final EnumVillage village;
    public final Class pieceClass;
    public final int weight;
    public final int limit;

    private EnumVillagePiece(EnumVillage village, int weight, int limit, Class pieceClass) {
        village.pieces.add(this);
        this.village = village;
        this.pieceClass = pieceClass;
        this.weight = weight;
        this.limit = limit;
    }

    @Override
    public EnumVillage getVillage() {
        return this.village;
    }

    public static VillageTools.GlobalVillage getVillageComponent(StructureVillagePieces.PieceWeight pieceWeight, StructureVillagePieces.Start startPiece, List pieces, Random random, int p1, int p2, int p3, int p4, int p5) {
        for (EnumVillagePiece piece : EnumVillagePiece.values()) {
            if (!pieceWeight.villagePieceClass.equals(piece.pieceClass)) continue;
            return (VillageTools.GlobalVillage)((Object)piece.buildComponent(pieceWeight, startPiece, pieces, random, p1, p2, p3, p4, p5));
        }
        return null;
    }

    public static void register() {
        for (EnumVillagePiece piece : EnumVillagePiece.values()) {
            MapGenStructureIO.func_143031_a((Class)piece.pieceClass, (String)piece.name());
        }
    }

    public StructureVillagePieces.PieceWeight getVillagePieceWeight(Random random, int i) {
        return new StructureVillagePieces.PieceWeight(this.pieceClass, this.weight, i + random.nextInt(this.limit));
    }

    public Class<?> getComponentClass() {
        return this.pieceClass;
    }

    public Object buildComponent(StructureVillagePieces.PieceWeight villagePiece, StructureVillagePieces.Start startPiece, List pieces, Random random, int p1, int p2, int p3, int p4, int p5) {
        switch (this) {
            case APACHE_HOUSE1: return VillageApache.House1.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case APACHE_HOUSE2: return VillageApache.House2.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case APACHE_CHIEFTENT: return VillageApache.ChiefTent.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case APACHE_LIVESTOCK: return VillageApache.Livestock.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case APACHE_SHAMANTENT: return VillageApache.ShamanTent.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case AZTEC_HOUSE1: return VillageAztec.House1.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case AZTEC_HOUSE2: return VillageAztec.House2.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case AZTEC_TEMPLE: return VillageAztec.Temple.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case AZTEC_PALACE: return VillageAztec.Palace.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case AZTEC_LIVESTOCK: return VillageAztec.Livestock.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case AZTEC_FIELD: return VillageAztec.Field.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case INUIT_IGLOO1: return VillageInuit.Igloo1.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case INUIT_IGLOO2: return VillageInuit.Igloo2.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case INUIT_CHIEFIGLOO: return VillageInuit.ChiefIgloo.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case INUIT_KENNEL: return VillageInuit.Kennel.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case SETTLED_CHURCH: return VillageSettled.Church.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case SETTLED_FIELD1: return VillageSettled.Field1.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case SETTLED_FIELD2: return VillageSettled.Field2.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case SETTLED_BUTCHERY: return VillageSettled.Butchery.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case SETTLED_LIBRARY: return VillageSettled.Library.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case SETTLED_FORGE: return VillageSettled.Forge.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case SETTLED_HOUSE3: return VillageSettled.House3.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case SETTLED_HOUSE4GARDEN: return VillageSettled.House4Garden.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case ZULU_HOUSE1: return VillageZulu.House1.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case ZULU_HOUSE2: return VillageZulu.House2.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case ZULU_HOUSE3: return VillageZulu.House3.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case ZULU_HOUSE4: return VillageZulu.House4.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case ZULU_LIVESTOCK: return VillageZulu.Livestock.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case TIBETAN_MAINHOUSE: return VillageTibetan.MainHouse.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case TIBETAN_HOUSE1: return VillageTibetan.House1.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case TIBETAN_HOUSE2: return VillageTibetan.House2.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case TIBETAN_FIELD: return VillageTibetan.Field.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case EGYPTIAN_HOUSE1: return VillageEgyptian.House1.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case EGYPTIAN_HOUSE2: return VillageEgyptian.House2.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case EGYPTIAN_HOUSE3: return VillageEgyptian.House3.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case EGYPTIAN_TOWER: return VillageEgyptian.Tower.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case EGYPTIAN_FIELD: return VillageEgyptian.Field.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case EGYPTIAN_TEMPLE: return VillageEgyptian.Temple.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case EGYPTIAN_PALACE: return VillageEgyptian.Palace.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case EGYPTIAN_FIELD2: return VillageEgyptian.Field2.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case LAKESIDE_HOUSE1: return VillageLakeside.House1.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case LAKESIDE_HOUSE2: return VillageLakeside.House2.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case LAKESIDE_TOWER: return VillageLakeside.Tower.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case LAKESIDE_BREEDING: return VillageLakeside.Breeding.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            case LAKESIDE_FIELD: return VillageLakeside.Field.buildComponent(startPiece, pieces, random, p1, p2, p3, p4, p5);
            default: return null;
        }
    }
}
