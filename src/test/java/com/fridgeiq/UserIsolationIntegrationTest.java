
package com.fridgeiq;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserIsolationIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private ShoppingRepository shoppingRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User userA;
    private User userB;

    private FoodItem foodA;
    private FoodItem foodB;

    private ShoppingItem shoppingA;
    private ShoppingItem shoppingB;

    @BeforeEach
    void setUp() {

        userA = userRepository.save(new User(
                "User A",
                "usera@example.com",
                passwordEncoder.encode("TestPassword123!")
        ));

        userB = userRepository.save(new User(
                "User B",
                "userb@example.com",
                passwordEncoder.encode("TestPassword456!")
        ));

        foodA = new FoodItem(
                "Chicken", "Meat", 2,
                LocalDate.now().plusDays(5));

        foodA.setUser(userA);
        foodA = foodRepository.save(foodA);

        foodB = new FoodItem(
                "Rice", "Grains", 3,
                LocalDate.now().plusDays(10));

        foodB.setUser(userB);
        foodB = foodRepository.save(foodB);

        shoppingA = new ShoppingItem("Milk");
        shoppingA.setUser(userA);
        shoppingA = shoppingRepository.save(shoppingA);

        shoppingB = new ShoppingItem("Bread");
        shoppingB.setUser(userB);
        shoppingB = shoppingRepository.save(shoppingB);
    }

    @Test
    void userAShouldOnlySeeOwnFood() {

        List<FoodItem> foods =
                foodRepository.findByUserId(userA.getId());

        assertEquals(1, foods.size());
        assertEquals("Chicken", foods.get(0).getName());
    }

    @Test
    void userBShouldOnlySeeOwnFood() {

        List<FoodItem> foods =
                foodRepository.findByUserId(userB.getId());

        assertEquals(1, foods.size());
        assertEquals("Rice", foods.get(0).getName());
    }

    @Test
    void userACannotRetrieveUserBsFoodByScopedQuery() {

        assertTrue(foodRepository
                .findByIdAndUserId(
                        foodB.getId(), userA.getId())
                .isEmpty());
    }

    @Test
    void userBCannotRetrieveUserAsFoodByScopedQuery() {

        assertTrue(foodRepository
                .findByIdAndUserId(
                        foodA.getId(), userB.getId())
                .isEmpty());
    }

    @Test
    void userAShouldOnlySeeOwnShoppingList() {

        List<ShoppingItem> items =
                shoppingRepository.findByUserId(userA.getId());

        assertEquals(1, items.size());
        assertEquals("Milk", items.get(0).getName());
    }

    @Test
    void userBShouldOnlySeeOwnShoppingList() {

        List<ShoppingItem> items =
                shoppingRepository.findByUserId(userB.getId());

        assertEquals(1, items.size());
        assertEquals("Bread", items.get(0).getName());
    }

    @Test
    void userACannotRetrieveUserBsShoppingItemByScopedQuery() {

        assertTrue(shoppingRepository
                .findByIdAndUserId(
                        shoppingB.getId(), userA.getId())
                .isEmpty());
    }

    @Test
    void clearingUserAShoppingListShouldNotAffectUserB() {

        shoppingRepository.deleteAll(
                shoppingRepository.findByUserId(userA.getId()));

        assertTrue(shoppingRepository
                .findByUserId(userA.getId())
                .isEmpty());

        assertEquals(1, shoppingRepository
                .findByUserId(userB.getId())
                .size());
    }
}
