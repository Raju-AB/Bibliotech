package com.infosys.library_management.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.infosys.library_management.dto.Category;
import com.infosys.library_management.exception.DuplicateResourceException;
import com.infosys.library_management.exception.ResourceNotFoundException;
import com.infosys.library_management.repository.CategoryRepository;

@Service
public class CategoryServiceImpl implements ICategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public Category createCategory(Category category) {
        if (categoryRepository.existsByNameIgnoreCase(category.getName())) {
            throw new DuplicateResourceException("Category '" + category.getName() + "' already exists.");
        }
        return categoryRepository.save(category);
    }

    @Override
    public Category updateCategory(int id, Category updatedCategory) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        if (!existing.getName().equalsIgnoreCase(updatedCategory.getName()) &&
                categoryRepository.existsByNameIgnoreCase(updatedCategory.getName())) {
            throw new DuplicateResourceException("Category '" + updatedCategory.getName() + "' already exists.");
        }

        existing.setName(updatedCategory.getName());
        return categoryRepository.save(existing);
    }

    @Override
    public String deleteCategory(int id) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        
        if (!existing.getBooks().isEmpty()) {
            throw new IllegalStateException("Cannot delete category '" + existing.getName() + "' because it has " + existing.getBooks().size() + " books associated with it.");
        }

        categoryRepository.deleteById(id);
        return "Category deleted successfully!";
    }

    @Override
    public Optional<Category> findById(int id) {
        return categoryRepository.findById(id);
    }

    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }
}
