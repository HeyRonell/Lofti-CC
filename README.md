# Lofti Co. Clothing Store API

Lofti Co. is an online clothing store that sells tops, bottoms and shoes. This repository is the backend: a REST API built with Java and Spring Boot that handles products, categories, user accounts, shopping carts, profiles and checkout.

I built it as my solo capstone project for Year Up United's Software Career Pathway. The project began with starter code that had some features working, some broken and some missing. My job was to finish it, fix it and test it.

## What it does

**Shoppers can**
- Browse products and filter them by category, price and color
- Register and log in
- Add items to a cart that is still there the next time they log in
- Change quantities or clear the cart
- View and update their profile
- Check out, which turns their cart into an order

**Admins can also**
- Add, edit and delete categories and products

## Screenshots

**Home page**

![Lofti Co. home page showing products](docs/screenshots/home.png)

**Filtering by category**

![Products filtered by category](docs/screenshots/category-filter.png)

**Shopping cart**

![Shopping cart with several items](docs/screenshots/cart.png)

**Profile**

![User profile page](docs/screenshots/profile.png)

**Checkout tests passing in Insomnia**

![Insomnia checkout tests passing](docs/screenshots/insomnia-checkout.png)

## Interesting piece of code: checkout

Checkout had no starter code, so I planned and built it from scratch. It lives in `OrderService` and uses the cart, the profile and the orders together.

```java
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
```

Why I find it interesting:

- **It's all or nothing.** `@Transactional` means that if any step fails, every step is undone. A customer can't end up with half an order or lose their cart.
- **The order of the steps matters.** The order is saved first because each line item needs the ID that the database creates for it.
- **Old orders stay accurate.** The price and address are copied into the order. If a product's price or a customer's address changes later, past orders don't.

## Bugs I fixed

| Bug | Cause | Fix |
|---|---|---|
| Product search left out most of the products | An extra filter kept only featured products | Removed the filter |
| Editing a product didn't save its new stock | `update()` never copied the stock value | Added the missing line |

Both fixes have unit tests so the bugs can't quietly come back.

## Endpoints

| Method | URL | What it does | Who can use it |
|---|---|---|---|
| POST | `/register` | Create an account | Anyone |
| POST | `/login` | Log in and get a token | Anyone |
| GET | `/products` | Search products (`cat`, `minPrice`, `maxPrice`, `subCategory`) | Anyone |
| GET | `/products/{id}` | View one product | Anyone |
| POST, PUT, DELETE | `/products`, `/products/{id}` | Manage products | Admin |
| GET | `/categories` | List categories | Anyone |
| GET | `/categories/{id}` | View one category | Anyone |
| GET | `/categories/{id}/products` | List a category's products | Anyone |
| POST, PUT, DELETE | `/categories`, `/categories/{id}` | Manage categories | Admin |
| GET | `/cart` | View your cart | Logged in |
| POST | `/cart/products/{productId}` | Add a product to your cart | Logged in |
| PUT | `/cart/products/{productId}` | Change a product's quantity | Logged in |
| DELETE | `/cart` | Clear your cart | Logged in |
| GET | `/profile` | View your profile | Logged in |
| PUT | `/profile` | Update your profile | Logged in |
| POST | `/orders` | Check out | Logged in |

## Built with

- Java 17
- Spring Boot 4 (Web, Data JPA, Security)
- MySQL
- JSON Web Tokens (JWT) for login
- JUnit 5, Mockito and H2 for testing
- Insomnia for testing the API
- Maven

## How it's organized

| Layer | Job |
|---|---|
| Controllers | Handle requests, permissions and status codes |
| Services | Hold the business logic |
| Repositories | Read and write the database |
| Models | Represent the data |

## Run it yourself

You'll need Java 17 or newer and MySQL.

1. Clone this repository.
2. Run `database/create_database_clothingstore.sql` in MySQL Workbench.
3. Set an environment variable named `DB_PASSWORD` to your MySQL password. If your username isn't `root`, set `DB_USERNAME` too.
4. Run `ECommerceApplication` in IntelliJ, or use the command line:
   ```
   ./mvnw spring-boot:run
   ```
   On Windows, use `mvnw.cmd spring-boot:run`.

The API runs at `http://localhost:8080`.

## Tests

The project has more than 60 automated tests covering the controllers, services and repositories. Run them with:

```
./mvnw test
```

I also tested the running API with an Insomnia collection that covers each phase of the project, including requests that should fail, such as checking out with an empty cart or using an admin feature as a shopper.

## Future versions

In order of priority:

1. **Checkout on the website.** The API supports it, but the site needs a checkout button and a confirmation page.
2. **Input validation.** Return a clear message when a field is missing or too long.
3. **Order history.** Let shoppers see their past orders.
4. **Stock tracking.** Lower the stock at checkout and stop orders for items that are sold out.
5. **Faster carts.** Load all the products in a cart with one database query instead of one query per item.
6. **Payments and shipping costs.**

## Author

Ronell Bautista | [GitHub](https://github.com/HeyRonell)
