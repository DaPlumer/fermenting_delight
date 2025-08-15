package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.AbstractPiglinEntity;
import net.minecraft.entity.mob.PiglinEntity;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;

import java.util.List;
import java.util.Objects;

public record NearbyPiglinAngerEffect(double radius) implements AlcoholHalfEffect {
	public static final MapCodec<NearbyPiglinAngerEffect> CODEC = Codec.DOUBLE.fieldOf("radius").xmap(NearbyPiglinAngerEffect::new,NearbyPiglinAngerEffect::radius);
	public static final PacketCodec<RegistryByteBuf, NearbyPiglinAngerEffect> PACKET_CODEC = PacketCodecs.DOUBLE.xmap(NearbyPiglinAngerEffect::new,NearbyPiglinAngerEffect::radius).cast();
	public static NearbyPiglinAngerEffect of(double radius){
		return new NearbyPiglinAngerEffect(radius);
	}
	@Override
	public Serializer<? extends AlcoholHalfEffect> getSerializer() {
		return PIGLIN_ANGERING;
	}

	@Override
	public boolean applyEffect(AlcoholEffectContext context) {
		List<PiglinEntity> piglins = context.user().getWorld().getNonSpectatingEntities(PiglinEntity.class, Box.of(context.user().getPos(), radius,radius,radius));
		List<ZombifiedPiglinEntity> zombifiedPiglinEntities = context.user().getWorld().getNonSpectatingEntities(ZombifiedPiglinEntity.class, Box.of(context.user().getPos(), radius,radius,radius));
		if(
				piglins.stream().anyMatch(piglinEntity -> Objects.equals(piglinEntity.getTarget(), context.user())) ||
				zombifiedPiglinEntities.stream().anyMatch(piglinEntity -> Objects.equals(piglinEntity.getTarget(), context.user()))
		) {
			piglins.forEach(entity -> entity.setTarget(context.user()));
			zombifiedPiglinEntities.forEach(entity -> entity.setTarget(context.user()));
			return true;
		}
		return false;
	}

	@Override
	public List<Text> getTooltipText() {
		return List.of(
				Text.translatable("alcohol_effect.piglin_anger").withColor(0x420327)
		);
	}
}
