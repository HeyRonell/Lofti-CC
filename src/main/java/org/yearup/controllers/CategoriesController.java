package org.yearup.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.repository.CategoryRepository;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;

import java.util.List;

// Anyone can view categories, but only admins can change them
@RestController // handles web requests and sends back JSON
@RequestMapping("/categories") // every URL in this class starts with /categories
@CrossOrigin // lets the website call this API from a different port
public class CategoriesController {
    private final CategoryService categoryService;
    private final ProductService productService;

    // Spring passes in the services this controller needs
    @Autowired
    public CategoriesController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    // GET /categories
    @GetMapping
    public List<Category> getAllCategories()
    {
        return categoryService.getAllCategories();
    }

    // GET /categories/1
    @GetMapping("{id}")
    public Category getById(@PathVariable int id)
    {
        Category category = categoryService.getById(id);

        if (category == null) { // 404 if the category doesn't exist
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found");
        }
        return category;
    }

    // GET /categories/1/products
    @GetMapping("{categoryId}/products")
    public List<Product> getProductsById(@PathVariable int categoryId)
    {
        if (categoryService.getById(categoryId) == null) { // 404 if the category doesn't exist
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found");
        }

        return productService.listByCategoryId(categoryId);
    }

    // POST /categories, admins only
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Category> addCategory(@RequestBody Category category)
    {
        // save it, then send it back with 201 Created
        Category saved = categoryService.create(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /categories/1, admins only
    @PutMapping("{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Category updateCategory(@PathVariable int id, @RequestBody Category category)
    {
        if  (categoryService.getById(id) == null) { // 404 if the category doesn't exist
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found");
        }
        return categoryService.update(id, category);
    }


    // DELETE /categories/1, admins only
    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable int id) // Void means there is no body to send back
    {
        if(categoryService.getById(id) == null) { // 404 if the category doesn't exist
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found");
        }
        categoryService.delete(id);
        return ResponseEntity.noContent().build(); // 204 means it worked and there is nothing to send back
    }
}
