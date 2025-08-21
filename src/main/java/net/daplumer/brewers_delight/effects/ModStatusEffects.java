package net.daplumer.brewers_delight.effects;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.effects.custom.*;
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
            new StatusEffectWrapper(StatusEffectCategory.HARMFUL, 0x5C594E)
                    .addAttributeModifier(EntityAttributes.MAX_HEALTH, Identifier.of(BrewersDelight.MOD_ID, "effect.frailness"), -4.0, EntityAttributeModifier.Operation.ADD_VALUE)
    );
    public static final RegistryEntry<StatusEffect> BUOYANT = register(
            "buoyant",
            new BuoyantEffect(StatusEffectCategory.HARMFUL, 0xA9FDFF)
    );
    public static final RegistryEntry<StatusEffect> HEAVY = register(
            "heavy",
            new HeavyEffect(StatusEffectCategory.HARMFUL, 0x232929)
    );
    public static final RegistryEntry<StatusEffect> VISION_BLUR = register(
            "vision_blur",
            new StatusEffectWrapper(StatusEffectCategory.HARMFUL, 0x92A7A8)
    );
    public static final RegistryEntry<StatusEffect> CREEPER_VISION = register(
            "creeper_vision", new StatusEffectWrapper(StatusEffectCategory.HARMFUL, 0x1D682F)
    );
    public static final RegistryEntry<StatusEffect> GUILDED = register(
            "guilded", new StatusEffectWrapper(StatusEffectCategory.BENEFICIAL, 0xFFF921)
    );
    public static final RegistryEntry<StatusEffect> FERTILITY = register(
            "fertility",
            new PlantGrowthEffect(StatusEffectCategory.BENEFICIAL, 0xF3C81B)
    );
    public static final RegistryEntry<StatusEffect> FLAMING = register(
            "flaming",
            new FlamingEffect(StatusEffectCategory.BENEFICIAL, 0xc96c03)
    );
    public static final RegistryEntry<StatusEffect> STICKY = register(
            "sticky",
            new StatusEffectWrapper(StatusEffectCategory.HARMFUL,0xcd782)
                    .addAttributeModifier(EntityAttributes.MOVEMENT_SPEED, Identifier.of(BrewersDelight.MOD_ID,"effect.sticky"), -1F, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(EntityAttributes.JUMP_STRENGTH, Identifier.of(BrewersDelight.MOD_ID,"effect.sticky"), -1F, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
    );


    public static RegistryEntry<StatusEffect> register(String name, StatusEffect instance){
        return Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of(BrewersDelight.MOD_ID,name), instance);
    }
    public static void initialize(){

    }
}
