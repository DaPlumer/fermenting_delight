package net.daplumer.fermenters_delight.initializers;

import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.blocks.custom.*;
import net.daplumer.fermenters_delight.blocks.pepper.PepperPlant;
import net.daplumer.fermenters_delight.blocks.pepper.PepperPlantEnd;
import net.daplumer.data_modification_utils.mod_registries.GeneralDataRegisterer;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.sound.BlockSoundGroup;

public interface FermentersDelightBlocks {
	GeneralDataRegisterer<Block, AbstractBlock.Settings> BLOCKS = FermentersDelight.REGISTERER.BLOCKS;
	static void initialize(){
	}

	Keg KEG = BLOCKS.register(
			"keg",
			Keg::new,
			AbstractBlock.Settings.create()
					.mapColor(MapColor.OAK_TAN)
					.strength(2.5F)
					.pistonBehavior(PistonBehavior.BLOCK)
					.sounds(BlockSoundGroup.WOOD)
					.burnable()
					.nonOpaque()
					.ticksRandomly()
	);
	Distiller DISTILLER = BLOCKS.register(
			"distiller",
			Distiller::new,
			AbstractBlock.Settings.create()
					.mapColor(Blocks.COPPER_BLOCK.getDefaultMapColor())
					.strength(.5F)
					.requiresTool()
					.pistonBehavior(PistonBehavior.BLOCK)
					.sounds(BlockSoundGroup.COPPER)
	);
	CocktailShaker COCKTAIL_SHAKER = BLOCKS.register(
			"cocktail_shaker",
			CocktailShaker::new,
			AbstractBlock.Settings.create()
					.mapColor(MapColor.STONE_GRAY)
					.strength(-1.0F, 3600000.0F)
					.nonOpaque()
					.pistonBehavior(PistonBehavior.DESTROY)
					.requiresTool()
	);
	AlcoholicDrinkBlock ALCOHOL_DRINK = BLOCKS.register(
			"alcoholic_drink_block",
			AlcoholicDrinkBlock::new,
			AbstractBlock.Settings.create()
					.nonOpaque()
					.strength(-1.0F, 3600000.0F)
					.noCollision()
					.noBlockBreakParticles()
					.pistonBehavior(PistonBehavior.DESTROY)
					.sounds(BlockSoundGroup.GLASS)
	);
	AlcoholCupBlock ALCOHOL_CUP = BLOCKS.register(
			"alcohol_cup_block",
			AlcoholCupBlock::new,
			AbstractBlock.Settings.create()
					.noCollision()
					.nonOpaque()
					.strength(-1.0F, 3600000.0F)
					.noBlockBreakParticles()
					.pistonBehavior(PistonBehavior.DESTROY)
					.sounds(BlockSoundGroup.GLASS)
	);
	Block CHILI_CRATE = BLOCKS.register(
		"chili_crate",
		AbstractBlock.Settings.create().sounds(BlockSoundGroup.WOOD).strength(2F,3F)
	);
	PepperPlant PEPPER_PLANT = BLOCKS.register(
		"pepper_plant",
		AbstractBlock.Settings.create().sounds(BlockSoundGroup.GRASS).breakInstantly().noCollision(),
		PepperPlant::new
	);
	PepperPlantEnd PEPPER_PLANT_END = BLOCKS.register(
		"pepper_plant_end",
		AbstractBlock.Settings.create().sounds(BlockSoundGroup.GRASS).breakInstantly().noCollision(),
		PepperPlantEnd::new
	);
	Block SALT_BLOCK = BLOCKS.register(
		"salt_block",
		AbstractBlock.Settings.create()
			.mapColor(MapColor.WHITE_GRAY)
			.sounds(BlockSoundGroup.SAND)
			.strength(0.5F)
			.instrument(NoteBlockInstrument.SNARE)
		);

}
