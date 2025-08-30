package net.daplumer.brewers_delight.mixin;

import net.daplumer.brewers_delight.blocks.placeable_drinks.ModelQuadGetter;
import net.minecraft.client.render.item.model.BasicItemModel;
import net.minecraft.client.render.model.BakedQuad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(BasicItemModel.class)
public interface BasicItemModelQuadGetter extends ModelQuadGetter {
	@Accessor("quads")
	List<BakedQuad> getQuads();
}
