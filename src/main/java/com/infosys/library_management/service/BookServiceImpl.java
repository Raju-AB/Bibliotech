package com.infosys.library_management.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.infosys.library_management.dto.Book;
import com.infosys.library_management.exception.DuplicateResourceException;
import com.infosys.library_management.exception.ResourceNotFoundException;
import com.infosys.library_management.repository.BookRepository;

/**
 * Concrete implementation of IBookService.
 * Contains business logic for insert/update, ISBN duplicate detection, and search.
 */
@Service
public class BookServiceImpl implements IBookService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private com.infosys.library_management.repository.CategoryRepository categoryRepository;

    @Override
    public String insertData(Book book) {
        boolean isUpdate = book.getId() > 0;
        
        // Handle Category assignment
        if (book.getCategory() != null && book.getCategory().getId() > 0) {
            com.infosys.library_management.dto.Category cat = categoryRepository.findById(book.getCategory().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + book.getCategory().getId()));
            book.setCategory(cat);
        } else {
            book.setCategory(null);
        }

        if (isUpdate) {
            Book existing = bookRepository.findById(book.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Book not found with id: " + book.getId()));

            // Update fields selectively
            existing.setTitle(book.getTitle());
            existing.setAuthor(book.getAuthor());
            existing.setIsbn(book.getIsbn());
            existing.setCategory(book.getCategory());
            existing.setPublisher(book.getPublisher());
            existing.setLanguage(book.getLanguage());
            existing.setEdition(book.getEdition());
            existing.setPublicationYear(book.getPublicationYear());
            existing.setPrice(book.getPrice());
            existing.setTotalCopies(book.getTotalCopies());
            existing.setAvailableCopies(book.getAvailableCopies());
            existing.setShelfLocation(book.getShelfLocation());
            existing.setStatus(book.getStatus());
            existing.setImageUrl(book.getImageUrl());
            existing.setDescription(book.getDescription());

            bookRepository.save(existing);
            return "Book updated successfully!";
        }

        // For new insert: check for duplicate ISBN if provided
        if (book.getIsbn() != null && !book.getIsbn().isBlank()
                && bookRepository.existsByIsbnIgnoreCase(book.getIsbn())) {
            throw new DuplicateResourceException(
                    "A book with ISBN \"" + book.getIsbn() + "\" already exists.");
        }

        // Check duplicate title
        if (bookRepository.existsByTitleIgnoreCase(book.getTitle())) {
            throw new DuplicateResourceException(
                    "A book with the title \"" + book.getTitle() + "\" already exists.");
        }

        bookRepository.save(book);
        return "Book added successfully!";
    }

    @Override
    public Optional<Book> fetchById(int id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found with id: " + id);
        }
        return bookRepository.findById(id);
    }

    @Override
    public List<Book> fetchAll() {
        return bookRepository.findAll();
    }

    @Override
    public org.springframework.data.domain.Page<Book> fetchPaginated(org.springframework.data.domain.Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    @Override
    public List<Book> searchByKeyword(String keyword) {
        return bookRepository.searchByKeyword(keyword);
    }

    @Override
    public List<Book> searchByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    @Override
    public List<Book> searchByAuthor(String authorName) {
        return bookRepository.findByAuthor_NameContainingIgnoreCase(authorName);
    }

    @Override
    public List<Book> searchByCategory(String categoryName) {
        return bookRepository.findByCategory_NameContainingIgnoreCase(categoryName);
    }

    @Override
    public List<Book> searchByIsbn(String isbn) {
        return bookRepository.findByIsbnIgnoreCase(isbn)
                .map(List::of)
                .orElseGet(List::of);
    }

    @Override
    public List<Book> searchByPublisher(String publisher) {
        return bookRepository.findByPublisherContainingIgnoreCase(publisher);
    }

    @Override
    public String deleteById(int id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
        return "Book with id " + id + " deleted successfully!";
    }

    @Override
    public String deleteAll() {
        long count = bookRepository.count();
        if (count == 0) return "No books to delete.";
        bookRepository.deleteAll();
        return count + " book(s) deleted successfully!";
    }
}
