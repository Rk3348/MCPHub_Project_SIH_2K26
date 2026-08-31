-- ==========================================================
-- MCPHub PostgreSQL Seed Data
-- Seed Crops, Maharashtra APMC Mandis, and Price Records
-- ==========================================================

-- 1. SEED CROPS
INSERT INTO crops (id, name, name_hi, name_mr, category, unit)
VALUES
    ('crop_onion', 'Onion', 'प्याज', 'कांदा', 'Vegetables', '₹/Quintal'),
    ('crop_wheat', 'Wheat', 'गेहूं', 'गहू', 'Grains & Cereals', '₹/Quintal'),
    ('crop_rice', 'Rice (Paddy)', 'चावल (धान)', 'तांदूळ (भात)', 'Grains & Cereals', '₹/Quintal'),
    ('crop_tomato', 'Tomato', 'टमाटर', 'टोमॅटो', 'Vegetables', '₹/Quintal'),
    ('crop_potato', 'Potato', 'आलू', 'बटाटा', 'Vegetables', '₹/Quintal')
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name,
    name_hi = EXCLUDED.name_hi,
    name_mr = EXCLUDED.name_mr,
    category = EXCLUDED.category,
    unit = EXCLUDED.unit;

-- 2. SEED MARKETS (APMC MANDIS IN MAHARASHTRA)
INSERT INTO markets (id, name, district, state, latitude, longitude)
VALUES
    ('mkt_lasalgaon', 'Lasalgaon APMC', 'Nashik', 'Maharashtra', 20.1444, 74.2281),
    ('mkt_nashik', 'Nashik APMC (Dindori Road)', 'Nashik', 'Maharashtra', 20.0110, 73.7903),
    ('mkt_pune', 'Pune APMC (Gultekdi)', 'Pune', 'Maharashtra', 18.4975, 73.8679),
    ('mkt_mumbai', 'Mumbai APMC (Vashi)', 'Thane', 'Maharashtra', 19.0760, 72.9977),
    ('mkt_ahmednagar', 'Ahmednagar APMC', 'Ahmednagar', 'Maharashtra', 19.0952, 74.7480)
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name,
    district = EXCLUDED.district,
    state = EXCLUDED.state,
    latitude = EXCLUDED.latitude,
    longitude = EXCLUDED.longitude;

