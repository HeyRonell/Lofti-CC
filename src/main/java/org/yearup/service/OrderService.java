package org.yearup.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.yearup.models.*;
import org.yearup.repository.*;

import java.time.LocalDateTime;

@Service
public class OrderService
{
    // Fields
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;

//    Constructor injection for spring to provide this information
    public OrderService(OrderRepository orderRepository,
                        OrderLineItemRepository orderLineItemRepository,
                        ShoppingCartService shoppingCartService,
                        ProfileService profileService) {

        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;

    }


    // if any step fails, everything is undone, so there is never half an order
    @Transactional
    public Order checkout(int userId)
    {
        ShoppingCart cart = shoppingCartService.getByUserId(userId);

        // nothing to buy: the controller turns this null into a 400
        if (cart.getItems().isEmpty())
        {
            return null;
        }

        Profile profile = profileService.getByUserId(userId);

        Order order = new Order();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());


        // save first, because the line items need the new order's ID
        Order saved = orderRepository.save(order);

        for (ShoppingCartItem item : cart.getItems().values())
        {
            OrderLineItem newItem = new OrderLineItem();
            newItem.setProductId(item.getProductId());
            newItem.setSalesPrice(item.getProduct().getPrice());
            newItem.setQuantity(item.getQuantity());
            newItem.setOrderId(saved.getOrderId());

            orderLineItemRepository.save(newItem);
        }

        shoppingCartService.clearCart(userId);
        return saved;
    }
}