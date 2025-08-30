package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.entity.mob.PiglinEntity;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.Box;

import java.util.List;
import java.util.Objects;

import static net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect.translatable;

public record NearbyPiglinAngerEffect(float radius) implements AlcoholHalfEffect {
	public static final MapCodec<NearbyPiglinAngerEffect> CODEC = Codecs.NON_NEGATIVE_FLOAT.fieldOf("radius").xmap(NearbyPiglinAngerEffect::new, NearbyPiglinAngerEffect::radius);
	public static final PacketCodec<RegistryByteBuf, NearbyPiglinAngerEffect> PACKET_CODEC = PacketCodecs.FLOAT.xmap(NearbyPiglinAngerEffect::new,NearbyPiglinAngerEffect::radius).cast();
	public static NearbyPiglinAngerEffect of(float radius){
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
	public List<MutableText> getTooltipText() {
		return List.of(translatable("piglin_anger", radius).withColor(0x420327));
	}
}
