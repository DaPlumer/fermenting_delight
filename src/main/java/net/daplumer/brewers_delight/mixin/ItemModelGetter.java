package net.daplumer.brewers_delight.mixin;

import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.item.model.BasicItemModel;
import net.minecraft.client.render.item.model.ItemModel;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.Function;

@Mixin(ItemModelManager.class)
public interface ItemModelGetter {
	@Accessor("modelGetter") public Function<Identifier,ItemModel> getModelGetter();
}
