package org.yearup.models;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class ShoppingCart
{
    // the key is the product ID, plus the size if there is one: "8" or "8-M"
    // that way, a Medium and a Large of the same hoodie are two separate items
    private Map<String, ShoppingCartItem> items = new LinkedHashMap<>(); // keeps them in the order they were added

    public Map<String, ShoppingCartItem> getItems()
    {
        return items;
    }

    public void setItems(Map<String, ShoppingCartItem> items)
    {
        this.items = items;
    }

    public boolean contains(int productId, String size)
    {
        return items.containsKey(makeKey(productId, size));
    }

    public void add(ShoppingCartItem item)
    {
        items.put(makeKey(item.getProductId(), item.getSize()), item);
    }

    public ShoppingCartItem get(int productId, String size)
    {
        return items.get(makeKey(productId, size));
    }

    private String makeKey(int productId, String size)
    {
        return size.isEmpty() ? "" + productId : productId + "-" + size;
    }

    public BigDecimal getTotal()
    {
        BigDecimal total = items.values()
                            .stream()
                            .map(ShoppingCartItem::getLineTotal)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total;
    }

}
