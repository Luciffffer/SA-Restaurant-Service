TRUNCATE TABLE restaurants CASCADE;

-- Restaurant 1

INSERT INTO restaurants (
                         id,
                         city,
                         contact_email,
                         country, logo_url,
                         manual_operation_state,
                         name,
                         number,
                         postal_code,
                         street,
                         type)
VALUES (
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'New York',
        'test@test.com',
        'USA',
        'https://example.com/logo.png',
        'AUTOMATIC',
        'Delicious Bites',
        '123',
        '10001',
        '5th Avenue',
        'SNACKBAR');

INSERT INTO restaurant_time_slots (close_time, open_time, restaurant_id, day_of_week)
VALUES ('22:00', '10:00', '11903f08-2582-411d-bf0f-3e6bdd30585f', 'MONDAY');

INSERT INTO restaurant_time_slots (close_time, open_time, restaurant_id, day_of_week)
VALUES ('22:00', '10:00', '11903f08-2582-411d-bf0f-3e6bdd30585f', 'TUESDAY');

INSERT INTO restaurant_time_slots (close_time, open_time, restaurant_id, day_of_week)
VALUES ('20:00', '13:00', '11903f08-2582-411d-bf0f-3e6bdd30585f', 'THURSDAY');

INSERT INTO dishes (
                    draft_price,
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
VALUES (
        14.99,
        false,
        9.99,
        'a1b2c3d4-e5f6-7890-abcd-ef1234567890',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'A delicious burger with fresh ingredients.',
        'https://example.com/burger.png',
        'Classic Burger',
        'A delicious burger with fresh ingredients.',
        'https://example.com/burger.png',
        'Classic Burger'
       );

INSERT INTO dishes (
                    draft_price,
                    out_of_stock,
                    id,
                    restaurant_id,
                    draft_description,
                    draft_image_url,
                    draft_name)
VALUES (
        7.99,
        false,
        'b2c3d4e5-f678-90ab-cdef-1234567890ab',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Crispy fries with a side of ketchup.',
        'https://example.com/fries.png',
        'French Fries'
       );

INSERT INTO dishes (
                    out_of_stock,
                    published_price,
                    id,
                    restaurant_id,
                    published_description,
                    published_image_url,
                    published_name)
VALUES (
        false,
        24.99,
        'c3d4e5f6-7890-abcd-ef12-34567890abcd',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Big bucket of chicken.',
        'https://example.com/soda.png',
        'Chicken Bucket'
       );

INSERT INTO dishes (
    draft_price,
    out_of_stock,
    id,
    restaurant_id,
    draft_description,
    draft_image_url,
    draft_name)
VALUES (
           10.99,
        false,
        'd4e5f678-90ab-cdef-1234-567890abcdef',
        '11903f08-2582-411d-bf0f-3e6bdd30585f',
        'Bacon for the real bacon lovers.',
        'https://example.com/bacon.png',
        'Bacon'
       );

-- Restaurant 2

INSERT INTO restaurants (
    id, city, contact_email, country, logo_url, manual_operation_state, name, number, postal_code, street, type
) VALUES (
             '223e4567-e89b-12d3-a456-426614174000',
             'Los Angeles',
             'lafood@example.com',
             'USA',
             'https://example.com/logo2.png',
             'AUTOMATIC',
             'Sunny Eats',
             '456',
             '90001',
             'Sunset Boulevard',
             'SNACKBAR'
         );

INSERT INTO restaurant_time_slots (close_time, open_time, restaurant_id, day_of_week)
VALUES ('23:00', '11:00', '223e4567-e89b-12d3-a456-426614174000', 'MONDAY');

INSERT INTO dishes (
    draft_price, out_of_stock, published_price, id, restaurant_id, draft_description, draft_image_url, draft_name, published_description, published_image_url, published_name
) VALUES (
             12.50, false, 10.00, 'e1f2a3b4-c5d6-7890-abcd-ef1234567891', '223e4567-e89b-12d3-a456-426614174000',
             'Fresh Caesar salad with homemade dressing.',
             'https://example.com/caesar.png',
             'Caesar Salad',
             'Fresh Caesar salad with homemade dressing.',
             'https://example.com/caesar.png',
             'Caesar Salad'
         );

INSERT INTO dishes (
    draft_price, out_of_stock, published_price, id, restaurant_id, draft_description, draft_image_url, draft_name, published_description, published_image_url, published_name
) VALUES (
             18.99, false, 15.99, 'f2a3b4c5-d678-90ab-cdef-1234567891ab', '223e4567-e89b-12d3-a456-426614174000',
             'Grilled salmon with lemon butter sauce.',
             'https://example.com/salmon.png',
             'Grilled Salmon',
             'Grilled salmon with lemon butter sauce.',
             'https://example.com/salmon.png',
             'Grilled Salmon'
         );

-- Restaurant 3

INSERT INTO restaurants (
    id, city, contact_email, country, logo_url, manual_operation_state, name, number, postal_code, street, type
) VALUES (
             '323e4567-e89b-12d3-a456-426614174001',
             'Chicago',
             'chicagodeli@example.com',
             'USA',
             'https://example.com/logo3.png',
             'AUTOMATIC',
             'Windy City Deli',
             '789',
             '60601',
             'Michigan Avenue',
             'CASUAL_DINING'
         );

INSERT INTO restaurant_time_slots (close_time, open_time, restaurant_id, day_of_week)
VALUES ('21:00', '09:00', '323e4567-e89b-12d3-a456-426614174001', 'TUESDAY');

INSERT INTO dishes (
    draft_price, out_of_stock, published_price, id, restaurant_id, draft_description, draft_image_url, draft_name, published_description, published_image_url, published_name
) VALUES (
             8.99, false, 7.99, 'a4b5c6d7-e890-abcd-ef12-34567891abcd', '323e4567-e89b-12d3-a456-426614174001',
             'Classic pastrami sandwich on rye.',
             'https://example.com/pastrami.png',
             'Pastrami Sandwich',
             'Classic pastrami sandwich on rye.',
             'https://example.com/pastrami.png',
             'Pastrami Sandwich'
         );

INSERT INTO dishes (
    draft_price, out_of_stock, published_price, id, restaurant_id, draft_description, draft_image_url, draft_name, published_description, published_image_url, published_name
) VALUES (
             5.50, false, 4.99, 'b5c6d7e8-90ab-cdef-1234-567891abcd12', '323e4567-e89b-12d3-a456-426614174001',
             'Homemade potato chips.',
             'https://example.com/chips.png',
             'Potato Chips',
             'Homemade potato chips.',
             'https://example.com/chips.png',
             'Potato Chips'
         );
