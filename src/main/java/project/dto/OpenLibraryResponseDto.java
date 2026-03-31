package project.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class OpenLibraryResponseDto {

    @JsonProperty("numFound")
    private Integer numFound;

    @JsonProperty("docs")
    private List<BookDoc> docs;

    @Data
    public static class BookDoc {
        @JsonProperty("key")
        private String key;
        @JsonProperty("title")
        private String title;
        @JsonProperty("author_name")
        private List<String> authorName;
        @JsonProperty("first_publish_year")
        private Integer firstPublishYear;
        @JsonProperty("number_of_pages_median")
        private Integer numberOfPagesMedian;
    }
}

