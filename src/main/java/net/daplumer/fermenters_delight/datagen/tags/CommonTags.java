package net.daplumer.fermenters_delight.datagen.tags;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public interface CommonTags {
	TagKey<Item> FOODS_CHILI = cItemTag("foods/chili");
	TagKey<Item> CHILI_CROPS = cItemTag("crops/chili");
	TagKey<Item> SALT = cItemTag("spices/salt");
	TagKey<Item> SPICES = cItemTag("spices");
	TagKey<Item> CHILI_FLAKES = cItemTag("spices/chili_flakes");
	TagKey<Item> STORAGE_BLOCKS_ITEM_CHILI = cItemTag("storage_blocks/chili");
	TagKey<Item> STORAGE_BLOCKS_ITEM_SALT = cItemTag("storage_blocks/salt");
	TagKey<Block> STORAGE_BLOCKS_CHILI = cBlockTag("storage_blocks/chili");
	TagKey<Block> STORAGE_BLOCKS_SALT = cBlockTag("storage_blocks/salt");

	static TagKey<Block> cBlockTag(String path) {return TagKey.of(RegistryKeys.BLOCK, Identifier.of("c", path));}

	static TagKey<Item> cItemTag(String path) {return TagKey.of(RegistryKeys.ITEM, Identifier.of("c", path));}
}
