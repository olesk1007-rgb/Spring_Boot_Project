package project.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Table(name = "books")
@Data
public class Book {

    @Id
    @Column(name = "book_key", length = 50)
    private String bookKey;

    private String title;
    private String author;
    private Integer firstPublishYear;
    private Integer pages;

    @Column(nullable = false)
    private Integer rentCostPerDay = 10;

    @Column(columnDefinition = "TEXT")
    private String cachedAnnotation;

    @OneToMany(mappedBy = "book")
    private List<Rental> rentals;

    @OneToMany(mappedBy = "book")
    private List<Review> reviews;
}

