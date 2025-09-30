package net.daplumer.fermenters_delight.alcohol.effects.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholHalfEffect;
import net.daplumer.fermenters_delight.effects.ModStatusEffects;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.MutableText;
import net.minecraft.util.Colors;

import java.util.List;

public record AccelerateEffect(float speed) implements AlcoholHalfEffect {
	public static final MapCodec<AccelerateEffect> CODEC = Codec.FLOAT.fieldOf("speed").xmap(AccelerateEffect::new, AccelerateEffect::speed);
	public static final PacketCodec<RegistryByteBuf, AccelerateEffect> PACKET_CODEC = PacketCodecs.FLOAT.xmap(AccelerateEffect::new, AccelerateEffect::speed).cast();
	@Override
	public Serializer<? extends AlcoholHalfEffect> getSerializer() {
		return ACCELERATE;
	}

	@Override
	public boolean applyEffect(AlcoholEffectContext context) {
		if(context.user().hasStatusEffect(ModStatusEffects.STICKY)) return false;
		context.user().addVelocity(context.user().getRotationVec(1.0F).multiply(speed));
		context.user().velocityModified = true;
		return true;
	}

	@Override
	public List<MutableText> getTooltipText() {
		return List.of(AlcoholHalfEffect.translatable("accelerate").withColor(Colors.CYAN));
	}
}
