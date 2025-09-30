package net.daplumer.fermenters_delight.mashes;

import net.daplumer.fermenters_delight.FermentersDelight;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class Mash extends Item {
	public static final ComponentType<MashData> MASH_DATA = Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(FermentersDelight.MOD_ID, "mash_data_component_type"), ComponentType.<MashData>builder().codec(MashData.getCODEC()).packetCodec(MashData.getPACKET_CODEC()).cache().build());
	public Mash(Settings settings) {
		super(settings);
	}
	private static void updateComponents(ItemStack stack, MashData data){
		stack.set(DataComponentTypes.ITEM_NAME, Text.translatable("item." + data.id.getNamespace() + "." + data.id.getPath()));
		stack.set(DataComponentTypes.ITEM_MODEL, data.id);

	}

	@Override
	public void postProcessComponents(ItemStack stack) {
		super.postProcessComponents(stack);
		updateComponents(stack, getMashData(stack));
	}
	public static MashData getMashData(ItemStack stack){
		return stack.getOrDefault(MASH_DATA, MashData.getNULL());
	}
	public static ItemStack ofData(MashData data){
		ItemStack stack = FermentersDelight.getMASH().getDefaultStack();
		stack.set(MASH_DATA, data);
		updateComponents(stack, data);
		return stack;
	}	public static ItemStack ofData(Identifier data){
		return ofData(new MashData(data));
	}

}
