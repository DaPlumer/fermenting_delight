package net.daplumer.brewing.datagen;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.AlcoholSet;
import net.daplumer.brewing.blocks.BrewingPot;
import net.daplumer.brewing.blocks.Keg;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.client.data.*;
import net.minecraft.client.render.model.json.ModelVariant;
import net.minecraft.client.render.model.json.ModelVariantOperator;
import net.minecraft.client.render.model.json.WeightedVariant;
import net.minecraft.item.Item;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;

import static net.minecraft.client.data.BlockStateModelGenerator.*;

public class ModelGen extends FabricModelProvider {
    public ModelGen(FabricDataOutput output) {
        super(output);
    }
    private static final BlockStateVariantMap<ModelVariantOperator> NORTH_DEFAULT_HORIZONTAL_ROTATION_OPERATIONS = BlockStateVariantMap.operations(
                    Properties.HORIZONTAL_FACING
            )
            .register(Direction.EAST, ROTATE_Y_270)
            .register(Direction.NORTH, ROTATE_Y_180)
            .register(Direction.WEST, ROTATE_Y_90)
            .register(Direction.SOUTH, NO_OP);
    public static final BlockStateVariantMap<ModelVariantOperator> AXIS = BlockStateVariantMap.operations(Properties.HORIZONTAL_AXIS)
            .register(Direction.Axis.Z, NO_OP)
            .register(Direction.Axis.X, ROTATE_Y_90);
    @Override
    public void generateBlockStateModels(BlockStateModelGenerator blockStateModelGenerator) {
        blockStateModelGenerator.blockStateCollector.accept(VariantsBlockModelDefinitionCreator.of(Brewing.KEG,
                createWeightedVariant(new ModelVariant(Identifier.of(Brewing.MOD_ID, "block/beer_barrel")))).coordinate(NORTH_DEFAULT_HORIZONTAL_ROTATION_OPERATIONS));
        blockStateModelGenerator.registerItemModel(Brewing.KEG.asItem(), Identifier.of(Brewing.MOD_ID, "block/beer_barrel"));

        blockStateModelGenerator.blockStateCollector.accept(VariantsBlockModelDefinitionCreator.of(
                Brewing.BREWING_POT
        ).with(BlockStateVariantMap.models(BrewingPot.CONTENTS)
                .register(BrewingPot.Contents.EMPTY, of(""))
                .register(BrewingPot.Contents.WATER, of("_water"))
                .register(BrewingPot.Contents.SLUDGE, of("_sludge"))).coordinate(AXIS)
        );
        blockStateModelGenerator.registerItemModel(Brewing.BREWING_POT.asItem(), Identifier.of(Brewing.MOD_ID, "block/boiling_pot"));
        blockStateModelGenerator.blockStateCollector.accept(VariantsBlockModelDefinitionCreator.of(
                Brewing.DISTILLER,
                createWeightedVariant(new ModelVariant(Identifier.of(Brewing.MOD_ID, "block/distiller")))).coordinate(NORTH_DEFAULT_HORIZONTAL_ROTATION_OPERATIONS)
        );
    }
    private static WeightedVariant of(String s){
        return createWeightedVariant(Identifier.of(Brewing.MOD_ID, "block/boiling_pot" + s));
    }

    @Override
    public void generateItemModels(ItemModelGenerator itemModelGenerator) {
        registerAlcohol(itemModelGenerator, Brewing.BEER, Identifier.of(Brewing.MOD_ID, "item/beer"));
        registerAlcohol(itemModelGenerator, Brewing.VODKA, Identifier.of(Brewing.MOD_ID, "item/vodka"));
        itemModelGenerator.register(Brewing.SLUDGE, Models.GENERATED);
    }

    public final void registerAlcohol(ItemModelGenerator generator, AlcoholSet set, Identifier id) {
        generator.output.accept(set.baseAlcohol(), ItemModels.basic(Models.GENERATED.upload(ModelIds.getItemModelId(set.baseAlcohol()), TextureMap.layer0(id), generator.modelCollector)));
    }

}
