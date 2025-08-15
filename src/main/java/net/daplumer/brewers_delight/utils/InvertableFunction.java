package net.daplumer.brewers_delight.utils;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Function;

public record InvertableFunction<T,D>(Function<T,D> function, Function<D,T> inverse) implements Function<T, D> {

    public InvertableFunction(Function<T, D> function, Function<D, T> inverse) {
        this.function = function;
        this.inverse = inverse;
    }
    @Override
    public D apply(T t) {
        return function.apply(t);
    }
    public T inverse(D d){
        return inverse.apply(d);
    }
    public InvertableFunction<D,T> inverseFunction(){
        return new InvertableFunction<>(inverse,function);
    }

    public @NotNull <V> InvertableFunction<T, V> then(@NotNull InvertableFunction<D,V> after) {
        return new InvertableFunction<>(function.andThen(after.function), after.inverse.andThen(inverse));
    }
    public Codec<D> xMap(Codec<T> codec){return codec.xmap(function,inverse);}
    public MapCodec<D> xMap(MapCodec<T> codec){return codec.xmap(function,inverse);}

    public static final InvertableFunction<Identifier, String> ID_TO_STRING = new InvertableFunction<>(Identifier::toString,Identifier::of);
    public static <T> InvertableFunction<Identifier, T> ofRegistry(Registry<T> tRegistry){return new InvertableFunction<>(tRegistry::get, tRegistry::getId);}
    public static InvertableFunction<String,String> replacement(String target, String replacement){return new InvertableFunction<>(string -> string.replace(target,replacement), string -> string.replace(replacement,target));}


    public static <T> InvertableFunction<Either<Optional<T>,Optional<T>>, Optional<Either<T,T>>> optionalToOutside(){
        return new InvertableFunction<>(
                either -> either.map(t->t.map(Either::left),t->t.map(Either::right)),
                either -> either.map(t -> t.mapBoth(Optional::of, Optional::of)).orElse(Either.right(Optional.empty()))
                );
    }
}
