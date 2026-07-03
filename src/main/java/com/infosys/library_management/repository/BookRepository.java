package com.infosys.library_management.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.infosys.library_management.dto.Book;

public interface BookRepository extends JpaRepository<Book, Integer> {

    // Find by ISBN
    Optional<Book> findByIsbnIgnoreCase(String isbn);
    boolean existsByIsbnIgnoreCase(String isbn);

    // Find books by title (case-insensitive)
    List<Book> findByTitleContainingIgnoreCase(String title);

    // Find books by author name (case-insensitive)
    List<Book> findByAuthor_NameContainingIgnoreCase(String authorName);

    // Find books by category name
    List<Book> findByCategory_NameContainingIgnoreCase(String categoryName);

    // Find books by publisher (case-insensitive)
    List<Book> findByPublisherContainingIgnoreCase(String publisher);

    // Find books by language
    List<Book> findByLanguageIgnoreCase(String language);

    // Find books by status
    List<Book> findByStatusIgnoreCase(String status);

    // Check if a book with the same title already exists
    boolean existsByTitleIgnoreCase(String title);

    // Search across multiple fields with a single keyword
    @Query("SELECT b FROM Book b LEFT JOIN b.category c LEFT JOIN b.author a WHERE " +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(a.name) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(b.publisher) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(b.isbn) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(b.language) LIKE LOWER(CONCAT('%', :kw, '%'))")
    List<Book> searchByKeyword(@Param("kw") String keyword);
}
