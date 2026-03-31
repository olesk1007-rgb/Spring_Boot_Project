package project.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.model.*;
import project.repository.*;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RentalService {

    private final RentalRepository rentalRepository;
    private final ReaderRepository readerRepository;
    private final BookRepository bookRepository;

    public Rental rentBook(String email, String bookKey, int days) {
        Reader reader = readerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Читача не знайдено"));
        Book book = bookRepository.findById(bookKey)
                .orElseThrow(() -> new RuntimeException("Книгу не знайдено"));

        boolean alreadyRented = rentalRepository
                .existsByReader_IdAndBook_BookKeyAndStatus(reader.getId(), bookKey, "ACTIVE");
        if (alreadyRented)
            throw new RuntimeException("Ви вже орендуєте цю книгу!");

        int totalCost = book.getRentCostPerDay() * days;
        if (reader.getReadingPoints() < totalCost)
            throw new RuntimeException("Недостатньо балів. Потрібно: "
                    + totalCost + ", у вас: " + reader.getReadingPoints());

        reader.setReadingPoints(reader.getReadingPoints() - totalCost);
        readerRepository.save(reader);

        Rental rental = new Rental();
        rental.setReader(reader);
        rental.setBook(book);
        rental.setRentedAt(LocalDateTime.now());
        rental.setReturnDeadline(LocalDateTime.now().plusDays(days));
        rental.setPointsSpent(totalCost);
        rental.setStatus("ACTIVE");

        return rentalRepository.save(rental);
    }

    public void returnBook(Long rentalId, String email) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new RuntimeException("Оренду не знайдено"));

        if (!rental.getReader().getEmail().equals(email))
            throw new RuntimeException("Це не ваша оренда!");
        if (!"ACTIVE".equals(rental.getStatus()))
            throw new RuntimeException("Оренда вже закрита!");

        LocalDateTime now = LocalDateTime.now();
        long usedDays = java.time.Duration.between(rental.getRentedAt(), now).toDays() + 1;
        long totalDays = java.time.Duration.between(
                rental.getRentedAt(), rental.getReturnDeadline()).toDays();
        long unusedDays = Math.max(0, totalDays - usedDays);
        int refundPoints = (int)(unusedDays * rental.getBook().getRentCostPerDay());

        Reader reader = rental.getReader();
        reader.setReadingPoints(reader.getReadingPoints() + refundPoints);
        readerRepository.save(reader);

        rental.setReturnedAt(now);
        rental.setStatus("RETURNED");
        rentalRepository.save(rental);
    }

    public List<Rental> getActiveRentals(String email) {
        Reader reader = readerRepository.findByEmail(email).orElse(null);
        if (reader == null) return List.of();
        return reader.getRentals().stream()
                .filter(r -> "ACTIVE".equals(r.getStatus()))
                .toList();
    }
}
