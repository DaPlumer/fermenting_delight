package net.daplumer.fermenters_delight.alcohol.effects.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.text.MutableText;

import java.util.List;

public record InsomniaEffect(int daysWithoutSleep) implements AlcoholHalfEffect {
	public static final MapCodec<InsomniaEffect> CODEC = Codec.INT.fieldOf("days_without_sleep").xmap(InsomniaEffect::new,InsomniaEffect::daysWithoutSleep);
	public static final PacketCodec<RegistryByteBuf, InsomniaEffect> PACKET_CODEC = PacketCodecs.INTEGER.xmap(InsomniaEffect::new, InsomniaEffect::daysWithoutSleep).cast();
	@Override
	public Serializer<? extends AlcoholHalfEffect> getSerializer() {
		return INSOMNIA;
	}

	@Override
	public boolean applyEffect(AlcoholEffectContext context) {
		context.user().resetStat(Stats.CUSTOM.getOrCreateStat(Stats.TIME_SINCE_REST));
		context.user().increaseStat(Stats.CUSTOM.getOrCreateStat(Stats.TIME_SINCE_REST), daysWithoutSleep);
		return true;
	}

	@Override
	public List<MutableText> getTooltipText() {
		return List.of(AlcoholHalfEffect.translatable("insomnia", daysWithoutSleep));
	}
}
