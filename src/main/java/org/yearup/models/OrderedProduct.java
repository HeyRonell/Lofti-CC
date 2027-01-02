package org.yearup.models;

import java.math.BigDecimal;
import java.math.RoundingMode;

// One product inside a past order. It is not a database table;
// OrderService builds it from an OrderLineItem and its Product.
public class OrderedProduct
{
    private Product product;
    private String size;
    private int quantity;
    private BigDecimal salesPrice; // the price when it was bought, not today's price

    public OrderedProduct(Product product, String size, int quantity, BigDecimal salesPrice)
    {
        this.product = product;
        this.size = size;
        this.quantity = quantity;
        this.salesPrice = salesPrice;
    }

    public Product getProduct()
    {
        return product;
    }

    public String getSize()
    {
        return size;
    }

    public int getQuantity()
    {
        return quantity;
    }

    public BigDecimal getSalesPrice()
    {
        return salesPrice;
    }

    public BigDecimal getLineTotal()
    {
        return salesPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }
}
