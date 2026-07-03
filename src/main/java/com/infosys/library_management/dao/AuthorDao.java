package com.infosys.library_management.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.infosys.library_management.dto.Author;
import com.infosys.library_management.repository.AuthorRepository;

@Repository
public class AuthorDao {
    @Autowired
    private AuthorRepository authorRepository;

    public Author save(Author author) {
        return authorRepository.save(author);
    }

    public Optional<Author> fetchById(int id) {
        return authorRepository.findById(id);
    }

    public List<Author> fetchAll() {
        return authorRepository.findAll();
    }

    public void deleteById(int id) {
        authorRepository.deleteById(id);
    }

    public void deleteAll() {
        authorRepository.deleteAll();
    }
}
