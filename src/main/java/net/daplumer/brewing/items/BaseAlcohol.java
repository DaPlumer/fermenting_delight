package net.daplumer.brewing.items;

import net.daplumer.brewing.alcohol.effects.AlcoholConsumeEffect;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.consume.UseAction;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public class BaseAlcohol extends Item {
    protected final int alcohol;
    public BaseAlcohol(Settings settings, int alcohol) {
        super(settings);
        this.alcohol = alcohol;
    }
    public static BaseAlcohol of(int alcohol, Identifier id){
        Settings settings = new Settings().maxCount(1);
        settings.modelId(id);
        settings.recipeRemainder(Items.GLASS_BOTTLE).useRemainder(Items.GLASS_BOTTLE);
        settings.registryKey(RegistryKey.of(RegistryKeys.ITEM, id));
        settings.food(new FoodComponent(0,0,true), ConsumableComponent.builder().sound(SoundEvents.ENTITY_GENERIC_DRINK).useAction(UseAction.DRINK).consumeEffect(AlcoholConsumeEffect.INSTANCE).build());
        return Registry.register(Registries.ITEM, id, new BaseAlcohol(settings, alcohol));
    }
    public int getAlcohol(){
        return alcohol;
    }
}
