
package com.fridgeiq;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/shopping")
public class ShoppingController {

    private final ShoppingRepository repository;
    private final UserRepository userRepository;

    public ShoppingController(
            ShoppingRepository repository,
            UserRepository userRepository) {

        this.repository = repository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED);
        }

        return userRepository.findByEmail(principal.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED));
    }

    @GetMapping
    public List<ShoppingItem> getShoppingList(
            Principal principal) {

        User user = getCurrentUser(principal);

        return repository.findByUserId(user.getId());
    }

    @PostMapping
    public List<ShoppingItem> addIngredients(
            @RequestBody List<String> ingredients,
            Principal principal) {

        User user = getCurrentUser(principal);

        for (String ingredient : ingredients) {

            if (ingredient == null) {
                continue;
            }

            String name = ingredient.trim();

            if (!name.isEmpty() &&
                    !repository.existsByUserIdAndNameIgnoreCase(
                            user.getId(), name)) {

                ShoppingItem item = new ShoppingItem(name);
                item.setUser(user);

                repository.save(item);
            }
        }

        return repository.findByUserId(user.getId());
    }

    @PutMapping("/{id}")
    public ShoppingItem togglePurchased(
            @PathVariable Long id,
            Principal principal) {

        User user = getCurrentUser(principal);

        ShoppingItem item = repository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND));

        item.setPurchased(!item.isPurchased());

        return repository.save(item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(
            @PathVariable Long id,
            Principal principal) {

        User user = getCurrentUser(principal);

        ShoppingItem item = repository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND));

        repository.delete(item);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearShoppingList(Principal principal) {

        User user = getCurrentUser(principal);

        repository.deleteAll(
                repository.findByUserId(user.getId()));
    }
}


