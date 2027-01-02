package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShoppingCartControllerTest
{
    // Fake services, so no database is needed
    private final ShoppingCartService shoppingCartService = mock(ShoppingCartService.class);
    private final UserService userService = mock(UserService.class);

    // The controller is real, because it is the thing being tested
    private final ShoppingCartController controller = new ShoppingCartController(shoppingCartService, userService);

    // Principal only has one method, getName(), so a short lambda can stand in for a logged-in user
    private final Principal ron = () -> "ron";
    private final Principal george = () -> "george";

    // Runs before every test: ron is user 4 and george is user 3
    @BeforeEach
    public void setUpUsers()
    {
        // two ways to look up the user, so the test works with either one
        when(userService.getIdByUsername("ron")).thenReturn(4);
        when(userService.getIdByUsername("george")).thenReturn(3);

        when(userService.getByUserName("ron")).thenReturn(new User(4, "ron", "", "ROLE_USER"));
        when(userService.getByUserName("george")).thenReturn(new User(3, "george", "", "ROLE_USER"));
    }

    // ---------- GET /cart ----------

    @Test
    public void getCart_shouldReturn_theCartFromTheService()
    {
        // arrange
        ShoppingCart cart = new ShoppingCart();
        when(shoppingCartService.getByUserId(4)).thenReturn(cart);

        // act
        ShoppingCart actual = controller.getCart(ron);

        // assert - assertSame fails if the controller returns a different, blank cart
        assertSame(cart, actual, "Because the user should see the cart that the service loaded.");
    }

    @Test
    public void getCart_shouldReturn_eachUsersOwnCart()
    {
        // arrange - two users with two different carts
        ShoppingCart ronsCart = new ShoppingCart();
        ShoppingCart georgesCart = new ShoppingCart();
        when(shoppingCartService.getByUserId(4)).thenReturn(ronsCart);
        when(shoppingCartService.getByUserId(3)).thenReturn(georgesCart);

        // act + assert
        assertSame(ronsCart, controller.getCart(ron), "Because ron should only see his own cart.");
        assertSame(georgesCart, controller.getCart(george), "Because george should only see his own cart.");
    }

    // ---------- POST /cart/products/{productId} ----------

    @Test
    public void addToCart_shouldReturn_201_andTheUpdatedCart()
    {
        // arrange - this only matches user 4, product 15 and size M, so mixed-up values would fail
        ShoppingCart updated = new ShoppingCart();
        when(shoppingCartService.addProduct(4, 15, "M")).thenReturn(updated);

        // act
        ResponseEntity<ShoppingCart> response = controller.addToCart(ron, 15, "M");

        // assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode(), "Because adding to the cart should return 201.");
        assertSame(updated, response.getBody(), "Because the website needs the updated cart.");
    }

    // ---------- PUT /cart/products/{productId} ----------

    @Test
    public void updateCart_shouldSendTheNewQuantity_andReturnTheUpdatedCart()
    {
        // arrange - this stands in for the request body { "quantity": 3 }
        ShoppingCartItem item = new ShoppingCartItem();
        item.setQuantity(3);

        ShoppingCart updated = new ShoppingCart();
        when(shoppingCartService.updateQuantity(4, 15, "M", 3)).thenReturn(updated);

        // act
        ShoppingCart actual = controller.updateCart(ron, 15, "M", item);

        // assert - passes only if the user, product, size and quantity were sent in the right order
        assertSame(updated, actual, "Because product 15 should be set to 3 in user 4's cart.");
    }

    // ---------- DELETE /cart/products/{productId} ----------

    @Test
    public void removeFromCart_shouldRemove_onlyTheSizeThatWasSent()
    {
        // arrange
        ShoppingCart updated = new ShoppingCart();
        when(shoppingCartService.removeProduct(4, 15, "M")).thenReturn(updated);

        // act + assert
        assertSame(updated, controller.removeFromCart(ron, 15, "M"), "Because only the Medium should be removed.");
    }

    // ---------- DELETE /cart ----------

    @Test
    public void clearCart_shouldClearTheCart_andReturnTheEmptyOne()
    {
        // arrange
        ShoppingCart empty = new ShoppingCart();
        when(shoppingCartService.clearCart(4)).thenReturn(empty);

        // act
        ShoppingCart actual = controller.clearCart(ron);

        // assert - the website reads this cart to refresh the page
        assertSame(empty, actual, "Because the website needs the empty cart back.");

        // confirms that user 4's cart was the one cleared
        verify(shoppingCartService).clearCart(4);
    }
}