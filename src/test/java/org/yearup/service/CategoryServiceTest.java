package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CategoryServiceTest
{
    // The repository is the layer below the service, so this time it is the fake one.
    private final CategoryRepository categoryRepository = mock(CategoryRepository.class);

    // The service is real, because it is the thing being tested.
    private final CategoryService categoryService = new CategoryService(categoryRepository);

    // ---------- getAllCategories ----------

    @Test
    public void getAllCategories_shouldReturn_everyCategoryFromTheRepository()
    {
        // arrange
        List<Category> categories = List.of(
                new Category(1, "Tops", "Upper body clothing"),
                new Category(2, "Bottoms", "Lower body clothing"));
        when(categoryRepository.findAll()).thenReturn(categories);

        // act
        List<Category> actual = categoryService.getAllCategories();

        // assert
        assertEquals(categories, actual, "Because the service should return every category.");
    }

    // ---------- getById ----------

    @Test
    public void getById_shouldReturn_theCategory_whenItExists()
    {
        // arrange - findById returns an Optional, so the category has to be wrapped in one
        Category tops = new Category(1, "Tops", "Upper body clothing");
        when(categoryRepository.findById(1)).thenReturn(Optional.of(tops));

        // act
        Category actual = categoryService.getById(1);

        // assert
        assertSame(tops, actual, "Because category 1 exists.");
    }

    @Test
    public void getById_shouldReturn_null_whenTheCategoryIsMissing()
    {
        // arrange - an empty Optional means "nothing was found"
        when(categoryRepository.findById(9999)).thenReturn(Optional.empty());

        // act
        Category actual = categoryService.getById(9999);

        // assert - the controller relies on this null to know when to send a 404
        assertNull(actual, "Because category 9999 does not exist.");
    }

    // ---------- create ----------

    @Test
    public void create_shouldReturn_theSavedCategory()
    {
        // arrange - the saved copy has the ID that the database would assign
        Category request = new Category(0, "Hats", "Caps and beanies");
        Category saved = new Category(4, "Hats", "Caps and beanies");
        when(categoryRepository.save(request)).thenReturn(saved);

        // act
        Category actual = categoryService.create(request);

        // assert
        assertSame(saved, actual, "Because the caller needs the version that has the new ID.");
    }

    @Test
    public void create_shouldResetTheId_soItCannotOverwriteAnExistingCategory()
    {
        // arrange - a request that sneaks in the ID of a real category
        Category request = new Category(1, "Hats", "Caps and beanies");

        // act
        categoryService.create(request);

        // assert - an ID of 0 tells JPA to insert a new row instead of updating row 1
        assertEquals(0, request.getCategoryId(), "Because a new category should never reuse an ID from the request.");
        verify(categoryRepository).save(request);
    }

    // ---------- update ----------

    @Test
    public void update_shouldSave_theNewNameAndDescription()
    {
        // arrange - the ID in the changes (99) is wrong on purpose
        Category existing = new Category(1, "Tops", "Old description");
        Category changes = new Category(99, "Shirts", "New description");
        when(categoryRepository.findById(1)).thenReturn(Optional.of(existing));
        when(categoryRepository.save(existing)).thenReturn(existing);

        // act
        Category actual = categoryService.update(1, changes);

        // assert - both fields changed, but the ID still comes from the URL
        assertEquals("Shirts", actual.getName(), "Because the name should be updated.");
        assertEquals("New description", actual.getDescription(), "Because the description should be updated.");
        assertEquals(1, actual.getCategoryId(), "Because the ID should never change.");

        // confirms that the row from the database was saved, not the request object
        verify(categoryRepository).save(existing);
    }

    @Test
    public void update_shouldThrow_whenTheCategoryIsMissing()
    {
        // arrange
        when(categoryRepository.findById(9999)).thenReturn(Optional.empty());

        // act + assert - orElseThrow() throws this exception when the Optional is empty
        assertThrows(NoSuchElementException.class,
                () -> categoryService.update(9999, new Category(0, "Shirts", "")));

        // nothing should be saved
        verify(categoryRepository, never()).save(any());
    }

    // ---------- delete ----------

    @Test
    public void delete_shouldDelete_theCategoryWithThatId()
    {
        // arrange - delete() looks the category up first, so the fake repository needs one to find
        Category hats = new Category(4, "Hats", "Caps and beanies");
        when(categoryRepository.findById(4)).thenReturn(Optional.of(hats));

        // act
        categoryService.delete(4);

        // assert - delete() returns nothing, so check that the repository was told to delete that category
        verify(categoryRepository).delete(hats);
    }
}