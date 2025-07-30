package net.daplumer.brewing.alcohol;

import com.mojang.serialization.Lifecycle;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.effects.MobEffect;
import net.daplumer.brewing.datagen.json.AlcoholicDrinkPairBuilder;
import net.daplumer.brewing.effects.Effects;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.util.Map;

public class AlcoholDynamicRegistry {
    public static final PacketCodec<RegistryByteBuf, DrinkComponents> DRINK_COMPONENTS_PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT,DrinkComponents::getNourishment,
            PacketCodecs.FLOAT,DrinkComponents::getSaturation,
            AlcoholEffect.PACKET_CODEC,DrinkComponents::getEffect,
            SoundEvent.ENTRY_PACKET_CODEC,DrinkComponents::getDrinkSound,
            DrinkComponents::new
    );
    public static final PacketCodec<RegistryByteBuf,AlcoholicDrinkData> COCKTAIL_PACKET_CODEC = PacketCodec.tuple(
            DRINK_COMPONENTS_PACKET_CODEC, AlcoholicDrinkData::getDrinkComponents,
            PacketCodecs.BOOLEAN, AlcoholicDrinkData::getHasVirginDrink,
            Identifier.PACKET_CODEC, AlcoholicDrinkData::getID,
            AlcoholicDrinkData::new
    );
    public static final Identifier IDENTIFIER = Identifier.of(Brewing.MOD_ID,"custom_alcohols");
    public static final RegistryKey<Registry<AlcoholicDrinkData>> REGISTRY_KEY = RegistryKey.ofRegistry(IDENTIFIER);
    public static void bootstrap(Registerable<AlcoholicDrinkData> alcoholDataRegisterable){
        register(alcoholDataRegisterable, new AlcoholicDrinkPairBuilder(Identifier.of(Brewing.MOD_ID, "apple_cider"),
                new MobEffect(
                    300,
                        Map.of(StatusEffects.SATURATION, 1),
                        Map.of(StatusEffects.HUNGER, 1)
                )
            ).food(3,1F)
        );
    }
    public static void register(Registerable<AlcoholicDrinkData> alcoholicDrinkDataRegisterable, AlcoholicDrinkData data){
        alcoholicDrinkDataRegisterable.register(RegistryKey.of(REGISTRY_KEY, data.getID()), data, Lifecycle.stable());
    }
    public static void register(Registerable<AlcoholicDrinkData> alcoholicDrinkDataRegisterable, AlcoholicDrinkPairBuilder builder){
        register(alcoholicDrinkDataRegisterable, builder.toAlcoholData());
    }
}
