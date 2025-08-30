package net.daplumer.brewers_delight.utils;

import com.mojang.datafixers.util.Pair;
import net.minecraft.structure.pool.StructurePoolElement;

import java.util.List;

public interface PoolSetable {
	void setPool(List<Pair<StructurePoolElement, Integer>> pairs);
}
