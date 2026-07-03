package com.infosys.library_management.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.infosys.library_management.dto.Book;
import com.infosys.library_management.dto.payload.BookRequestDTO;
import com.infosys.library_management.dto.payload.BookResponseDTO;
import org.modelmapper.ModelMapper;
import com.infosys.library_management.service.IBookService;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

/**
 * REST Controller for Library Book management.
 * Base path: /books
 *
 * Endpoints:
 *   POST   /books            → Add a new book
 *   PUT    /books/{id}       → Update an existing book
 *   GET    /books/all        → Fetch all books
 *   GET    /books/{id}       → Fetch a book by ID
 *   GET    /books/search     → Search books by keyword
 *   DELETE /books/{id}       → Delete a book by ID
 *   DELETE /books/deleteAll  → Delete all books
 */
@RestController
@RequestMapping("/books")
public class BookController {

	@Autowired
	private IBookService bookService;

	@Autowired
	private ModelMapper modelMapper;

	// ─── CREATE ───────────────────────────────────────────────────────────────

	/**
	 * Add a new book.
	 * POST /books
	 * Returns 201 Created on success.
	 */
	@PostMapping
	public ResponseEntity<String> addBook(@Valid @RequestBody BookRequestDTO bookDto) {
		Book book = modelMapper.map(bookDto, Book.class);
		book.setId(0);
		String message = bookService.insertData(book);
		return ResponseEntity.status(HttpStatus.CREATED).body(message);
	}

	// ─── UPDATE ───────────────────────────────────────────────────────────────

	/**
	 * Update an existing book by ID.
	 * PUT /books/{id}
	 * Returns 200 OK on success, 404 if book not found.
	 */
	@PutMapping("/{id}")
	public ResponseEntity<String> updateBook(
			@PathVariable int id,
			@Valid @RequestBody BookRequestDTO bookDto) {
		Book book = modelMapper.map(bookDto, Book.class);
		book.setId(id);
		String message = bookService.insertData(book);
		return ResponseEntity.ok(message);
	}

	// ─── READ ─────────────────────────────────────────────────────────────────

	/**
	 * Fetch paginated and sorted books.
	 * GET /books?page=0&size=20&sort=title,asc
	 * Returns 200 OK with a page of books.
	 */
	@GetMapping
	public ResponseEntity<org.springframework.data.domain.Page<BookResponseDTO>> fetchPaginated(
			org.springframework.data.domain.Pageable pageable) {
		org.springframework.data.domain.Page<Book> books = bookService.fetchPaginated(pageable);
		org.springframework.data.domain.Page<BookResponseDTO> dtoPage = books.map(b -> modelMapper.map(b, BookResponseDTO.class));
		return ResponseEntity.ok(dtoPage);
	}

	/**
	 * Fetch all books.
	 * GET /books/all
	 * Returns 200 OK with a list of all books.
	 */
	@GetMapping("/all")
	public ResponseEntity<List<BookResponseDTO>> fetchAll() {
		List<BookResponseDTO> books = bookService.fetchAll()
				.stream().map(b -> modelMapper.map(b, BookResponseDTO.class)).collect(Collectors.toList());
		return ResponseEntity.ok(books);
	}

	/**
	 * Fetch a single book by its ID.
	 * GET /books/{id}
	 * Returns 200 OK with the book, or 404 if not found.
	 */
	@GetMapping("/{id}")
	public ResponseEntity<BookResponseDTO> fetchById(@PathVariable int id) {
		return bookService.fetchById(id)
				.map(b -> modelMapper.map(b, BookResponseDTO.class))
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	/**
	 * Search books by a keyword across title, author, and publisher.
	 * GET /books/search?query=java
	 * Returns 200 OK with matching books list.
	 */
	@GetMapping("/search")
	public ResponseEntity<List<BookResponseDTO>> search(@RequestParam String query) {
		List<BookResponseDTO> results = bookService.searchByKeyword(query)
				.stream().map(b -> modelMapper.map(b, BookResponseDTO.class)).collect(Collectors.toList());
		return ResponseEntity.ok(results);
	}

	// ─── SPECIFIC SEARCHES ────────────────────────────────────────────────────

	@GetMapping("/search/title")
	public ResponseEntity<List<BookResponseDTO>> searchByTitle(@RequestParam String query) {
		List<BookResponseDTO> results = bookService.searchByTitle(query)
				.stream().map(b -> modelMapper.map(b, BookResponseDTO.class)).collect(Collectors.toList());
		return ResponseEntity.ok(results);
	}

	@GetMapping("/search/author")
	public ResponseEntity<List<BookResponseDTO>> searchByAuthor(@RequestParam String name) {
		List<BookResponseDTO> results = bookService.searchByAuthor(name)
				.stream().map(b -> modelMapper.map(b, BookResponseDTO.class)).collect(Collectors.toList());
		return ResponseEntity.ok(results);
	}

	@GetMapping("/search/category")
	public ResponseEntity<List<BookResponseDTO>> searchByCategory(@RequestParam String name) {
		List<BookResponseDTO> results = bookService.searchByCategory(name)
				.stream().map(b -> modelMapper.map(b, BookResponseDTO.class)).collect(Collectors.toList());
		return ResponseEntity.ok(results);
	}

	@GetMapping("/search/isbn")
	public ResponseEntity<List<BookResponseDTO>> searchByIsbn(@RequestParam String isbn) {
		List<BookResponseDTO> results = bookService.searchByIsbn(isbn)
				.stream().map(b -> modelMapper.map(b, BookResponseDTO.class)).collect(Collectors.toList());
		return ResponseEntity.ok(results);
	}

	@GetMapping("/search/publisher")
	public ResponseEntity<List<BookResponseDTO>> searchByPublisher(@RequestParam String name) {
		List<BookResponseDTO> results = bookService.searchByPublisher(name)
				.stream().map(b -> modelMapper.map(b, BookResponseDTO.class)).collect(Collectors.toList());
		return ResponseEntity.ok(results);
	}

	// ─── DELETE ───────────────────────────────────────────────────────────────

	/**
	 * Delete a book by its ID.
	 * DELETE /books/{id}
	 * Returns 200 OK on success, 404 if not found.
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteById(@PathVariable int id) {
		String message = bookService.deleteById(id);
		return ResponseEntity.ok(message);
	}

	/**
	 * Delete all books.
	 * DELETE /books/deleteAll
	 * Returns 200 OK with count of deleted books.
	 */
	@DeleteMapping("/deleteAll")
	public ResponseEntity<String> deleteAll() {
		String message = bookService.deleteAll();
		return ResponseEntity.ok(message);
	}

}
