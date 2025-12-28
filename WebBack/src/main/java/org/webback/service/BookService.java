package org.webback.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.webback.dto.BookDTO;
import org.webback.entity.Book;
import org.webback.entity.Category;
import org.webback.repository.BookRepository;
import org.webback.repository.CategoryRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    // 获取所有书籍
    public List<BookDTO> getAllBooks() {
        List<Book> books = bookRepository.findAll(); // 这会自动联表查出 category
        return books.stream().map(BookDTO::new).collect(Collectors.toList());
    }

    public List<BookDTO> searchBooks(String keyword) {
        List<Book> books = bookRepository.searchByKeyword(keyword);
        return books.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private BookDTO convertToDTO(Book book) {
        BookDTO dto = new BookDTO(book);
        dto.setId(book.getId());
        dto.setName(book.getName());
        dto.setAuthor(book.getAuthor());
        dto.setPrice(book.getPrice());

        if (book.getCategory() != null) {
            dto.setCategoryId(book.getCategory().getId());
            dto.setCategoryName(book.getCategory().getName());
        }
        return dto;
    }

    // 根据ID获取书籍
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("未找到ID为 " + id + " 的书籍"));
    }

    // 新增书籍
    public Book saveBook(Book book) {
        return bookRepository.save(book);
    }

    // 更新书籍
    // Service 层
    public Book updateBook(Long id, Book updatedBook) {
        Book existingBook = getBookById(id); // 获取原始书籍实体

        if (updatedBook.getName() != null && !updatedBook.getName().trim().isEmpty()) {
            existingBook.setName(updatedBook.getName());
        }

        if (updatedBook.getAuthor() != null && !updatedBook.getAuthor().trim().isEmpty()) {
            existingBook.setAuthor(updatedBook.getAuthor());
        }

        if (updatedBook.getPrice() != null) {
            existingBook.setPrice(updatedBook.getPrice());
        }

        if (updatedBook.getStock() != null) {
            existingBook.setStock(updatedBook.getStock());
        }

        if (updatedBook.getDescription() != null && !updatedBook.getDescription().trim().isEmpty()) {
            existingBook.setDescription(updatedBook.getDescription());
        }

        if (updatedBook.getImageUrl() != null && !updatedBook.getImageUrl().trim().isEmpty()) {
            existingBook.setImageUrl(updatedBook.getImageUrl());
        }

        if (updatedBook.getCategory() != null && updatedBook.getCategory().getId() != null) {
            Category category = categoryRepository.findById(updatedBook.getCategory().getId())
                    .orElseThrow(() -> new RuntimeException("分类不存在"));
            existingBook.setCategory(category);
        }

        return bookRepository.save(existingBook);
    }



    // 删除书籍
    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }


    public List<BookDTO> getBooksByCategory(Long categoryId) {
        List<Book> books = bookRepository.findByCategory_Id(categoryId);
        return books.stream()
                .map(this::convertToDTO)  // 用你写的 convertToDTO 方法
                .collect(Collectors.toList());
    }

}
