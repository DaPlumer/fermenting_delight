package net.daplumer.brewing.alcohol;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.effects.AlcoholConsumeData;
import net.daplumer.brewing.alcohol.effects.custom.StatusEffectEffect;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.event.registry.DynamicRegistryView;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public class AlcoholDynamicRegistry {
    private AlcoholDynamicRegistry(){}
    public static final RegistryKey<Registry<AlcoholicDrinkData>> REGISTRY_KEY = RegistryKey.ofRegistry(Identifier.of(Brewing.MOD_ID, "alcohols"));
    public static void bootstrap(Registerable<AlcoholicDrinkData> registerable){
        register(registerable, new AlcoholicDrinkData(
                Identifier.of(Brewing.MOD_ID, "apple_cider"),
                new AlcoholConsumeData(
                        300,
                        StatusEffectEffect.of(StatusEffects.SATURATION),
                        StatusEffectEffect.of(StatusEffects.HUNGER)
                    ),
                1,
                .5F,
                SoundEvents.ENTITY_GENERIC_DRINK
                )
        );
    }
    public static void register(Registerable<AlcoholicDrinkData> registerable, AlcoholicDrinkData data){
        registerable.register(RegistryKey.of(REGISTRY_KEY, data.id()), data);
    }
    public static void initialize(){
        DynamicRegistries.registerSynced(REGISTRY_KEY, AlcoholicDrinkData.CODEC.codec());
    }


}
