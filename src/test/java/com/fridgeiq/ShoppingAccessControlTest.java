
package com.fridgeiq;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShoppingAccessControlTest {

    private ShoppingRepository shoppingRepository;
    private UserRepository userRepository;
    private ShoppingController controller;

    private User user;
    private ShoppingItem item;
    private Principal principal;

    @BeforeEach
    void setUp() {

        shoppingRepository = mock(ShoppingRepository.class);
        userRepository = mock(UserRepository.class);

        controller = new ShoppingController(
                shoppingRepository, userRepository);

        user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        principal = () -> "test@example.com";

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        item = new ShoppingItem("Milk");
        item.setUser(user);
    }

    @Test
    void shouldReturnOnlyCurrentUsersShoppingList() {

        when(shoppingRepository.findByUserId(1L))
                .thenReturn(List.of(item));

        List<ShoppingItem> result =
                controller.getShoppingList(principal);

        assertEquals(1, result.size());
        assertEquals("Milk", result.get(0).getName());

        verify(shoppingRepository).findByUserId(1L);
        verify(shoppingRepository, never()).findAll();
    }

    @Test
    void shouldRejectUnauthenticatedUser() {

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> controller.getShoppingList(null));

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatusCode());

        verifyNoInteractions(shoppingRepository);
    }

    @Test
    void shouldPreventUpdatingAnotherUsersItem() {

        when(shoppingRepository.findByIdAndUserId(20L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> controller.togglePurchased(
                                20L, principal));

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        verify(shoppingRepository, never())
                .save(any(ShoppingItem.class));
    }

    @Test
    void shouldPreventDeletingAnotherUsersItem() {

        when(shoppingRepository.findByIdAndUserId(20L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> controller.deleteItem(
                                20L, principal));

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        verify(shoppingRepository, never())
                .delete(any(ShoppingItem.class));
    }

    @Test
    void shouldAllowUpdatingOwnedItem() {

        when(shoppingRepository.findByIdAndUserId(10L, 1L))
                .thenReturn(Optional.of(item));

        when(shoppingRepository.save(item))
                .thenReturn(item);

        ShoppingItem updated =
                controller.togglePurchased(10L, principal);

        assertTrue(updated.isPurchased());

        verify(shoppingRepository).save(item);
    }

    @Test
    void shouldAllowDeletingOwnedItem() {

        when(shoppingRepository.findByIdAndUserId(10L, 1L))
                .thenReturn(Optional.of(item));

        controller.deleteItem(10L, principal);

        verify(shoppingRepository).delete(item);
    }

    @Test
    void shouldClearOnlyCurrentUsersShoppingList() {

        List<ShoppingItem> ownedItems = List.of(item);

        when(shoppingRepository.findByUserId(1L))
                .thenReturn(ownedItems);

        controller.clearShoppingList(principal);

        verify(shoppingRepository).deleteAll(ownedItems);
        verify(shoppingRepository, never()).deleteAll();
    }

    @Test
    void shouldPreventDuplicateIngredients() {

        when(shoppingRepository
                .existsByUserIdAndNameIgnoreCase(1L, "Milk"))
                .thenReturn(true);

        when(shoppingRepository.findByUserId(1L))
                .thenReturn(List.of(item));

        controller.addIngredients(
                List.of("Milk"), principal);

        verify(shoppingRepository, never())
                .save(any(ShoppingItem.class));
    }
}
