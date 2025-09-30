package net.daplumer.fermenters_delight.alcohol.ordering;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Identifier;

import java.util.Optional;

public record AlcoholicDataOrderInfo(Optional<Identifier> goesBefore, Optional<Identifier> goesAfter) {
	public static final AlcoholicDataOrderInfo EMPTY = new AlcoholicDataOrderInfo(Optional.empty(), Optional.empty());
	public static final MapCodec<AlcoholicDataOrderInfo> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Identifier.CODEC.optionalFieldOf("goes_before").forGetter(AlcoholicDataOrderInfo::goesBefore),
			Identifier.CODEC.optionalFieldOf("goes_after").forGetter(AlcoholicDataOrderInfo::goesAfter)
			).apply(instance, AlcoholicDataOrderInfo::new)
	);
	public static final PacketCodec<RegistryByteBuf, AlcoholicDataOrderInfo> PACKET_CODEC = PacketCodec.tuple(
			PacketCodecs.optional(Identifier.PACKET_CODEC), AlcoholicDataOrderInfo::goesBefore,
			PacketCodecs.optional(Identifier.PACKET_CODEC), AlcoholicDataOrderInfo::goesAfter,
			AlcoholicDataOrderInfo::new
	);
}
