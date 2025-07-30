package net.daplumer.brewing.datagen;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.daplumer.brewing.alcohol.effects.LocalTeleportEffect;
import net.daplumer.brewing.datagen.json.AlcoholicDrinkPairBuilder;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;

import java.util.concurrent.CompletableFuture;

public class BrewingAlcoholicDrinkDataProvider extends AlcoholicDrinkDataProvider{
    public BrewingAlcoholicDrinkDataProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(dataOutput, registriesFuture);
    }

    @Override
    AlcoholicDrinkPairBuilder[] getDrinksToRegister() {
        return new AlcoholicDrinkPairBuilder[]{
                new AlcoholicDrinkPairBuilder(
                        Identifier.of(Brewing.MOD_ID, "chorus_cider"),
                        LocalTeleportEffect.of(
                                600,
                                5,
                                30,
                                25,
                                20,
                                15
                        )
                )
                .food(1,.5F)
        };
    }

    @Override
    public String getName() {
        return "BrewingAlcoholicDrinkDataProvider";
    }
}
