package org.yearup.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CategoriesControllerTest
{
    // Fake services: they only return what each test tells them to, so no database is needed.
    // JUnit makes a new copy of this class for every test, so the fakes always start clean.
    private final CategoryService categoryService = mock(CategoryService.class);
    private final ProductService productService = mock(ProductService.class);

    // The controller is real, because it is the thing being tested.
    private final CategoriesController controller = new CategoriesController(categoryService, productService);

    // ---------- GET /categories ----------

    @Test
    public void getAllCategories_shouldReturn_everyCategoryFromTheService()
    {
        // arrange
        List<Category> categories = List.of(
                new Category(1, "Tops", "Upper body clothing"),
                new Category(2, "Bottoms", "Lower body clothing"));
        when(categoryService.getAllCategories()).thenReturn(categories);

        // act
        List<Category> actual = controller.getAllCategories();

        // assert
        assertEquals(categories, actual, "Because the controller should pass along the service's full list.");
    }

    // ---------- GET /categories/{id} ----------

    @Test
    public void getById_shouldReturn_theCategory_whenItExists()
    {
        // arrange
        Category tops = new Category(1, "Tops", "Upper body clothing");
        when(categoryService.getById(1)).thenReturn(tops);

        // act
        Category actual = controller.getById(1);

        // assert - assertSame checks that it is the exact same object
        assertSame(tops, actual, "Because category 1 exists.");
    }

    @Test
    public void getById_shouldThrow_404_whenTheCategoryIsMissing()
    {
        // arrange
        when(categoryService.getById(9999)).thenReturn(null);

        // act - assertThrows passes only if the code inside it throws this exception
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.getById(9999));

        // assert
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode(), "Because category 9999 does not exist.");
    }

    // ---------- GET /categories/{categoryId}/products ----------

    @Test
    public void getProductsById_shouldReturn_theProductsInTheCategory()
    {
        // arrange - the category must exist first, or the controller stops with a 404
        Product hoodie = new Product(5, "Gray Hoodie", new BigDecimal("49.99"), 1, "", "Gray", 40, false, "");
        when(categoryService.getById(1)).thenReturn(new Category(1, "Tops", ""));
        when(productService.listByCategoryId(1)).thenReturn(List.of(hoodie));

        // act
        List<Product> actual = controller.getProductsById(1);

        // assert
        assertEquals(List.of(hoodie), actual, "Because the Gray Hoodie is in category 1.");
    }

    @Test
    public void getProductsById_shouldReturn_anEmptyList_whenTheCategoryHasNoProducts()
    {
        // arrange - a real category that has nothing in it yet
        when(categoryService.getById(4)).thenReturn(new Category(4, "Hats", ""));
        when(productService.listByCategoryId(4)).thenReturn(List.of());

        // act
        List<Product> actual = controller.getProductsById(4);

        // assert
        assertTrue(actual.isEmpty(), "Because an empty category is not an error.");
    }

    @Test
    public void getProductsById_shouldThrow_404_whenTheCategoryIsMissing()
    {
        // arrange
        when(categoryService.getById(9999)).thenReturn(null);

        // act
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.getProductsById(9999));

        // assert
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode(), "Because category 9999 does not exist.");

        // it should stop at the 404 and never go looking for products
        verify(productService, never()).listByCategoryId(anyInt());
    }

    // ---------- POST /categories ----------

    @Test
    public void addCategory_shouldReturn_201_andTheSavedCategory()
    {
        // arrange - two objects, because the saved one has the new ID and the request does not
        Category request = new Category(0, "Hats", "Caps and beanies");
        Category saved = new Category(4, "Hats", "Caps and beanies");
        when(categoryService.create(request)).thenReturn(saved);

        // act
        ResponseEntity<Category> response = controller.addCategory(request);

        // assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode(), "Because adding a category should return 201.");
        assertSame(saved, response.getBody(), "Because the client needs the version that has the new ID.");
    }

    // ---------- PUT /categories/{id} ----------

    @Test
    public void updateCategory_shouldReturn_theUpdatedCategory()
    {
        // arrange
        Category changes = new Category(0, "Shirts", "New description");
        Category updated = new Category(1, "Shirts", "New description");
        when(categoryService.getById(1)).thenReturn(new Category(1, "Tops", "Old description"));
        when(categoryService.update(1, changes)).thenReturn(updated);

        // act
        Category actual = controller.updateCategory(1, changes);

        // assert - there is no status to check, because Spring adds the 200 by itself
        assertSame(updated, actual, "Because the client should get the updated category back.");
    }

    @Test
    public void updateCategory_shouldThrow_404_whenTheCategoryIsMissing()
    {
        // arrange
        when(categoryService.getById(9999)).thenReturn(null);

        // act
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.updateCategory(9999, new Category(0, "Shirts", "")));

        // assert
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode(), "Because category 9999 does not exist.");
        verify(categoryService, never()).update(anyInt(), any());
    }

    // ---------- DELETE /categories/{id} ----------

    @Test
    public void deleteCategory_shouldDelete_andReturn_204()
    {
        // arrange
        when(categoryService.getById(4)).thenReturn(new Category(4, "Hats", ""));

        // act
        ResponseEntity<Void> response = controller.deleteCategory(4);

        // assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode(), "Because a delete should return 204.");
        assertNull(response.getBody(), "Because a 204 has nothing to send back.");

        // delete() returns nothing, so the only proof is that it was called with the right ID
        verify(categoryService).delete(4);
    }

    @Test
    public void deleteCategory_shouldThrow_404_whenTheCategoryIsMissing()
    {
        // arrange
        when(categoryService.getById(9999)).thenReturn(null);

        // act
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.deleteCategory(9999));

        // assert
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode(), "Because category 9999 does not exist.");
        verify(categoryService, never()).delete(anyInt());
    }
}