package com.infosys.library_management.controller;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.infosys.library_management.dto.Book;
import com.infosys.library_management.dto.IssueBook;
import com.infosys.library_management.dto.User;
import com.infosys.library_management.exception.ResourceNotFoundException;
import com.infosys.library_management.repository.BookRepository;
import com.infosys.library_management.repository.IssueBookRepository;
import com.infosys.library_management.repository.UserRepository;
import com.infosys.library_management.security.CustomUserDetailsService.CustomUserDetails;
import com.infosys.library_management.service.EmailService;

import com.infosys.library_management.dto.payload.IssueDTO;
import org.modelmapper.ModelMapper;
import java.util.stream.Collectors;

/**
 * IssueBook Management endpoints.
 *   POST /issue-book/issue?bookId=&userId=  — Issue a book (LIBRARIAN only)
 *   POST /issue-book/return/{recordId}      — Return a book (LIBRARIAN only)
 *   GET  /issue-book/history                — User's own issue history
 */
@RestController
@RequestMapping("/issue-book")
public class IssueBookController {

    @Autowired private IssueBookRepository issueBookRepo;
    @Autowired private BookRepository bookRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private EmailService emailService;
    @Autowired private ModelMapper modelMapper;

    // ─── ISSUE ────────────────────────────────────────────────────────────────

    @PostMapping("/issue")
    public ResponseEntity<String> issueBook(
            @RequestParam int bookId,
            @RequestParam int userId) {

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (book.getAvailableCopies() <= 0) {
            return ResponseEntity.badRequest().body("Cannot Issue: No available copies for this book.");
        }

        // Decrement available copies
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        IssueBook record = new IssueBook();
        record.setBook(book);
        record.setUser(user);
        record.setIssueDate(LocalDate.now());
        record.setDueDate(LocalDate.now().plusDays(14)); // Set due date to 14 days from now
        record.setStatus("ISSUED");
        issueBookRepo.save(record);

        // Send email notification
        if (user.getEmail() != null && !user.getEmail().isBlank()) {
            String subject = "Book Issued Successfully: " + book.getTitle();
            String body = "Dear " + user.getName() + ",\n\n"
                    + "The book '" + book.getTitle() + "' has been successfully issued to your account.\n"
                    + "Issue Date: " + record.getIssueDate() + "\n"
                    + "Due Date: " + record.getDueDate() + "\n\n"
                    + "Please return the book on or before the due date to avoid fines.\n\n"
                    + "Thank you,\nLibrary Management Team";
            emailService.sendEmail(user.getEmail(), subject, body);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Book '" + book.getTitle() + "' issued to '" + user.getUsername() + "' on " + LocalDate.now() + ". Due date: " + record.getDueDate() + ".");
    }

    // ─── RETURN ───────────────────────────────────────────────────────────────

    @PostMapping("/return/{recordId}")
    public ResponseEntity<String> returnBook(@PathVariable int recordId) {
        IssueBook record = issueBookRepo.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue record not found with id: " + recordId));

        if ("RETURNED".equals(record.getStatus())) {
            return ResponseEntity.badRequest().body("This book has already been returned.");
        }

        // Increment available copies
        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        // Fine Calculation
        LocalDate today = LocalDate.now();
        long daysLate = ChronoUnit.DAYS.between(record.getDueDate(), today);
        int fine = 0;
        if (daysLate > 0) {
            fine = (int) daysLate * 10;
        }
        record.setFine(fine);

        record.setReturnDate(today);
        record.setStatus("RETURNED");
        issueBookRepo.save(record);

        String message = "Book '" + record.getBook().getTitle()
                + "' returned by '" + record.getUser().getUsername()
                + "' on " + today + ".";
        if (fine > 0) {
            message += " Late by " + daysLate + " days. Fine applied: ₹" + fine;
        }

        return ResponseEntity.ok(message);
    }

    // ─── HISTORY ──────────────────────────────────────────────────────────────

    @GetMapping("/history")
    public ResponseEntity<List<IssueDTO>> getBorrowHistory(
            @AuthenticationPrincipal UserDetails userDetails) {

        CustomUserDetails customUser = (CustomUserDetails) userDetails;
        int userId = customUser.getUser().getId();
        List<IssueDTO> history = issueBookRepo.findByUserId(userId)
                .stream().map(i -> modelMapper.map(i, IssueDTO.class)).collect(Collectors.toList());
        return ResponseEntity.ok(history);
    }
}
