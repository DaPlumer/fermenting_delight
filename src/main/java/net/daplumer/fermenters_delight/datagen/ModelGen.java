package net.daplumer.fermenters_delight.datagen;

import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.blocks.pepper.PepperPlant;
import net.daplumer.fermenters_delight.initializers.FermentersDelightBlocks;
import net.daplumer.fermenters_delight.initializers.FermentersDelightItems;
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
        blockStateModelGenerator.blockStateCollector.accept(VariantsBlockModelDefinitionCreator.of(FermentersDelightBlocks.KEG,
                createWeightedVariant(new ModelVariant(Identifier.of(FermentersDelight.MOD_ID, "block/beer_barrel")))).coordinate(NORTH_DEFAULT_HORIZONTAL_ROTATION_OPERATIONS));
        blockStateModelGenerator.registerItemModel(FermentersDelightBlocks.KEG.asItem(), Identifier.of(FermentersDelight.MOD_ID, "block/beer_barrel"));
        blockStateModelGenerator.blockStateCollector.accept(VariantsBlockModelDefinitionCreator.of(
                FermentersDelightBlocks.DISTILLER,
                createWeightedVariant(new ModelVariant(Identifier.of(FermentersDelight.MOD_ID, "block/distiller")))).coordinate(NORTH_DEFAULT_HORIZONTAL_ROTATION_OPERATIONS)
        );
        blockStateModelGenerator.blockStateCollector.accept(VariantsBlockModelDefinitionCreator.of(FermentersDelightBlocks.COCKTAIL_SHAKER, createWeightedVariant(Identifier.of(FermentersDelight.MOD_ID, "block/cocktail_shaker"))));
        blockStateModelGenerator.registerParentedItemModel(FermentersDelightBlocks.COCKTAIL_SHAKER ,Identifier.of(FermentersDelight.MOD_ID, "block/cocktail_shaker"));
        blockStateModelGenerator.registerParentedItemModel(FermentersDelightBlocks.CHILI_CRATE, FermentersDelight.id("block/chili_crate"));
        blockStateModelGenerator.blockStateCollector.accept(VariantsBlockModelDefinitionCreator.of(FermentersDelightBlocks.CHILI_CRATE, createWeightedVariant(FermentersDelight.id("block/chili_crate"))));
        blockStateModelGenerator.blockStateCollector.accept(
            VariantsBlockModelDefinitionCreator.of(FermentersDelightBlocks.PEPPER_PLANT_END, createWeightedVariant(FermentersDelight.id("block/pepper_plant_end")))
        );
        blockStateModelGenerator.blockStateCollector.accept(
            VariantsBlockModelDefinitionCreator.of(FermentersDelightBlocks.PEPPER_PLANT)
                .with(BlockStateVariantMap.models(PepperPlant.GROWTH).generate(
                    val -> createWeightedVariant(FermentersDelight.id("block/pepper_plant_" + val))
                ))
        );
        blockStateModelGenerator.registerSimpleCubeAll(FermentersDelightBlocks.SALT_BLOCK);
    }

    @Override
    public void generateItemModels(ItemModelGenerator itemModelGenerator) {
        itemModelGenerator.register(FermentersDelightItems.SALT, Models.GENERATED);
        itemModelGenerator.register(FermentersDelightItems.SLUDGE, Models.GENERATED);
        itemModelGenerator.register(FermentersDelightItems.KIMCHI, Models.GENERATED);
        itemModelGenerator.register(FermentersDelightItems.CHILI_PEPPER, Models.GENERATED);
        itemModelGenerator.register(FermentersDelightItems.CHILI_FLAKES, Models.GENERATED);
        itemModelGenerator.register(FermentersDelightItems.UNFERMENTED_KIMCHI, Models.GENERATED);
        itemModelGenerator.register(FermentersDelightItems.RICE_CURRY, Models.GENERATED);
        itemModelGenerator.register(FermentersDelightItems.KIMCHI_SSAMBAP, Models.GENERATED);
    }

}
