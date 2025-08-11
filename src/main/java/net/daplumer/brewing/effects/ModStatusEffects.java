package net.daplumer.brewing.effects;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.effects.custom.BuoyantEffect;
import net.daplumer.brewing.effects.custom.HeavyEffect;
import net.daplumer.brewing.effects.custom.PlantGrowthEffect;
import net.daplumer.brewing.effects.custom.StatusEffectWrapper;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public final class ModStatusEffects {
    private ModStatusEffects(){};
    public static final RegistryEntry<StatusEffect> FRAILNESS = register(
            "frailness",
            new StatusEffectWrapper(StatusEffectCategory.HARMFUL, 0)
                    .addAttributeModifier(EntityAttributes.MAX_HEALTH, Identifier.of(Brewing.MOD_ID, "effect.frailness"), -4.0, EntityAttributeModifier.Operation.ADD_VALUE)
    );
    public static final RegistryEntry<StatusEffect> BUOYANT = register(
            "buoyant",
            new BuoyantEffect(StatusEffectCategory.HARMFUL, 0)
    );
    public static final RegistryEntry<StatusEffect> HEAVY = register(
            "heavy",
            new HeavyEffect(StatusEffectCategory.HARMFUL, 0)
    );
    public static final RegistryEntry<StatusEffect> VISION_BLUR = register(
            "vision_blur",
            new StatusEffectWrapper(StatusEffectCategory.HARMFUL, 0)
    );
    public static final RegistryEntry<StatusEffect> CREEPER_VISION = register(
            "creeper_vision", new StatusEffectWrapper(StatusEffectCategory.HARMFUL, 0)
    );
    public static final RegistryEntry<StatusEffect> FERTILITY = register(
            "fertility",
            new PlantGrowthEffect(StatusEffectCategory.BENEFICIAL, 0)
    );


    public static RegistryEntry<StatusEffect> register(String name, StatusEffect instance){
        return Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of(Brewing.MOD_ID,name), instance);
    }
    public static void initialize(){

    }
}
