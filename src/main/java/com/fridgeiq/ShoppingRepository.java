
package com.fridgeiq;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ShoppingRepository
        extends JpaRepository<ShoppingItem, Long> {

    List<ShoppingItem> findByUserId(Long userId);

    Optional<ShoppingItem> findByIdAndUserId(
            Long id, Long userId);

    boolean existsByUserIdAndNameIgnoreCase(
            Long userId, String name);
}


