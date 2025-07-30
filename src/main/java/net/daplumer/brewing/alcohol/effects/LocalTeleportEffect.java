package net.daplumer.brewing.alcohol.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Keyable;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewing.alcohol.AlcoholEffect;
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
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public record LocalTeleportEffect(int hangoverDelay, Map<Difficulty, Double> maxRangesMap, float diameter) implements AlcoholEffect {

    public static final MapCodec<LocalTeleportEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codecs.POSITIVE_INT.fieldOf("hangover_length").forGetter(LocalTeleportEffect::hangoverDelay),
            Codec.simpleMap(Difficulty.CODEC, Codec.DOUBLE, Keyable.forStrings(()->Arrays.stream(Difficulty.values()).map(Difficulty::asString))).fieldOf("maximum_ranges").forGetter(LocalTeleportEffect::maxRangesMap),
            Codecs.POSITIVE_FLOAT.fieldOf("diameter").forGetter(LocalTeleportEffect::diameter)
    ).apply(instance, LocalTeleportEffect::new));
    public static final PacketCodec<RegistryByteBuf, LocalTeleportEffect> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT,
            LocalTeleportEffect::hangoverDelay,
            PacketCodecs.map(HashMap::new, Difficulty.PACKET_CODEC, PacketCodecs.DOUBLE, Difficulty.values().length),
            LocalTeleportEffect::maxRangesMap,
            PacketCodecs.FLOAT,
            LocalTeleportEffect::diameter,
            LocalTeleportEffect::new
    );
    public static final EffectType<LocalTeleportEffect> LOCAL_TELEPORTATION = EffectType.register("local_teleportation", LocalTeleportEffect.CODEC, LocalTeleportEffect.PACKET_CODEC);

    @Override
    public Integer getDuration() {
        return hangoverDelay;
    }

    @Override
    public boolean applyPreHangoverEffect(World world, Integer duration, LivingEntity user) {
        HitResult hit = user.raycast(maxRangesMap.get(user.getWorld().getDifficulty()), 0, false);

        //I just copied this from the TeleportRandomly Consume Effect
        boolean bl = false;
        for (int i = 0; i < 16; i++) {
            double d = hit.getPos().getX() + (user.getRandom().nextDouble() - 0.5) * diameter;
            double e = MathHelper.clamp(
                    hit.getPos().getY() + (user.getRandom().nextDouble() - 0.5) * diameter,
                    world.getBottomY(),
                    (world.getBottomY() + ((ServerWorld)world).getLogicalHeight() - 1)
            );
            double f = hit.getPos().getZ() + (user.getRandom().nextDouble() - 0.5) * diameter;
            if (user.hasVehicle()) {
                user.stopRiding();
            }
            Vec3d vec3d = user.getPos();
            if (user.teleport(d, e, f, true)) {
                world.emitGameEvent(GameEvent.TELEPORT, vec3d, GameEvent.Emitter.of(user));
                SoundCategory soundCategory;
                SoundEvent soundEvent;
                if (user instanceof FoxEntity) {
                    soundEvent = SoundEvents.ENTITY_FOX_TELEPORT;
                    soundCategory = SoundCategory.NEUTRAL;
                } else {
                    soundEvent = SoundEvents.ITEM_CHORUS_FRUIT_TELEPORT;
                    soundCategory = SoundCategory.PLAYERS;
                }
                world.playSound(null, hit.getPos().getX(), hit.getPos().getY(), hit.getPos().getZ(), soundEvent, soundCategory);
                user.onLanding();
                bl = true;
                break;
            }
        }
        if (bl && user instanceof PlayerEntity playerEntity) {
            playerEntity.clearCurrentExplosion();
        }
        return bl;
    }

    @Override
    public EffectType<? extends AlcoholEffect> type() {
        return LOCAL_TELEPORTATION;
    }
    public static void initialize(){

    }
    public static LocalTeleportEffect of(
            int hangoverDelay,
            float positionUncertainty,
            double maxRangeOnPeaceful,
            double maxRangeOnEasy,
            double maxRangeOnNormal,
            double maxRangeOnHard
    ){
        return new LocalTeleportEffect(hangoverDelay, Map.of(
                Difficulty.PEACEFUL, maxRangeOnPeaceful,
                Difficulty.EASY, maxRangeOnEasy,
                Difficulty.NORMAL, maxRangeOnNormal,
                Difficulty.HARD, maxRangeOnHard
        ), positionUncertainty);
    }
}
