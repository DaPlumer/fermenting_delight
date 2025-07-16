package net.daplumer.brewing.alcohol;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewing.items.BaseAlcohol;
import net.daplumer.brewing.items.FermentedMash;
import net.daplumer.brewing.items.Mash;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.dynamic.Codecs;

public record AlcoholSet(Mash mash, FermentedMash fermentedMash, BaseAlcohol baseAlcohol) {
    public static AlcoholSet of(Item baseItem,DistillationMethod distillationMethod, int alcohol){
        Identifier baseItemId = Registries.ITEM.getId(baseItem);
        BaseAlcohol baseAlcohol = BaseAlcohol.of(alcohol, baseItemId.withSuffixedPath("_alcohol"));
        FermentedMash fermentedMash = FermentedMash.of(distillationMethod, baseAlcohol, baseItemId.withPrefixedPath("fermented_").withSuffixedPath("_mash"));
        Mash mash = Mash.of(baseItem, fermentedMash);
        return new AlcoholSet(mash,fermentedMash,baseAlcohol);
    }
    public Item getBaseItem(){
        return mash.getIngredient();
    }
    public DistillationMethod getDistillationMethod(){
        return fermentedMash.getDistillationMethod();
    }
    public int getAlcohol(){
        return baseAlcohol.getAlcohol();
    }
    public static final Codec<AlcoholSet> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Registries.ITEM.getCodec().fieldOf("base_item").forGetter(AlcoholSet::getBaseItem),
            StringIdentifiable.createCodec(DistillationMethod::values).fieldOf("distillation_method").forGetter(AlcoholSet::getDistillationMethod),
            Codecs.rangedInt(0,255).fieldOf("alcohol").forGetter(AlcoholSet::getAlcohol)
    ).apply(instance, AlcoholSet::of));
}
