package net.daplumer.fermenters_delight.alcohol;

import net.daplumer.fermenters_delight.alcohol.effects.AlcoholConsumeData;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholHalfEffect;
import net.daplumer.fermenters_delight.datagen.tools.Time;
import net.minecraft.item.tooltip.TooltipData;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

import static net.daplumer.fermenters_delight.alcohol.effects.AlcoholHalfEffect.translatable;

public record AlcoholTooltipData(List<Text>texts) implements TooltipData {
	public static AlcoholTooltipData of (AlcoholConsumeData data){
		return new AlcoholTooltipData(texts(data));
	}
	public static List<Text> texts(AlcoholConsumeData data){
		List<Text> texts = new ArrayList<>();
		if(data.duration() != 0){
			if(data.duration() >= Time.SECOND) texts.add(translatable("duration").append(AlcoholHalfEffect.ofTicks(data.duration())));
			if(!data.instanceEffect().getTooltipText().isEmpty()){
				texts.add(translatable("instance_effects"));
				texts.addAll(data.instanceEffect().getTooltipText().stream().map(it -> Text.literal("    ").append(it)).toList());
			}if(!data.hangoverEffect().getTooltipText().isEmpty()){
				texts.add(translatable("hangover_effects"));
				texts.addAll(data.hangoverEffect().getTooltipText().stream().map(it -> Text.literal("    ").append(it)).toList());
			}
		}
		return texts;

	}
}
