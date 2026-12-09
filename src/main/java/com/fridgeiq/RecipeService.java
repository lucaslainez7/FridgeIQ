package com.fridgeiq;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecipeService {

    private final FoodRepository repository;
    private final UserRepository userRepository;

    public RecipeService(
            FoodRepository repository,
            UserRepository userRepository) {

        this.repository = repository;
        this.userRepository = userRepository;
    }

    private final List<Recipe> recipes = List.of(

            new Recipe(
                    "Chicken Rice Bowl",
                    List.of("Chicken", "Rice", "Spinach"),
                    "https://www.google.com/search?q=chicken+rice+bowl+recipe"
            ),

            new Recipe(
                    "Cheese Omelette",
                    List.of("Eggs", "Milk", "Cheese"),
                    "https://www.google.com/search?q=cheese+omelette+recipe"
            ),

            new Recipe(
                    "Chicken Salad",
                    List.of("Chicken", "Lettuce", "Tomatoes"),
                    "https://www.google.com/search?q=chicken+salad+recipe"
            ),

            new Recipe(
                    "French Toast",
                    List.of("Bread", "Eggs", "Milk"),
                    "https://www.google.com/search?q=french+toast+recipe"
            ),

            new Recipe(
                    "Pasta",
                    List.of("Pasta", "Tomatoes", "Cheese"),
                    "https://www.google.com/search?q=tomato+cheese+pasta+recipe"
            ),

            new Recipe(
                    "Chicken and Rice",
                    List.of("Chicken", "Rice"),
                    "https://www.google.com/search?q=chicken+and+rice+recipe"
            ),

            new Recipe(
                    "Egg Fried Rice",
                    List.of("Eggs", "Rice", "Soy Sauce"),
                    "https://www.google.com/search?q=egg+fried+rice+recipe"
            )
    );

    public List<Map<String, Object>> recommendRecipes(
            Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED);
        }

        User user = userRepository
                .findByEmail(principal.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED));

        List<FoodItem> inventory =
                repository.findByUserId(user.getId());

        Set<String> availableFoods = inventory.stream()
                .filter(food ->
                        food.getDaysUntilExpiration() >= 0)
                .filter(food -> food.getQuantity() > 0)
                .map(food -> food.getName().trim()
                        .toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        Set<String> expiringFoods = inventory.stream()
                .filter(food ->
                        food.getDaysUntilExpiration() >= 0)
                .filter(food ->
                        food.getDaysUntilExpiration() <= 3)
                .filter(food -> food.getQuantity() > 0)
                .map(food -> food.getName().trim()
                        .toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        List<Map<String, Object>> results =
                new ArrayList<>();

        for (Recipe recipe : recipes) {

            List<String> available = new ArrayList<>();
            List<String> missing = new ArrayList<>();
            List<String> expiring = new ArrayList<>();

            for (String ingredient : recipe.getIngredients()) {

                String key =
                        ingredient.toLowerCase(Locale.ROOT);

                if (availableFoods.contains(key)) {

                    available.add(ingredient);

                    if (expiringFoods.contains(key)) {
                        expiring.add(ingredient);
                    }

                } else {
                    missing.add(ingredient);
                }
            }

            int matchPercentage = (int) Math.round(
                    available.size() * 100.0 /
                            recipe.getIngredients().size()
            );

            Map<String, Object> result =
                    new LinkedHashMap<>();

            result.put("name", recipe.getName());
            result.put("ingredients", recipe.getIngredients());
            result.put("availableIngredients", available);
            result.put("missingIngredients", missing);
            result.put("expiringIngredients", expiring);
            result.put("matchPercentage", matchPercentage);
            result.put("recipeUrl", recipe.getRecipeUrl());

            results.add(result);
        }

        results.sort((a, b) -> {

            int comparison = Integer.compare(
                    (Integer) b.get("matchPercentage"),
                    (Integer) a.get("matchPercentage")
            );

            if (comparison != 0) {
                return comparison;
            }

            return Integer.compare(
                    ((List<?>) b.get("expiringIngredients")).size(),
                    ((List<?>) a.get("expiringIngredients")).size()
            );
        });

        return results;
    }
}

