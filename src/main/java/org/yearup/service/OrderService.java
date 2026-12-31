package org.yearup.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.yearup.models.*;
import org.yearup.repository.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService
{
    // what checkout and order history need to do their work
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;
    private final ProductService productService;

    // Spring passes these in when the app starts
    public OrderService(OrderRepository orderRepository,
                        OrderLineItemRepository orderLineItemRepository,
                        ShoppingCartService shoppingCartService,
                        ProfileService profileService,
                        ProductService productService) {

        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
        this.productService = productService;

    }

    // favorite line of code

    // @Transactional makes it all or nothing: if any step fails, everything is undone,
    // so a customer never ends up with half an order, or an empty cart and no order
    @Transactional
    public Order checkout(int userId)
    {
        // userId comes from the login token, so people can only check out their own cart
        ShoppingCart cart = shoppingCartService.getByUserId(userId);

        // nothing to buy, so stop here; the controller turns this null into a 400 error
        if (cart.getItems().isEmpty())
        {
            return null;
        }

        // get the profile, because that is where the shipping address is
        Profile profile = profileService.getByUserId(userId);

        // creating the order: who bought it, when, and where it is going
        // the address is copied in, so old orders stay right even if the customer moves
        Order order = new Order();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());

        // save the order before its items: the database creates the order ID here,
        // and every item in the loop needs the ID
        Order saved = orderRepository.save(order);

        // go through the cart, and turn each product into a line item
        for (ShoppingCartItem item : cart.getItems().values())
        {
            OrderLineItem newItem = new OrderLineItem();
            newItem.setProductId(item.getProductId());

            // the price is copied too, so old orders show what the customer really paid
            newItem.setSalesPrice(item.getProduct().getPrice());
            newItem.setQuantity(item.getQuantity());

            // this ID connects the item to its order
            newItem.setOrderId(saved.getOrderId());

            orderLineItemRepository.save(newItem);
        }

        // empty the cart, but only now that everything is saved
        shoppingCartService.clearCart(userId);

        // the controller sends the finished order back to the website
        return saved;
    }

    // every past order for one user, newest first
    public List<OrderDetails> getOrderHistory(int userId)
    {
        List<OrderDetails> history = new ArrayList<>();

        for (Order order : orderRepository.findByUserIdOrderByOrderIdDesc(userId))
        {
            OrderDetails details = new OrderDetails(order);

            // look up each product, so the website has its name and photo
            for (OrderLineItem line : orderLineItemRepository.findByOrderId(order.getOrderId()))
            {
                Product product = productService.getById(line.getProductId());
                details.add(new OrderedProduct(product, line.getQuantity(), line.getSalesPrice()));
            }

            history.add(details);
        }

        return history;
    }
}