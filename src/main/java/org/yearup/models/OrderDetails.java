package org.yearup.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// One past order together with the products in it, for the order history.
// Like ShoppingCart, it is not a database table.
public class OrderDetails
{
    private Order order;
    private List<OrderedProduct> products = new ArrayList<>();

    public OrderDetails(Order order)
    {
        this.order = order;
    }

    public void add(OrderedProduct product)
    {
        products.add(product);
    }

    public Order getOrder()
    {
        return order;
    }

    public List<OrderedProduct> getProducts()
    {
        return products;
    }

    // adds up every product in the order
    public BigDecimal getTotal()
    {
        BigDecimal total = BigDecimal.ZERO;

        for (OrderedProduct product : products)
        {
            total = total.add(product.getLineTotal());
        }

        return total;
    }
}
