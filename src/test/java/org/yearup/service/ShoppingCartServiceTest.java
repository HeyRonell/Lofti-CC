package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.repository.ShoppingCartRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShoppingCartServiceTest
{
    // The two things the service depends on are fake
    private final ShoppingCartRepository shoppingCartRepository = mock(ShoppingCartRepository.class);
    private final ProductService productService = mock(ProductService.class);

    // The service is real, because it is the thing being tested
    private final ShoppingCartService shoppingCartService = new ShoppingCartService(shoppingCartRepository, productService);

    // Sample products shared by the tests
    private final Product jacket = new Product(8, "Denim Jacket", new BigDecimal("79.99"), 1, "", "Blue", 25, true, "");
    private final Product sandals = new Product(42, "Sandals", new BigDecimal("34.99"), 3, "", "Brown", 45, false, "");

    // Helper: builds one row of the shopping_cart table, to keep the tests short
    private CartItem row(int userId, int productId, int quantity)
    {
        CartItem row = new CartItem();
        row.setUserId(userId);
        row.setProductId(productId);
        row.setQuantity(quantity);
        return row;
    }

    // ---------- getByUserId ----------

    @Test
    public void getByUserId_shouldBuild_theCartWithProductsQuantitiesAndTotal()
    {
        // arrange - the rows only hold IDs, so the service has to look up each product
        when(shoppingCartRepository.findByUserId(4)).thenReturn(List.of(row(4, 8, 2), row(4, 42, 1)));
        when(productService.getById(8)).thenReturn(jacket);
        when(productService.getById(42)).thenReturn(sandals);

        // act
        ShoppingCart cart = shoppingCartService.getByUserId(4);

        // assert
        assertEquals(2, cart.getItems().size(), "Because the user has two different products.");
        assertSame(jacket, cart.get(8).getProduct(), "Because the full product should be attached.");
        assertEquals(2, cart.get(8).getQuantity(), "Because the quantity should come from the cart row.");
        assertEquals(new BigDecimal("194.97"), cart.getTotal(), "Because 79.99 x 2 + 34.99 = 194.97.");
    }

    @Test
    public void getByUserId_shouldReturn_anEmptyCart_whenThereAreNoRows()
    {
        // arrange
        when(shoppingCartRepository.findByUserId(4)).thenReturn(List.of());

        // act
        ShoppingCart cart = shoppingCartService.getByUserId(4);

        // assert - an empty cart, not null, so the website always has something to read
        assertTrue(cart.getItems().isEmpty(), "Because nothing has been added yet.");
        assertEquals(BigDecimal.ZERO, cart.getTotal(), "Because an empty cart costs nothing.");
    }

    // ---------- addProduct ----------

    @Test
    public void addProduct_shouldSave_aNewRowWithQuantity1_whenTheProductIsNotInTheCart()
    {
        // arrange - null means the product isn't in the cart yet
        when(shoppingCartRepository.findByUserIdAndProductId(4, 8)).thenReturn(null);

        // act
        shoppingCartService.addProduct(4, 8);

        // assert - the service creates this row itself, so the captor grabs whatever was passed to save()
        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        verify(shoppingCartRepository).save(captor.capture());
        CartItem saved = captor.getValue();

        assertEquals(4, saved.getUserId(), "Because the row should belong to user 4.");
        assertEquals(8, saved.getProductId(), "Because product 8 was added.");
        assertEquals(1, saved.getQuantity(), "Because the first add should start at 1.");
    }

    @Test
    public void addProduct_shouldIncreaseTheQuantityBy1_whenTheProductIsAlreadyInTheCart()
    {
        // arrange - starts at 2, so a result of 3 proves it added 1 instead of resetting
        CartItem existing = row(4, 8, 2);
        when(shoppingCartRepository.findByUserIdAndProductId(4, 8)).thenReturn(existing);

        // act
        shoppingCartService.addProduct(4, 8);

        // assert
        assertEquals(3, existing.getQuantity(), "Because 2 + 1 = 3.");
        verify(shoppingCartRepository).save(existing);
    }

    @Test
    public void addProduct_shouldReturn_theUpdatedCart()
    {
        // arrange - the row that would be in the database after saving
        when(shoppingCartRepository.findByUserId(4)).thenReturn(List.of(row(4, 8, 1)));
        when(productService.getById(8)).thenReturn(jacket);

        // act
        ShoppingCart cart = shoppingCartService.addProduct(4, 8);

        // assert
        assertTrue(cart.contains(8), "Because the returned cart should include the new product.");
    }

    // ---------- updateQuantity ----------

    @Test
    public void updateQuantity_shouldSet_theNewQuantity_whenTheProductIsInTheCart()
    {
        // arrange
        CartItem existing = row(4, 8, 2);
        when(shoppingCartRepository.findByUserIdAndProductId(4, 8)).thenReturn(existing);

        // act
        shoppingCartService.updateQuantity(4, 8, 5);

        // assert - 5, not 7, because it replaces the old quantity instead of adding to it
        assertEquals(5, existing.getQuantity(), "Because the quantity should be set to 5.");
        verify(shoppingCartRepository).save(existing);
    }

    @Test
    public void updateQuantity_shouldNotSave_whenTheProductIsNotInTheCart()
    {
        // arrange
        when(shoppingCartRepository.findByUserIdAndProductId(4, 8)).thenReturn(null);

        // act
        shoppingCartService.updateQuantity(4, 8, 5);

        // assert - the guidelines say to update only products already in the cart
        verify(shoppingCartRepository, never()).save(any());
    }

    // ---------- clearCart ----------

    @Test
    public void clearCart_shouldDelete_theUsersRows_andReturnAnEmptyCart()
    {
        // arrange - no rows are left after the delete
        when(shoppingCartRepository.findByUserId(4)).thenReturn(List.of());

        // act
        ShoppingCart cart = shoppingCartService.clearCart(4);

        // assert
        verify(shoppingCartRepository).deleteByUserId(4);
        assertTrue(cart.getItems().isEmpty(), "Because the cart was just cleared.");
    }
}