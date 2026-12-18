package com.example.online_library.controller;

import com.example.online_library.model.Book;
import com.example.online_library.service.BookService;
import com.example.online_library.service.BorrowingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final BorrowingService borrowingService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featuredBooks", bookService.getAllBooks().stream().limit(4).toList());
        return "index";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/books")
    public String catalog(@RequestParam(required = false) String q,
                          @RequestParam(required = false) String category,
                          Model model) {
        List<Book> books = bookService.searchBooks(q, category);
        model.addAttribute("books", books);
        model.addAttribute("query", q == null ? "" : q);
        model.addAttribute("activeCategory", category == null ? "" : category);
        return "books";
    }

    @GetMapping("/books/{id}")
    public String bookDetails(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.getBookById(id));
        return "book-details";
    }

    @PostMapping("/books/{id}/borrow")
    public String borrowBook(@PathVariable Long id,
                             Principal principal,
                             RedirectAttributes redirectAttributes) {
        try {
            borrowingService.borrowBook(principal.getName(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Book borrowed successfully!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/books/" + id;
    }
}