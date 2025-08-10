package net.daplumer.brewing.alcohol;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.effects.AlcoholConsumeData;
import net.daplumer.brewing.alcohol.effects.AlcoholConsumeEffect;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipData;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Optional;

public class AlcoholicDrink extends Item {
    public static final int SECOND = 20;
    public static final int MINUTE = SECOND * 60;
    public static final ComponentType<AlcoholicDrinkData> CONSUME_DATA = Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(Brewing.MOD_ID, "alcoholic_drink_data_type"), ComponentType.<AlcoholicDrinkData>builder().codec(AlcoholicDrinkData.CODEC.codec()).packetCodec(AlcoholicDrinkData.PACKET_CODEC).cache().build());

    public AlcoholicDrink(Settings settings) {
        super(settings);
    }

    @Override
    public void postProcessComponents(ItemStack stack) {
        super.postProcessComponents(stack);
        AlcoholicDrinkData data = stack.getOrDefault(CONSUME_DATA, AlcoholicDrinkData.DEFAULT);
        stack.set(DataComponentTypes.ITEM_NAME, Text.translatable("item." + data.id().getNamespace() + "." + data.id().getPath()));
        stack.set(DataComponentTypes.ITEM_MODEL, data.modelId());
        stack.set(DataComponentTypes.FOOD, new FoodComponent(data.nutrition(),data.saturation(), true));
        stack.set(DataComponentTypes.CONSUMABLE, ConsumableComponent.builder().consumeEffect(AlcoholConsumeEffect.INSTANCE).sound(data.drinkSound()).build());
    }
    public static ItemStack ofData(AlcoholicDrinkData data){
        ItemStack stack = Brewing.ALCOHOLIC_DRINK.getDefaultStack();
        stack.set(CONSUME_DATA, data);
        stack.set(DataComponentTypes.ITEM_NAME, Text.translatable("item." + data.id().getNamespace() + "." + data.id().getPath()));
        stack.set(DataComponentTypes.ITEM_MODEL, data.modelId());
        stack.set(DataComponentTypes.FOOD, new FoodComponent(data.nutrition(),data.saturation(), true));
        stack.set(DataComponentTypes.CONSUMABLE, ConsumableComponent.builder().consumeEffect(AlcoholConsumeEffect.INSTANCE).sound(data.drinkSound()).build());
        return stack;
    }
}