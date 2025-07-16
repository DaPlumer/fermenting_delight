package net.daplumer.brewing.items;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.DistillationMethod;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class FermentedMash extends Item {
    protected final DistillationMethod distillationMethod;
    protected final BaseAlcohol distilledVersion;
    public FermentedMash(Settings settings, DistillationMethod distillationMethod, BaseAlcohol distilledVersion) {
        super(settings);
        this.distillationMethod = distillationMethod;
        this.distilledVersion = distilledVersion;
    }
    public ItemStack updateNonDistilledItemStack(ItemStack stack){
        if(distillationMethod.equals(DistillationMethod.NONE)) return stack.withItem(distilledVersion);
        return stack;
    }

    public DistillationMethod getDistillationMethod(){
        return distillationMethod;
    }

    public BaseAlcohol getDistilledVersion(){
        return distilledVersion;
    }
    public boolean existsInGame(){
        return distillationMethod != DistillationMethod.NONE;
    }
    public static FermentedMash of(DistillationMethod distillationMethod, BaseAlcohol distilledVersion, Identifier id){
        Settings settings = new Settings();
        settings.registryKey(RegistryKey.of(RegistryKeys.ITEM, id));
        settings.recipeRemainder(Items.GLASS_BOTTLE).useRemainder(Items.GLASS_BOTTLE);
        settings.modelId(Identifier.of(Brewing.MOD_ID,"fermented_mash"));
        return Registry.register(Registries.ITEM, id, new FermentedMash(settings.maxCount(1),distillationMethod,distilledVersion));
    }
}
