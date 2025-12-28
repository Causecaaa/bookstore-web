package org.webback.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.webback.entity.CartItem;
import org.webback.entity.Category;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}