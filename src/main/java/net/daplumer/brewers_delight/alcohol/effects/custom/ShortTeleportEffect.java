package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Keyable;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.FoxEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record ShortTeleportEffect(Map<Difficulty, Double> distanceMap, float positionUncertainty) implements AlcoholHalfEffect {
    public static ShortTeleportEffect of(Double peacefulDistance, Double easyDistance, Double normalDistance, Double hardDistance, float positionUncertainty){
        return new ShortTeleportEffect(
                Map.of(
                        Difficulty.PEACEFUL, peacefulDistance,
                        Difficulty.EASY, easyDistance,
                        Difficulty.NORMAL, normalDistance,
                        Difficulty.HARD, hardDistance
                ),
                positionUncertainty
        );
    }
    public static final MapCodec<ShortTeleportEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.simpleMap(Difficulty.CODEC, Codec.DOUBLE, Keyable.forStrings(() -> Arrays.stream(Difficulty.values()).map(Difficulty::asString))).fieldOf("maximum_distances").forGetter(ShortTeleportEffect::distanceMap),
            Codecs.POSITIVE_FLOAT.fieldOf("position_uncertainty").forGetter(ShortTeleportEffect::positionUncertainty)
    ).apply(instance,ShortTeleportEffect::new));
    public static final PacketCodec<RegistryByteBuf, ShortTeleportEffect> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.map(HashMap::new, Difficulty.PACKET_CODEC, PacketCodecs.DOUBLE), ShortTeleportEffect::distanceMap,
            PacketCodecs.FLOAT, ShortTeleportEffect::positionUncertainty,
            ShortTeleportEffect::new
    );

    @Override
    public Serializer<? extends AlcoholHalfEffect> getSerializer() {
        return SHORT_TELEPORT;
    }

    @Override
    public boolean applyEffect(AlcoholEffectContext context) {
        World world = context.user().getWorld();
        double maxDistance = distanceMap.get(context.user().getWorld().getDifficulty());
        HitResult hitResult = context.user().raycast(maxDistance, 0, true);
        boolean bl = false;
        Vec3d pos = hitResult.getPos();
        //pretty much copy-pasted
        for (int i = 0; i < 16; i++) {
            double d = pos.getX() + (context.user().getRandom().nextDouble() - 0.5) * positionUncertainty;
            double e = MathHelper.clamp(
                    pos.getY() + (context.user().getRandom().nextDouble() - 0.5) * positionUncertainty,
                    world.getBottomY(),
                    (world.getBottomY() + ((ServerWorld)world).getLogicalHeight() - 1)
            );
            double f = pos.getZ() + (context.user().getRandom().nextDouble() - 0.5) * positionUncertainty;
            if (context.user().hasVehicle()) {
                context.user().stopRiding();
            }

            Vec3d vec3d = context.user().getPos();
            if (context.user().teleport(d, e, f, true)) {
                world.emitGameEvent(GameEvent.TELEPORT, vec3d, GameEvent.Emitter.of(context.user()));
                world.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.ITEM_CHORUS_FRUIT_TELEPORT, SoundCategory.PLAYERS);
                context.user().onLanding();
                bl = true;
                break;
            }
        }
        context.user().clearCurrentExplosion();
        return bl;
    }

    @Override
    public List<Text> getTooltipText() {
        return List.of(
                Text.translatable("alcohol_effect.position_hop").withColor(Colors.PURPLE)
        );
    }

    public static void initialize(){}
}
