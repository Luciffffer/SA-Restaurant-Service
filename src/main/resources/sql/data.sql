TRUNCATE TABLE restaurants CASCADE;

-- Restaurant 1

INSERT INTO restaurants (id,
                         owner_id,
                         city,
                         contact_email,
                         country, logo_url,
                         manual_operation_state,
                         name,
                         number,
                         postal_code,
                         street,
                         type,
                         cover_image_url)
VALUES ('11903f08-2582-411d-bf0f-3e6bdd30585f',
        '41042d7d-ba52-4570-93dd-8b642b57f9c0',
        'New York',
        'test@test.com',
        'USA',
        'https://cdn.produkto.io/photos/2025/05/04/mcdonalds-logo-2006.webp',
        'AUTOMATIC',
        'Delicious Bites',
        '123',
        '10001',
        '5th Avenue',
        'SNACKBAR',
        'https://www.mashed.com/img/gallery/16-popular-mcdonalds-menu-items-ranked-upgrade/l-intro-1706118904.jpg');

INSERT INTO restaurant_time_slots (close_time, open_time, restaurant_id, day_of_week)
VALUES ('22:00', '10:00', '11903f08-2582-411d-bf0f-3e6bdd30585f', 'MONDAY');

INSERT INTO restaurant_time_slots (close_time, open_time, restaurant_id, day_of_week)
VALUES ('22:00', '10:00', '11903f08-2582-411d-bf0f-3e6bdd30585f', 'TUESDAY');

INSERT INTO restaurant_time_slots (close_time, open_time, restaurant_id, day_of_week)
VALUES ('20:00', '13:00', '11903f08-2582-411d-bf0f-3e6bdd30585f', 'THURSDAY');

INSERT INTO dishes (draft_price,
                    out_of_stock,
                    published_price,
                    id,
                    restaurant_id,
                    draft_description,
                    draft_image_url,
                    draft_name,
                    published_description,
                    published_image_url,
                    published_name)
VALUES (14.99,
        false,
        9.99,
        'a1b2c3d4-e5f6-7890-abcd-ef1234567890',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'A delicious burger with fresh ingredients.',
        'https://example.com/burger.png',
        'Classic Burger',
        'A delicious burger with fresh ingredients.',
        'https://example.com/burger.png',
        'Classic Burger');

INSERT INTO dishes (draft_price,
                    out_of_stock,
                    id,
                    restaurant_id,
                    draft_description,
                    draft_image_url,
                    draft_name)
VALUES (7.99,
        false,
        'b2c3d4e5-f678-90ab-cdef-1234567890ab',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Crispy fries with a side of ketchup.',
        'https://example.com/fries.png',
        'French Fries');

INSERT INTO dishes (out_of_stock,
                    published_price,
                    id,
                    restaurant_id,
                    published_description,
                    published_image_url,
                    published_name)
VALUES (false,
        24.99,
        'c3d4e5f6-7890-abcd-ef12-34567890abcd',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Big bucket of chicken.',
        'https://example.com/soda.png',
        'Chicken Bucket');

INSERT INTO dishes (draft_price,
                    out_of_stock,
                    id,
                    restaurant_id,
                    draft_description,
                    draft_image_url,
                    draft_name)
VALUES (10.99,
        false,
        'd4e5f678-90ab-cdef-1234-567890abcdef',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Bacon for the real bacon lovers.',
        'https://example.com/bacon.png',
        'Bacon');

INSERT INTO dishes (out_of_stock,
                    published_price,
                    id,
                    restaurant_id,
                    published_description,
                    published_image_url,
                    published_name)
VALUES (false,
        18.99,
        '3bdd2ee0-8d5f-4825-af0c-11e2baea4e6d',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Spicy buffalo wings with ranch dipping sauce.',
        'https://example.com/buffalo-wings.png',
        'Buffalo Wings');

INSERT INTO dishes (out_of_stock,
                    published_price,
                    id,
                    restaurant_id,
                    published_description,
                    published_image_url,
                    published_name)
