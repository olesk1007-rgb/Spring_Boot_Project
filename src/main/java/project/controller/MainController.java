package project.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import project.model.Reader;
import project.service.*;

@Controller
@RequiredArgsConstructor
public class MainController {

    private final ReaderService readerService;
    private final RentalService rentalService;
    private final ReviewService reviewService;
    private final BookService bookService;

    @GetMapping("/")
    public String loginPage() { return "login"; }

    @PostMapping("/login")
    public String handleLogin(@RequestParam String email,
                              @RequestParam String password, Model model) {
        try {
            Reader reader = readerService.login(email, password);
            model.addAttribute("reader", reader);
            return "library";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    @PostMapping("/register")
    public String handleRegister(@RequestParam String email,
                                 @RequestParam String password,
                                 @RequestParam String username,
                                 Model model) {
        try {
            Reader reader = readerService.register(email, password, username);
            model.addAttribute("reader", reader);
            return "library";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/library")
    public String showLibrary(@RequestParam String email, Model model) {
        Reader reader = readerService.findByEmail(email);
        if (reader == null) return "redirect:/";
        model.addAttribute("reader", reader);
        return "library";
    }

    @GetMapping("/cabinet")
    public String showCabinet(@RequestParam String email, Model model) {
        Reader reader = readerService.findByEmail(email);
        if (reader == null) return "redirect:/";
        model.addAttribute("reader", reader);
        model.addAttribute("activeRentals", rentalService.getActiveRentals(email));
        model.addAttribute("myReviews", reviewService.getMyReviews(email));
        return "cabinet";
    }

    @PostMapping("/rent")
    @ResponseBody
    public ResponseEntity<String> rent(@RequestParam String email,
                                       @RequestParam String bookKey,
                                       @RequestParam int days) {
        try {
            rentalService.rentBook(email, bookKey, days);
            return ResponseEntity.ok("Книгу успішно орендовано на " + days + " днів!");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/return")
    @ResponseBody
    public ResponseEntity<String> returnBook(@RequestParam Long rentalId,
                                             @RequestParam String email) {
        try {
            rentalService.returnBook(rentalId, email);
            return ResponseEntity.ok("Книгу успішно повернено!");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/review")
    @ResponseBody
    public ResponseEntity<String> addReview(@RequestParam String email,
                                            @RequestParam String bookKey,
                                            @RequestParam int rating,
                                            @RequestParam String reviewText) {
        try {
            reviewService.addReview(email, bookKey, rating, reviewText);
            return ResponseEntity.ok("Рецензію опубліковано!");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

