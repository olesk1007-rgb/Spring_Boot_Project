package project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import project.model.Rental;
import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByReader_Id(Long readerId);
    boolean existsByReader_IdAndBook_BookKeyAndStatus(Long readerId, String bookKey, String status);
}