-- 3. SEED CURRENT PRICES
INSERT INTO prices (id, crop_id, market_id, min_price, max_price, modal_price, unit, price_date, source)
VALUES
    -- Onion
    ('prc_on_lasal', 'crop_onion', 'mkt_lasalgaon', 2200.00, 2650.00, 2450.00, '₹/Quintal', CURRENT_DATE, 'Agmarknet / e-NAM Live Feed'),
    ('prc_on_nash', 'crop_onion', 'mkt_nashik', 2150.00, 2580.00, 2390.00, '₹/Quintal', CURRENT_DATE, 'Agmarknet Live Feed'),
    ('prc_on_pune', 'crop_onion', 'mkt_pune', 2350.00, 2800.00, 2620.00, '₹/Quintal', CURRENT_DATE, 'Maharashtra MSAMB Feed'),
    ('prc_on_mum', 'crop_onion', 'mkt_mumbai', 2550.00, 3100.00, 2890.00, '₹/Quintal', CURRENT_DATE, 'Agmarknet Terminal Feed'),
    ('prc_on_ahmed', 'crop_onion', 'mkt_ahmednagar', 2050.00, 2480.00, 2310.00, '₹/Quintal', CURRENT_DATE, 'e-NAM Feed'),

    -- Wheat
    ('prc_wh_lasal', 'crop_wheat', 'mkt_lasalgaon', 2350.00, 2680.00, 2520.00, '₹/Quintal', CURRENT_DATE, 'Agmarknet Live Feed'),
    ('prc_wh_nash', 'crop_wheat', 'mkt_nashik', 2380.00, 2710.00, 2550.00, '₹/Quintal', CURRENT_DATE, 'Agmarknet Live Feed'),
    ('prc_wh_pune', 'crop_wheat', 'mkt_pune', 2450.00, 2850.00, 2680.00, '₹/Quintal', CURRENT_DATE, 'Maharashtra MSAMB Feed'),
    ('prc_wh_mum', 'crop_wheat', 'mkt_mumbai', 2600.00, 3050.00, 2840.00, '₹/Quintal', CURRENT_DATE, 'Agmarknet Terminal Feed'),
    ('prc_wh_ahmed', 'crop_wheat', 'mkt_ahmednagar', 2320.00, 2640.00, 2490.00, '₹/Quintal', CURRENT_DATE, 'e-NAM Feed'),

    -- Rice
    ('prc_rc_pune', 'crop_rice', 'mkt_pune', 3300.00, 4100.00, 3750.00, '₹/Quintal', CURRENT_DATE, 'Maharashtra MSAMB Feed'),
    ('prc_rc_mum', 'crop_rice', 'mkt_mumbai', 3600.00, 4500.00, 4120.00, '₹/Quintal', CURRENT_DATE, 'Agmarknet Terminal Feed'),
    ('prc_rc_nash', 'crop_rice', 'mkt_nashik', 3200.00, 3850.00, 3580.00, '₹/Quintal', CURRENT_DATE, 'Agmarknet Live Feed'),

    -- Tomato
    ('prc_tm_nash', 'crop_tomato', 'mkt_nashik', 1400.00, 2100.00, 1780.00, '₹/Quintal', CURRENT_DATE, 'Agmarknet Live Feed'),
    ('prc_tm_pune', 'crop_tomato', 'mkt_pune', 1650.00, 2400.00, 2050.00, '₹/Quintal', CURRENT_DATE, 'Maharashtra MSAMB Feed'),
    ('prc_tm_mum', 'crop_tomato', 'mkt_mumbai', 1900.00, 2750.00, 2380.00, '₹/Quintal', CURRENT_DATE, 'Agmarknet Terminal Feed'),

    -- Potato
    ('prc_pt_mum', 'crop_potato', 'mkt_mumbai', 1550.00, 2050.00, 1820.00, '₹/Quintal', CURRENT_DATE, 'Agmarknet Terminal Feed'),
    ('prc_pt_pune', 'crop_potato', 'mkt_pune', 1450.00, 1920.00, 1710.00, '₹/Quintal', CURRENT_DATE, 'Maharashtra MSAMB Feed'),
    ('prc_pt_nash', 'crop_potato', 'mkt_nashik', 1380.00, 1820.00, 1630.00, '₹/Quintal', CURRENT_DATE, 'Agmarknet Live Feed')
ON CONFLICT (id) DO UPDATE SET
    min_price = EXCLUDED.min_price,
    max_price = EXCLUDED.max_price,
    modal_price = EXCLUDED.modal_price,
    price_date = EXCLUDED.price_date,
    source = EXCLUDED.source;

