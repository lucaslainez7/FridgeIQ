
package com.fridgeiq;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecipeServiceTest {

    private FoodRepository foodRepository;
    private UserRepository userRepository;
    private RecipeService recipeService;
    private Principal principal;

    @BeforeEach
    void setUp() {

        foodRepository = mock(FoodRepository.class);
        userRepository = mock(UserRepository.class);

        recipeService = new RecipeService(
                foodRepository, userRepository);

        User user = mock(User.class);

        when(user.getId()).thenReturn(1L);

        principal = () -> "test@example.com";

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
    }

    private FoodItem food(String name, int days, int quantity) {

        return new FoodItem(
                name,
                "Test Category",
                quantity,
                LocalDate.now().plusDays(days));
    }

    private Map<String, Object> findRecipe(String name) {

        return recipeService.recommendRecipes(principal)
                .stream()
                .filter(recipe -> name.equals(recipe.get("name")))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void shouldRejectUnauthenticatedUser() {

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> recipeService.recommendRecipes(null));

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatusCode());

        verifyNoInteractions(foodRepository);
    }

    @Test
    void shouldUseOnlyCurrentUsersInventory() {

        when(foodRepository.findByUserId(1L))
                .thenReturn(List.of());

        recipeService.recommendRecipes(principal);

        verify(foodRepository).findByUserId(1L);

        verify(foodRepository, never()).findAll();
    }

    @Test
    void shouldCalculateFullRecipeMatch() {

        when(foodRepository.findByUserId(1L))
                .thenReturn(List.of(
                        food("Chicken", 5, 2),
                        food("Rice", 10, 1),
                        food("Spinach", 5, 1)
                ));

        Map<String, Object> recipe =
                findRecipe("Chicken Rice Bowl");

        assertEquals(100, recipe.get("matchPercentage"));
    }

    @Test
    void shouldCalculatePartialRecipeMatch() {

        when(foodRepository.findByUserId(1L))
                .thenReturn(List.of(
                        food("Chicken", 5, 2),
                        food("Rice", 10, 1)
                ));

        Map<String, Object> recipe =
                findRecipe("Chicken Rice Bowl");

        assertEquals(67, recipe.get("matchPercentage"));

        assertEquals(List.of("Spinach"),
                recipe.get("missingIngredients"));
    }

    @Test
    void shouldExcludeExpiredIngredients() {

        when(foodRepository.findByUserId(1L))
                .thenReturn(List.of(
                        food("Chicken", -1, 2),
                        food("Rice", 10, 1)
                ));

        Map<String, Object> recipe =
                findRecipe("Chicken Rice Bowl");

        assertEquals(List.of("Rice"),
                recipe.get("availableIngredients"));
    }

    @Test
    void shouldExcludeZeroQuantityIngredients() {

        when(foodRepository.findByUserId(1L))
                .thenReturn(List.of(
                        food("Chicken", 5, 0),
                        food("Rice", 10, 1)
                ));

        Map<String, Object> recipe =
                findRecipe("Chicken Rice Bowl");

        assertEquals(List.of("Rice"),
                recipe.get("availableIngredients"));
    }

    @Test
    void shouldIdentifyExpiringIngredients() {

        when(foodRepository.findByUserId(1L))
                .thenReturn(List.of(
                        food("Chicken", 2, 1),
                        food("Rice", 10, 1),
                        food("Spinach", 1, 1)
                ));

        Map<String, Object> recipe =
                findRecipe("Chicken Rice Bowl");

        assertEquals(List.of("Chicken", "Spinach"),
                recipe.get("expiringIngredients"));
    }

    @Test
    void shouldMatchIngredientsIgnoringCapitalization() {

        when(foodRepository.findByUserId(1L))
                .thenReturn(List.of(
                        food("CHICKEN", 5, 1),
                        food("rice", 5, 1),
                        food("sPiNaCh", 5, 1)
                ));

        Map<String, Object> recipe =
                findRecipe("Chicken Rice Bowl");

        assertEquals(100, recipe.get("matchPercentage"));
    }
}
