package project.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import project.dto.BookDetailsDto;
import project.model.Book;
import project.service.BookService;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookRestController {

    private final BookService bookService;

    @GetMapping("/search")
    public ResponseEntity<List<Book>> search(@RequestParam String query) {
        return ResponseEntity.ok(bookService.searchAndCache(query));
    }

    @GetMapping("/{bookKey}")
    public ResponseEntity<BookDetailsDto> details(
            @PathVariable String bookKey) {
        return ResponseEntity.ok(
                bookService.getDetails(bookKey.replace("-", "/")));
    }
}
