---
title: "Phase 1: Browse categories"
labels: enhancement, required
---

**As a shopper, I want to browse categories and their products so that I can find the clothes I want.**

### Tasks
- [ ] Add the controller annotations and constructor to `CategoriesController`
- [ ] Implement `getAllCategories()` and `getById()` in `CategoryService`
- [ ] `GET /categories`
- [ ] `GET /categories/{id}`
- [ ] `GET /categories/{id}/products`

### Done when
- Insomnia tests 1.1 to 1.4 pass (including 404 for a category that doesn't exist)
- The category filter loads on the website
