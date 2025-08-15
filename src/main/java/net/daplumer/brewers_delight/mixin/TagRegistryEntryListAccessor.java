package net.daplumer.brewers_delight.mixin;

import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.entry.RegistryEntryOwner;
import net.minecraft.registry.tag.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RegistryEntryList.Named.class)
public interface TagRegistryEntryListAccessor<T> extends RegistryEntryList<T> {
	@Invoker("<init>")
	static<T> RegistryEntryList.Named<T> initInvoker(RegistryEntryOwner<T> owner, TagKey<T> tag){
		throw new RuntimeException("");
	}
}
