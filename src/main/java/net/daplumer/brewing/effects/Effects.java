package net.daplumer.brewing.effects;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.AlcoholConsumeEffect;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public class Effects {
    public static final RegistryEntry<StatusEffect> DRUNK_EFFECT = register("drunk", new DrunkEffect()
            .addAttributeModifier(
                    EntityAttributes.ATTACK_DAMAGE,
                    Identifier.ofVanilla("effect.strength"),
                    2.0,
                    EntityAttributeModifier.Operation.ADD_VALUE
            )
    );
    public static final RegistryEntry<StatusEffect> TIPSY_EFFECT = register("tipsy", new TipsyEffect());

    public static RegistryEntry<StatusEffect> register(String name, StatusEffect instance){
        return Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of(Brewing.MOD_ID,name), instance);
    }
    public static void initialize(){
        AlcoholConsumeEffect.initialize();
    }
}
