package com.infosys.library_management.service;

import com.infosys.library_management.dto.IssueBook;
import com.infosys.library_management.repository.IssueBookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class EmailScheduler {

    @Autowired
    private IssueBookRepository issueBookRepo;

    @Autowired
    private EmailService emailService;

    /**
     * Run every day at 8:00 AM to send due date reminders.
     * Cron format: Seconds Minutes Hours Day-of-Month Month Day-of-Week
     */
    @Scheduled(cron = "0 0 8 * * ?")
    public void sendDueDateReminders() {
        log.info("Running scheduled due date reminder check...");
        
        // Find books that are due exactly tomorrow and are still issued
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<IssueBook> dueTomorrow = issueBookRepo.findByStatusAndDueDate("ISSUED", tomorrow);

        for (IssueBook record : dueTomorrow) {
            if (record.getUser() != null && record.getUser().getEmail() != null && !record.getUser().getEmail().isBlank()) {
                String subject = "Reminder: Book Due Tomorrow - " + record.getBook().getTitle();
                String body = "Dear " + record.getUser().getName() + ",\n\n"
                        + "This is a friendly reminder that the book '" + record.getBook().getTitle() + "' "
                        + "is due tomorrow (" + record.getDueDate() + ").\n\n"
                        + "Please return it on time to avoid any late fines (₹10 per day).\n\n"
                        + "Thank you,\nLibrary Management Team";

                emailService.sendEmail(record.getUser().getEmail(), subject, body);
            }
        }
    }
}
