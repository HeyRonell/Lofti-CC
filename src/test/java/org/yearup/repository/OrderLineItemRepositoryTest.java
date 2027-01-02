package org.yearup.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.yearup.models.OrderLineItem;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Uses the same in-memory test database as OrderRepositoryTest
@DataJpaTest
class OrderLineItemRepositoryTest
{
    // This is the real repository, not a mock
    @Autowired
    private OrderLineItemRepository orderLineItemRepository;

    // Lets the tests talk to the database directly
    @PersistenceContext
    private EntityManager entityManager;

    // Helper: builds a line item for order 12 that hasn't been saved yet.
    // The discount is left alone on purpose, to check that it starts at zero.
    private OrderLineItem newLine(int productId, String price, int quantity)
    {
        OrderLineItem line = new OrderLineItem();
        line.setOrderId(12);
        line.setProductId(productId);
        line.setSalesPrice(new BigDecimal(price));
        line.setQuantity(quantity);
        line.setSize("M");
        return line;
    }

    // Sends the SQL now and makes JPA forget, so the next read really comes from the database
    private void sendToDatabase()
    {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    public void save_shouldGive_eachLineItsOwnId_evenInTheSameOrder()
    {
        // act - two products in the same order
        OrderLineItem jacket = orderLineItemRepository.save(newLine(8, "79.99", 2));
        OrderLineItem sandals = orderLineItemRepository.save(newLine(42, "34.99", 1));

        // assert
        assertTrue(jacket.getOrderLineItemId() > 0, "Because the database should create the ID.");
        assertNotEquals(jacket.getOrderLineItemId(), sandals.getOrderLineItemId(), "Because each line needs its own ID.");
        assertEquals(jacket.getOrderId(), sandals.getOrderId(), "Because both lines belong to order 12.");
    }

    @Test
    public void findById_shouldReturn_everythingThatWasSaved()
    {
        // arrange
        int lineId = orderLineItemRepository.save(newLine(8, "79.99", 2)).getOrderLineItemId();
        sendToDatabase();

        // act
        OrderLineItem actual = orderLineItemRepository.findById(lineId).orElse(null);

        // assert
        assertNotNull(actual, "Because the line item was just saved.");
        assertEquals(12, actual.getOrderId());
        assertEquals(8, actual.getProductId());
        assertEquals(new BigDecimal("79.99"), actual.getSalesPrice(), "Because the cents should not be lost.");
        assertEquals(2, actual.getQuantity());
        assertEquals("M", actual.getSize());

        // compareTo treats 0 and 0.00 as equal, but equals() does not
        assertEquals(0, BigDecimal.ZERO.compareTo(actual.getDiscount()), "Because the discount should start at zero.");
    }

    @Test
    public void findById_shouldReturn_empty_whenTheLineItemIsMissing()
    {
        // act + assert
        assertTrue(orderLineItemRepository.findById(9999).isEmpty(), "Because line item 9999 does not exist.");
    }

    @Test
    public void findByOrderId_shouldReturn_onlyThatOrdersLineItems()
    {
        // arrange - two line items for order 12 and one for order 13
        orderLineItemRepository.save(newLine(8, "79.99", 2));
        orderLineItemRepository.save(newLine(42, "34.99", 1));
        OrderLineItem otherOrder = newLine(10, "24.99", 1);
        otherOrder.setOrderId(13);
        orderLineItemRepository.save(otherOrder);
        sendToDatabase();

        // act + assert
        assertEquals(2, orderLineItemRepository.findByOrderId(12).size(), "Because the third line is in order 13.");
    }

    @Test
    public void lineItem_shouldUse_theSameTableAndColumnNamesAsTheRealDatabase()
    {
        // arrange
        int lineId = orderLineItemRepository.save(newLine(8, "79.99", 2)).getOrderLineItemId();
        sendToDatabase();

        // act - plain SQL with the names from the clothing store script.
        // This fails if @Table or @Column in OrderLineItem has a different name.
        Object[] row = (Object[]) entityManager.createNativeQuery(
                        "SELECT order_id, product_id, sales_price, quantity, discount, size " +
                        "FROM order_line_items WHERE order_line_item_id = :lineId")
                .setParameter("lineId", lineId)
                .getSingleResult();

        // assert
        assertEquals(12, ((Number) row[0]).intValue(), "Because order_id should hold the order's ID.");
        assertEquals(8, ((Number) row[1]).intValue(), "Because product_id should hold the product's ID.");
        assertEquals(new BigDecimal("79.99"), row[2], "Because sales_price should hold the price.");
        assertEquals("M", row[5], "Because size should hold the size.");
    }
}
