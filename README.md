# Lofti Co. Clothing Store API

Lofti Co. is an online clothing store that sells tops, bottoms and shoes. This repository is the backend: a REST API built with Java and Spring Boot that handles products, categories, user accounts, shopping carts, profiles and checkout.

The website that uses this API is in its own repository: [lofti-frontend](https://github.com/HeyRonell/lofti-frontend).

I built it as my solo capstone project for Year Up United's Software Career Pathway. The project began with starter code that had some features working, some broken and some missing. My job was to finish it, fix it and test it.

## What it does

**Shoppers can**
- Search for products by name, color or type of clothing
- Browse products and filter them by category, clothing type, price and color
- Register and log in
- Add items to a cart that is still there the next time they log in
- Change quantities, remove one item or clear the whole cart
- View and update their profile
- Check out on the website, which turns their cart into an order

**Admins can also**
- Add, edit and delete categories and products

## Screenshots

**Home page**

![Lofti Co. home page with header art, clothing type buttons and featured tops](docs/screenshots/home.png)

**Searching**

![Search suggestions with photos and prices for the word jacket](docs/screenshots/search.png)

**Shopping by type**

![Tops filtered to show only outerwear](docs/screenshots/category-filter.png)

**Shopping cart**

![Shopping cart with two items and the shipping address](docs/screenshots/cart.png)

**Order placed**

![Order confirmation page](docs/screenshots/order.png)

**Profile**

![User profile page](docs/screenshots/profile.png)

**Checkout tests passing in Insomnia**

![Insomnia checkout tests passing](docs/screenshots/insomnia-checkout.png)

## The website

The class provided a plain starter website. The new design is inspired by UNIQLO, with features that match what the API can do:

- Header art that changes for each category, with prices that come from the API
- A home page with featured items for each category, chosen by the `featured` value in the database, and a "Show more" button that opens the full category
- A search box that suggests products as you type
- Photo buttons for 13 types of clothing, like outerwear, jeans and boots
- Filters for color and price
- A cart with quantity and remove buttons
- Checkout with an order confirmation
- A greeting that uses the first name from the shopper's profile
- Small animations, which turn off for people who prefer less motion
- A layout that works on phones, tablets and computers

The changes to the website's HTML, CSS and JavaScript were written by Claude, an AI assistant. I directed the design, chose the photos and tested each change.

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
| DELETE | `/cart/products/{productId}` | Remove one product from your cart | Logged in |
| DELETE | `/cart` | Clear your cart | Logged in |
| GET | `/profile` | View your profile | Logged in |
| PUT | `/profile` | Update your profile | Logged in |
| POST | `/orders` | Check out | Logged in |

### Interactive API docs

`openapi.yaml` describes every endpoint, including what to send and what comes back. While the API is running, you can read it and try the endpoints in your browser at `http://localhost:8080/swagger-ui.html`.

To try an endpoint that needs a login, send `POST /login` first, copy the token, then paste it into the **Authorize** button at the top of the page.

## Built with

- Java 17
- Spring Boot 4 (Web, Data JPA, Security)
- MySQL
- JSON Web Tokens (JWT) for login
- JUnit 5, Mockito and H2 for testing
- Insomnia for testing the API
- OpenAPI and Swagger UI for the API docs
- Maven
- HTML, CSS, JavaScript, Bootstrap and Axios for the website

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
2. Run `database/create_database_clothingstore.sql` in MySQL Workbench. Running it again resets the store to its starting data.
3. Open `src/main/resources/application.properties` and enter your own MySQL username and password.
4. Run `ECommerceApplication` in IntelliJ, or use the command line:
   ```
   ./mvnw spring-boot:run
   ```
   On Windows, use `mvnw.cmd spring-boot:run`.

The API runs at `http://localhost:8080`.

To use the website, start the API first. Then clone [lofti-frontend](https://github.com/HeyRonell/lofti-frontend), open it in IntelliJ, right-click `index.html` and choose **Open In > Browser**.

You can log in with one of the sample accounts. The password for all of them is `password`.

| Username | Role |
|---|---|
| `george` | Shopper, with items already in the cart |
| `user` | Shopper |
| `admin` | Admin |

## Tests

The project has more than 60 automated tests covering the controllers, services and repositories. Run them with:

```
./mvnw test
```

I also tested the running API with an Insomnia collection that covers each phase of the project, including requests that should fail, such as checking out with an empty cart or using an admin feature as a shopper.

## Future versions

In order of priority:

1. **Input validation.** Return a clear message when a field is missing or too long, or when a cart quantity is zero or less.
2. **Order history.** Let shoppers see their past orders.
3. **Stock tracking.** Lower the stock at checkout and stop orders for items that are sold out.
4. **Search in the API.** The website loads every product and searches through them itself. A bigger store should search in the database.
5. **Clothing types in the database.** The website sorts products into types by their names. Saving the type with each product would be more reliable.
6. **Faster carts.** Load all the products in a cart with one database query instead of one query per item.
7. **Payments and shipping costs.**

## Credits

Product and header photos come from the class starter files, [Unsplash](https://unsplash.com) and [Pexels](https://www.pexels.com). See [image-sources.txt](src/main/resources/image-sources.txt) for details.

## Author

Ronell Bautista | [GitHub](https://github.com/HeyRonell)
