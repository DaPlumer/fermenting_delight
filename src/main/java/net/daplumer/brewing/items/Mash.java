package net.daplumer.brewing.items;

import com.mojang.serialization.Lifecycle;
import net.daplumer.brewing.Brewing;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.Language;
import org.jetbrains.annotations.NotNull;

public class Mash extends Item implements Comparable<Mash> {
    public static final RegistryKey<Registry<Mash>> MASHES_REGISTRY_KEY = RegistryKey.ofRegistry(Identifier.of(Brewing.MOD_ID, "mashes"));
    public static final Registry<Mash> MASHES = new SimpleRegistry<>(MASHES_REGISTRY_KEY, Lifecycle.stable());

    protected final Item baseItem;
    protected Mash(Settings settings, Item baseItem) {
        super(settings);
        this.baseItem = baseItem;
    }
    public static Mash of(Item ingredient){
        Item.Settings settings = new Settings();
        Identifier ingredientId = Registries.ITEM.getId(ingredient);
        Identifier id = ingredientId.withSuffixedPath("_mash");
        settings.maxCount(1).modelId(Identifier.of(Brewing.MOD_ID,"mash")).registryKey(RegistryKey.of(RegistryKeys.ITEM, id));
        settings.recipeRemainder(Items.GLASS_BOTTLE).useRemainder(Items.GLASS_BOTTLE);
        Mash mash = Registry.register(Registries.ITEM, id, new Mash(settings, ingredient));
        Registry.register(MASHES, ingredientId, mash);
        return mash;
    }
    public static Mash getOf(Item ingredient){
        return MASHES.get(Registries.ITEM.getId(ingredient));
    }
    public Item getIngredient(){
        return baseItem;
    }
    @Override
    public int compareTo(@NotNull Mash o) {
        return String.CASE_INSENSITIVE_ORDER.compare(Language.getInstance().get(getTranslationKey()),Language.getInstance().get(o.getTranslationKey()));
    }
}
