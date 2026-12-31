# Lofti Co. Clothing Store API

Lofti Co. is an online clothing store that sells tops, bottoms and shoes. This repository is the backend: a REST API built with Java and Spring Boot that handles products, categories, user accounts, shopping carts, profiles and checkout.

The website that uses this API is in its own repository: [lofti-frontend](https://github.com/HeyRonell/lofti-frontend).

I built it as my solo capstone project for Year Up United's Software Career Pathway. The project began with starter code that had some features working, some broken and some missing. My job was to finish it, fix it and test it.

## What it does

**Shoppers can**
- Search for products by name, color or type of clothing
- Browse products and filter them by category, clothing type, price and color
- Create an account and log in
- Add items to a cart that is still there the next time they log in
- Change quantities, remove one item or clear the whole cart
- View and update their profile
- Check out on the website, which turns their cart into an order
- See their past orders, with the prices they paid

**Admins can also**
- Add, edit and delete categories and products

The admin features work in the API and are tested in Insomnia. The website doesn't have admin pages yet.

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

**Profile and order history**

![User profile page with the order history under it](docs/screenshots/profile.png)

**All 142 Insomnia tests passing**

![Insomnia runner showing 142 out of 142 tests passed](docs/screenshots/insomnia-tests.png)

## The website

The class provided a plain starter website. The new design is inspired by UNIQLO, with features that match what the API can do:

- Header art that changes for each category, with prices that come from the API
- A home page with featured items for each category, chosen by the `featured` value in the database, and a "Show more" button that opens the full category
- A search box that suggests products as you type
- Photo buttons for 13 types of clothing, like outerwear, jeans and boots
- Filters for color and price
- A cart with quantity and remove buttons
- A sign-up form that checks that both passwords match
- Checkout with an order confirmation
- Order history under the profile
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
| GET | `/orders` | View your past orders | Logged in |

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

### Project structure

The main folders and files:

```text
Lofti-CC/
├── database/                              # SQL scripts that create and fill the store
│   └── create_database_clothingstore.sql  # the script Lofti Co. uses
├── docs/screenshots/                      # pictures used in this README
├── src/
│   ├── main/
│   │   ├── java/org/yearup/
│   │   │   ├── controllers/               # handle requests, permissions and status codes
│   │   │   ├── service/                   # business logic, including checkout
│   │   │   ├── repository/                # read and write the database
│   │   │   ├── models/                    # products, categories, carts, profiles and orders
│   │   │   ├── security/                  # logins, tokens and roles
│   │   │   └── ECommerceApplication.java  # starts the API
│   │   └── resources/
│   │       ├── static/openapi.yaml        # the API docs shown in Swagger
│   │       ├── application.properties     # database and login settings
│   │       └── image-sources.txt          # photo credits
│   └── test/                              # automated tests and their sample data
├── openapi.yaml                           # a copy of the API docs
├── pom.xml                                # the libraries the project uses
└── README.md
```

The website is in its own repository: [lofti-frontend](https://github.com/HeyRonell/lofti-frontend).

### Class diagrams

These show the backend classes I created or updated, and the starter classes they work with.

- **Green (new):** classes I created
- **Yellow (updated):** starter classes I finished or fixed
- **Gray (starter):** classes that came with the project and didn't change

**How the classes work together**

An arrow means "uses". Requests move from left to right: controller, then service, then repository.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    class CategoriesController:::updated {
        <<updated>>
        +getAllCategories() List~Category~
        +getById() Category
        +getProductsById() List~Product~
        +addCategory() Category
        +updateCategory() Category
        +deleteCategory()
    }
    class ShoppingCartController:::updated {
        <<updated>>
        +getCart() ShoppingCart
        +addToCart() ShoppingCart
        +updateCart() ShoppingCart
        +removeFromCart() ShoppingCart
        +clearCart() ShoppingCart
    }
    class OrderController:::added {
        <<new>>
        +checkout() Order
        +getOrders() List~OrderDetails~
    }
    class ProfileController:::added {
        <<new>>
        +getProfile() Profile
        +updateProfile() Profile
    }

    class CategoryService:::updated {
        <<updated>>
        +getAllCategories() List~Category~
        +getById() Category
        +create() Category
        +update() Category
        +delete()
    }
    class ProductService:::updated {
        <<updated>>
        +search() List~Product~
        +update() Product
    }
    class ShoppingCartService:::updated {
        <<updated>>
        +getByUserId() ShoppingCart
        +addProduct() ShoppingCart
        +updateQuantity() ShoppingCart
        +removeProduct() ShoppingCart
        +clearCart() ShoppingCart
    }
    class OrderService:::added {
        <<new>>
        +checkout() Order
        +getOrderHistory() List~OrderDetails~
    }
    class ProfileService:::updated {
        <<updated>>
        +getByUserId() Profile
        +update() Profile
    }

    class CategoryRepository:::starter {
        <<starter>>
    }
    class ProductRepository:::starter {
        <<starter>>
    }
    class ShoppingCartRepository:::starter {
        <<starter>>
    }
    class OrderRepository:::added {
        <<new>>
        +findByUserIdOrderByOrderIdDesc() List~Order~
    }
    class OrderLineItemRepository:::added {
        <<new>>
        +findByOrderId() List~OrderLineItem~
    }
    class ProfileRepository:::starter {
        <<starter>>
    }

    CategoriesController --> CategoryService
    CategoriesController --> ProductService
    ShoppingCartController --> ShoppingCartService
    OrderController --> OrderService
    ProfileController --> ProfileService

    OrderService --> ShoppingCartService
    OrderService --> ProfileService
    OrderService --> ProductService
    ShoppingCartService --> ProductService

    CategoryService --> CategoryRepository
    ProductService --> ProductRepository
    ShoppingCartService --> ShoppingCartRepository
    OrderService --> OrderRepository
    OrderService --> OrderLineItemRepository
    ProfileService --> ProfileRepository

    classDef added fill:#d9f2e0,stroke:#1f7a3f,color:#000
    classDef updated fill:#fff1cc,stroke:#a86b00,color:#000
    classDef starter fill:#ececec,stroke:#777,color:#000
```

To keep the diagram easy to read, updated classes list only the methods I wrote or changed. The cart, profile and order controllers also use the starter `UserService` to find out who is logged in.

**The data they use**

`CartItem` is a saved row in the database. `ShoppingCart` and `ShoppingCartItem` are built from those rows when someone opens their cart. In the same way, `OrderDetails` and `OrderedProduct` are built from saved orders when someone opens their order history.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB

    class Order:::added {
        <<new>>
        -int orderId
        -int userId
        -LocalDateTime date
        -String address
        -String city
        -String state
        -String zip
        -BigDecimal shippingAmount
    }
    class OrderLineItem:::added {
        <<new>>
        -int orderLineItemId
        -int orderId
        -int productId
        -BigDecimal salesPrice
        -int quantity
        -BigDecimal discount
    }
    class OrderDetails:::added {
        <<new>>
        -Order order
        -List products
        +getTotal() BigDecimal
    }
    class OrderedProduct:::added {
        <<new>>
        -Product product
        -int quantity
        -BigDecimal salesPrice
        +getLineTotal() BigDecimal
    }
    class User:::starter {
        <<starter>>
        -int id
        -String username
    }
    class Profile:::starter {
        <<starter>>
        -int userId
        -String firstName
        -String address
    }
    class CartItem:::starter {
        <<starter>>
        -int cartItemId
        -int userId
        -int productId
        -int quantity
    }
    class ShoppingCart:::starter {
        <<starter>>
        -Map items
        +getTotal() BigDecimal
    }
    class ShoppingCartItem:::starter {
        <<starter>>
        -Product product
        -int quantity
        +getLineTotal() BigDecimal
    }
    class Product:::starter {
        <<starter>>
        -int productId
        -String name
        -BigDecimal price
        -int categoryId
        -int stock
    }
    class Category:::starter {
        <<starter>>
        -int categoryId
        -String name
    }

    User "1" -- "1" Profile : has
    User "1" -- "0..*" Order : places
    User "1" -- "0..*" CartItem : saves
    Order "1" *-- "1..*" OrderLineItem : contains
    OrderLineItem "0..*" --> "1" Product : productId
    OrderDetails "1" --> "1" Order : order
    OrderDetails "1" *-- "1..*" OrderedProduct : products
    OrderedProduct "0..*" --> "1" Product : product
    CartItem "0..*" --> "1" Product : productId
    ShoppingCart "1" *-- "0..*" ShoppingCartItem : items
    ShoppingCartItem "0..*" --> "1" Product : product
    Category "1" -- "0..*" Product : groups

    classDef added fill:#d9f2e0,stroke:#1f7a3f,color:#000
    classDef starter fill:#ececec,stroke:#777,color:#000
```

The starter classes show only their main fields.

**How to read the numbers**

The number next to a class tells you how many of that class there can be.

| Symbol | Meaning | Example |
|---|---|---|
| `1` | Exactly one | Each order belongs to one user |
| `0..*` | Zero or more | A user can have no orders yet, or many |
| `1..*` | One or more | An order has at least one item, because checkout stops if the cart is empty |

A black diamond means one thing is made up of the other. An order is made up of its line items.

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

I also tested the running API with an Insomnia collection of 142 tests, all passing. It covers each phase of the project, including requests that should fail, such as checking out with an empty cart or using an admin feature as a shopper.

## Future versions

In order of priority:

1. **Input validation.** Return a clear message when a field is missing or too long, or when a cart quantity is zero or less.
2. **Admin pages on the website.** The API already lets admins manage products and categories, so the website needs pages for it.
3. **Stock tracking.** Lower the stock at checkout and stop orders for items that are sold out.
4. **Search in the API.** The website loads every product and searches through them itself. A bigger store should search in the database.
5. **Clothing types in the database.** The website sorts products into types by their names. Saving the type with each product would be more reliable.
6. **Faster carts and order history.** Load all the products with one database query instead of one query per item.
7. **Payments and shipping costs.**

## Credits

Product and header photos come from the class starter files, [Unsplash](https://unsplash.com) and [Pexels](https://www.pexels.com). See [image-sources.txt](src/main/resources/image-sources.txt) for details.

## Author

Ronell Bautista | [GitHub](https://github.com/HeyRonell)
