package net.daplumer.brewers_delight.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.daplumer.brewers_delight.alcohol.serialization.AlcoholicDrinkDataSerialization;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.mixin.resource.loader.KeyedResourceReloadListenerMixin;
import net.minecraft.recipe.ServerRecipeManager;
import net.minecraft.resource.ResourceReloader;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;

//@Mixin(ServerRecipeManager.class)
//public abstract class ServerRecipeDependencyMixin implements IdentifiableResourceReloadListener {
//	ResourceReloader.Synchronizer
//	@Overwrite
//	public Collection<Identifier> getFabricDependencies(){
//		Object This = this;
//		if(This instanceof ServerRecipeManager) Collections.addAll(super.get, AlcoholicDrinkDataSerialization.IDENTIFIER);
//		return super.ger;
//	}
//}
