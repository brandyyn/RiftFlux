package terraWorld.terraArts.Common.Item;

import net.minecraft.util.EnumChatFormatting;

public enum ArtifactRarity {
    GOOD(EnumChatFormatting.GREEN),
    RARE(EnumChatFormatting.BLUE),
    UNIQUE(EnumChatFormatting.DARK_PURPLE),
    LEGENDARY(EnumChatFormatting.GOLD),
    ULTIMATE(EnumChatFormatting.RED);

    private final EnumChatFormatting color;

    ArtifactRarity(EnumChatFormatting color) {
        this.color = color;
    }

    public String colorCode() {
        return color.toString();
    }
}
