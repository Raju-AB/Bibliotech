package com.infosys.library_management.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.infosys.library_management.dto.IssueBook;

@Repository
public interface IssueBookRepository extends JpaRepository<IssueBook, Integer> {
    List<IssueBook> findByUserId(int userId);

    List<IssueBook> findByStatusAndDueDate(String status, java.time.LocalDate dueDate);
}
