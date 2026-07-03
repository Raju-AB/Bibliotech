package com.infosys.library_management.service;

import java.util.List;
import java.util.Optional;

import com.infosys.library_management.dto.Author;

public interface IAuthorService {
    String insertData(Author author);
    Optional<Author> fetchById(int id);
    List<Author> fetchAll();
    String deleteById(int id);
    String deleteAll();
}
