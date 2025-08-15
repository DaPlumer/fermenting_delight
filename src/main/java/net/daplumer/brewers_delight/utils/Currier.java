package net.daplumer.brewers_delight.utils;

import com.mojang.datafixers.util.Function3;

import java.util.function.BiFunction;
import java.util.function.Function;

public final class Currier {
	private Currier(){}
	public static <A,B,C> Function<B,C> curry0(BiFunction<A,B,C> function2, A a){
		return b -> function2.apply(a,b);
	}
	public static <A,B,C> Function<A,C> curry1(BiFunction<A,B,C> function2, B b){
		return a -> function2.apply(a,b);
	}
	public static <A,B,C,D> BiFunction<B,C,D> curry0(Function3<A,B,C,D> function3, A a){
		return (b,c) -> function3.apply(a,b,c);
	}
	public static <A,B,C,D> BiFunction<A,C,D> curry1(Function3<A,B,C,D> function3, B b){
		return (a,c) -> function3.apply(a,b,c);
	}
	public static <A,B,C,D> BiFunction<A,B,D> curry2(Function3<A,B,C,D> function3, C c){
		return (a,b) -> function3.apply(a,b,c);
	}
	public static <A,B,C,D> Function<C,D> curry01(Function3<A,B,C,D> function3, A a, B b){
		return (c) -> function3.apply(a,b,c);
	}
	public static <A,B,C,D> Function<B,D> curry02(Function3<A,B,C,D> function3, A a, C c){
		return (b) -> function3.apply(a,b,c);
	}
	public static <A,B,C,D> Function<A,D> curry12(Function3<A,B,C,D> function3, B b, C c){
		return (a) -> function3.apply(a,b,c);
	}
}
