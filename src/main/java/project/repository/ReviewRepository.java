package project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import project.model.Review;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByBook_BookKey(String bookKey);
    Optional<Review> findByReader_IdAndBook_BookKey(Long readerId, String bookKey);
    List<Review> findByReader_Id(Long readerId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.book.bookKey = :bookKey")
    Double findAverageRatingByBookKey(String bookKey);
}
