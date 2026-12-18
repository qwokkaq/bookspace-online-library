package com.example.online_library.controller;

import com.example.online_library.model.Borrowing;
import com.example.online_library.model.User;
import com.example.online_library.service.BorrowingService;
import com.example.online_library.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class BorrowingController {

    private final BorrowingService borrowingService;
    private final UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User user = userService.findByEmail(principal.getName());
        List<Borrowing> history = borrowingService.getBorrowingHistory(principal.getName());

        LocalDate today = LocalDate.now();
        List<Borrowing> active = history.stream()
                .filter(b -> "BORROWED".equals(b.getStatus()))
                .toList();
        long overdueCount = active.stream()
                .filter(b -> b.getDueDate().isBefore(today))
                .count();
        long returnedCount = history.stream()
                .filter(b -> "RETURNED".equals(b.getStatus()))
                .count();

        model.addAttribute("user", user);
        model.addAttribute("activeBorrowings", active);
        model.addAttribute("history", history);
        model.addAttribute("borrowedCount", active.size());
        model.addAttribute("overdueCount", overdueCount);
        model.addAttribute("returnedCount", returnedCount);
        model.addAttribute("today", today);
        return "dashboard";
    }

    @PostMapping("/borrowings/{id}/return")
    public String returnBook(@PathVariable Long id,
                             Principal principal,
                             RedirectAttributes redirectAttributes) {
        try {
            borrowingService.returnBook(principal.getName(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Book returned!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/dashboard";
    }
}