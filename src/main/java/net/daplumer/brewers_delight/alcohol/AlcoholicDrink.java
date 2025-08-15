package net.daplumer.brewers_delight.alcohol;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholConsumeEffect;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholDrinkBlockEntity;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholicDrinkBlockEntityRenderer;
import net.daplumer.brewers_delight.blocks.custom.AlcoholicDrinkBlock;
import net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.*;
import net.minecraft.item.tooltip.TooltipData;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class AlcoholicDrink extends BlockItem {
    public static final int SECOND = 20;
    public static final int MINUTE = SECOND * 60;
    public static final ComponentType<AlcoholicDrinkData> CONSUME_DATA = Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(BrewersDelight.MOD_ID, "alcoholic_drink_data_type"), ComponentType.<AlcoholicDrinkData>builder().codec(AlcoholicDrinkData.CODEC.codec()).packetCodec(AlcoholicDrinkData.PACKET_CODEC).cache().build());

    public AlcoholicDrink(Settings settings) {
        super(BrewersDelight.ALCOHOLIC_DRINK_BLOCK,settings);
    }

    @Override
    public void postProcessComponents(ItemStack stack) {
        super.postProcessComponents(stack);
        AlcoholicDrinkData data = stack.getOrDefault(CONSUME_DATA, AlcoholicDrinkData.EMPTY);
        stack.set(DataComponentTypes.ITEM_NAME, Text.translatable("item." + data.id().getNamespace() + "." + data.id().getPath()));
        stack.set(DataComponentTypes.ITEM_MODEL, data.modelId());
        stack.set(DataComponentTypes.FOOD, new FoodComponent(data.nutrition(),data.saturation(), true));
        stack.set(DataComponentTypes.CONSUMABLE, ConsumableComponent.builder().consumeEffect(AlcoholConsumeEffect.INSTANCE).sound(data.drinkSound()).build());
    }
    public static ItemStack ofData(AlcoholicDrinkData data){
        ItemStack stack = BrewersDelight.ALCOHOLIC_DRINK.getDefaultStack();
        stack.set(CONSUME_DATA, data);
        stack.set(DataComponentTypes.ITEM_NAME, Text.translatable("item." + data.id().getNamespace() + "." + data.id().getPath()));
        stack.set(DataComponentTypes.ITEM_MODEL, data.modelId());
        stack.set(DataComponentTypes.FOOD, new FoodComponent(data.nutrition(),data.saturation(), true));
        stack.set(DataComponentTypes.CONSUMABLE, ConsumableComponent.builder().consumeEffect(AlcoholConsumeEffect.INSTANCE).sound(data.drinkSound()).build());
        return stack;
    }
    public static ItemStack forDisplay(Identifier id){
        return ofData(AlcoholicDrinkBuilder.virgin().build(id));
    }
    public static ItemStack forDisplay(String id){
        return ofData(AlcoholicDrinkBuilder.virgin().build(Identifier.of(BrewersDelight.MOD_ID,id)));
    }

    @Override
    public Optional<TooltipData> getTooltipData(ItemStack stack) {
        return stack.contains(CONSUME_DATA)? Optional.of(AlcoholTooltipData.of(stack.get(CONSUME_DATA).consumeEffect())):Optional.empty();
    }

    @Override
    public Block getBlock() {
        return BrewersDelight.ALCOHOLIC_DRINK_BLOCK;
    }
}