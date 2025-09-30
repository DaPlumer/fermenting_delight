package net.daplumer.fermenters_delight.recipe

import com.mojang.serialization.Codec
import com.mojang.serialization.Lifecycle
import io.netty.buffer.ByteBuf
import net.daplumer.fermenters_delight.FermentersDelight
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrink.forDisplay
import net.daplumer.fermenters_delight.datagen.FermentingAlcoholicDrinkDataProvider.*
import net.daplumer.fermenters_delight.initializers.FermentersDelightBlocks
import net.daplumer.fermenters_delight.mashes.Mashes
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget.Tab
import net.minecraft.item.ItemStack
import net.minecraft.item.Items
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.codec.PacketCodecs
import net.minecraft.recipe.book.RecipeBookCategory
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry
import net.minecraft.registry.RegistryKey
import net.minecraft.registry.SimpleDefaultedRegistry
import net.minecraft.util.Identifier
import java.util.*

open class RecipeCategoryType(val registryIdPrefix: String, miscItemStack: ItemStack){
    val registryKey:RegistryKey<Registry<RecipeCategory>> = RegistryKey.ofRegistry(Identifier.of(FermentersDelight.MOD_ID, registryIdPrefix + "_recipe_categories"))
    val registry:Registry<RecipeCategory> = SimpleDefaultedRegistry(FermentersDelight.MOD_ID + ":misc", registryKey, Lifecycle.stable(), false)
    val codec:Codec<RecipeCategory> = registry.codec
    val packetCodec:PacketCodec<ByteBuf, RecipeCategory> = PacketCodecs.entryOf(registry)
    val misc: RecipeCategory = RecipeCategory("misc", miscItemStack)
    val tabs:List<Tab> by lazy { registry.stream().map{ Tab(it.firstStack, Optional.ofNullable(it.secondStack), it.category) }.toList() }
    inner class RecipeCategory(val category: RecipeBookCategory, val firstStack:ItemStack, val secondStack:ItemStack? = null){
        constructor(id:Identifier, firstStack: ItemStack, secondStack: ItemStack? = null) : this(
            Registry.register(Registries.RECIPE_BOOK_CATEGORY, id.withPrefixedPath(registryIdPrefix + "_"), RecipeBookCategory()),
            firstStack, secondStack){Registry.register(registry, id, this)}
        constructor(id:String, firstStack: ItemStack, secondStack: ItemStack? = null):this(Identifier.of(
            FermentersDelight.MOD_ID, id), firstStack, secondStack)
    }
    object COCKTAIL_SHAKING: RecipeCategoryType("cocktail_shaking", Items.COMPASS.defaultStack){
        val alcoholic = RecipeCategory("alcoholic", forDisplay(BEER))
        val virgin = RecipeCategory("virgin_drink", Items.POTION.defaultStack)
    }
    object FERMENTING: RecipeCategoryType("fermenting", forDisplay(BEER)){
        val wines = RecipeCategory("wines", forDisplay(SWEET_BERRY_WINE), forDisplay(GLOW_BERRY_WINE))
        val ciders = RecipeCategory("ciders", forDisplay(APPLE_CIDER), forDisplay(CHORUS_CIDER))
        val mashes = RecipeCategory("mashes", forDisplay(Mashes.KELP_MASH))
    }
    object DISTILLATION: RecipeCategoryType("distillation", FermentersDelightBlocks.KEG.asItem().defaultStack)
}
fun init(){}

