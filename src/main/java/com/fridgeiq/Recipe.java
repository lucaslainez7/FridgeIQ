
package com.fridgeiq;

import java.util.List;

public class Recipe {

    private final String name;
    private final List<String> ingredients;
    private final String recipeUrl;

    public Recipe(String name, List<String> ingredients,
                  String recipeUrl) {
        this.name = name;
        this.ingredients = ingredients;
        this.recipeUrl = recipeUrl;
    }

    public String getName() {
        return name;
    }

    public List<String> getIngredients() {
        return ingredients;
    }

    public String getRecipeUrl() {
        return recipeUrl;
    }
}

