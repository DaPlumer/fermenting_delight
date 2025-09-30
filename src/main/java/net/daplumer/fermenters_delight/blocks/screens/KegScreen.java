package net.daplumer.fermenters_delight.blocks.screens;

import net.daplumer.fermenters_delight.FermentersDelight;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.CyclingSlotIcon;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

public class KegScreen extends HandledScreen<KegScreenHandler> {
    public static final Identifier BACKGROUND = Identifier.of(FermentersDelight.MOD_ID, "textures/gui/container/keg.png");
    private static final Identifier MASH_TEXTURE = Identifier.of(FermentersDelight.MOD_ID, "container/slot/mash");
    public KegScreen(KegScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
    }
    private final CyclingSlotIcon mashIcon = new CyclingSlotIcon(0);

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        super.render(context, mouseX, mouseY, deltaTicks);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void drawBackground(DrawContext context, float deltaTicks, int mouseX, int mouseY) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, this.x, this.y, 0.0F, 0.0F, this.backgroundWidth, this.backgroundHeight, 256, 256);
        mashIcon.render(handler,context,deltaTicks,x,y);

    }

    @Override
    protected void handledScreenTick() {
        mashIcon.updateTexture(List.of(Identifier.of(FermentersDelight.MOD_ID, "container/slot/mash")));
    }
}
