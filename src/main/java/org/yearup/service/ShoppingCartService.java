package org.yearup.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

@Service
public class ShoppingCartService
{
    // cart rows only hold product IDs, so ProductService looks up the products
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    // builds the cart from the user's saved rows
    public ShoppingCart getByUserId(int userId)
    {
        ShoppingCart cart = new ShoppingCart();

        for (CartItem row: shoppingCartRepository.findByUserId(userId)) {
            ShoppingCartItem item = new ShoppingCartItem();
            item.setProduct(productService.getById(row.getProductId()));
            item.setQuantity(row.getQuantity());
            item.setSize(row.getSize());
            cart.add(item);
        }
        return cart;
    }

    // adds the product, or one more if that product is already in the cart in the same size
    public ShoppingCart addProduct(int userId, int productId, String size) {

        CartItem row = shoppingCartRepository.findByUserIdAndProductIdAndSize(userId, productId, size);

        if (row == null) { // not in the cart yet, so start a new row
            row = new CartItem();
            row.setUserId(userId);
            row.setProductId(productId);
            row.setSize(size);
        } else {
            row.setQuantity(row.getQuantity() + 1);
        }
        shoppingCartRepository.save(row);
        return getByUserId(userId);
    }

    @Transactional
    public ShoppingCart removeProduct(int userId, int productId, String size) {
        CartItem row = shoppingCartRepository.findByUserIdAndProductIdAndSize(userId, productId, size);
        if (row != null) {
            shoppingCartRepository.delete(row);
        }

        return getByUserId(userId);
    }

    @Transactional
    public ShoppingCart updateQuantity(int userId, int productId, String size, int quantity) {
        CartItem row = shoppingCartRepository.findByUserIdAndProductIdAndSize(userId, productId, size);

        if (row != null) {
            row.setQuantity(quantity);
            shoppingCartRepository.save(row);
        }

        return getByUserId(userId);
    }

    @Transactional
    public ShoppingCart clearCart(int userId) {
        shoppingCartRepository.deleteByUserId(userId);
        return getByUserId(userId);
    }
}
