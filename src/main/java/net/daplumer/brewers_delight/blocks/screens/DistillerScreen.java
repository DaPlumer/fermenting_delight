package net.daplumer.brewers_delight.blocks.screens;

import net.daplumer.brewers_delight.BrewersDelight;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class DistillerScreen extends HandledScreen<DistillerScreenHandler> {
    public static final Identifier BACKGROUND = Identifier.of(BrewersDelight.MOD_ID, "textures/gui/container/distiller.png");
    public static final Identifier BLAZE_POWDER = Identifier.ofVanilla("container/slot/brewing_fuel");
    public static final Identifier MASH = Identifier.of(BrewersDelight.MOD_ID, "container/slot/mash");
    public static final Identifier GLASS_BOTTLE = Identifier.of(BrewersDelight.MOD_ID, "container/slot/glass_bottle");
    public static final Identifier DROPS = Identifier.of(BrewersDelight.MOD_ID, "container/distiller/drops");
    public static final Identifier ARROW = Identifier.of(BrewersDelight.MOD_ID, "container/distiller/arrow");
    public static final Identifier FUEL_BAR = Identifier.of(BrewersDelight.MOD_ID, "container/distiller/blaze");
    public DistillerScreen(DistillerScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        titleX = 56 ;
        titleY = 12;
        backgroundHeight = 180;
        playerInventoryTitleY += 32;
    }
    byte leftBubbles = 0;
    byte middleBubbles = 0;
    byte rightBubbles = 0;
    byte hash = 0;
    float bubblesProgress = 0;
    public static final int XShift = 0;
    public static final int YShift = 0;

    @Override
    protected void drawBackground(DrawContext context, float deltaTicks, int mouseX, int mouseY) {
        int progress = getScreenHandler().getProgress();
        int fuel = getScreenHandler().getFuel();
        context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, this.x, this.y, 0.0F, 0.0F, this.backgroundWidth, this.backgroundHeight, 256, 256);
        int fuelLength = MathHelper.clamp((fuel*20/1200),0,29);
        if(fuelLength > 0){
            context.drawGuiTexture(RenderPipelines.GUI_TEXTURED,FUEL_BAR, 20, 4, 0,0,this.x + 52 + XShift,this.y + 67 + YShift, fuelLength, 4);
        }
        if(getScreenHandler().getRecipeTime() > 0){
            int arrowLength = MathHelper.clamp((progress*35)/ getScreenHandler().getRecipeTime(), 0, 35);
            if(arrowLength > 0){
                context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, ARROW, 7, 35, 0, 35 - arrowLength, x + 90 + XShift, y + 31 + 35 - arrowLength,7,arrowLength);
            }
        }


        this.drawMouseoverTooltip(context, mouseX, mouseY);

        drawSlotOverlay(3, MASH, context);
        drawSlotOverlay(4, GLASS_BOTTLE, context);
        drawSlotOverlay(2, BLAZE_POWDER, context);
        if(progress > 0){
            bubblesProgress += deltaTicks;
            if((bubblesProgress > 10)){
                bubblesProgress -= 10;
                leftBubbles *= 2;
                middleBubbles *= 2;
                rightBubbles *= 2;
                hash += (byte) progress;
                hash |= leftBubbles;
                hash *= middleBubbles;
                hash ^= rightBubbles;
                hash ^= (byte) fuel;
                if((((hash ^ rightBubbles) & 3) == 0) &! ((leftBubbles & 0b11111) > 0)) leftBubbles++;
                if((((hash ^ leftBubbles) & 3) == 0) &! ((middleBubbles & 0b11111) > 0)) middleBubbles++;
                if((((hash ^ middleBubbles) & 3) == 0) &! ((rightBubbles & 0b11111) > 0)) rightBubbles++;
            }
            for (int i = 0; i < 6; i++ ) if((leftBubbles & (1<<i)) > 0) drawLeftBubble(context,i);
            for (int i = 0; i < 8; i++ ) if((middleBubbles & (1<<i)) > 0) drawCenterBubble(context,i);
            for (int i = 0; i < 6; i++ ) if((rightBubbles & (1<<i)) > 0) drawRightBubble(context,i);
        }

    }
    private void drawBubble(DrawContext context, BubbleSize size, int x, int y){
        int pixelSize = switch (size){
            case LARGE -> 5;
            case MEDIUM -> 4;
            case SMALL -> 3;
        };
        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, size.id, x + this.x +XShift,y + this.y + YShift, pixelSize, pixelSize);

    }
    private void drawLeftBubble(DrawContext context, int id){
        drawBubble(context, getLeftBubbleSize(id), getLeftBubbleX(id), getLeftBubbleY(id));
    }
    private void drawRightBubble(DrawContext context, int id){
        drawBubble(context, getRightBubbleSize(id), getRightBubbleX(id), getRightBubbleY(id));
    }
    private void drawCenterBubble(DrawContext context, int id){
        drawBubble(context, getCenterBubbleSize(id), getCenterBubbleX(id), getCenterBubbleY(id));
    }

    private static int getLeftBubbleX(int id){
        return switch (id){
            case 0,3,4 -> 56;
            case 1,2 -> 55;
            case 5 -> 60;

			default -> throw new IllegalStateException("Unexpected value: " + id);
		};
    }
    private static int getCenterBubbleX(int id){
        return switch (id){
            case 0 -> 60;
            case 1 -> 64;
            case 2 -> 65;
            case 3,4 ->61;
            case 5 -> 63;
            case 6,7 -> 57;

            default -> throw new IllegalStateException("Unexpected value: " + id);
        };
    }
    private static int getLeftBubbleY(int id){
        return switch (id){
            case 0 ->62;
            case 1 ->57;
            case 2 ->50;
            case 3 ->38;
            case 4 ->29;
            case 5 ->18;
            default -> throw new IllegalStateException("Unexpected value: " + id);
        };
    }
    private static int getCenterBubbleY(int id){
        return switch (id){
            case 0 ->60;
            case 1 ->55;
            case 2 ->50;
            case 3 ->45;
            case 4 ->40;
            case 5 ->35;
            case 6 ->22;
            case 7 ->14;
            default -> throw new IllegalStateException("Unexpected value: " + id);
        };
    }
    private static int getRightBubbleY(int id){
        return switch (id){
            case 0 ->61;
            case 1 ->56;
            case 2 ->52;
            case 3 ->45;
            case 4 ->33;
            case 5 ->26;
            default -> throw new IllegalStateException("Unexpected value: " + id);
        };
    }
    private static int getRightBubbleX(int id){
        return switch (id){
            case 0 ->66;
            case 1 ->60;
            case 2,5 ->61;
            case 3 ->56;
            case 4 ->59;
            default -> throw new IllegalStateException("Unexpected value: " + id);
        };
    }
    private static BubbleSize getLeftBubbleSize(int id){
        return switch (id){

            case 1,3 -> BubbleSize.MEDIUM;
            case 2 -> BubbleSize.LARGE;
            default -> BubbleSize.SMALL;
        };
    }
    private static BubbleSize getCenterBubbleSize(int id){
        return switch (id){

            case 1 -> BubbleSize.MEDIUM;
            case 0,3 -> BubbleSize.LARGE;
            default -> BubbleSize.SMALL;
        };
    }
    private static BubbleSize getRightBubbleSize(int id){
        return id == 5?BubbleSize.MEDIUM:BubbleSize.SMALL;
    }
    private enum BubbleSize{
        SMALL("small"),
        MEDIUM("medium"),
        LARGE("large");
        private Identifier id;
        BubbleSize(String id){
            this.id = Identifier.of(BrewersDelight.MOD_ID,"container/distiller/" + id + "_drop");
        }
        Identifier getId(){
            return id;
        }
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
