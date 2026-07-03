package com.infosys.library_management.service;

import java.util.List;
import java.util.Optional;

import com.infosys.library_management.dto.Category;

public interface ICategoryService {
    Category createCategory(Category category);
    Category updateCategory(int id, Category category);
    String deleteCategory(int id);
    Optional<Category> findById(int id);
    List<Category> findAll();
}
