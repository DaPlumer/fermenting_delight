package net.daplumer.brewers_delight.alcohol;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.text.Text;
import net.minecraft.util.StringHelper;

import java.util.ArrayList;
import java.util.List;

public class AlcoholTooltipComponent implements TooltipComponent {
	private final List<Text> texts;
	private final int height;
	public static AlcoholTooltipComponent of(AlcoholTooltipData data){
		return new AlcoholTooltipComponent(data.texts());

	}

	private AlcoholTooltipComponent(List<Text> texts) {
		this.texts = texts;
		height = texts.size() * 10;
	}

	@Override
	public int getHeight(TextRenderer textRenderer) {
		return height;
	}

	@Override
	public int getWidth(TextRenderer textRenderer) {
		return texts.stream().mapToInt(textRenderer::getWidth).max().orElse(0);
	}

	@Override
	public void drawText(DrawContext context, TextRenderer textRenderer, int x, int y) {
		for (int i = 0; i < texts.size(); i++) {
			context.drawText(textRenderer, texts.get(i), x, y + i * 10, -1, true);
		}
	}
}
