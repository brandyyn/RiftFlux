package gravestone.block.enums;

public enum EnumHangedMobs {
   NONE,
   STEVE,
   VILLAGER,
   ZOMBIE,
   ZOMBIE_VILLAGER,
   SKELETON,
   WITHER_SKELETON,
   WITCH,
   ZOMBIE_PIGMAN;

   private static final EnumHangedMobs[] BY_ID = values();

   public static EnumHangedMobs getByID(int id) {
      return id < BY_ID.length ? BY_ID[id] : NONE;
   }

   public static EnumHangedMobs getRandom(java.util.Random random) {
      return BY_ID[random.nextInt(BY_ID.length)];
   }
}
