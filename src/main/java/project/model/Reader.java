package project.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "readers")
@Data
public class Reader {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    @Column(nullable = false)
    private Integer readingPoints = 1500;

    private LocalDate registeredAt;

    @OneToMany(mappedBy = "reader", cascade = CascadeType.ALL)
    private List<Rental> rentals;

    @OneToMany(mappedBy = "reader", cascade = CascadeType.ALL)
    private List<Review> reviews;
}

