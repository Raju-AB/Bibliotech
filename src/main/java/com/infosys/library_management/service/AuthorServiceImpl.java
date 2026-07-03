package com.infosys.library_management.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.infosys.library_management.dao.AuthorDao;
import com.infosys.library_management.dto.Author;

@Service
public class AuthorServiceImpl implements IAuthorService {

    @Autowired
    private AuthorDao authorDao;

    @Override
    public String insertData(Author author) {
        authorDao.save(author);
        return "Author Details Saved Successfully";
    }

    @Override
    public Optional<Author> fetchById(int id) {
        return authorDao.fetchById(id);
    }

    @Override
    public List<Author> fetchAll() {
        return authorDao.fetchAll();
    }

    @Override
    public String deleteById(int id) {
        authorDao.deleteById(id);
        return "Author Deleted Successfully";
    }

    @Override
    public String deleteAll() {
        authorDao.deleteAll();
        return "All Authors Deleted Successfully";
    }
}
