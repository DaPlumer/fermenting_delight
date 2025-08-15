package net.daplumer.brewers_delight.datagen.tools;

import com.google.gson.JsonElement;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.minecraft.client.data.ItemModels;
import net.minecraft.client.data.ModelSupplier;
import net.minecraft.client.data.Models;
import net.minecraft.client.data.TextureMap;
import net.minecraft.client.item.ItemAsset;
import net.minecraft.data.DataOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.DataWriter;
import net.minecraft.util.Identifier;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public final class DrinkModelProvider implements DataProvider {
	private final Identifier[] mashes;
	private final DataOutput output;
	private final String name;
	public DrinkModelProvider(String name, DataOutput output, Identifier... mashes) {
		this.name = name;
		this.mashes = mashes;
		this.output = output;
	}
	public static Factory<DrinkModelProvider> of(String name, Identifier... ids){
		return output -> new DrinkModelProvider(name, output, ids);
	}

	@Override
	public CompletableFuture<?> run(DataWriter writer) {
		ModelSuppliers modelSupplier = new ModelSuppliers();
		DataOutput.PathResolver itemPathResolver = output.getResolver(DataOutput.OutputType.RESOURCE_PACK, "items");
		DataOutput.PathResolver modelsPathResolver = output.getResolver(DataOutput.OutputType.RESOURCE_PACK, "models");
		return CompletableFuture.allOf(
				registerIds(writer, itemPathResolver, modelSupplier),
				modelSupplier.writeAllToPath(writer, modelsPathResolver)
		);


	}
	private CompletableFuture<?> registerIds(DataWriter writer,DataOutput.PathResolver itemPathResolver, ModelSuppliers modelSupplier){
		return CompletableFuture.allOf(Arrays.stream(mashes).map(
						id -> DataProvider.writeCodecToPath(writer, ItemAsset.CODEC, new ItemAsset(ItemModels.basic(Models.GENERATED.upload(id.withPrefixedPath("item/"), TextureMap.layer0(id.withPrefixedPath("item/")), modelSupplier)), ItemAsset.Properties.DEFAULT), itemPathResolver.resolveJson(id))
				).toArray(CompletableFuture[]::new));

	}
	@Override
	public String getName() {return name;}
	private static class ModelSuppliers implements BiConsumer<Identifier, ModelSupplier> {
		private final Map<Identifier, ModelSupplier> modelSuppliers = new HashMap<>();

		public void accept(Identifier identifier, ModelSupplier modelSupplier) {
			Supplier<JsonElement> supplier = this.modelSuppliers.put(identifier, modelSupplier);
			if (supplier != null) {
				throw new IllegalStateException("Duplicate model definition for " + identifier);
			}
		}
		public CompletableFuture<?> writeAllToPath(DataWriter writer, DataOutput.PathResolver pathResolver) {
			return DataProvider.writeAllToPath(writer, Supplier::get, pathResolver::resolveJson, this.modelSuppliers);
		}
	}
}
