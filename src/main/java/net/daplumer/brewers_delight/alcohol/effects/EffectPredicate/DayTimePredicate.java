package net.daplumer.brewers_delight.alcohol.effects.EffectPredicate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewers_delight.alcohol.cups.AlcoholCup;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectPredicate;
import net.daplumer.brewers_delight.datagen.tools.Time;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.StringIdentifiable;

import java.util.List;

import static net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectPredicate.translatable;

public record DayTimePredicate(TimeOfDay lowerBound, TimeOfDay upperBound) implements AlcoholEffectPredicate {
	@Override
	public Serializer<?> getSerializer() {
		return TIME_OF_DAY;
	}

	@Override
	public List<MutableText> getTooltipText() {
		if((lowerBound.time - upperBound.time) % Time.MINECRAFT_DAY <= Time.MINUTE * 10)
			 return List.of(translatable("time_of_day",      translatable("time." + lowerBound.asString()), translatable("time." + upperBound.asString())));
		else return List.of(translatable("time_of_day_long", translatable("time." + lowerBound.asString()), translatable("time." + upperBound.asString())));
	}

	@Override
	public boolean test(AlcoholEffectContext context) {
		long time = context.user().getWorld().getTimeOfDay() % Time.MINECRAFT_DAY ;
		if(lowerBound.time > upperBound.time) return time >= lowerBound.time || time <= upperBound.time;
		else return time >= lowerBound.time && time <= upperBound().time;
	}
	public static final MapCodec<DayTimePredicate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			TimeOfDay.CODEC.fieldOf("from").forGetter(DayTimePredicate::lowerBound),
			TimeOfDay.CODEC.fieldOf("until").forGetter(DayTimePredicate::upperBound)
			).apply(instance,DayTimePredicate::new)
	);
	public static final PacketCodec<RegistryByteBuf, DayTimePredicate> PACKET_CODEC = PacketCodec.tuple(
			TimeOfDay.PACKET_CODEC, DayTimePredicate::lowerBound,
			TimeOfDay.PACKET_CODEC, DayTimePredicate::upperBound,
			DayTimePredicate::new
	);


	public enum TimeOfDay implements StringIdentifiable{
		MORNING(0),
		DAY(1000),
		NOON(6000),
		EVENING(12000),
		NIGHT(13000),
		MIDNIGHT(18000);
		public static final Codec<TimeOfDay> CODEC = Codec.stringResolver(StringIdentifiable::asString, str -> valueOf(str.toUpperCase()));
		public static final PacketCodec<RegistryByteBuf, TimeOfDay> PACKET_CODEC = PacketCodecs.indexed(index -> TimeOfDay.values()[index], Enum::ordinal).cast();
		public final long time;

		TimeOfDay(long time) {this.time = time;}

		@Override
		public String asString() {return toString().toLowerCase();}

		public long getTime() {
			return time;
		}


	}

}
