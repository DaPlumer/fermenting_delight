package net.daplumer.brewing.recipe.display;

import com.google.common.base.Predicates;
import net.daplumer.brewing.Brewing;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ButtonTextures;
import net.minecraft.client.gui.screen.recipebook.GhostRecipe;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import net.minecraft.client.gui.screen.recipebook.RecipeResultCollection;
import net.minecraft.recipe.RecipeFinder;
import net.minecraft.recipe.display.RecipeDisplay;
import net.minecraft.screen.AbstractRecipeScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.context.ContextParameterMap;

import java.util.List;

public abstract class CustomWidget<T extends AbstractRecipeScreenHandler> extends RecipeBookWidget<T> {
    final Identifier filterWidgetId;
    private static final ButtonTextures TEXTURES = new ButtonTextures(
            Identifier.of(Brewing.MOD_ID,"recipe_book/filter_enabled"),
            Identifier.of(Brewing.MOD_ID,"recipe_book/filter_disabled"),
            Identifier.of(Brewing.MOD_ID,"recipe_book/filter_enabled_highlighted"),
            Identifier.of(Brewing.MOD_ID,"recipe_book/filter_disabled_highlighted")
    );

    public CustomWidget(T craftingScreenHandler, List<Tab> tabs, Identifier filterWidgetId) {
        super(craftingScreenHandler, tabs);
        this.filterWidgetId = filterWidgetId;
    }

    @Override
    protected void setBookButtonTexture() {
        toggleCraftableButton.setTextures(TEXTURES);
    }

    @Override
    protected void populateRecipes(RecipeResultCollection recipeResultCollection, RecipeFinder recipeFinder) {
        recipeResultCollection.populateRecipes(recipeFinder, Predicates.alwaysTrue());
    }

    @Override
    protected Text getToggleCraftableButtonText() {
        return Text.translatable("gui.recipebook.toggleRecipes.craftable");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        super.render(context, mouseX, mouseY, deltaTicks);
        if(isOpen()) context.drawGuiTexture(RenderPipelines.GUI_TEXTURED,filterWidgetId,toggleCraftableButton.getX() + 12, toggleCraftableButton.getY() + 2, 12, 12);
    }
}
