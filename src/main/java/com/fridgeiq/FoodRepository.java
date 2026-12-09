
package com.fridgeiq;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FoodRepository
        extends JpaRepository<FoodItem, Long> {

    List<FoodItem> findByUserId(Long userId);

    Optional<FoodItem> findByIdAndUserId(
            Long id, Long userId);

    List<FoodItem> findByUserIdAndNameContainingIgnoreCase(
            Long userId, String name);

}


