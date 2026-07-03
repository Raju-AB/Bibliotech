package com.infosys.library_management.dto.payload;

import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IssueDTO {
    private int id;
    private BookSummaryDTO book;
    private UserSummaryDTO user;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private int fine;
    private String status;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookSummaryDTO {
        private int id;
        private String title;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserSummaryDTO {
        private int id;
        private String username;
        private String name;
    }
}