-- 4. SEED HISTORICAL PRICES (30-DAY TIMELINE SAMPLES)
INSERT INTO price_history (id, crop_id, market_id, price, price_date, source)
VALUES
    -- Onion History
    ('hist_on_1', 'crop_onion', 'mkt_lasalgaon', 2150.00, CURRENT_DATE - INTERVAL '28 days', 'Agmarknet Daily Record'),
    ('hist_on_2', 'crop_onion', 'mkt_lasalgaon', 2200.00, CURRENT_DATE - INTERVAL '24 days', 'Agmarknet Daily Record'),
    ('hist_on_3', 'crop_onion', 'mkt_lasalgaon', 2280.00, CURRENT_DATE - INTERVAL '20 days', 'Agmarknet Daily Record'),
    ('hist_on_4', 'crop_onion', 'mkt_lasalgaon', 2340.00, CURRENT_DATE - INTERVAL '15 days', 'Agmarknet Daily Record'),
    ('hist_on_5', 'crop_onion', 'mkt_lasalgaon', 2390.00, CURRENT_DATE - INTERVAL '10 days', 'Agmarknet Daily Record'),
    ('hist_on_6', 'crop_onion', 'mkt_lasalgaon', 2420.00, CURRENT_DATE - INTERVAL '5 days', 'Agmarknet Daily Record'),
    ('hist_on_7', 'crop_onion', 'mkt_lasalgaon', 2450.00, CURRENT_DATE, 'Agmarknet Daily Record'),

    -- Wheat History
    ('hist_wh_1', 'crop_wheat', 'mkt_nashik', 2460.00, CURRENT_DATE - INTERVAL '28 days', 'Agmarknet Daily Record'),
    ('hist_wh_2', 'crop_wheat', 'mkt_nashik', 2480.00, CURRENT_DATE - INTERVAL '24 days', 'Agmarknet Daily Record'),
    ('hist_wh_3', 'crop_wheat', 'mkt_nashik', 2490.00, CURRENT_DATE - INTERVAL '20 days', 'Agmarknet Daily Record'),
    ('hist_wh_4', 'crop_wheat', 'mkt_nashik', 2510.00, CURRENT_DATE - INTERVAL '15 days', 'Agmarknet Daily Record'),
    ('hist_wh_5', 'crop_wheat', 'mkt_nashik', 2515.00, CURRENT_DATE - INTERVAL '10 days', 'Agmarknet Daily Record'),
    ('hist_wh_6', 'crop_wheat', 'mkt_nashik', 2530.00, CURRENT_DATE - INTERVAL '5 days', 'Agmarknet Daily Record'),
    ('hist_wh_7', 'crop_wheat', 'mkt_nashik', 2550.00, CURRENT_DATE, 'Agmarknet Daily Record'),

    -- Tomato History
    ('hist_tm_1', 'crop_tomato', 'mkt_nashik', 2450.00, CURRENT_DATE - INTERVAL '28 days', 'Agmarknet Daily Record'),
    ('hist_tm_2', 'crop_tomato', 'mkt_nashik', 2300.00, CURRENT_DATE - INTERVAL '24 days', 'Agmarknet Daily Record'),
    ('hist_tm_3', 'crop_tomato', 'mkt_nashik', 2150.00, CURRENT_DATE - INTERVAL '20 days', 'Agmarknet Daily Record'),
    ('hist_tm_4', 'crop_tomato', 'mkt_nashik', 2000.00, CURRENT_DATE - INTERVAL '15 days', 'Agmarknet Daily Record'),
    ('hist_tm_5', 'crop_tomato', 'mkt_nashik', 1900.00, CURRENT_DATE - INTERVAL '10 days', 'Agmarknet Daily Record'),
    ('hist_tm_6', 'crop_tomato', 'mkt_nashik', 1840.00, CURRENT_DATE - INTERVAL '5 days', 'Agmarknet Daily Record'),
    ('hist_tm_7', 'crop_tomato', 'mkt_nashik', 1780.00, CURRENT_DATE, 'Agmarknet Daily Record')
ON CONFLICT (id) DO UPDATE SET
    price = EXCLUDED.price,
    price_date = EXCLUDED.price_date;

-- 5. SEED SAMPLE USER (DEMO FARMER PROFILE)
INSERT INTO users (id, name, email, password_hash, language)
VALUES
    ('usr_ramesh_kadam', 'Ramesh Kadam', 'ramesh.kadam@mcphub.in', '$2b$10$w8F.w7wQO0x7O4lD9s4sbe0W6c0v.xL5v0rA5c3q9t0a7h2', 'Marathi')
ON CONFLICT (id) DO NOTHING;

-- 6. SEED SAMPLE AI QUERY LOG
INSERT INTO ai_queries (id, user_id, question, answer, language)
VALUES
    ('ai_q_demo_1', 'usr_ramesh_kadam', 'Should I sell my onion stock today at Lasalgaon or wait for next week?', 'Based on current arrivals and upward momentum of +3.2%, holding for 3-5 days is recommended as Pune and Mumbai terminal demand is high.', 'Marathi')
ON CONFLICT (id) DO NOTHING;
