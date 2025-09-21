package net.daplumer.brewers_delight.datagen;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.blocks.pepper.PepperPlant;
import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.daplumer.brewers_delight.initializers.BrewersDelightItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.client.data.*;
import net.minecraft.client.render.model.json.ModelVariant;
import net.minecraft.client.render.model.json.ModelVariantOperator;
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
        blockStateModelGenerator.blockStateCollector.accept(VariantsBlockModelDefinitionCreator.of(BrewersDelightBlocks.KEG,
                createWeightedVariant(new ModelVariant(Identifier.of(BrewersDelight.MOD_ID, "block/beer_barrel")))).coordinate(NORTH_DEFAULT_HORIZONTAL_ROTATION_OPERATIONS));
        blockStateModelGenerator.registerItemModel(BrewersDelightBlocks.KEG.asItem(), Identifier.of(BrewersDelight.MOD_ID, "block/beer_barrel"));
        blockStateModelGenerator.blockStateCollector.accept(VariantsBlockModelDefinitionCreator.of(
                BrewersDelightBlocks.DISTILLER,
                createWeightedVariant(new ModelVariant(Identifier.of(BrewersDelight.MOD_ID, "block/distiller")))).coordinate(NORTH_DEFAULT_HORIZONTAL_ROTATION_OPERATIONS)
        );
        blockStateModelGenerator.blockStateCollector.accept(VariantsBlockModelDefinitionCreator.of(BrewersDelightBlocks.COCKTAIL_SHAKER, createWeightedVariant(Identifier.of(BrewersDelight.MOD_ID, "block/cocktail_shaker"))));
        blockStateModelGenerator.registerParentedItemModel(BrewersDelightBlocks.COCKTAIL_SHAKER ,Identifier.of(BrewersDelight.MOD_ID, "block/cocktail_shaker"));
        blockStateModelGenerator.registerParentedItemModel(BrewersDelightBlocks.CHILI_CRATE, BrewersDelight.id("block/chili_crate"));
        blockStateModelGenerator.blockStateCollector.accept(VariantsBlockModelDefinitionCreator.of(BrewersDelightBlocks.CHILI_CRATE, createWeightedVariant(BrewersDelight.id("block/chili_crate"))));
        blockStateModelGenerator.blockStateCollector.accept(
            VariantsBlockModelDefinitionCreator.of(BrewersDelightBlocks.PEPPER_PLANT_END, createWeightedVariant(BrewersDelight.id("block/pepper_plant_end")))
        );
        blockStateModelGenerator.blockStateCollector.accept(
            VariantsBlockModelDefinitionCreator.of(BrewersDelightBlocks.PEPPER_PLANT)
                .with(BlockStateVariantMap.models(PepperPlant.GROWTH).generate(
                    val -> createWeightedVariant(BrewersDelight.id("block/pepper_plant_" + val))
                ))
        );
        blockStateModelGenerator.registerSimpleCubeAll(BrewersDelightBlocks.SALT_BLOCK);
    }

    @Override
    public void generateItemModels(ItemModelGenerator itemModelGenerator) {
        itemModelGenerator.register(BrewersDelightItems.SALT, Models.GENERATED);
        itemModelGenerator.register(BrewersDelightItems.SLUDGE, Models.GENERATED);
        itemModelGenerator.register(BrewersDelightItems.KIMCHI, Models.GENERATED);
        itemModelGenerator.register(BrewersDelightItems.CHILI_PEPPER, Models.GENERATED);
        itemModelGenerator.register(BrewersDelightItems.CHILI_FLAKES, Models.GENERATED);
        itemModelGenerator.register(BrewersDelightItems.UNFERMENTED_KIMCHI, Models.GENERATED);
        itemModelGenerator.register(BrewersDelightItems.RICE_CURRY, Models.GENERATED);
        itemModelGenerator.register(BrewersDelightItems.KIMCHI_SSAMBAP, Models.GENERATED);
    }

}
