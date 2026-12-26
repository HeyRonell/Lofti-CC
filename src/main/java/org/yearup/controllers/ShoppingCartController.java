package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.ShoppingCart;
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
        ShoppingCart cart = new ShoppingCart();
        // get the currently logged in username
        String userName = principal.getName();
        // find database user by username
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // use the shoppingCartService to get all items in the cart and return the cart
        shoppingCartService.getByUserId(userId);
        return cart;
    }

    // add a POST method to add a product to the cart - the url should be
    // https://localhost:8080/cart/products/15  (15 is the productId to be added)
    // return the updated cart with status 201 Created
    @PostMapping("products/{productId}")
    public ResponseEntity<ShoppingCart> addToCart(Principal principal, @PathVariable int productId) {

        int userId = getUserId(principal);

        ShoppingCart cart = shoppingCartService.addProduct(getUserId(principal), productId);
        return ResponseEntity.status(HttpStatus.CREATED).body(cart);
    }

    // method that we can use in our PostMapping
    private int getUserId(Principal principal)
    {
        String userName = principal.getName(); // token holding the username
        User user = userService.getByUserName(userName); // find the full user in the DB
        return user.getId();
    }

    // add a PUT method to update an existing product in the cart - the url should be
    // https://localhost:8080/cart/products/15  (15 is the productId to be updated)
    // the BODY should be a ShoppingCartItem - quantity is the only value that will be updated; return the cart (200 OK)
    @PutMapping
    public ShoppingCart updateCart(Principal principal) {

    }


    // add a DELETE method to clear all products from the current users cart
    // https://localhost:8080/cart  - return the (now empty) cart so the front end can refresh it (200 OK)

    @DeleteMapping
    public ResponseEntity<ShoppingCart> deleteCart(Principal principal) {
        if (ShoppingCartService.getUserId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ShoppingCart service is null");
        }
    }
}
