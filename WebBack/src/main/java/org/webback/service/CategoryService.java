package org.webback.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.webback.entity.Category;
import org.webback.repository.CategoryRepository;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    // 获取所有分类
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // 修改分类名称
    public Category updateCategory(Long id, String newName) {
        Optional<Category> optionalCategory = categoryRepository.findById(id);
        if (optionalCategory.isPresent()) {
            Category category = optionalCategory.get();
            category.setName(newName);
            return categoryRepository.save(category);
        } else {
            throw new RuntimeException("分类ID " + id + " 不存在");
        }
    }
}
