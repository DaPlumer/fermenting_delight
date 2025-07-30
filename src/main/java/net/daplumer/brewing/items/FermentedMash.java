package net.daplumer.brewing.items;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class FermentedMash extends Item {
    public FermentedMash(Settings settings) {
        super(settings);
    }
    public static FermentedMash of(Identifier id){
        Settings settings = new Settings();
        settings.registryKey(RegistryKey.of(RegistryKeys.ITEM, id));
        settings.recipeRemainder(Items.GLASS_BOTTLE).useRemainder(Items.GLASS_BOTTLE).maxCount(1);
        return Registry.register(Registries.ITEM, id, new FermentedMash(settings));
    }
}
