USE sys;

# ---------------------------------------------------------------------- #
# Target DBMS:           MySQL                                           #
# Project name:          ClothingStore                                #
# ---------------------------------------------------------------------- #
DROP DATABASE IF EXISTS clothingstore;

CREATE DATABASE IF NOT EXISTS clothingstore;

USE clothingstore;

# ---------------------------------------------------------------------- #
# Tables                                                                 #
# ---------------------------------------------------------------------- #

CREATE TABLE users (
    user_id INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    hashed_password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id)
);

CREATE TABLE profiles (
    user_id INT NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(200) NOT NULL,
    address VARCHAR(200) NOT NULL,
    city VARCHAR(50) NOT NULL,
    state VARCHAR(50) NOT NULL,
    zip VARCHAR(20) NOT NULL,
    PRIMARY KEY (user_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE categories (
    category_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    PRIMARY KEY (category_id)
);

CREATE TABLE products (
    product_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    category_id INT NOT NULL,
    description TEXT,
    subcategory VARCHAR(20),
    image_url VARCHAR(200),
    stock INT NOT NULL DEFAULT 0,
    featured BOOL NOT NULL DEFAULT 0,
    PRIMARY KEY (product_id),
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
);

CREATE TABLE orders (
    order_id INT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL,
    date DATETIME NOT NULL,
    address VARCHAR(100) NOT NULL,
    city VARCHAR(50) NOT NULL,
    state VARCHAR(50) NOT NULL,
    zip VARCHAR(20) NOT NULL,
    shipping_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    PRIMARY KEY (order_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE order_line_items (
    order_line_item_id INT NOT NULL AUTO_INCREMENT,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    sales_price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL,
    discount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    PRIMARY KEY (order_line_item_id),
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- new tables
CREATE TABLE shopping_cart (
    cart_item_id INT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    PRIMARY KEY (cart_item_id),
    UNIQUE KEY uq_cart_user_product (user_id, product_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);


/*  INSERT Users  */
INSERT INTO users (username, hashed_password, role) 
VALUES  ('user','$2a$10$NkufUPF3V8dEPSZeo1fzHe9ScBu.LOay9S3N32M84yuUM2OJYEJ/.','ROLE_USER'),
        ('admin','$2a$10$lfQi9jSfhZZhfS6/Kyzv3u3418IgnWXWDQDk7IbcwlCFPgxg9Iud2','ROLE_ADMIN'),
        ('george','$2a$10$lfQi9jSfhZZhfS6/Kyzv3u3418IgnWXWDQDk7IbcwlCFPgxg9Iud2','ROLE_USER');

/* INSERT Profiles */
INSERT INTO profiles (user_id, first_name, last_name, phone, email, address, city, state, zip)
VALUES  (1, 'Joe', 'Joesephus', '800-555-1234', 'joejoesephus@email.com', '789 Oak Avenue', 'Dallas', 'TX', '75051'),
        (2, 'Adam', 'Admamson', '800-555-1212', 'aaadamson@email.com', '456 Elm Street','Dallas','TX','75052'),
        (3, 'George', 'Jetson', '800-555-9876', 'george.jetson@email.com', '123 Birch Parkway','Dallas','TX','75051')     ;

/* INSERT Categories */
INSERT INTO categories (name, description) 
VALUES  ('Tops', 'T-shirts, hoodies, sweaters, jackets, and other upper body clothing.'),
        ('Bottoms', 'Jeans, pants, shorts, skirts, and other lower body clothing.'),
        ('Shoes', 'Sneakers, boots, dress shoes, sandals, and all footwear.');

/* INSERT Products */
-- Tops (Category 1)
INSERT INTO products (name, price, category_id, description, image_url, stock, featured, subcategory) 
VALUES  ('ButterGoods Classic Logo Hoodie', 89.99, 1, 'Australian streetwear brand with quality construction.', 'buttergoods-hoodie.jpg', 25, 1, 'Black'),
        ('Champion Powerblend Hoodie', 54.99, 1, 'Classic athletic hoodie with C logo.', 'champion-hoodie.jpg', 40, 1, 'Gray'),
        ('Plain White T-Shirt', 19.99, 1, 'Basic cotton crew neck t-shirt.', 'full-white-tshirt.jpg', 100, 1, 'White'),
        ('Black Graphic T-Shirt', 19.99, 1, 'Relaxed cotton t-shirt with a lightning print.', 'full-graphic-tshirt.jpg', 95, 1, 'Black'),
        ('Cropped Hoodie', 49.99, 1, 'Soft fleece hoodie with a cropped fit.', 'full-cropped-hoodie.jpg', 40, 0, 'Yellow'),
        ('Crewneck Sweatshirt', 59.99, 1, 'Heavyweight crewneck with a clean, plain front.', 'full-black-crewneck.jpg', 35, 0, 'Black'),
        ('Printed Button-Up Shirt', 44.99, 1, 'Relaxed shirt with an all-over print.', 'full-printed-shirt.jpg', 30, 0, 'Olive'),
        ('Oversized Denim Jacket', 79.99, 1, 'Roomy black denim jacket for layering.', 'full-black-denim-jacket.jpg', 25, 1, 'Black'),
        ('Pocket T-Shirt', 34.99, 1, 'Soft cotton t-shirt with a printed pocket.', 'full-pocket-tshirt.jpg', 60, 0, 'Green'),
        ('Shoulder Stripe T-Shirt', 24.99, 1, 'Loose white t-shirt with black shoulder stripes.', 'full-stripe-tshirt.jpg', 70, 0, 'White'),
        ('Button-Down Shirt', 49.99, 1, 'Collared cotton shirt in white.', 'full-button-down.jpg', 40, 0, 'White'),
        ('Tank Top', 19.99, 1, 'Basic sleeveless cotton tank.', 'full-black-tank.jpg', 85, 0, 'Black'),
        ('Oversized T-Shirt', 32.99, 1, 'Extra long t-shirt with contrast stitching.', 'full-oversized-tshirt.jpg', 55, 0, 'Charcoal'),
        ('Turtleneck Sweater', 64.99, 1, 'Fitted knit turtleneck.', 'full-turtleneck.jpg', 30, 0, 'Black'),
        ('Off-Shoulder Blouse', 39.99, 1, 'Ruffled blouse with full sleeves.', 'full-off-shoulder-blouse.jpg', 40, 0, 'White'),
        
        
        ('Floral Dress', 64.99, 1, 'V-neck dress with a red floral print.', 'full-floral-dress.jpg', 20, 0, 'Black'),
        ('Wrap Dress', 69.99, 1, 'Long sleeve wrap dress with a tie waist.', 'full-yellow-wrap-dress.jpg', 25, 1, 'Yellow'),
        ('Double-Breasted Blazer', 74.99, 1, 'Bold blazer with a relaxed fit.', 'full-purple-blazer.jpg', 30, 0, 'Purple');

-- Bottoms (Category 2)
INSERT INTO products (name, price, category_id, description, image_url, stock, featured, subcategory) 
VALUES  ('Wide-Leg Jeans', 69.99, 2, 'Light wash denim with a wide leg.', 'full-wide-leg-jeans.jpg', 50, 1, 'Blue'),
        ('Black Jeans', 69.99, 2, 'Modern black denim jeans.', 'black-jeans.jpg', 45, 1, 'Black'),
        ('High-Waisted Jeans', 74.99, 2, 'Modern high-rise skinny jeans.', 'high-waist-jeans.jpg', 45, 1, 'Blue'),
        ('Khaki Chinos', 54.99, 2, 'Casual cropped chinos in khaki.', 'full-khaki-chinos.jpg', 40, 0, 'Khaki'),
        ('Track Pants', 49.99, 2, 'Comfortable athletic sweatpants.', 'track-pants.jpg', 35, 0, 'Black'),
        
        ('Denim Shorts', 34.99, 2, 'Classic mid-rise denim shorts.', 'denim-shorts.jpg', 50, 0, 'Blue'),
        
        

        ('Wide-Leg Dress Pants', 54.99, 2, 'High-waisted trousers with a flowing leg.', 'full-wide-leg-dress-pants.jpg', 30, 0, 'Navy'),
        ('Sweatpants', 44.99, 2, 'Soft fleece sweatpants with a drawstring waist.', 'full-yellow-sweatpants.jpg', 40, 0, 'Yellow'),
        
        ('Cargo Pants', 59.99, 2, 'Utility pants with multiple pockets.', 'full-black-cargo-pants.jpg', 25, 0, 'Black'),
        ('Athletic Shorts', 29.99, 2, 'Performance shorts for working out.', 'athletic-shorts.jpg', 50, 0, 'Black'),
        ('Tiered Maxi Skirt', 44.99, 2, 'Long flowing skirt with ruffled tiers.', 'maxi-skirt.jpg', 30, 0, 'Purple'),
        ('Baggy Jeans', 64.99, 2, 'Dark wash denim with a loose fit.', 'full-baggy-jeans.jpg', 40, 0, 'Navy'),
        ('Swim Shorts', 34.99, 2, 'Quick-dry shorts for swimming.', 'board-shorts.jpg', 35, 0, 'Red'),
        ('Palazzo Pants', 49.99, 2, 'Wide-leg flowing pants.', 'palazzo-pants.jpg', 25, 0, 'Black'),
        ('Floral Board Shorts', 39.99, 2, 'Knee-length shorts with a floral print.', 'bermuda-shorts.jpg', 45, 0, 'Pink');

-- Shoes (Category 3)
INSERT INTO products (name, price, category_id, description, image_url, stock, featured, subcategory) 
VALUES  ('Adidas Sneakers', 89.99, 3, 'Classic sneakers with three stripes branding.', 'adidas-campus.jpg', 35, 1, 'Black'),
        ('Reebok Classic Leather', 79.99, 3, 'Iconic white leather sneakers with classic styling.', 'reebok-classic.jpg', 40, 1, 'White'),
        ('Pastel Sneakers', 49.99, 3, 'Chunky sneakers in soft pastel colors.', 'full-pastel-sneakers.jpg', 60, 1, 'Pink'),
        ('Black Canvas Sneakers', 49.99, 3, 'Classic black canvas sneakers.', 'black-canvas-shoes.jpg', 55, 1, 'Black'),
        ('Running Shoes', 79.99, 3, 'Lightweight knit running shoes.', 'full-red-running-shoes.jpg', 40, 0, 'Red'),
        ('Leather Slides', 54.99, 3, 'Easy slip-on slides with crossed straps.', 'slip-on-shoes.jpg', 50, 0, 'Tan'),
        ('High-Top Sneakers', 64.99, 3, 'Classic high-top canvas sneakers.', 'full-yellow-high-tops.jpg', 35, 0, 'Yellow'),
        ('Leather Boots', 129.99, 3, 'Durable leather ankle boots.', 'full-leather-boots.jpg', 20, 1, 'Brown'),
        ('Sport Sandals', 34.99, 3, 'Comfortable strappy sandals for summer.', 'sandals.jpg', 45, 0, 'Black'),
        ('Flip Flops', 19.99, 3, 'Basic rubber flip flop sandals.', 'flip-flops.jpg', 80, 0, 'Gray'),
        ('Dress Shoes', 199.99, 3, 'Formal leather dress shoes.', 'dress-shoes.jpg', 25, 0, 'Black'),
        ('Rain Boots', 44.99, 3, 'Waterproof rubber boots.', 'rain-boots.jpg', 30, 0, 'Yellow'),
        ('Hiking Boots', 119.99, 3, 'Sturdy outdoor hiking boots.', 'full-hiking-boots.jpg', 15, 0, 'Brown'),
        ('Pointed Flats', 39.99, 3, 'Satin slip-on flats with a pointed toe.', 'ballet-flats.jpg', 40, 0, 'Beige'),
        ('Pointed Heels', 69.99, 3, 'Classic patent dress heels.', 'full-black-heels.jpg', 25, 0, 'Black'),
        ('Lace-Up Ankle Boots', 99.99, 3, 'Square-toe boots with a block heel.', 'full-lace-up-ankle-boots.jpg', 20, 0, 'Beige'),
        ('Basketball Shoes', 99.99, 3, 'High-performance shoes for basketball.', 'full-basketball-shoes.jpg', 30, 0, 'Gray'),
        ('Skateboard Shoes', 64.99, 3, 'Durable shoes designed for skateboarding.', 'skate-shoes.jpg', 35, 0, 'Black'),
        ('Red Pointed Heels', 74.99, 3, 'Suede heels with a slim stiletto.', 'full-red-heels.jpg', 25, 0, 'Red'),
        ('Combat Boots', 109.99, 3, 'Military-style lace-up boots.', 'full-combat-boots.jpg', 20, 0, 'Black');

-- more tops and sneakers
INSERT INTO products (name, price, category_id, description, image_url, stock, featured, subcategory)
VALUES  ('Puffer Jacket', 94.99, 1, 'Warm quilted jacket with a high collar.', 'full-puffer-jacket.jpg', 15, 0, 'White'),
        ('Bomber Jacket', 59.99, 1, 'Lightweight zip-up bomber jacket.', 'full-bomber-jacket.jpg', 25, 0, 'Rust'),
        ('Nike Air Force 1 Sneakers', 94.99, 3, 'Black leather sneakers with a thick sole.', 'full-nike-air-force-1.jpg', 25, 0, 'Black');

-- new arrivals
INSERT INTO products (name, price, category_id, description, image_url, stock, featured, subcategory)
VALUES  ('Red Evening Dress', 149.99, 1, 'Floor-length dress with a full skirt.', 'full-red-evening-dress.jpg', 15, 1, 'Red'),
        ('Satin Slip Dress', 129.99, 1, 'Long satin dress with a side slit.', 'full-black-slip-dress.jpg', 15, 0, 'Black'),
        ('Beach Wrap Dress', 89.99, 1, 'Light maxi dress that ties at the waist.', 'full-beach-wrap-dress.jpg', 20, 1, 'Blue'),
        ('Flutter Sleeve Maxi Dress', 79.99, 1, 'Emerald maxi dress with a ruffled neckline.', 'full-green-maxi-dress.jpg', 20, 0, 'Green'),
        ('Button-Front Dress', 74.99, 1, 'Collared mini dress with a tie waist.', 'full-white-button-dress.jpg', 25, 0, 'White'),
        ('Tunic Dress', 69.99, 1, 'Long sleeve tunic dress with a high collar.', 'full-tunic-dress.jpg', 20, 0, 'Pink'),
        ('Belted Romper', 54.99, 1, 'Sleeveless romper with a matching belt.', 'full-belted-romper.jpg', 25, 0, 'Olive'),
        ('Patchwork Coat', 139.99, 1, 'Long wool-blend coat with a patchwork pattern.', 'full-patchwork-coat.jpg', 12, 1, 'Brown'),
        ('White Blazer', 119.99, 1, 'Oversized double-breasted blazer.', 'full-white-blazer.jpg', 18, 0, 'White'),
        ('Varsity Jacket', 89.99, 1, 'Bright varsity jacket with letter patches.', 'full-varsity-jacket.jpg', 20, 0, 'Red'),
        ('Hooded Puffer Vest', 79.99, 1, 'Quilted vest with a hood.', 'full-hooded-vest.jpg', 25, 0, 'Black'),
        ('Nike Training Sneakers', 109.99, 3, 'Bright training sneakers with a wide, stable sole.', 'full-nike-training-sneakers.jpg', 30, 1, 'Green'),
        ('Western Boots', 139.99, 3, 'Tall two-tone boots with stitched details.', 'full-western-boots.jpg', 15, 1, 'White'),
        ('Suede Ankle Boots', 94.99, 3, 'Soft suede boots with button details.', 'full-suede-ankle-boots.jpg', 20, 0, 'Tan'),
        ('Work Boots', 124.99, 3, 'Rugged leather boots with a thick sole.', 'full-work-boots.jpg', 20, 0, 'Brown'),
        ('Satin Bow Heels', 74.99, 3, 'Open-toe heels with a satin bow.', 'full-bow-heels.jpg', 20, 0, 'Beige'),
        ('Strappy Heels', 79.99, 3, 'Tie-up heels with ruffled straps.', 'full-strappy-heels.jpg', 18, 0, 'Red'),
        ('Belted Trench Coat', 119.99, 1, 'Short trench coat with a tie waist.', 'full-pink-trench-coat.jpg', 15, 1, 'Pink'),
        ('Jellyfish Print Shirt', 49.99, 1, 'Relaxed button-up with a bright ocean print.', 'full-jellyfish-shirt.jpg', 25, 0, 'Navy'),
        ('Sherpa Denim Jacket', 99.99, 1, 'Black denim jacket with a warm sherpa lining.', 'full-sherpa-denim-jacket.jpg', 18, 0, 'Black');

-- add shopping cart items
INSERT INTO shopping_cart (user_id, product_id, quantity)
VALUES  (3, 8, 1),
        (3, 10, 1);