package org.webback.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.webback.entity.CartItem;
import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUserId(Long userId);
    void deleteByUserIdAndBookId(Long userId, Long bookId);
}
