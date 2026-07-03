package com.infosys.library_management.dto.payload;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;

@Data
public class BookRequestDTO {
    @NotBlank(message = "Title is mandatory")
    @Size(max = 255, message = "Title cannot exceed 255 characters")
    private String title;

    private AuthorDTO author;
    private CategoryDTO category;

    @Size(max = 20, message = "ISBN cannot exceed 20 characters")
    private String isbn;

    @Size(max = 255, message = "Publisher cannot exceed 255 characters")
    private String publisher;

    @Min(value = 1000, message = "Publication year must be valid")
    private int publicationYear;

    @Size(max = 50, message = "Edition cannot exceed 50 characters")
    private String edition;

    @Size(max = 50, message = "Language cannot exceed 50 characters")
    private String language;

    @Min(value = 1, message = "Total copies must be at least 1")
    private int totalCopies = 1;

    @Min(value = 0, message = "Available copies cannot be negative")
    private int availableCopies = 1;

    @Size(max = 50, message = "Shelf location cannot exceed 50 characters")
    private String shelfLocation;

    @Size(max = 20, message = "Status cannot exceed 20 characters")
    private String status = "AVAILABLE";

    private String description;
    private String imageUrl;
    private double price;
}
