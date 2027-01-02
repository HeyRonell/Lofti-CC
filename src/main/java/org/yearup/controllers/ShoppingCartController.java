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

// Only logged-in users can use the cart, and each user only sees their own
@RestController
@RequestMapping("cart")
@CrossOrigin // lets the website call this API from a different port
@PreAuthorize("isAuthenticated()") // the user must be logged in
public class ShoppingCartController
{
    // the services do the work; this class handles the requests
    private ShoppingCartService shoppingCartService;
    private UserService userService;

    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService) {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }

    // Principal is the logged-in user. Spring fills it in from the token.
    @GetMapping
    public ShoppingCart getCart(Principal principal)
    {
        return shoppingCartService.getByUserId(getUserId(principal));
    }

    // size is optional, like /cart/products/8?size=M, so products without sizes still work
    @PostMapping("products/{productId}")
    public ResponseEntity<ShoppingCart> addToCart(Principal principal, @PathVariable int productId,
                                                  @RequestParam(defaultValue = "") String size) {

        int userId = getUserId(principal);

        ShoppingCart cart = shoppingCartService.addProduct(getUserId(principal), productId, size);
        return ResponseEntity.status(HttpStatus.CREATED).body(cart);
    }

    @PutMapping("products/{productId}")
    public ShoppingCart updateCart(Principal principal, @PathVariable int productId,
                                   @RequestParam(defaultValue = "") String size, @RequestBody ShoppingCartItem item) {
        return shoppingCartService.updateQuantity(getUserId(principal), productId, size, item.getQuantity());
    }

    @DeleteMapping("/products/{productId}")
    public ShoppingCart removeFromCart(Principal principal, @PathVariable int productId,
                                       @RequestParam(defaultValue = "") String size) {
        return  shoppingCartService.removeProduct(getUserId(principal), productId, size);
    }

    @DeleteMapping
    public ShoppingCart clearCart(Principal principal) {
        return shoppingCartService.clearCart(getUserId(principal));
    }

    // finds the logged-in user's ID
    private int getUserId(Principal principal)
    {
        String userName = principal.getName(); // the token tells us who is logged in
        User user = userService.getByUserName(userName); // look up the rest of their account
        return user.getId();
    }

}
