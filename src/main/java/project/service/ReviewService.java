package project.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.model.*;
import project.repository.*;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReaderRepository readerRepository;
    private final BookRepository bookRepository;
    private final RentalRepository rentalRepository;

    public Review addReview(String email, String bookKey, int rating, String text) {
        Reader reader = readerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Читача не знайдено"));

        boolean hasRented = rentalRepository
                .existsByReader_IdAndBook_BookKeyAndStatus(reader.getId(), bookKey, "RETURNED");
        boolean hasActiveRental = rentalRepository
                .existsByReader_IdAndBook_BookKeyAndStatus(reader.getId(), bookKey, "ACTIVE");
        if (!hasRented && !hasActiveRental)
            throw new RuntimeException("Ви можете залишити рецензію лише на орендовану книгу!");

        if (reviewRepository.findByReader_IdAndBook_BookKey(reader.getId(), bookKey).isPresent())
            throw new RuntimeException("Ви вже залишили рецензію на цю книгу!");

        Book book = bookRepository.findById(bookKey)
                .orElseThrow(() -> new RuntimeException("Книгу не знайдено"));

        Review review = new Review();
        review.setReader(reader);
        review.setBook(book);
        review.setRating(rating);
        review.setReviewText(text);

        return reviewRepository.save(review);
    }

    public List<Review> getBookReviews(String bookKey) {
        return reviewRepository.findByBook_BookKey(bookKey);
    }

    public List<Review> getMyReviews(String email) {
        Reader reader = readerRepository.findByEmail(email).orElse(null);
        if (reader == null) return List.of();
        return reviewRepository.findByReader_Id(reader.getId());
    }

}

