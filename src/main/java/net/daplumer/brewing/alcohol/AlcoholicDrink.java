package net.daplumer.brewing.alcohol;

import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.text.Text;
import net.minecraft.util.Unit;

public class AlcoholicDrink extends Item {
    public static final ComponentType<AlcoholicDrinkData> DRINK_DATA_COMPONENT_TYPE = ComponentType.<AlcoholicDrinkData>builder().codec(AlcoholDecodingKt.getCocktailDataCodec().codec()).packetCodec(AlcoholDynamicRegistry.COCKTAIL_PACKET_CODEC).cache().build();
    public static final ComponentType<Unit> ALCOHOLIC = ComponentType.<Unit>builder().codec(Unit.CODEC).packetCodec(Unit.PACKET_CODEC).build();
    public AlcoholicDrink(Settings settings) {
        super(settings);
    }
    private boolean isEnabled = true;
    public void enable(){
        isEnabled = true;
    }
    public void disable(){
        isEnabled = false;
    }

    @Override
    public boolean isEnabled(FeatureSet enabledFeatures) {
        return super.isEnabled(enabledFeatures) && isEnabled;
    }

    @Override
    public void postProcessComponents(ItemStack stack) {
        super.postProcessComponents(stack);
        AlcoholicDrinkData data = stack.get(DRINK_DATA_COMPONENT_TYPE);
        assert data != null;
        DrinkComponents components = data.getDrinkComponents();
        Boolean alcoholic = stack.contains(ALCOHOLIC);
        stack.set(DataComponentTypes.FOOD, new FoodComponent(components.getNourishment(), components.getSaturation(), true));
        ConsumableComponent.Builder builder = ConsumableComponent.builder().finishSound(components.getDrinkSound());
        if(alcoholic) builder.consumeEffect(components.getEffect());
        stack.set(DataComponentTypes.CONSUMABLE, builder.build());
        stack.set(DataComponentTypes.ITEM_MODEL, data.getID());
        stack.set(DataComponentTypes.ITEM_NAME, Text.translatable("item."+ data.getID().getNamespace() + "." +((alcoholic)?"":"virgin_")+ data.getID().getPath()));
    }
}
