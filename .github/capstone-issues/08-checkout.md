---
title: "Phase 5 (optional): Check out"
labels: enhancement
---

**As a logged-in shopper, I want to check out so that my cart becomes an order.**

### Tasks
- [ ] Diagram the order flow (cart, order, line items, clear cart)
- [ ] Create the order and line item models and repositories
- [ ] Create the order service and controller
- [ ] `POST /orders` returns 201 and clears the cart
- [ ] Return 400 when the cart is empty

### Done when
- Insomnia tests 5.1 to 5.7 pass
- `orders` and `order_line_items` have the correct rows in MySQL
