package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Order;
import org.yearup.models.OrderDetails;
import org.yearup.models.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("orders")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class OrderController {
    private OrderService orderService;
    private UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<Order> checkout(Principal principal) {
        Order order = orderService.checkout(getUserId(principal));
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    // the token says who is asking, so users can only see their own orders
    @GetMapping
    public List<OrderDetails> getOrders(Principal principal) {
        return orderService.getOrderHistory(getUserId(principal));
    }

    // finds the logged-in user's ID
    private int getUserId(Principal principal)
    {
        String userName = principal.getName(); // the token tells us who is logged in
        User user = userService.getByUserName(userName); // look up the rest of their account
        return user.getId();
    }
}
