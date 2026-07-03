package com.infosys.library_management.service;

import java.util.List;
import java.util.Optional;

import com.infosys.library_management.dto.Book;

/**
 * Service interface defining the contract for all Book operations.
 */
public interface IBookService {

    /** Insert a new book or update an existing one. */
    String insertData(Book book);

    /** Fetch a single book by its ID. */
    Optional<Book> fetchById(int id);

    /** Fetch all books from the library. */
    List<Book> fetchAll();

    /** Fetch a paginated list of books. */
    org.springframework.data.domain.Page<Book> fetchPaginated(org.springframework.data.domain.Pageable pageable);

    /** Search books by a keyword across multiple fields. */
    List<Book> searchByKeyword(String keyword);

    /** Search books specifically by title */
    List<Book> searchByTitle(String title);

    /** Search books specifically by author name */
    List<Book> searchByAuthor(String authorName);

    /** Search books specifically by category name */
    List<Book> searchByCategory(String categoryName);

    /** Search books specifically by ISBN */
    List<Book> searchByIsbn(String isbn);

    /** Search books specifically by publisher */
    List<Book> searchByPublisher(String publisher);

    /** Delete a book by its ID. */
    String deleteById(int id);

    /** Delete all books from the library. */
    String deleteAll();
}
