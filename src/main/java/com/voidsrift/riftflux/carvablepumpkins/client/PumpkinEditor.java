package com.voidsrift.riftflux.carvablepumpkins.client;

import com.voidsrift.riftflux.carvablepumpkins.CarvablePumpkinsContent;
import com.voidsrift.riftflux.carvablepumpkins.PumpkinCarvingStyle;
import com.voidsrift.riftflux.carvablepumpkins.PumpkinEditorClosePacket;
import com.voidsrift.riftflux.carvablepumpkins.PumpkinFacePacket;
import com.voidsrift.riftflux.carvablepumpkins.PumpkinOpenPacket;
import com.voidsrift.riftflux.carvablepumpkins.TileEntityCarvablePumpkin;
import com.voidsrift.riftflux.carvablepumpkins.PumpkinPresetEditPacket;
import com.voidsrift.riftflux.carvablepumpkins.PumpkinUserPresets;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import com.voidsrift.riftflux.carvablepumpkins.PumpkinDrafts;
import com.voidsrift.riftflux.carvablepumpkins.PumpkinDrafts.Draft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** Event-driven edits are published immediately; Exit keeps all applied changes. */
public final class PumpkinEditor extends GuiScreen {
    private static final ResourceLocation BACKGROUND=new ResourceLocation("minecraft:textures/blocks/pumpkin_side.png");
    private final int x,y,z,side;
    private final int[] rows;
    private boolean lit;
    private int tint;
    private boolean orangeOutline,outlineDisabled;
    private int preset=-1;
    private final PumpkinDrafts drafts=new PumpkinDrafts();
    private int left,top,cell;
    private int lastU=-1,lastV,lastButton=-1;
    private GuiButton delete;
    private GuiButton save;
    private final List<PumpkinUserPresets.Entry> library;
    public PumpkinEditor(PumpkinOpenPacket packet) {
        x=packet.x;y=packet.y;z=packet.z;side=packet.side;
        rows=packet.rows.clone();lit=packet.lit;tint=packet.tint;orangeOutline=packet.orangeOutline;outlineDisabled=packet.outlineDisabled;
        drafts.remember(-1,rows,orangeOutline,outlineDisabled);
        library = new ArrayList<PumpkinUserPresets.Entry>(packet.presets);
    }
    public void reopen(PumpkinOpenPacket packet) {
        int builtins = PumpkinPresets.PRESETS.size();
        int firstChanged = 0;
        int common = Math.min(library.size(), packet.presets.size());
        while (firstChanged < common && library.get(firstChanged).matches(packet.presets.get(firstChanged))) {
            firstChanged++;
        }
        if (firstChanged < library.size()) {
            drafts.clearFrom(builtins + firstChanged, builtins + library.size());
            if (preset >= builtins + firstChanged) preset = -1;
        }
        library.clear();
        library.addAll(packet.presets);
        System.arraycopy(packet.rows,0,rows,0,16);
        lit=packet.lit;tint=packet.tint;orangeOutline=packet.orangeOutline;outlineDisabled=packet.outlineDisabled;
        rememberDraft();
    }
    @Override public boolean doesGuiPauseGame() { return false; }
    @Override public void initGui() {
        cell=Math.max(4,Math.min(24,Math.min((height-74)/16,(width-16)/16)));
        left=width/2-cell*8;top=Math.max(4,(height-cell*16-56)/2);
        buttonList.clear();int buttonsY=top+cell*16+8;
        int bx=width/2-136;
        buttonList.add(new GuiButton(2,bx,buttonsY,84,20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.preset")));
        buttonList.add(new GuiButton(6,bx+88,buttonsY,96,20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.outline_toggle")));
        buttonList.add(new GuiButton(3,bx+188,buttonsY,84,20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.preset_2")));
        save=new GuiButton(7,bx,buttonsY+24,88,20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.save_preset"));buttonList.add(save);
        delete=new GuiButton(8,bx+92,buttonsY+24,88,20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.delete_preset"));buttonList.add(delete);
        buttonList.add(new GuiButton(5,bx+184,buttonsY+24,88,20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.exit")));updateDelete();
    }
    @Override public void drawScreen(int mouseX,int mouseY,float partialTicks) {
        drawDefaultBackground();GL11.glColor4f(1,1,1,1);
        mc.getTextureManager().bindTexture(BACKGROUND);
        func_146110_a(left,top,0,0,cell*16,cell*16,cell*16,cell*16);
        for(int v=0;v<16;v++) for(int u=0;u<16;u++) {
            if((rows[v]&(1<<u))==0) continue;
            int px=left+u*cell,py=top+v*cell;
            int rgb=PumpkinCarvingStyle.pixel(rows,u,v,lit,tint,orangeOutline,outlineDisabled);
            drawRect(px,py,px+cell,py+cell,0xFF000000|rgb);
        }
        if(mouseX>=left&&mouseY>=top&&mouseX<left+cell*16&&mouseY<top+cell*16) {
            int px=left+(mouseX-left)/cell*cell,py=top+(mouseY-top)/cell*cell;
            drawRect(px,py,px+cell,py+cell,0x66FF0000);
        }
        super.drawScreen(mouseX,mouseY,partialTicks);
    }
    @Override protected void mouseClicked(int mouseX,int mouseY,int button) { super.mouseClicked(mouseX,mouseY,button);paint(mouseX,mouseY,button); }
    @Override protected void mouseClickMove(int mouseX,int mouseY,int button,long elapsed) { paint(mouseX,mouseY,button); }
    @Override protected void mouseMovedOrUp(int mouseX,int mouseY,int button) { super.mouseMovedOrUp(mouseX,mouseY,button);if(button>=0) { lastU=-1;lastButton=-1; } }
    private void paint(int mouseX,int mouseY,int button) {
        if((button!=0&&button!=1)||mouseX<left||mouseY<top||mouseX>=left+cell*16||mouseY>=top+cell*16) { lastU=-1;lastButton=-1;return; }
        int u=(mouseX-left)/cell,v=(mouseY-top)/cell;
        int px=lastU>=0&&lastButton==button?lastU:u,py=lastU>=0&&lastButton==button?lastV:v;
        int dx=Math.abs(u-px),dy=-Math.abs(v-py),sx=px<u?1:-1,sy=py<v?1:-1,error=dx+dy;
        boolean changed=false;
        // Join successive input events so fast strokes have no skipped pixels.
        while(true) {
            int next=button==0?rows[py]|(1<<px):rows[py]&~(1<<px);
            if(next!=rows[py]) { rows[py]=next;changed=true; }
            if(px==u&&py==v) break;
            int twice=2*error;
            if(twice>=dy) { error+=dy;px+=sx; }
            if(twice<=dx) { error+=dx;py+=sy; }
        }
        lastU=u;lastV=v;lastButton=button;
        if(changed) publish();
    }
    private void publish() { PumpkinFacePacket packet=new PumpkinFacePacket(x,y,z,side,rows,orangeOutline);packet.outlineDisabled=outlineDisabled;CarvablePumpkinsContent.network.sendToServer(packet); }
    @Override public void onGuiClosed() { CarvablePumpkinsContent.network.sendToServer(new PumpkinEditorClosePacket(x,y,z,side)); }
    @Override protected void actionPerformed(GuiButton button) {
        switch(button.id) {
            case 2:cycle(-1);break;
            case 3:cycle(1);break;
            case 5:mc.displayGuiScreen(null);break;
            case 6:
                if(outlineDisabled) { if(orangeOutline) orangeOutline=false;else outlineDisabled=false; }
                else if(!orangeOutline) orangeOutline=true;
                else outlineDisabled=true;
                publish();break;
            case 7:
                if (library.size() >= PumpkinUserPresets.LIMIT) break;
                rememberDraft();
                PumpkinUserPresets.Entry entry = new PumpkinUserPresets.Entry(rows, orangeOutline, outlineDisabled);
                CarvablePumpkinsContent.network.sendToServer(new PumpkinPresetEditPacket(library.size(), entry));
                preset = PumpkinPresets.PRESETS.size() + library.size();
                library.add(entry);
                updateDelete();
                break;
            case 8:
                int index = preset - PumpkinPresets.PRESETS.size();
                if (index < 0 || index >= library.size()) break;
                CarvablePumpkinsContent.network.sendToServer(new PumpkinPresetEditPacket(index, null));
                drafts.deleted(preset, PumpkinPresets.PRESETS.size() + library.size());
                library.remove(index);
                preset = -1;
                updateDelete();
                break;
            default:break;
        }
    }
    private void cycle(int step) {
        int builtins=PumpkinPresets.PRESETS.size(),count=builtins+library.size();
        if(count==0) return;
        rememberDraft();
        // Include the opening drawing as a temporary working preset, so going
        // back from the first preset also restores edits made before cycling.
        preset=((preset+1+step+count+1)%(count+1))-1;
        int[] selected;boolean style=orangeOutline,disabled=outlineDisabled;
        Draft draft=drafts.get(preset);
        if(draft!=null) { selected=draft.rows;style=draft.orange;disabled=draft.disabled; }
        else if(preset<builtins) selected=PumpkinPresets.PRESETS.get(preset).rows;
        else { PumpkinUserPresets.Entry entry=library.get(preset-builtins);selected=entry.rows;style=entry.orangeOutline;disabled=entry.outlineDisabled; }
        boolean changed=disabled!=outlineDisabled||style!=orangeOutline||!Arrays.equals(rows,selected);
        System.arraycopy(selected,0,rows,0,16);orangeOutline=style;outlineDisabled=disabled;updateDelete();
        if(changed) publish();
    }
    private void rememberDraft() {
        drafts.remember(preset,rows,orangeOutline,outlineDisabled);
    }
    private void updateDelete() {
        if (save != null) save.enabled = library.size() < PumpkinUserPresets.LIMIT;
        if (delete != null) delete.enabled = preset >= PumpkinPresets.PRESETS.size()
                && preset < PumpkinPresets.PRESETS.size() + library.size();
    }
    public void synchronise(TileEntityCarvablePumpkin tile) {
        if(tile.xCoord!=x||tile.yCoord!=y||tile.zCoord!=z) return;
        lit=tile.data.lit;tint=tile.data.tint;
    }
    public void presetsReloaded(int previousCount) {
        if(preset>=previousCount) preset+=PumpkinPresets.PRESETS.size()-previousCount;
        else if(preset>=PumpkinPresets.PRESETS.size()) preset=-1;
        updateDelete();
    }
}

