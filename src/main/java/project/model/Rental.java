package project.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "rentals")
@Data
@NoArgsConstructor
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "reader_id", nullable = false)
    private Reader reader;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "book_key", nullable = false)
    private Book book;

    @Column(nullable = false)
    private LocalDateTime rentedAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime returnDeadline;

    private LocalDateTime returnedAt;

    @Column(nullable = false)
    private Integer pointsSpent;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";
}

