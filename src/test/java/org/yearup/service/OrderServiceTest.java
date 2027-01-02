package org.yearup.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.yearup.models.Order;
import org.yearup.models.OrderDetails;
import org.yearup.models.OrderLineItem;
import org.yearup.models.Product;
import org.yearup.models.Profile;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderServiceTest
{
    // The five things the service depends on are fake, so no database is needed
    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final OrderLineItemRepository orderLineItemRepository = mock(OrderLineItemRepository.class);
    private final ShoppingCartService shoppingCartService = mock(ShoppingCartService.class);
    private final ProfileService profileService = mock(ProfileService.class);
    private final ProductService productService = mock(ProductService.class);

    // The service is real, because it is the thing being tested
    private final OrderService orderService = new OrderService(orderRepository, orderLineItemRepository,
            shoppingCartService, profileService, productService);

    // Runs before every test: user 4 has an address and two products in the cart
    @BeforeEach
    public void setUpCheckout()
    {
        ShoppingCart cart = new ShoppingCart();
        cart.add(cartItem(8, "79.99", 2));
        cart.add(cartItem(42, "34.99", 1));
        when(shoppingCartService.getByUserId(4)).thenReturn(cart);

        when(profileService.getByUserId(4)).thenReturn(new Profile(4, "Test", "User", "555-123-4567",
                "test@email.com", "123 Main St", "Richmond", "CA", "94801"));

        // act like the database: give the new order an ID when it is saved
        when(orderRepository.save(any(Order.class))).thenAnswer(call -> {
            Order order = call.getArgument(0);
            order.setOrderId(12);
            return order;
        });
    }

    // Helper: builds one cart item, to keep the tests short
    private ShoppingCartItem cartItem(int productId, String price, int quantity)
    {
        ShoppingCartItem item = new ShoppingCartItem();
        item.setProduct(new Product(productId, "Product " + productId, new BigDecimal(price), 1, "", "", 10, false, ""));
        item.setQuantity(quantity);
        item.setSize("M");
        return item;
    }

    // ---------- the order ----------

    @Test
    public void checkout_shouldCreate_anOrderWithTheUserAndTheirAddress()
    {
        // act
        Order order = orderService.checkout(4);

        // assert - every value is different, so copying the wrong field is noticed
        assertEquals(12, order.getOrderId(), "Because the database gave the order this ID.");
        assertEquals(4, order.getUserId(), "Because user 4 checked out.");
        assertEquals("123 Main St", order.getAddress());
        assertEquals("Richmond", order.getCity());
        assertEquals("CA", order.getState());
        assertEquals("94801", order.getZip());
        assertEquals(BigDecimal.ZERO, order.getShippingAmount(), "Because shipping is free for now.");
    }

    @Test
    public void checkout_shouldDateTheOrder_withTheCurrentTime()
    {
        // arrange - the exact time can't be predicted, so note the time before and after
        LocalDateTime before = LocalDateTime.now();

        // act
        Order order = orderService.checkout(4);

        // assert
        LocalDateTime after = LocalDateTime.now();
        assertFalse(order.getDate().isBefore(before), "Because the order was made after the test started.");
        assertFalse(order.getDate().isAfter(after), "Because the order can't be from the future.");
    }

    // ---------- the line items ----------

    @Test
    public void checkout_shouldSave_oneLineItemForEachProduct()
    {
        // act
        orderService.checkout(4);

        // assert - the captor collects every line item that was passed to save()
        ArgumentCaptor<OrderLineItem> captor = ArgumentCaptor.forClass(OrderLineItem.class);
        verify(orderLineItemRepository, times(2)).save(captor.capture());
        List<OrderLineItem> lines = captor.getAllValues();

        // the cart is a Map, so find each line by its product instead of relying on the order
        OrderLineItem jacket = lines.stream().filter(line -> line.getProductId() == 8).findFirst().orElseThrow();
        assertEquals(12, jacket.getOrderId(), "Because it should be linked to the new order.");
        assertEquals(new BigDecimal("79.99"), jacket.getSalesPrice(), "Because this is the price of one, not two.");
        assertEquals(2, jacket.getQuantity());
        assertEquals("M", jacket.getSize(), "Because the order should remember the size.");

        OrderLineItem sandals = lines.stream().filter(line -> line.getProductId() == 42).findFirst().orElseThrow();
        assertEquals(12, sandals.getOrderId(), "Because it should be linked to the new order.");
        assertEquals(new BigDecimal("34.99"), sandals.getSalesPrice());
        assertEquals(1, sandals.getQuantity());
    }

    // ---------- the steps ----------

    @Test
    public void checkout_shouldSaveTheOrder_thenTheLineItems_thenClearTheCart()
    {
        // act
        orderService.checkout(4);

        // assert - InOrder fails if these happen in a different order
        InOrder steps = inOrder(orderRepository, orderLineItemRepository, shoppingCartService);
        steps.verify(orderRepository).save(any(Order.class));
        steps.verify(orderLineItemRepository, times(2)).save(any(OrderLineItem.class));
        steps.verify(shoppingCartService).clearCart(4);
    }

    // ---------- when something is wrong ----------

    @Test
    public void checkout_shouldReturn_null_andSaveNothing_whenTheCartIsEmpty()
    {
        // arrange
        when(shoppingCartService.getByUserId(4)).thenReturn(new ShoppingCart());

        // act
        Order order = orderService.checkout(4);

        // assert - the controller turns this null into a 400
        assertNull(order, "Because there is nothing to buy.");
        verify(orderRepository, never()).save(any());
        verify(orderLineItemRepository, never()).save(any());
    }

    @Test
    public void checkout_shouldNotClearTheCart_whenALineItemFailsToSave()
    {
        // arrange - pretend the database rejects the line items
        when(orderLineItemRepository.save(any())).thenThrow(new IllegalStateException("Database problem"));

        // act + assert - the error has to get out of the method, because that is what
        // tells @Transactional to undo the order
        assertThrows(IllegalStateException.class, () -> orderService.checkout(4));
        verify(shoppingCartService, never()).clearCart(anyInt());
    }

    // ---------- order history ----------

    @Test
    public void getOrderHistory_shouldReturn_eachOrderWithItsProductsAndTotal()
    {
        // arrange - one order with two jackets. They cost 79.99 then, but 99.99 now.
        Order order = new Order();
        order.setOrderId(12);
        OrderLineItem line = new OrderLineItem();
        line.setOrderId(12);
        line.setProductId(8);
        line.setQuantity(2);
        line.setSize("M");
        line.setSalesPrice(new BigDecimal("79.99"));
        Product jacket = new Product(8, "Jacket", new BigDecimal("99.99"), 1, "", "", 10, false, "");

        when(orderRepository.findByUserIdOrderByOrderIdDesc(4)).thenReturn(List.of(order));
        when(orderLineItemRepository.findByOrderId(12)).thenReturn(List.of(line));
        when(productService.getById(8)).thenReturn(jacket);

        // act
        List<OrderDetails> history = orderService.getOrderHistory(4);

        // assert
        assertEquals(1, history.size());
        assertEquals(12, history.get(0).getOrder().getOrderId());
        assertEquals("Jacket", history.get(0).getProducts().get(0).getProduct().getName());
        assertEquals(2, history.get(0).getProducts().get(0).getQuantity());
        assertEquals("M", history.get(0).getProducts().get(0).getSize());
        assertEquals(new BigDecimal("159.98"), history.get(0).getTotal(), "Because it should use the price they paid.");
    }

    @Test
    public void getOrderHistory_shouldReturn_anEmptyList_whenThereAreNoOrders()
    {
        // arrange
        when(orderRepository.findByUserIdOrderByOrderIdDesc(4)).thenReturn(List.of());

        // act + assert
        assertTrue(orderService.getOrderHistory(4).isEmpty(), "Because user 4 hasn't ordered anything.");
    }
}
