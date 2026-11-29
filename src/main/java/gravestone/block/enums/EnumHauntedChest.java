package gravestone.block.enums;

import gravestone.ModGraveStone;

public enum EnumHauntedChest implements IBlockEnum {
   BATS_CHEST("block.haunted_chest.bats_chest"),
   SKELETON_CHEST("block.haunted_chest.skeleton_chest");

   private static final EnumHauntedChest[] BY_ID = values();
   private String name;

   private EnumHauntedChest(String name) {
      this.name = name;
   }

   public String getName() {
      return ModGraveStone.proxy.getLocalizedString(this.name);
   }

   public static EnumHauntedChest getById(byte id) {
      return id < BY_ID.length ? BY_ID[id] : BATS_CHEST;
   }

   public static EnumHauntedChest getRandom(java.util.Random random) {
      return BY_ID[random.nextInt(BY_ID.length)];
   }
}
