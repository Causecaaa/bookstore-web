package org.webback.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.webback.dto.BookDTO;
import org.webback.entity.Book;
import org.webback.service.BookService;
import org.webback.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/book")
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private UserService userService;

    @GetMapping("/findAll")
    public List<BookDTO> getAllBooks(@RequestParam(value = "query", required = false) String query) {
        if (query == null || query.isEmpty()) {
            return bookService.getAllBooks();  // 不传参数返回全部
        } else {
            return bookService.searchBooks(query);  // 根据关键字搜索
        }
    }

    @GetMapping("/getBookById/{id}")
    public Book getBookById(@PathVariable Long id) {
        return bookService.getBookById(id);
    }

    @PostMapping("/saveBookById/{id}")
    public Book addBook(@RequestHeader("Authorization") String authHeader, @RequestBody Book book) {
        userService.checkAdmin(authHeader);
        return bookService.saveBook(book);
    }

    @PutMapping("/updateBookById/{id}")
    public Book updateBook(@RequestHeader("Authorization") String authHeader, @PathVariable Long id, @RequestBody Book book) {
        userService.checkAdmin(authHeader);
        return bookService.updateBook(id, book);
    }

    @DeleteMapping("/deleteBookById/{id}")
    public void deleteBook(@RequestHeader("Authorization") String authHeader, @PathVariable Long id) {
        userService.checkAdmin(authHeader);
        bookService.deleteBook(id);
    }

    @GetMapping("/search")
    public List<BookDTO> searchBooks(@RequestParam String keyword) {
        return bookService.searchBooks(keyword);
    }

    @GetMapping("/category/{categoryId}")
    public List<BookDTO> getBooksByCategory(@PathVariable Long categoryId) {
        return bookService.getBooksByCategory(categoryId);
    }
}
