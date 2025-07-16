package net.daplumer.brewing.alcohol;

import net.daplumer.brewing.utils.InvertableFunction;
import net.minecraft.registry.Registry;
import net.minecraft.state.property.Property;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class RegistryProperty<T extends Comparable<T>> extends Property<T>{
    public static final InvertableFunction<String,String> STRING_ENCODER = InvertableFunction.replacement(":","____");

    protected final Registry<T> registry;
    public final InvertableFunction<@Nullable T, String> encoder;
    public RegistryProperty(String name, Class<T> type, Registry<T> registry) {
        super(name, type);
        this.registry = registry;
        encoder = InvertableFunction.ofRegistry(registry).inverseFunction().then(InvertableFunction.ID_TO_STRING.then(STRING_ENCODER));
    }
    @Override
    public List<T> getValues() {
        List<T> vals = new java.util.ArrayList<>(registry.stream().toList());
        return vals;
    }
    @Override
    public String name(T value) {
        return encoder.apply(value);
    }

    @Override
    public Optional<T> parse(String name) {
        return Optional.ofNullable(encoder.inverse(name));
    }

    @Override
    public int ordinal(T value) {
        return registry.getRawId(value);
    }
}
