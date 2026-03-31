package project.dto;

import lombok.Data;

@Data
public class BookDetailsDto {
    private String bookKey;
    private String title;
    private String author;
    private Integer firstPublishYear;
    private Integer pages;
    private Integer rentCostPerDay;
    private String annotation;
    private Double averageRating;
}
