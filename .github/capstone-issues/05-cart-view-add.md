---
title: "Phase 3 (optional): View cart and add items"
labels: enhancement
---

**As a logged-in shopper, I want to add products to a cart that is saved so that my items are still there next time I log in.**

### Tasks
- [ ] Turn `ShoppingCartController` into a REST controller for logged-in users only
- [ ] Build the cart in `ShoppingCartService.getByUserId()` from the cart rows and products
- [ ] `GET /cart`
- [ ] `POST /cart/products/{id}` returns 201 (new item starts at 1, repeat adds 1)

### Done when
- Insomnia tests 3.1, 3.2 and 3.4 to 3.8 pass (3.4 needs the clear-cart story first)
- Items are still in the cart after logging out and back in
