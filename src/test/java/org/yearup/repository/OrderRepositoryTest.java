package org.yearup.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.yearup.models.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Starts a small in-memory database (H2) just for these tests, so your MySQL data is never touched.
// Each test is undone when it finishes, so the tests can't affect each other.
@DataJpaTest
class OrderRepositoryTest
{
    // This is the real repository, not a mock, because the database work is what's being tested
    @Autowired
    private OrderRepository orderRepository;

    // Lets the tests talk to the database directly
    @PersistenceContext
    private EntityManager entityManager;

    // Helper: builds an order that hasn't been saved yet
    private Order newOrder()
    {
        Order order = new Order();
        order.setUserId(1);
        order.setDate(LocalDateTime.of(2026, 12, 29, 10, 30));
        order.setAddress("123 Main St");
        order.setCity("Richmond");
        order.setState("CA");
        order.setZip("94801");
        order.setShippingAmount(new BigDecimal("5.99"));
        return order;
    }

    // JPA remembers objects it has already seen. flush() sends the SQL now, and clear() makes JPA
    // forget, so the next read really comes from the database.
    private void sendToDatabase()
    {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    public void save_shouldGive_eachOrderItsOwnId()
    {
        // act
        Order first = orderRepository.save(newOrder());
        Order second = orderRepository.save(newOrder());

        // assert - checkout needs this ID to link the line items
        assertTrue(first.getOrderId() > 0, "Because the database should create the ID.");
        assertNotEquals(first.getOrderId(), second.getOrderId(), "Because every order needs its own ID.");
    }

    @Test
    public void findById_shouldReturn_everythingThatWasSaved()
    {
        // arrange
        int orderId = orderRepository.save(newOrder()).getOrderId();
        sendToDatabase();

        // act
        Order actual = orderRepository.findById(orderId).orElse(null);

        // assert
        assertNotNull(actual, "Because the order was just saved.");
        assertEquals(1, actual.getUserId());
        assertEquals(LocalDateTime.of(2026, 12, 29, 10, 30), actual.getDate());
        assertEquals("123 Main St", actual.getAddress());
        assertEquals("Richmond", actual.getCity());
        assertEquals("CA", actual.getState());
        assertEquals("94801", actual.getZip());
        assertEquals(new BigDecimal("5.99"), actual.getShippingAmount());
    }

    @Test
    public void findById_shouldReturn_empty_whenTheOrderIsMissing()
    {
        // act + assert
        assertTrue(orderRepository.findById(9999).isEmpty(), "Because order 9999 does not exist.");
    }

    @Test
    public void findByUserId_shouldReturn_onlyThatUsersOrders_newestFirst()
    {
        // arrange - two orders for user 1 and one for user 2
        int first = orderRepository.save(newOrder()).getOrderId();
        int second = orderRepository.save(newOrder()).getOrderId();
        Order someoneElses = newOrder();
        someoneElses.setUserId(2);
        orderRepository.save(someoneElses);
        sendToDatabase();

        // act
        List<Order> actual = orderRepository.findByUserIdOrderByOrderIdDesc(1);

        // assert
        assertEquals(2, actual.size(), "Because the third order belongs to user 2.");
        assertEquals(second, actual.get(0).getOrderId(), "Because the newest order comes first.");
        assertEquals(first, actual.get(1).getOrderId());
    }

    @Test
    public void order_shouldUse_theSameTableAndColumnNamesAsTheRealDatabase()
    {
        // arrange
        int orderId = orderRepository.save(newOrder()).getOrderId();
        sendToDatabase();

        // act - plain SQL with the names from the clothing store script.
        // This fails if @Table or @Column in Order has a different name.
        Object[] row = (Object[]) entityManager.createNativeQuery(
                        "SELECT user_id, date, address, city, state, zip, shipping_amount " +
                        "FROM orders WHERE order_id = :orderId")
                .setParameter("orderId", orderId)
                .getSingleResult();

        // assert
        assertEquals(1, ((Number) row[0]).intValue(), "Because user_id should hold the user's ID.");
        assertEquals("123 Main St", row[2], "Because address should hold the street address.");
    }
}
