package com.infosys.library_management.dto;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Book extends BaseAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Size(max = 20, message = "ISBN must be at most 20 characters")
    @Column(unique = true)
    private String isbn;

    @NotBlank(message = "Title cannot be blank")
    @Size(min = 1, max = 255, message = "Title must be between 1 and 255 characters")
    @Column(nullable = false)
    private String title;

    @jakarta.persistence.ManyToOne
    @jakarta.persistence.JoinColumn(name = "author_id")
    private Author author;

    @jakarta.persistence.ManyToOne
    @jakarta.persistence.JoinColumn(name = "category_id")
    private Category category;

    @Size(max = 150, message = "Publisher must be at most 150 characters")
    private String publisher;

    @Size(max = 50, message = "Language must be at most 50 characters")
    private String language;

    @Size(max = 50, message = "Edition must be at most 50 characters")
    private String edition;

    @Min(value = 0, message = "Publication year must be non-negative")
    private int publicationYear;

    @Min(value = 0, message = "Price must be non-negative")
    private double price;

    @Min(value = 0, message = "Total copies must be non-negative")
    @Column(nullable = false)
    private int totalCopies = 1;

    @Min(value = 0, message = "Available copies must be non-negative")
    @Column(nullable = false)
    private int availableCopies = 1;

    @Size(max = 50, message = "Shelf location must be at most 50 characters")
    private String shelfLocation;

    @Size(max = 20, message = "Status must be at most 20 characters")
    @Column(nullable = false)
    private String status = "AVAILABLE";

    @Size(max = 500, message = "Image URL must be at most 500 characters")
    private String imageUrl;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String description;

    @PrePersist
    protected void onCreate() {
        if (this.status == null || this.status.isBlank()) this.status = "AVAILABLE";
        if (this.totalCopies <= 0) this.totalCopies = 1;
        if (this.availableCopies <= 0) this.availableCopies = this.totalCopies;
    }
}
