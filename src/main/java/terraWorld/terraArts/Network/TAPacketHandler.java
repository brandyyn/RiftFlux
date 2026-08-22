package terraWorld.terraArts.Network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.player.EntityPlayerMP;
import terraWorld.terraArts.Utils.TAUtils;
import terraWorld.terraArts.API.CombineryRecipe;
import terraWorld.terraArts.API.TAApi;
import terraWorld.terraArts.Common.Inventory.ContainerCombinery;
import net.minecraft.inventory.IInventory;

public final class TAPacketHandler implements IMessageHandler<TAPacketIMSG, IMessage> {
    @Override
    public IMessage onMessage(final TAPacketIMSG message, final MessageContext context) {
        final EntityPlayerMP player = context.getServerHandler().playerEntity;
        if (player == null) return null;
            TAUtils.enqueueServerAction(new Runnable() {
            @Override public void run() {
                if (message.getAction() == TAPacketIMSG.DOUBLE_JUMP) {
                    TAUtils.performDoubleJump(player);
                } else if (message.getAction() == TAPacketIMSG.HOLD_FLIGHT) {
                    TAUtils.applyHeldFlight(player);
                } else if (message.getAction() == TAPacketIMSG.COMBINE
                        && player.openContainer instanceof ContainerCombinery) {
                    IInventory inventory = ((ContainerCombinery) player.openContainer).getCombinerInventory();
                    CombineryRecipe recipe = TAApi.getRecipeByCP(inventory.getStackInSlot(0), inventory.getStackInSlot(1));
                    if (recipe != null && inventory.getStackInSlot(2) == null
                            && (player.capabilities.isCreativeMode || player.experienceLevel >= recipe.recCost)) {
                        inventory.setInventorySlotContents(0, null);
                        inventory.setInventorySlotContents(1, null);
                        inventory.setInventorySlotContents(2, recipe.result.copy());
                        if (!player.capabilities.isCreativeMode) player.addExperienceLevel(-recipe.recCost);
                        inventory.markDirty();
                    }
                }
            }
        });
        return null;
    }
}
