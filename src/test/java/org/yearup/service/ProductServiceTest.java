package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;
import java.util.Optional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProductServiceTest
{
    // a fake repository, so the test doesn't need a database
    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final ProductService productService = new ProductService(productRepository);

    @Test
    public void search_withNoFilters_shouldReturn_featuredAndNonFeaturedProducts()
    {
        // arrange
        Product featured = new Product(1, "Denim Jacket", new BigDecimal("79.99"), 1, "", "Blue", 25, true, "");
        Product notFeatured = new Product(2, "Gray Hoodie", new BigDecimal("49.99"), 1, "", "Gray", 40, false, "");
        when(productRepository.findAll()).thenReturn(List.of(featured, notFeatured));

        // act
        List<Product> actual = productService.search(null, null, null, null);

        // assert
        assertEquals(2, actual.size(), "Because non-featured products should be returned too.");
    }

    @Test
    public void searchtest2()
    {
        // arrange
        Product featured = new Product(1, "Denim Jacket", new BigDecimal("79.99"), 1, "", "Blue", 25, true, "");
        Product notFeatured = new Product(2, "Gray Hoodie", new BigDecimal("49.99"), 1, "", "Gray", 40, false, "");
        when(productRepository.findAll()).thenReturn(List.of(featured, notFeatured));

        // act These are values we search for. Null being what the user doesn't fill out and bigDecimal is what the filter is checking for.
        List<Product> actual = productService.search(null, new BigDecimal("60.00"), null, null);

        // assert first one checks to see how many return the second will check for the name to see if it matches.
        assertEquals(1, actual.size(), "Because non-featured products should be returned too.");
        assertEquals("Denim Jacket", actual.get(0).getName(), "Because non-featured products should be returned too.");
    }

    @Test
    public void update_shouldSave_theNewStock()
    {
        // arrange
        Product existing = new Product(1, "Denim Jacket", new BigDecimal("79.99"), 1, "", "Blue", 25, true, "");
        Product changes = new Product(1, "Denim Jacket", new BigDecimal("79.99"), 1, "", "Blue", 100, true, "");
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(existing);

        // act
        Product actual = productService.update(1, changes);

        // assert
        // TODO (you): check that actual's stock is 100
        assertEquals(100, actual.getStock(), "should push out 100.");
    }
}