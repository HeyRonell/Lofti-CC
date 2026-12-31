package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Order;
import org.yearup.models.OrderDetails;
import org.yearup.models.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OrderControllerTest
{
    // Fake services, so no database is needed
    private final OrderService orderService = mock(OrderService.class);
    private final UserService userService = mock(UserService.class);

    // The controller is real, because it is the thing being tested
    private final OrderController controller = new OrderController(orderService, userService);

    // Two logged-in users
    private final Principal ron = () -> "ron";
    private final Principal george = () -> "george";

    // Runs before every test: ron is user 4 and george is user 3
    @BeforeEach
    public void setUpUsers()
    {
        when(userService.getByUserName("ron")).thenReturn(new User(4, "ron", "", "ROLE_USER"));
        when(userService.getByUserName("george")).thenReturn(new User(3, "george", "", "ROLE_USER"));

        // only needed if you later switch getUserId() to getIdByUsername()
        when(userService.getIdByUsername("ron")).thenReturn(4);
        when(userService.getIdByUsername("george")).thenReturn(3);
    }

    @Test
    public void checkout_shouldReturn_201_andTheNewOrder()
    {
        // arrange
        Order order = new Order();
        when(orderService.checkout(4)).thenReturn(order);

        // act
        ResponseEntity<Order> response = controller.checkout(ron);

        // assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode(), "Because checkout creates a new order.");
        assertSame(order, response.getBody(), "Because the user should get their order back.");
    }

    @Test
    public void checkout_shouldThrow_400_whenTheCartIsEmpty()
    {
        // arrange - the service returns null when there is nothing to buy
        when(orderService.checkout(4)).thenReturn(null);

        // act
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.checkout(ron));

        // assert
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode(), "Because the cart is empty.");
    }

    @Test
    public void checkout_shouldUse_eachUsersOwnCart()
    {
        // arrange - two users with two different orders
        Order ronsOrder = new Order();
        Order georgesOrder = new Order();
        when(orderService.checkout(4)).thenReturn(ronsOrder);
        when(orderService.checkout(3)).thenReturn(georgesOrder);

        // act + assert
        assertSame(ronsOrder, controller.checkout(ron).getBody(), "Because ron should check out his own cart.");
        assertSame(georgesOrder, controller.checkout(george).getBody(), "Because george should check out his own cart.");
    }

    @Test
    public void getOrders_shouldReturn_eachUsersOwnOrders()
    {
        // arrange - two users with two different histories
        List<OrderDetails> ronsOrders = List.of(new OrderDetails(new Order()));
        List<OrderDetails> georgesOrders = List.of();
        when(orderService.getOrderHistory(4)).thenReturn(ronsOrders);
        when(orderService.getOrderHistory(3)).thenReturn(georgesOrders);

        // act + assert
        assertSame(ronsOrders, controller.getOrders(ron), "Because ron should see his own orders.");
        assertSame(georgesOrders, controller.getOrders(george), "Because george should see his own orders.");
    }
}
