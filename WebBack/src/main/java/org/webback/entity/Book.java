package org.webback.entity;

import jakarta.persistence.*;
import org.webback.entity.Category;

@Entity
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String author;
    private Double price;
    private Integer stock;
    private String description;
    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "category_id") // 这里会自动生成 category_id 列，并作为外键关联 CategoryRepository
    private Category category;

    public Book() {}

    public Book(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    // 可选：如果你仍然想通过 getCategoryId() 获取 ID 给 DTO 用：
    public Long getCategoryId() {
        return category != null ? category.getId() : null;
    }
}
