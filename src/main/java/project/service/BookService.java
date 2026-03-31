package project.service;

import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import project.dto.BookDetailsDto;
import project.dto.OpenLibraryResponseDto;
import project.model.Book;
import project.repository.BookRepository;
import project.repository.ReviewRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final ReviewRepository reviewRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    private static final String SEARCH_URL =
            "https://openlibrary.org/search.json?q=%s&limit=10";

    public List<Book> searchAndCache(String query) {
        String url = String.format(SEARCH_URL, query.replace(" ", "+"));
        OpenLibraryResponseDto response =
                restTemplate.getForObject(url, OpenLibraryResponseDto.class);

        if (response == null || response.getDocs() == null) return List.of();

        return response.getDocs().stream().map(doc -> {
            Book book = bookRepository.findById(doc.getKey()).orElse(new Book());
            book.setBookKey(doc.getKey());
            book.setTitle(doc.getTitle());
            book.setAuthor(doc.getAuthorName() != null && !doc.getAuthorName().isEmpty()
                    ? doc.getAuthorName().get(0) : "Невідомо");
            book.setFirstPublishYear(doc.getFirstPublishYear());
            book.setPages(doc.getNumberOfPagesMedian());
            if (book.getRentCostPerDay() == null) book.setRentCostPerDay(10);
            return bookRepository.save(book);
        }).collect(Collectors.toList());
    }

    public BookDetailsDto getDetails(String bookKey) {
        Book book = bookRepository.findById(bookKey)
                .orElseThrow(() -> new RuntimeException("Книгу не знайдено"));

        if (book.getCachedAnnotation() == null) {
            book.setCachedAnnotation(parseAnnotation(bookKey));
            bookRepository.save(book);
        }

        BookDetailsDto dto = new BookDetailsDto();
        dto.setBookKey(book.getBookKey());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setFirstPublishYear(book.getFirstPublishYear());
        dto.setPages(book.getPages());
        dto.setRentCostPerDay(book.getRentCostPerDay());
        dto.setAnnotation(book.getCachedAnnotation());
        dto.setAverageRating(reviewRepository.findAverageRatingByBookKey(bookKey));
        return dto;
    }

    private String parseAnnotation(String bookKey) {
        try {
            String url = "https://openlibrary.org" + bookKey;
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(5000)
                    .get();
            Elements desc = doc.select(".book-description-content");
            if (!desc.isEmpty()) return desc.first().text();
        } catch (Exception e) {
            System.err.println("Jsoup error: " + e.getMessage());
        }
        return "Анотація тимчасово недоступна.";
    }
}

