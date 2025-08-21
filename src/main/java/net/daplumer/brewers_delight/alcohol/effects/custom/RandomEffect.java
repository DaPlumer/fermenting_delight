package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;

public record RandomEffect(List<AlcoholHalfEffect> effects) implements AlcoholHalfEffect {
	public static RandomEffect of(AlcoholHalfEffect... effects){
		return new RandomEffect((List.of(effects)));
	}
	public static final MapCodec<RandomEffect> CODEC = AlcoholHalfEffect.CODEC.listOf().fieldOf("effects").xmap(RandomEffect::new, RandomEffect::effects);
	public static final PacketCodec<RegistryByteBuf, RandomEffect> PACKET_CODEC = PacketCodecs.<RegistryByteBuf, AlcoholHalfEffect>toList().apply(AlcoholHalfEffect.PACKET_CODEC).xmap(RandomEffect::new, RandomEffect::effects);
	@Override
	public Serializer<? extends AlcoholHalfEffect> getSerializer() {
		return RANDOM;
	}

	/**
	 * @param context data for applying the alcoholEffect
	 * @return if the effect was successfully applied
	 */
	@Override
	public boolean applyEffect(AlcoholEffectContext context) {
		return Util.getRandom(effects, context.random()).applyEffect(context);
	}

	@Override
	public List<Text> getTooltipText() {
		List<Text> texts = new ArrayList<>();
		texts.add(Text.translatable("tooltip.alcohol_effect.possible"));
		texts.addAll(effects.stream().flatMap(effect -> effect.getTooltipText().stream()).map(text -> Text.literal("    ").append(text)).toList());
		return texts;
	}
}
