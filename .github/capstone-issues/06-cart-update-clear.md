---
title: "Phase 3 (optional): Change quantity and clear cart"
labels: enhancement
---

**As a logged-in shopper, I want to change quantities and clear my cart so that I only buy what I want.**

### Tasks
- [ ] `DELETE /cart` returns 200 with the empty cart
- [ ] Annotate the service's `clearCart` method with `@Transactional`
- [ ] Bonus: `PUT /cart/products/{id}` updates the quantity, only if the item is already in the cart

### Done when
- Insomnia tests 3.3 and 3.9 to 3.12 pass
- The Clear button works on the website
