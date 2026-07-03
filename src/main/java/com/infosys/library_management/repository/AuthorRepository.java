package com.infosys.library_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.infosys.library_management.dto.Author;

public interface AuthorRepository extends JpaRepository<Author, Integer> {
    boolean existsByNameIgnoreCase(String name);
}
