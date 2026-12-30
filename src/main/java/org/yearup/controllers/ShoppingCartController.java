package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.CartItem;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

// convert this class to a REST controller
// only logged in users should have access to these actions
@RestController
@RequestMapping("cart")
@CrossOrigin // lets the website call this api from a different port
@PreAuthorize("isAuthenticated()") // checks for logged-in user
public class ShoppingCartController
{
    // a shopping cart controller depends on the service layer
    private ShoppingCartService shoppingCartService;
    private UserService userService;

    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService) {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }

    // each method in this controller requires a Principal object as a parameter
    @GetMapping
    public ShoppingCart getCart(Principal principal)
    {
        // use the shoppingCartService to get all items in the cart and return the cart
        return shoppingCartService.getByUserId(getUserId(principal));
    }

    @PostMapping("products/{productId}")
    public ResponseEntity<ShoppingCart> addToCart(Principal principal, @PathVariable int productId) {

        int userId = getUserId(principal);

        ShoppingCart cart = shoppingCartService.addProduct(getUserId(principal), productId);
        return ResponseEntity.status(HttpStatus.CREATED).body(cart);
    }

    @PutMapping("products/{productId}")
    public ShoppingCart updateCart(Principal principal, @PathVariable int productId, @RequestBody ShoppingCartItem item) {
        return shoppingCartService.updateQuantity(getUserId(principal), productId, item.getQuantity());
    }

    @DeleteMapping("/products/{productId}")
    public ShoppingCart removeFromCart(Principal principal, @PathVariable int productId) {
        return  shoppingCartService.removeProduct(getUserId(principal), productId);
    }

    @DeleteMapping
    public ShoppingCart clearCart(Principal principal) {
        return shoppingCartService.clearCart(getUserId(principal));
    }

    // Additional methods
    private int getUserId(Principal principal)
    {
        String userName = principal.getName(); // token holding the username
        User user = userService.getByUserName(userName); // find the full user in the DB
        return user.getId();
    }

}
