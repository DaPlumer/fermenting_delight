package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;

import java.util.List;

public enum DeathEffect implements AlcoholHalfEffect {
	INSTANCE;
	public static final MapCodec<DeathEffect> CODEC = MapCodec.unit(INSTANCE);
	public static final PacketCodec<RegistryByteBuf, DeathEffect> PACKET_CODEC = PacketCodec.unit(INSTANCE);

	@Override
	public Serializer<? extends AlcoholHalfEffect> getSerializer() {
		return DEATH;
	}

	@Override
	public boolean applyEffect(AlcoholEffectContext context) {
		//if(context.user().getWorld() instanceof ServerWorld serverWorld) context.user().kill(serverWorld);
		return true;
	}

	@Override
	public List<MutableText> getTooltipText() {
		return List.of(AlcoholHalfEffect.translatable("death"));
	}
}