VALUES (false,
        12.99,
        'ebfbff49-1f12-4caf-912a-138a42ac138d',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Crispy fish and chips with tartar sauce.',
        'https://example.com/fish-chips.png',
        'Fish & Chips');

INSERT INTO dishes (out_of_stock,
                    published_price,
                    id,
                    restaurant_id,
                    published_description,
                    published_image_url,
                    published_name)
VALUES (false,
        8.99,
        '2eff3dc2-611f-4e02-a73a-b161281214c6',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Loaded nachos with cheese, jalapeños, and sour cream.',
        'https://example.com/nachos.png',
        'Loaded Nachos');

INSERT INTO dishes (out_of_stock,
                    published_price,
                    id,
                    restaurant_id,
                    published_description,
                    published_image_url,
                    published_name)
VALUES (false,
        16.99,
        '2efd2b3d-7246-476a-9e5b-bf76ce2d9437',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Tender BBQ ribs with coleslaw and cornbread.',
        'https://example.com/bbq-ribs.png',
        'BBQ Ribs Platter');

INSERT INTO dishes (out_of_stock,
                    published_price,
                    id,
                    restaurant_id,
                    published_description,
                    published_image_url,
                    published_name)
VALUES (false,
        6.99,
        'db8a8886-de84-4b6c-b76a-08d22877c746',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Classic chocolate milkshake with whipped cream.',
        'https://example.com/chocolate-shake.png',
        'Chocolate Milkshake');

INSERT INTO dishes (out_of_stock,
                    published_price,
                    id,
                    restaurant_id,
                    published_description,
                    published_image_url,
                    published_name)
VALUES (false,
        4.99,
        '0194cafc-03f6-4c02-9579-b17e5b8fe3ec',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Fresh garden salad with choice of dressing.',
        'https://example.com/garden-salad.png',
        'Garden Salad');

INSERT INTO dishes (out_of_stock,
                    published_price,
                    id,
                    restaurant_id,
                    published_description,
                    published_image_url,
                    published_name)
VALUES (false,
        14.99,
        'a4802b4c-503c-4781-a42c-0e8f2cca2297',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Crispy chicken tenders with honey mustard sauce.',
        'https://example.com/chicken-tenders.png',
        'Crispy Chicken Tenders');

INSERT INTO dishes (out_of_stock,
                    draft_price,
                    id,
                    restaurant_id,
                    draft_description,
                    draft_image_url,
                    draft_name)
VALUES (false,
        11.99,
        '200eb2b4-c216-4d57-8e2a-4aea03c1acc7',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Grilled cheese sandwich with tomato soup.',
        'https://example.com/grilled-cheese.png',
        'Grilled Cheese Combo');

INSERT INTO dishes (out_of_stock,
                    draft_price,
                    id,
                    restaurant_id,
                    draft_description,
                    draft_image_url,
                    draft_name)
VALUES (false,
        4.99,
        'fb1fa8e9-d21d-4137-8af0-af441166e64d',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Fresh garden salad with choice of dressing.',
        'https://example.com/garden-salad.png',
        'Garden Salad');

INSERT INTO dishes (out_of_stock,
                    draft_price,
                    id,
                    restaurant_id,
                    draft_description,
                    draft_image_url,
                    draft_name)
VALUES (false,
        14.99,
        'a493d125-db32-458a-a205-79e16ab674af',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Crispy chicken tenders with honey mustard sauce.',
        'https://example.com/chicken-tenders.png',
        'Crispy Chicken Tenders');


-- Restaurant 2

INSERT INTO restaurants (id, owner_id, city, contact_email, country, logo_url, manual_operation_state, name, number,
                         postal_code, street, type, cover_image_url)
