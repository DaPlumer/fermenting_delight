package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.google.common.base.Predicates;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.Box;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Predicate;

public record NearbyEntityStatusEffectEffect(double range, RegistryEntry<StatusEffect> effect, int level, Optional<EntityPredicate> predicate) implements AlcoholHalfEffect {
	public NearbyEntityStatusEffectEffect(double range, RegistryEntry<StatusEffect> effect){
		this(range, effect, 0, Optional.empty());
	}
	public NearbyEntityStatusEffectEffect(double range, RegistryEntry<StatusEffect> effect, int level){
		this(range, effect, level, Optional.empty());
	}
	public NearbyEntityStatusEffectEffect(double range, RegistryEntry<StatusEffect> effect, EntityPredicate predicate){
		this(range, effect, 0, Optional.of(predicate));
	}
	public static final MapCodec<NearbyEntityStatusEffectEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Codec.DOUBLE.fieldOf("size").forGetter(NearbyEntityStatusEffectEffect::range),
		StatusEffect.ENTRY_CODEC.fieldOf("effect").forGetter(NearbyEntityStatusEffectEffect::effect),
		Codecs.NON_NEGATIVE_INT.optionalFieldOf("level", 0).forGetter(NearbyEntityStatusEffectEffect::level),
		EntityPredicate.CODEC.optionalFieldOf("predicate").forGetter(NearbyEntityStatusEffectEffect::predicate)
	).apply(instance, NearbyEntityStatusEffectEffect::new)
	);
	public static final PacketCodec<RegistryByteBuf, NearbyEntityStatusEffectEffect> PACKET_CODEC = PacketCodecs.codec(CODEC.codec()).cast();

	@Override
	public Serializer<? extends AlcoholHalfEffect> getSerializer() {
		return NEARBY_STATUS_EFFECT;
	}

	@Override
	public boolean applyEffect(AlcoholEffectContext context) {
		return !context.user().getWorld().getOtherEntities(context.user(), Box.of(context.user().getPos(), range, range, range), predicate.map(it -> (Predicate<Entity>) livingEntity -> context.user() instanceof ServerPlayerEntity player && it.test(player, livingEntity)).orElse(Predicates.alwaysTrue())).stream().filter(it -> applyStatusEffectInstance(it, context)).toList().isEmpty();
	}
	private boolean applyStatusEffectInstance(Entity entity, AlcoholEffectContext context){
		return entity instanceof LivingEntity livingEntity && livingEntity.addStatusEffect(new StatusEffectInstance(effect, context.duration(), level), context.user()
		);
	}

	@Override
	public List<MutableText> getTooltipText() {
		MutableText text = Text.translatable(effect.getKey().orElseThrow().getValue().toTranslationKey("effect")).withColor(effect.value().getColor());
		if (level != 0) text.append(" ").append(AlcoholHalfEffect.leveled(level));

		return List.of(AlcoholHalfEffect.translatable("nearby_entity", text, range / 2));
	}

}
