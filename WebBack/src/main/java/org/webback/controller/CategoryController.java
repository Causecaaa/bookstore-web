package org.webback.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.webback.entity.Category;
import org.webback.service.CategoryService;
import org.webback.util.AuthUtil;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private AuthUtil authUtil;

    @GetMapping("/all")
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateCategory(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        return authUtil.handleWithAdmin(tokenHeader, () -> {
            String newName = body.get("name");
            if (newName == null || newName.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("分类名不能为空");
            }
            Category updated = categoryService.updateCategory(id, newName);
            return ResponseEntity.ok(updated);
        });
    }
}