VALUES ('223e4567-e89b-12d3-a456-426614174000',
        '41042d7d-ba52-4570-93dd-8b642b57f9c0',
        'Los Angeles',
        'lafood@example.com',
        'USA',
        'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSgC2YPEyahBYV0HMFLGtoCv5gim3gBwmN5ig&s',
        'AUTOMATIC',
        'Sunny Eats',
        '456',
        '90001',
        'Sunset Boulevard',
        'SNACKBAR',
        'https://res.cloudinary.com/hz3gmuqw6/image/upload/c_fill,q_auto,w_750/f_auto/los-angeles-food-phptrdDoU');

INSERT INTO restaurant_time_slots (close_time, open_time, restaurant_id, day_of_week)
VALUES ('23:00', '11:00', '223e4567-e89b-12d3-a456-426614174000', 'MONDAY');

INSERT INTO dishes (draft_price, out_of_stock, published_price, id, restaurant_id, draft_description, draft_image_url,
                    draft_name, published_description, published_image_url, published_name)
VALUES (12.50, false, 10.00, 'e1f2a3b4-c5d6-7890-abcd-ef1234567891', '223e4567-e89b-12d3-a456-426614174000',
        'Fresh Caesar salad with homemade dressing.',
        'https://example.com/caesar.png',
        'Caesar Salad',
        'Fresh Caesar salad with homemade dressing.',
        'https://example.com/caesar.png',
        'Caesar Salad');

INSERT INTO dishes (draft_price, out_of_stock, published_price, id, restaurant_id, draft_description, draft_image_url,
                    draft_name, published_description, published_image_url, published_name)
VALUES (18.99, false, 15.99, 'f2a3b4c5-d678-90ab-cdef-1234567891ab', '223e4567-e89b-12d3-a456-426614174000',
        'Grilled salmon with lemon butter sauce.',
        'https://example.com/salmon.png',
        'Grilled Salmon',
        'Grilled salmon with lemon butter sauce.',
        'https://example.com/salmon.png',
        'Grilled Salmon');

-- Restaurant 3

INSERT INTO restaurants (id, owner_id, city, contact_email, country, logo_url, manual_operation_state, name, number,
                         postal_code,
                         street, type, cover_image_url)
VALUES ('323e4567-e89b-12d3-a456-426614174001',
        '41042d7d-ba52-4570-93dd-8b642b57f9c0',
        'Chicago',
        'chicagodeli@example.com',
        'USA',
        'https://images.squarespace-cdn.com/content/v1/65c6a98a5fb57879a1854407/5a3173b4-de04-45ec-8251-7cd136ec83a4/IMG_0307.PNG',
        'AUTOMATIC',
        'Windy City Deli',
        '789',
        '60601',
        'Michigan Avenue',
        'CASUAL_DINING',
        'https://cdn11.bigcommerce.com/s-3xaaslonk2/images/stencil/original/image-manager/og-image-ultimate-combos.jpg');

INSERT INTO restaurant_time_slots (close_time, open_time, restaurant_id, day_of_week)
VALUES ('21:00', '09:00', '323e4567-e89b-12d3-a456-426614174001', 'TUESDAY');

INSERT INTO dishes (draft_price, out_of_stock, published_price, id, restaurant_id, draft_description, draft_image_url,
                    draft_name, published_description, published_image_url, published_name)
VALUES (8.99, false, 7.99, 'a4b5c6d7-e890-abcd-ef12-34567891abcd', '323e4567-e89b-12d3-a456-426614174001',
        'Classic pastrami sandwich on rye.',
        'https://example.com/pastrami.png',
        'Pastrami Sandwich',
        'Classic pastrami sandwich on rye.',
        'https://example.com/pastrami.png',
        'Pastrami Sandwich');

INSERT INTO dishes (draft_price, out_of_stock, published_price, id, restaurant_id, draft_description, draft_image_url,
                    draft_name, published_description, published_image_url, published_name)
VALUES (5.50, false, 4.99, 'b5c6d7e8-90ab-cdef-1234-567891abcd12', '323e4567-e89b-12d3-a456-426614174001',
        'Homemade potato chips.',
        'https://example.com/chips.png',
        'Potato Chips',
        'Homemade potato chips.',
        'https://example.com/chips.png',
        'Potato Chips');
