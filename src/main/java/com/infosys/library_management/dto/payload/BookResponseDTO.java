package com.infosys.library_management.dto.payload;

import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookResponseDTO {
    private int id;
    private String title;
    private AuthorDTO author;
    private CategoryDTO category;
    private String isbn;
    private String publisher;
    private int publicationYear;
    private String edition;
    private String language;
    private int totalCopies;
    private int availableCopies;
    private String shelfLocation;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String description;
    private String imageUrl;
    private double price;
}
