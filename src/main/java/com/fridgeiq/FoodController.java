
package com.fridgeiq;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/foods")
public class FoodController {

    private final FoodRepository repository;
    private final UserRepository userRepository;

    public FoodController(FoodRepository repository,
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
    public List<FoodItem> getAllFoods(Principal principal) {

        User user = getCurrentUser(principal);

        return repository.findByUserId(user.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FoodItem addFood(
            @Valid @RequestBody FoodItem food,
            Principal principal) {

        User user = getCurrentUser(principal);

        FoodItem newFood = new FoodItem(
                food.getName(),
                food.getCategory(),
                food.getQuantity(),
                food.getExpirationDate());

        newFood.setUser(user);

        return repository.save(newFood);
    }

    @GetMapping("/{id}")
    public FoodItem getFood(
            @PathVariable Long id,
            Principal principal) {

        User user = getCurrentUser(principal);

        return repository.findByIdAndUserId(
                        id, user.getId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{id}")
    public FoodItem updateFood(
            @PathVariable Long id,
            @Valid @RequestBody FoodItem updatedFood,
            Principal principal) {

        FoodItem food = getFood(id, principal);

        food.setName(updatedFood.getName());
        food.setCategory(updatedFood.getCategory());
        food.setQuantity(updatedFood.getQuantity());
        food.setExpirationDate(
                updatedFood.getExpirationDate());

        return repository.save(food);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFood(
            @PathVariable Long id,
            Principal principal) {

        repository.delete(getFood(id, principal));
    }
}


