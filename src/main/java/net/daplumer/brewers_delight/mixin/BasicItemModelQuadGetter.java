package net.daplumer.brewers_delight.mixin;

import net.minecraft.client.render.item.model.BasicItemModel;
import net.minecraft.client.render.item.model.ItemModel;
import net.minecraft.client.render.model.BakedQuad;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
import java.util.function.Supplier;

@Mixin(BasicItemModel.class)
public interface BasicItemModelQuadGetter {
	@Accessor("quads")
	List<BakedQuad> quads();
}
