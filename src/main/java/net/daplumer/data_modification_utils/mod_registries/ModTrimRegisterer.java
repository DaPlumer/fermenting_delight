package net.daplumer.data_modification_utils.mod_registries;

import net.minecraft.item.equipment.trim.ArmorTrimPattern;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public class ModTrimRegisterer{
    public static final List<RegistryKey<ArmorTrimPattern>> PATTERNS = new ArrayList<>();
    public static void add(Identifier id){
        PATTERNS.add(RegistryKey.of(RegistryKeys.TRIM_PATTERN,id));
    }


}
