package net.daplumer.fermenters_delight.effects;

import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.effects.custom.*;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

public final class ModStatusEffects {
    public static final RegistryEntry<StatusEffect> IMMORTAL = register(
        "immortal",
        new StatusEffectWrapper(StatusEffectCategory.BENEFICIAL, 0x41e67f)
    );
    public static final RegistryEntry<StatusEffect> SILENT = register(
        "silent",
        new StatusEffectWrapper(StatusEffectCategory.BENEFICIAL, 0x05625d)
    );

    private ModStatusEffects(){}
    public static final RegistryEntry<StatusEffect> FRAILNESS = register(
            "frailness",
            new StatusEffectWrapper(StatusEffectCategory.HARMFUL, 0x5C594E)
                    .addAttributeModifier(EntityAttributes.MAX_HEALTH, of("frailness"), -4.0, EntityAttributeModifier.Operation.ADD_VALUE)
    );
    public static final RegistryEntry<StatusEffect> BUOYANT = register(
            "buoyant",
            new BuoyantEffect(StatusEffectCategory.HARMFUL, 0xA9FDFF)
    );
    public static final RegistryEntry<StatusEffect> HEAVY = register(
            "heavy",
            new HeavyEffect(StatusEffectCategory.HARMFUL, 0x232929)
    );
    public static final RegistryEntry<StatusEffect> CREEPER_VISION = register(
            "creeper_vision", new StatusEffectWrapper(StatusEffectCategory.HARMFUL, 0x1D682F)
    );
    public static final RegistryEntry<StatusEffect> WARPED = register(
            "warped", new WarpedEffect(StatusEffectCategory.BENEFICIAL, 0x14b485)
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
                    .addAttributeModifier(EntityAttributes.MOVEMENT_SPEED, of("sticky"), -1F, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(EntityAttributes.JUMP_STRENGTH, of("sticky"), -1F, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
    );
    public static final RegistryEntry<StatusEffect> QUICK_ATTACK = register(
            "quick_attack",
            new StatusEffectWrapper(StatusEffectCategory.BENEFICIAL,0x490b6e)
                    .addAttributeModifier(EntityAttributes.ATTACK_SPEED, of("quick_attack"), .2F, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
    );

    private static @NotNull Identifier of(String path) {
        return Identifier.of(FermentersDelight.MOD_ID,path);
    }

    public static final RegistryEntry<StatusEffect> REACH = register(
            "reach",
            new StatusEffectWrapper(StatusEffectCategory.BENEFICIAL, 0x4d3317)
                    .addAttributeModifier(EntityAttributes.BLOCK_INTERACTION_RANGE, of("reach"), 1.5, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(EntityAttributes.ENTITY_INTERACTION_RANGE, of("reach"), 1.5, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
    );
    public static final RegistryEntry<StatusEffect> STRONG_KNEES = register(
        "strong_knees",
        new StatusEffectWrapper(StatusEffectCategory.BENEFICIAL, 0x790b12)
            .addAttributeModifier(EntityAttributes.SAFE_FALL_DISTANCE, of("strong_knees"), 500, EntityAttributeModifier.Operation.ADD_VALUE)
    );
    public static final RegistryEntry<StatusEffect> CLIMBING = register(
        "climbing",
        new StatusEffectWrapper(StatusEffectCategory.BENEFICIAL, 0xdddddd)
    );


    public static RegistryEntry<StatusEffect> register(String name, StatusEffect instance){
        return Registry.registerReference(Registries.STATUS_EFFECT, of(name), instance);
    }
    public static void initialize(){
        StatusEffects.GLOWING.value()
                .addAttributeModifier(EntityAttributes.TEMPT_RANGE, Identifier.ofVanilla("effect.glowing"), 2, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE);

    }
}
