package net.daplumer.brewers_delight.alcohol;

import net.daplumer.brewers_delight.alcohol.effects.AlcoholConsumeData;
import net.daplumer.brewers_delight.alcohol.effects.custom.NullEffect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.tooltip.TooltipData;
import net.minecraft.text.Text;
import net.minecraft.util.StringHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public record AlcoholTooltipData(List<Text>texts) implements TooltipData {
	public static AlcoholTooltipData of (AlcoholConsumeData data){
		return new AlcoholTooltipData(texts(data));
	}
	public static List<Text> texts(AlcoholConsumeData data){
		List<Text> texts = new ArrayList<>();
		if(data.duration() != 0){
			texts.add(Text.translatable("alcohol_effect.duration").append( Text.literal(StringHelper.formatTicks(data.duration(), MinecraftClient.getInstance().world.getTickManager().getTickRate()))));
			if(!data.instanceEffect().getTooltipText().isEmpty()){
				texts.add(Text.translatable("alcohol_effect.instance_effects"));
				texts.addAll(data.instanceEffect().getTooltipText().stream().map(it -> Text.literal("    ").append(it)).toList());
			}if(!data.hangoverEffect().getTooltipText().isEmpty()){
				texts.add(Text.translatable("alcohol_effect.hangover_effects"));
				texts.addAll(data.hangoverEffect().getTooltipText().stream().map(it -> Text.literal("    ").append(it)).toList());
			}
		}
		return texts;

	}
}
