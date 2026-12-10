
package com.fridgeiq;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class FoodExpirationTest {

    private FoodItem createFood(int daysUntilExpiration) {

        return new FoodItem(
                "Test Food",
                "Test Category",
                1,
                LocalDate.now().plusDays(daysUntilExpiration)
        );
    }

    @Test
    void shouldIdentifyExpiredFood() {

        FoodItem food = createFood(-1);

        assertEquals("Expired", food.getStatus());
    }

    @Test
    void shouldIdentifyFoodExpiringToday() {

        FoodItem food = createFood(0);

        assertEquals("Expiring Soon", food.getStatus());
    }

    @Test
    void shouldIdentifyFoodExpiringTomorrow() {

        FoodItem food = createFood(1);

        assertEquals("Expiring Soon", food.getStatus());
    }

    @Test
    void shouldIdentifyThreeDayExpirationBoundary() {

        FoodItem food = createFood(3);

        assertEquals("Expiring Soon", food.getStatus());
    }

    @Test
    void shouldIdentifyFourDayFreshnessBoundary() {

        FoodItem food = createFood(4);

        assertEquals("Fresh", food.getStatus());
    }

    @Test
    void shouldCalculateRemainingDaysCorrectly() {

        FoodItem food = createFood(10);

        assertEquals(10L, food.getDaysUntilExpiration());
    }

    @Test
    void shouldCalculateDaysPastExpiration() {

        FoodItem food = createFood(-5);

        assertEquals(-5L, food.getDaysUntilExpiration());
        assertEquals("Expired", food.getStatus());
    }
}
