package net.daplumer.brewing.blocks.screens;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.blocks.block_entities.DistillerBlockEntity;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class DistillerScreen extends HandledScreen<DistillerScreenHandler> {
    public static final Identifier BACKGROUND = Identifier.of(Brewing.MOD_ID, "textures/gui/distiller.png");
    public static final Identifier BLAZE_POWDER = Identifier.ofVanilla("container/slot/brewing_fuel");
    public static final Identifier MASH = Identifier.of(Brewing.MOD_ID, "container/slot/mash");
    public static final Identifier GLASS_BOTTLE = Identifier.of(Brewing.MOD_ID, "container/slot/glass_bottle");
    public static final Identifier DROPS = Identifier.of(Brewing.MOD_ID, "container/distiller/drops");
    public static final Identifier ARROW = Identifier.of(Brewing.MOD_ID, "container/distiller/arrow");
    public static final Identifier FUEL_BAR = Identifier.of(Brewing.MOD_ID, "container/distiller/blaze");
    public DistillerScreen(DistillerScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        titleX = 80;
    }
    byte bubbles = 0;
    byte hash = 0;
    float bubblesProgress = 0;
    public static final int XShift = 13;
    public static final int YShift = 3;

    @Override
    protected void drawBackground(DrawContext context, float deltaTicks, int mouseX, int mouseY) {
        int progress = getScreenHandler().getProgress();
        int fuel = getScreenHandler().getFuel();
        context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, this.x, this.y, 0.0F, 0.0F, this.backgroundWidth, this.backgroundHeight, 256, 256);
        int fuelLength = MathHelper.clamp(((fuel*69)/3600),0,69);
        if(fuelLength > 0){
            context.drawGuiTexture(RenderPipelines.GUI_TEXTURED,FUEL_BAR, 69, 4, 69 - fuelLength,0,this.x + 62 + XShift + 69 - fuelLength,this.y + 72 + YShift, fuelLength, 4);
        }
        this.drawMouseoverTooltip(context, mouseX, mouseY);
        drawSlotOverlay(0, MASH, context);
        drawSlotOverlay(1, GLASS_BOTTLE, context);
        drawSlotOverlay(2, BLAZE_POWDER, context);
        if(progress > 0){
            int progressRatio = MathHelper.clamp((progress * 38)/ DistillerBlockEntity.EVAPORATION_TIME,0,38);
            if(progressRatio > 1) context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, ARROW,7,38,0, 38-progressRatio, this.x + 53+ XShift, this.y + 21 + 38-progressRatio + YShift,7,progressRatio);
            bubblesProgress += deltaTicks;
            if((bubblesProgress > 10)){
                bubblesProgress -= 10;
                bubbles *= 2;
                hash += (byte) progress;
                hash -= (byte) progressRatio;
                hash |= bubbles;
                hash ^= (byte) fuel;
                if(((hash & 7) == 0) &! ((bubbles & 0b11111) > 0)) bubbles++;
            }
            for (int i = 0; i < 5; i++ ) if((bubbles & (1<<i)) > 0) drawBubble(i,this.x,this.y,context);
        } else {bubbles = 0; bubblesProgress = 0;}

    }
    protected void drawBubble(int index, int x, int y, DrawContext context){
        int drawX = x + 93 + XShift;
        int drawY = y + 35 + YShift;
        drawX += 3 * (index & 1);
        drawY += 2 * index;
        context.drawGuiTexture(
                RenderPipelines.GUI_TEXTURED,
                DROPS,
                drawX,
                drawY,
                3,
                3
        );
    }
    protected void drawSlotOverlay(int slot, Identifier sprite, DrawContext context){
        Slot slot1 = getScreenHandler().getSlot(slot);
        if(!slot1.hasStack()){
            context.drawGuiTexture(
                    RenderPipelines.GUI_TEXTURED,
                    sprite,
                    slot1.x + this.x,
                    slot1.y + this.y,
                    16,
                    16
            );
        }
    }
}
