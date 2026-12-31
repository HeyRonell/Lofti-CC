package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.List;

@Service
public class CategoryService
{
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories()
    {
        return categoryRepository.findAll();
    }

    public Category getById(int categoryId)
    {
        // null means the category wasn't found
        return categoryRepository.findById(categoryId).orElse(null);
    }

    public Category create(Category category)
    {
        // an ID of 0 tells JPA to add a new row instead of changing an existing one
        category.setCategoryId(0);
        return categoryRepository.save(category);
    }

    public Category update(int categoryId, Category category)
    {
        // change the saved category, so its ID always stays the same
        Category existing = categoryRepository.findById(categoryId).orElseThrow();
        existing.setName(category.getName());
        existing.setDescription(category.getDescription());
        return categoryRepository.save(existing);
    }

    public void delete(int categoryId)
    {
        // the controller already checked that the category exists
        Category existingCategory = getById(categoryId);

        categoryRepository.delete(existingCategory);
    }
}
