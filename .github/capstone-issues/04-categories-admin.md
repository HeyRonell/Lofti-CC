---
title: "Phase 1: Admin manages categories"
labels: enhancement, required
---

**As an admin, I want to add, edit and delete categories so that I can keep the store organized.**

### Tasks
- [ ] Implement `create()`, `update()` and `delete()` in `CategoryService`
- [ ] `POST /categories` returns 201
- [ ] `PUT /categories/{id}` returns 200
- [ ] `DELETE /categories/{id}` returns 204
- [ ] Restrict all three to the ADMIN role

### Done when
- Insomnia tests 1.5 to 1.16 pass
- No token gets 401, and a regular user gets 403
