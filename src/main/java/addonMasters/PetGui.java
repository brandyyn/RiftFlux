/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.gui.GuiTextField
 *  net.minecraft.client.renderer.entity.RenderLiving
 *  net.minecraft.client.renderer.entity.RenderManager
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.world.World
 *  org.lwjgl.opengl.GL11
 */
package addonMasters;

import addonMasters.RpgMastersAddon;
import addonMasters.entity.BeastMasterPet;
import addonMasters.entity.IPet;
import addonMasters.entity.pet.BoarPet;
import addonMasters.entity.pet.BullPet;
import addonMasters.entity.pet.ChickenPet;
import addonMasters.entity.pet.SpiderPet;
import addonMasters.packets.PacketPetGui;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import rpgInventory.gui.rpginv.PlayerRpgInventory;

public class PetGui
extends GuiScreen {
    private static final ResourceLocation PET_GUI_TEXTURE =
        new ResourceLocation("rpginventorymod:textures/gui/petgui.png");
    BeastMasterPet thePet;
    int petType;
    EntityPlayer p;
    ItemStack petCrystal;
    PlayerRpgInventory inv;
    private GuiTextField textfield;
    public int xSizeOfTexture = 181;
    public int ySizeOfTexture = 166;
    public String petStats = net.minecraft.util.StatCollector.translateToLocal("gui.rpginventory.pet.stats");
    public String info = net.minecraft.util.StatCollector.translateToLocal("gui.rpginventory.pet.additional_info");
    public short petAtk;
    public short currentHP;
    public short totalHP;
    public String saddle;
    public String levelInfo;
    public short PetLevel;
    public String PetName;
    public short playerLevel;
    private short rotationCounter = 0;
    private short petcandyConsumed = 0;
    private short petLevelsAdded = 0;
    private short playerLevelsLost = 0;
    Class clazz;
    RenderLiving ren;
    EntityLiving fake;
    private static final int SUBMIT_BUTTON = 1;
    private static final int CLOSE_BUTTON = 2;
    private static final int BACK_BUTTON = 3;
    private static final int IMBUE_BUTTON = 4;

    public PetGui(EntityPlayer p1, PlayerRpgInventory inv) {
        this.p = p1;
        this.inv = inv;
    }

    protected void actionPerformed(GuiButton guibutton) {
        if (guibutton.id == 1) {
            this.PetName = this.textfield.getText();
        }
        if (guibutton.id == 2) {
            this.mc.thePlayer.closeScreen();
        }
        if (guibutton.id == 3) {
            this.mc.thePlayer.closeScreen();
        }
        if (guibutton.id == 4) {
            if (this.playerLevel < this.PetLevel / 2 + 1 && this.PetLevel < 200) {
                this.levelInfo = net.minecraft.util.StatCollector.translateToLocalFormatted("gui.rpginventory.pet.need_levels", MathHelper.floor_float((float)(this.PetLevel / 2)) + 1);
            } else if (this.PetLevel >= 200) {
                this.PetLevel = (short)200;
                this.levelInfo = net.minecraft.util.StatCollector.translateToLocal("gui.rpginventory.pet.max_level");
            } else if (this.playerLevel >= this.PetLevel / 2 + 1) {
                this.playerLevel = (short)(this.playerLevel - (MathHelper.floor_float((float)((float)this.PetLevel / 2.0f)) + 1));
                this.levelInfo = net.minecraft.util.StatCollector.translateToLocalFormatted("gui.rpginventory.pet.level_added", MathHelper.floor_float((float)((float)this.PetLevel / 2.0f)) + 1, this.playerLevel);
                this.PetLevel = (short)(this.PetLevel + 1);
                this.currentHP = this.totalHP = (short)(this.petType == 1 ? 15 + MathHelper.floor_float((float)((float)this.PetLevel / 2.5f)) : (this.petType == 2 ? 18 + MathHelper.floor_float((float)((float)this.PetLevel / 2.2f)) : 20 + MathHelper.floor_float((float)((float)this.PetLevel / 2.0f))));
                this.petLevelsAdded = (short)(this.petLevelsAdded + 1);
                this.playerLevelsLost = (short)((double)this.playerLevelsLost + (Math.floor(this.PetLevel) / 2.0 + 1.0));
            }
        }
    }

    public boolean doesGuiPauseGame() {
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void drawScreen(int i, int j, float f) {
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        this.drawDefaultBackground();
        try {
            this.mc.renderEngine.bindTexture(PET_GUI_TEXTURE);
            int posX = (this.width - this.xSizeOfTexture) / 2;
            int posY = (this.height - this.ySizeOfTexture) / 2;
            this.drawTexturedModalRect(posX, posY, 0, 0, this.xSizeOfTexture, this.ySizeOfTexture);
        }
        finally {
            this.textfield.drawTextBox();
        }
        super.drawScreen(i, j, f);
        this.drawString(this.fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("gui.rpginventory.pet.name", this.PetName), this.width / 2 - 20, this.height / 2 - 79, 0xFFFFFF);
        this.drawString(this.fontRendererObj, this.petStats, this.width / 2 - 85, this.height / 2 - 10, 65535);
        this.drawString(this.fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.lvl_s", this.PetLevel), this.width / 2 - 80, this.height / 2, 0xFFFFFF);
        this.drawString(this.fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.atk_s", this.petAtk), this.width / 2 - 80, this.height / 2 + 10, 0xFFFFFF);
        this.drawString(this.fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.hp_s_s", this.currentHP, this.totalHP), this.width / 2 - 80, this.height / 2 + 20, 0xFFFFFF);
        this.drawString(this.fontRendererObj, this.info, this.width / 2 - 85, this.height / 2 + 45, 0xFF00FF);
        this.fontRendererObj.drawSplitString(this.saddle, this.width / 2 - 80 + 1, this.height / 2 + 55 + 1, this.xSizeOfTexture - 9, 0x444444);
        this.fontRendererObj.drawSplitString(this.saddle, this.width / 2 - 80, this.height / 2 + 55, this.xSizeOfTexture - 10, 0xFFFFFF);
        this.fontRendererObj.drawSplitString(this.levelInfo, this.width / 2 + 95 + 1, this.height / 2 + 65 + 1, this.width - (this.width / 2 + 95) + 1, 0x444444);
        this.fontRendererObj.drawSplitString(this.levelInfo, this.width / 2 + 95, this.height / 2 + 65, this.width - (this.width / 2 + 95), 0xFFFFFF);
        if (this.PetLevel >= 200) {
            this.PetLevel = (short)200;
            this.drawString(this.fontRendererObj, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.maxed_out"), this.width / 2 - 30, this.height / 2, 65280);
        }
        GL11.glPushMatrix();
        GL11.glTranslatef((float)(this.width / 2 - 52), (float)(this.height / 2 - 23), (float)40.0f);
        GL11.glRotatef((float)180.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        GL11.glRotatef((float)180.0f, (float)1.0f, (float)0.0f, (float)0.0f);
        short s = this.rotationCounter;
        this.rotationCounter = (short)(s + 1);
        GL11.glRotatef((float)s, (float)0.0f, (float)1.0f, (float)0.0f);
        this.fake.setPositionAndRotation(0.0, 0.0, 0.0, 0.0f, 0.0f);
        GL11.glScaled((double)40.0, (double)40.0, (double)-40.0);
        this.ren.doRender(this.fake, 0.0, 0.0, 0.0, 0.0f, 1.0f);
        GL11.glPopMatrix();
    }

    public void initGui() {
        this.petCrystal = this.inv.getCrystal();
        if (IPet.playersWithActivePets.containsKey(this.p.getDisplayName())) {
            this.thePet = (BeastMasterPet)IPet.playersWithActivePets.get(this.p.getDisplayName()).getPet();
            if (this.thePet != null) {
                this.petCrystal = this.thePet.writePetToItemStack();
                this.inv.setInventorySlotContents(6, this.petCrystal);
            }
        }
        this.petType = this.petCrystal.getItemDamage();
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        this.mc.renderEngine.bindTexture(PET_GUI_TEXTURE);
        int posX = (this.width - this.xSizeOfTexture) / 2;
        int posY = (this.height - this.ySizeOfTexture) / 2;
        this.buttonList.clear();
        this.buttonList.add(new GuiButton(1, posX + 70, posY + 36, 40, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.submit")));
        this.buttonList.add(new GuiButton(2, posX + 182, posY, 30, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.close")));
        this.buttonList.add(new GuiButton(3, posX + 182, posY + 22, 30, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.back")));
        this.buttonList.add(new GuiButton(4, posX + 182, posY + 120, 40, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.imbue")));
        NBTTagCompound tags = this.petCrystal.getTagCompound();
        if (tags == null) {
            this.petCrystal.setTagCompound(new NBTTagCompound());
        }
        try {
            this.PetLevel = (short)tags.getInteger("PetLevel");
        }
        catch (NullPointerException ex) {
            this.PetLevel = 0;
        }
        try {
            this.petAtk = (short)tags.getInteger("PetAttack");
        }
        catch (NullPointerException ex) {
            this.petAtk = (short)4;
        }
        try {
            this.currentHP = (short)tags.getFloat("PetHealth");
        }
        catch (NullPointerException ex) {
            this.currentHP = (short)18;
        }
        try {
            this.totalHP = (short)tags.getFloat("PetMaxHealth");
        }
        catch (NullPointerException ex) {
            this.totalHP = (short)18;
        }
        try {
            this.PetName = tags.getString("PetName");
        }
        catch (NullPointerException ex) {
            this.PetName = this.petCrystal.getDisplayName();
        }
        if (this.petAtk == 0) {
            this.petAtk = (short)4;
        }
        if (this.totalHP == 0) {
            this.totalHP = (short)18;
            this.currentHP = (short)18;
        }
        if (this.currentHP == 0) {
            this.currentHP = 1;
        }
        if (this.PetName == null || this.PetName.isEmpty()) {
            this.PetName = this.petCrystal.getDisplayName();
        }
        this.saddle = this.PetLevel >= 50 ? (tags.hasKey("isSaddled") ? (tags.getBoolean("isSaddled") ? net.minecraft.util.StatCollector.translateToLocalFormatted("gui.rpginventory.pet.saddled", this.PetName) : net.minecraft.util.StatCollector.translateToLocalFormatted("gui.rpginventory.pet.not_saddled", this.PetName)) : net.minecraft.util.StatCollector.translateToLocalFormatted("gui.rpginventory.pet.not_saddled", this.PetName)) : net.minecraft.util.StatCollector.translateToLocalFormatted("gui.rpginventory.pet.needs_level_50", this.PetName);
        this.textfield = new GuiTextField(this.fontRendererObj, posX + 70, posY + 14, 100, 20);
        this.textfield.setText(this.PetName);
        this.textfield.setMaxStringLength(32);
        this.playerLevel = (short)Minecraft.getMinecraft().thePlayer.experienceLevel;
        this.levelInfo = net.minecraft.util.StatCollector.translateToLocalFormatted("gui.rpginventory.pet.imbue_cost", this.PetLevel / 2 + 1);
        this.clazz = this.petType == 1 ? BoarPet.class : (this.petType == 2 ? SpiderPet.class : (this.petType == 3 ? ChickenPet.class : BullPet.class));
        this.ren = (RenderLiving)RenderManager.instance.getEntityClassRenderObject(this.clazz);
        try {
            this.fake = this.petType == 1 ? new BoarPet(this.p.worldObj) : this.petType == 2 ? new SpiderPet(this.p.worldObj) : this.petType == 3 ? new ChickenPet(this.p.worldObj) : new BullPet(this.p.worldObj);
        }
        catch (Throwable ex) {
            Logger.getLogger(PetGui.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    protected void keyTyped(char c, int i) {
        super.keyTyped(c, i);
        this.textfield.textboxKeyTyped(c, i);
    }

    protected void mouseClicked(int i, int j, int k) {
        super.mouseClicked(i, j, k);
        this.textfield.mouseClicked(i, j, k);
    }

    public void onGuiClosed() {
        this.sendChanges();
        super.onGuiClosed();
    }

    public void sendChanges() {
        RpgMastersAddon.SNW.sendToServer((IMessage)new PacketPetGui(this.PetName, this.PetLevel, this.currentHP, this.totalHP, this.petAtk, this.playerLevelsLost));
    }
}
