
package com.fridgeiq;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FoodAccessControlTest {

    private FoodRepository foodRepository;
    private UserRepository userRepository;
    private FoodController controller;

    private User user;
    private FoodItem food;
    private Principal principal;

    @BeforeEach
    void setUp() {

        foodRepository = mock(FoodRepository.class);
        userRepository = mock(UserRepository.class);

        controller = new FoodController(
                foodRepository, userRepository);

        user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        principal = () -> "test@example.com";

        when(userRepository.findByEmail(
                "test@example.com"))
                .thenReturn(Optional.of(user));

        food = new FoodItem(
                "Chicken",
                "Meat",
                2,
                LocalDate.now().plusDays(5));

        food.setUser(user);
    }

    @Test
    void shouldReturnOnlyCurrentUserInventory() {

        when(foodRepository.findByUserId(1L))
                .thenReturn(List.of(food));

        List<FoodItem> result =
                controller.getAllFoods(principal);

        assertEquals(1, result.size());
        assertEquals("Chicken", result.get(0).getName());

        verify(foodRepository).findByUserId(1L);
        verify(foodRepository, never()).findAll();
    }

    @Test
    void shouldAllowAccessToOwnedFood() {

        when(foodRepository.findByIdAndUserId(10L, 1L))
                .thenReturn(Optional.of(food));

        assertSame(food,
                controller.getFood(10L, principal));
    }

    @Test
    void shouldRejectAccessToAnotherUsersFood() {

        when(foodRepository.findByIdAndUserId(20L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> controller.getFood(
                                20L, principal));

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());
    }

    @Test
    void shouldRejectUnauthenticatedUser() {

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> controller.getAllFoods(null));

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatusCode());

        verifyNoInteractions(foodRepository);
    }

    @Test
    void shouldPreventDeletingAnotherUsersFood() {

        when(foodRepository.findByIdAndUserId(20L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> controller.deleteFood(
                                20L, principal));

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        verify(foodRepository, never())
                .delete(any(FoodItem.class));
    }

    @Test
    void shouldPreventUpdatingAnotherUsersFood() {

        when(foodRepository.findByIdAndUserId(20L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> controller.updateFood(
                                20L, food, principal));

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        verify(foodRepository, never())
                .save(any(FoodItem.class));
    }

    @Test
    void shouldAllowDeletingOwnedFood() {

        when(foodRepository.findByIdAndUserId(10L, 1L))
                .thenReturn(Optional.of(food));

        controller.deleteFood(10L, principal);

        verify(foodRepository).delete(food);
    }

    @Test
    void shouldAssignNewFoodToAuthenticatedUser() {

        when(foodRepository.save(any(FoodItem.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        FoodItem created =
                controller.addFood(food, principal);

        assertSame(user, created.getUser());

        verify(foodRepository)
                .save(any(FoodItem.class));
    }
}
