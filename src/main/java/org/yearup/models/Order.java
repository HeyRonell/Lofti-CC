package org.yearup.models;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity // objects in this class are rows in our tables
@Table(name = "orders") // assigning the name of the table
public class Order {
    @Id // this field is our primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // database creates this
    @Column(name = "order_Id") // this tells us it goes with the designated column. In this case, its order_id
    private int orderId;

    @Column(name = "user_Id")
    private int userId;

    private LocalDateTime date;
    private String address;
    private String city;
    private String state;
    private String zip;

    @Column(name = "shipping_amount")
    private BigDecimal shippingAmount = BigDecimal.ZERO;

}
