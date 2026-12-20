-- SmartZone initial data. Spring runs this file on every start (spring.sql.init.mode=always),
-- so every INSERT is guarded: it runs only when the 'catalog' seed is not loaded yet AND the table is empty.
-- Users are created in Java (DataInitializer) because their passwords must be hashed with BCrypt.

INSERT INTO categories (slug, sort_order)
SELECT v.slug, v.sort_order FROM (VALUES
    ('smartphones', 1),
    ('laptops', 2),
    ('accessories', 3),
    ('watches', 4),
    ('audio', 5),
    ('tablets', 6),
    ('gaming', 7)
) AS v(slug, sort_order)
WHERE NOT EXISTS (SELECT 1 FROM app_seed WHERE name = 'catalog') AND NOT EXISTS (SELECT 1 FROM categories);

INSERT INTO products (slug, name, brand, category_id, description, base_price, discount_percent, image, popularity)
SELECT v.slug, v.name, v.brand, c.id, v.description, v.price, v.discount, v.image, v.popularity FROM (VALUES
    ('iphone-16', 'iPhone 16', 'Apple', 'smartphones', 'Чип A18, 128 ГБ, двойная камера 48 Мп и кнопка управления камерой.', 87990, 10, 'iphone-16.png', 100),
    ('galaxy-s25', 'Samsung Galaxy S25', 'Samsung', 'smartphones', 'Экран 6,2" Dynamic AMOLED, Snapdragon 8 Elite, 256 ГБ и функции Galaxy AI.', 98990, 0, 'galaxy-s25.png', 92),
    ('iphone-16-pro', 'iPhone 16 Pro', 'Apple', 'smartphones', 'Титановый корпус, чип A18 Pro, тройная камера и экран 120 Гц.', 119990, 0, 'iphone-16-pro.png', 78),
    ('pixel-9', 'Google Pixel 9', 'Google', 'smartphones', 'Чип Tensor G4, чистый Android и семь лет обновлений.', 74990, 0, 'pixel-9.png', 70),
    ('xiaomi-14t', 'Xiaomi 14T', 'Xiaomi', 'smartphones', 'Камера Leica, экран 144 Гц и быстрая зарядка 67 Вт.', 54990, 12, 'xiaomi-14t.png', 66),
    ('macbook-air-m4', 'MacBook Air M4', 'Apple', 'laptops', 'Чип M4, 13,6" Liquid Retina, до 18 часов работы без зарядки.', 122990, 15, 'macbook-air-m4.png', 98),
    ('ideapad-slim-5', 'Lenovo IdeaPad Slim 5', 'Lenovo', 'laptops', 'Тонкий ноутбук для учёбы и работы: 16 ГБ памяти и SSD 512 ГБ.', 59990, 0, 'ideapad-slim-5.png', 55),
    ('ipad-air', 'iPad Air', 'Apple', 'tablets', 'Чип M2, экран Liquid Retina 11" и поддержка Apple Pencil Pro.', 77990, 0, 'ipad-air.png', 80),
    ('apple-watch-series-10', 'Apple Watch Series 10', 'Apple', 'watches', 'Самый тонкий Apple Watch, большой экран и датчик ЭКГ.', 39990, 0, 'apple-watch-series-10.png', 85),
    ('galaxy-watch-7', 'Samsung Galaxy Watch 7', 'Samsung', 'watches', 'Контроль сна и пульса, GPS и защита от воды.', 27990, 0, 'galaxy-watch-7.png', 60),
    ('airpods-pro-2', 'AirPods Pro 2', 'Apple', 'audio', 'Активное шумоподавление, адаптивный звук и чехол с USB-C.', 27490, 20, 'airpods-pro-2.png', 96),
    ('sony-wh-1000xm5', 'Sony WH-1000XM5', 'Sony', 'audio', 'Полноразмерные наушники с лучшим шумоподавлением и батареей на 30 часов.', 29990, 15, 'sony-wh-1000xm5.png', 74),
    ('galaxy-buds-3-pro', 'Samsung Galaxy Buds3 Pro', 'Samsung', 'audio', 'Беспроводные наушники с шумоподавлением и Hi-Fi звуком.', 17990, 18, 'galaxy-buds-3-pro.png', 62),
    ('iphone-16-case', 'Силиконовый чехол для iPhone 16', 'Apple', 'accessories', 'Мягкий силиконовый чехол с поддержкой MagSafe.', 2990, 0, 'iphone-16-case.png', 50),
    ('usb-c-cable-1m', 'Кабель USB-C, 1 м', 'Apple', 'accessories', 'Кабель для зарядки и передачи данных.', 1490, 0, 'usb-c-cable-1m.png', 48),
    ('charger-20w', 'Зарядное устройство 20 Вт', 'Apple', 'accessories', 'Компактный адаптер USB-C для быстрой зарядки iPhone и iPad.', 1990, 0, 'charger-20w.png', 52),
    ('screen-protector', 'Защитное стекло', 'Baseus', 'accessories', 'Закалённое стекло 9H с олеофобным покрытием.', 990, 0, 'screen-protector.png', 40),
    ('airtag', 'AirTag', 'Apple', 'accessories', 'Метка для поиска ключей, сумок и других вещей через приложение «Локатор».', 3990, 0, 'airtag.png', 45),
    ('power-bank', 'Портативная батарея', 'Anker', 'accessories', 'Внешний аккумулятор 10 000 мАч с быстрой зарядкой.', 3490, 0, 'power-bank.png', 42)
) AS v(slug, name, brand, category, description, price, discount, image, popularity)
JOIN categories c ON c.slug = v.category
WHERE NOT EXISTS (SELECT 1 FROM app_seed WHERE name = 'catalog') AND NOT EXISTS (SELECT 1 FROM products);

INSERT INTO inventory (product_id, sku, quantity, min_level)
SELECT p.id, v.sku, v.quantity, v.min_level FROM (VALUES
    ('iphone-16', 'SZ-0001', 24, 5),
    ('galaxy-s25', 'SZ-0002', 18, 5),
    ('iphone-16-pro', 'SZ-0003', 9, 3),
    ('pixel-9', 'SZ-0004', 12, 5),
    ('xiaomi-14t', 'SZ-0005', 15, 5),
    ('macbook-air-m4', 'SZ-0006', 3, 5),
    ('ideapad-slim-5', 'SZ-0007', 7, 3),
    ('ipad-air', 'SZ-0008', 10, 4),
    ('apple-watch-series-10', 'SZ-0009', 14, 4),
    ('galaxy-watch-7', 'SZ-0010', 11, 4),
    ('airpods-pro-2', 'SZ-0011', 40, 10),
    ('sony-wh-1000xm5', 'SZ-0012', 8, 4),
    ('galaxy-buds-3-pro', 'SZ-0013', 0, 5),
    ('iphone-16-case', 'SZ-0014', 60, 10),
    ('usb-c-cable-1m', 'SZ-0015', 120, 20),
    ('charger-20w', 'SZ-0016', 80, 15),
    ('screen-protector', 'SZ-0017', 150, 20),
    ('airtag', 'SZ-0018', 35, 10),
    ('power-bank', 'SZ-0019', 25, 8)
) AS v(slug, sku, quantity, min_level)
JOIN products p ON p.slug = v.slug
WHERE NOT EXISTS (SELECT 1 FROM app_seed WHERE name = 'catalog') AND NOT EXISTS (SELECT 1 FROM inventory);

INSERT INTO discounts (code, discount_type, discount_value, ends_at)
SELECT v.code, v.discount_type, v.discount_value, v.ends_at FROM (VALUES
    ('NEWYEAR10', 'PERCENT', 10, TIMESTAMP '2027-01-10 23:59:59'),
    ('WELCOME500', 'FIXED', 500, CAST(NULL AS TIMESTAMP))
) AS v(code, discount_type, discount_value, ends_at)
WHERE NOT EXISTS (SELECT 1 FROM app_seed WHERE name = 'catalog') AND NOT EXISTS (SELECT 1 FROM discounts);

INSERT INTO app_seed (name)
SELECT 'catalog' WHERE NOT EXISTS (SELECT 1 FROM app_seed WHERE name = 'catalog');

-- ---------------------------------------------------------------- catalog v2 (December 2026)
-- 57 more products (gaming, laptops, audio...) and real photos. Runs once, also on an existing
-- database: products are added by slug, so nothing that is already there is duplicated or overwritten.

INSERT INTO products (slug, name, brand, category_id, description, base_price, discount_percent, image, popularity)
SELECT v.slug, v.name, v.brand, c.id, v.description, v.price, v.discount, v.image, v.popularity FROM (VALUES
    ('iphone-16-pro-max', 'iPhone 16 Pro Max', 'Apple', 'smartphones', 'Экран 6,9", чип A18 Pro, 256 ГБ, тетрапризменный зум 5x и рекордная автономность.', 139990, 0, CAST(NULL AS VARCHAR(200)), 90),
    ('iphone-15', 'iPhone 15', 'Apple', 'smartphones', 'Dynamic Island, камера 48 Мп, USB-C и корпус из цветного стекла. 128 ГБ.', 69990, 8, CAST(NULL AS VARCHAR(200)), 84),
    ('iphone-16e', 'iPhone 16e', 'Apple', 'smartphones', 'Доступный iPhone с чипом A18, экраном 6,1" OLED и Apple Intelligence.', 62990, 0, CAST(NULL AS VARCHAR(200)), 64),
    ('galaxy-s25-ultra', 'Samsung Galaxy S25 Ultra', 'Samsung', 'smartphones', 'Титановый корпус, стилус S Pen, камера 200 Мп и Snapdragon 8 Elite. 256 ГБ.', 134990, 7, CAST(NULL AS VARCHAR(200)), 88),
    ('galaxy-a55', 'Samsung Galaxy A55', 'Samsung', 'smartphones', 'Экран Super AMOLED 120 Гц, защита IP67 и 5000 мАч. 128 ГБ.', 34990, 10, CAST(NULL AS VARCHAR(200)), 72),
    ('galaxy-z-flip6', 'Samsung Galaxy Z Flip6', 'Samsung', 'smartphones', 'Складной смартфон-раскладушка с внешним экраном 3,4" и камерой 50 Мп.', 89990, 12, CAST(NULL AS VARCHAR(200)), 58),
    ('galaxy-z-fold6', 'Samsung Galaxy Z Fold6', 'Samsung', 'smartphones', 'Смартфон-планшет: внутренний экран 7,6", Galaxy AI и 512 ГБ.', 164990, 0, CAST(NULL AS VARCHAR(200)), 50),
    ('pixel-9-pro', 'Google Pixel 9 Pro', 'Google', 'smartphones', 'Тройная камера с зумом 5x, Tensor G4 и 16 ГБ памяти.', 94990, 5, CAST(NULL AS VARCHAR(200)), 57),
    ('redmi-note-14-pro', 'Xiaomi Redmi Note 14 Pro', 'Xiaomi', 'smartphones', 'Камера 200 Мп, AMOLED 120 Гц, зарядка 45 Вт и защита IP68.', 27990, 15, CAST(NULL AS VARCHAR(200)), 76),
    ('oneplus-13', 'OnePlus 13', 'OnePlus', 'smartphones', 'Snapdragon 8 Elite, камера Hasselblad и зарядка 100 Вт.', 84990, 0, CAST(NULL AS VARCHAR(200)), 52),
    ('nothing-phone-3a', 'Nothing Phone (3a)', 'Nothing', 'smartphones', 'Прозрачный дизайн с подсветкой Glyph, зум 3x и 5000 мАч.', 32990, 0, CAST(NULL AS VARCHAR(200)), 55),
    ('honor-magic7-pro', 'Honor Magic7 Pro', 'Honor', 'smartphones', 'Перископ 200 Мп, экран 6,8" и батарея 5850 мАч.', 89990, 10, CAST(NULL AS VARCHAR(200)), 46),
    ('macbook-pro-14-m4', 'MacBook Pro 14" M4', 'Apple', 'laptops', 'Чип M4, экран Liquid Retina XDR 14,2", 16 ГБ, SSD 512 ГБ.', 179990, 0, CAST(NULL AS VARCHAR(200)), 82),
    ('macbook-air-15-m3', 'MacBook Air 15" M3', 'Apple', 'laptops', 'Большой экран 15,3", чип M3 и бесшумная работа без вентилятора.', 139990, 10, CAST(NULL AS VARCHAR(200)), 68),
    ('asus-rog-zephyrus-g14', 'ASUS ROG Zephyrus G14', 'ASUS', 'laptops', 'Игровой ноутбук: Ryzen 9, RTX 4070, OLED 120 Гц.', 189990, 8, CAST(NULL AS VARCHAR(200)), 60),
    ('dell-xps-13', 'Dell XPS 13', 'Dell', 'laptops', 'Ультрабук из алюминия, InfinityEdge 13,4", Intel Core Ultra 7.', 129990, 0, CAST(NULL AS VARCHAR(200)), 48),
    ('lenovo-legion-5', 'Lenovo Legion 5', 'Lenovo', 'laptops', 'Игровой ноутбук 16" 165 Гц, RTX 4060 и Ryzen 7.', 119990, 12, CAST(NULL AS VARCHAR(200)), 62),
    ('hp-pavilion-15', 'HP Pavilion 15', 'HP', 'laptops', 'Ноутбук для дома и учёбы: Core i5, 16 ГБ, SSD 512 ГБ.', 54990, 0, CAST(NULL AS VARCHAR(200)), 50),
    ('acer-aspire-5', 'Acer Aspire 5', 'Acer', 'laptops', 'Надёжный ноутбук 15,6" Full HD по доступной цене.', 42990, 10, CAST(NULL AS VARCHAR(200)), 47),
    ('surface-laptop-7', 'Microsoft Surface Laptop 7', 'Microsoft', 'laptops', 'Snapdragon X Elite, сенсорный экран 13,8" и до 20 часов работы.', 134990, 0, CAST(NULL AS VARCHAR(200)), 44),
    ('ipad-10', 'iPad (10-го поколения)', 'Apple', 'tablets', 'Экран 10,9", чип A14 Bionic, USB-C и Touch ID.', 39990, 10, CAST(NULL AS VARCHAR(200)), 74),
    ('ipad-pro-m4', 'iPad Pro M4', 'Apple', 'tablets', 'Самый тонкий iPad: Ultra Retina XDR OLED 11" и чип M4.', 129990, 0, CAST(NULL AS VARCHAR(200)), 66),
    ('ipad-mini-7', 'iPad mini', 'Apple', 'tablets', 'Компактный планшет 8,3" с чипом A17 Pro и Apple Pencil Pro.', 59990, 0, CAST(NULL AS VARCHAR(200)), 58),
    ('galaxy-tab-s10', 'Samsung Galaxy Tab S10+', 'Samsung', 'tablets', 'AMOLED 12,4", стилус S Pen в комплекте и защита IP68.', 94990, 10, CAST(NULL AS VARCHAR(200)), 52),
    ('xiaomi-pad-7', 'Xiaomi Pad 7', 'Xiaomi', 'tablets', 'Экран 11,2" 3.2K 144 Гц и Snapdragon 7+ Gen 3.', 32990, 0, CAST(NULL AS VARCHAR(200)), 49),
    ('apple-watch-ultra-2', 'Apple Watch Ultra 2', 'Apple', 'watches', 'Титановый корпус 49 мм, двухчастотный GPS и до 36 часов работы.', 79990, 0, CAST(NULL AS VARCHAR(200)), 70),
    ('apple-watch-se', 'Apple Watch SE', 'Apple', 'watches', 'Все главные функции Apple Watch по доступной цене.', 24990, 10, CAST(NULL AS VARCHAR(200)), 66),
    ('galaxy-watch-ultra', 'Samsung Galaxy Watch Ultra', 'Samsung', 'watches', 'Титановые часы 47 мм для спорта и путешествий.', 54990, 15, CAST(NULL AS VARCHAR(200)), 48),
    ('garmin-forerunner-265', 'Garmin Forerunner 265', 'Garmin', 'watches', 'Беговые часы с AMOLED-экраном, GPS и планами тренировок.', 44990, 0, CAST(NULL AS VARCHAR(200)), 45),
    ('xiaomi-smart-band-9', 'Xiaomi Smart Band 9', 'Xiaomi', 'watches', 'Фитнес-браслет: AMOLED 1,62", пульс, сон и 21 день работы.', 3490, 0, CAST(NULL AS VARCHAR(200)), 68),
    ('huawei-watch-gt-5', 'Huawei Watch GT 5', 'Huawei', 'watches', 'Стильные часы с автономностью до 14 дней.', 22990, 12, CAST(NULL AS VARCHAR(200)), 44),
    ('airpods-4', 'AirPods 4', 'Apple', 'audio', 'Новая форма, чип H2, пространственный звук и чехол USB-C.', 14990, 0, CAST(NULL AS VARCHAR(200)), 86),
    ('airpods-max', 'AirPods Max', 'Apple', 'audio', 'Полноразмерные наушники с шумоподавлением и Hi-Fi звуком.', 54990, 10, CAST(NULL AS VARCHAR(200)), 56),
    ('sony-wf-1000xm5', 'Sony WF-1000XM5', 'Sony', 'audio', 'Флагманские TWS-наушники с лучшим шумоподавлением Sony.', 24990, 10, CAST(NULL AS VARCHAR(200)), 58),
    ('jbl-flip-6', 'JBL Flip 6', 'JBL', 'audio', 'Портативная колонка с защитой IP67 и мощным басом.', 9990, 15, CAST(NULL AS VARCHAR(200)), 72),
    ('jbl-charge-5', 'JBL Charge 5', 'JBL', 'audio', 'Колонка с батареей на 20 часов и функцией power bank.', 14990, 0, CAST(NULL AS VARCHAR(200)), 60),
    ('marshall-emberton-2', 'Marshall Emberton II', 'Marshall', 'audio', 'Колонка в фирменном стиле Marshall, 30+ часов работы.', 15990, 0, CAST(NULL AS VARCHAR(200)), 50),
    ('bose-qc-ultra', 'Bose QuietComfort Ultra', 'Bose', 'audio', 'Наушники с пространственным звуком и мощным шумоподавлением.', 39990, 12, CAST(NULL AS VARCHAR(200)), 47),
    ('homepod-mini', 'Apple HomePod mini', 'Apple', 'audio', 'Умная колонка с Siri и объёмным звуком.', 9990, 0, CAST(NULL AS VARCHAR(200)), 46),
    ('ps5-slim', 'Sony PlayStation 5 Slim', 'Sony', 'gaming', 'Консоль нового поколения: SSD 1 ТБ, 4K и дисковод Blu-ray.', 62990, 8, CAST(NULL AS VARCHAR(200)), 99),
    ('ps5-dualsense', 'Геймпад DualSense', 'Sony', 'gaming', 'Беспроводной контроллер PS5 с адаптивными триггерами.', 6990, 0, CAST(NULL AS VARCHAR(200)), 88),
    ('ps-portal', 'PlayStation Portal', 'Sony', 'gaming', 'Портативное устройство для игры в PS5 по Wi-Fi, экран 8".', 21990, 0, CAST(NULL AS VARCHAR(200)), 63),
    ('xbox-series-x', 'Xbox Series X', 'Microsoft', 'gaming', 'Самая мощная Xbox: 12 терафлопс, 4K 120 FPS, SSD 1 ТБ.', 59990, 10, CAST(NULL AS VARCHAR(200)), 80),
    ('xbox-series-s', 'Xbox Series S', 'Microsoft', 'gaming', 'Компактная полностью цифровая консоль, 512 ГБ.', 32990, 12, CAST(NULL AS VARCHAR(200)), 77),
    ('xbox-controller', 'Геймпад Xbox Wireless', 'Microsoft', 'gaming', 'Беспроводной контроллер для Xbox, ПК и смартфонов.', 5490, 0, CAST(NULL AS VARCHAR(200)), 70),
    ('switch-oled', 'Nintendo Switch OLED', 'Nintendo', 'gaming', 'Гибридная консоль с OLED-экраном 7": играйте дома и в дороге.', 34990, 0, CAST(NULL AS VARCHAR(200)), 85),
    ('switch-lite', 'Nintendo Switch Lite', 'Nintendo', 'gaming', 'Лёгкая портативная консоль для игр в дороге.', 19990, 10, CAST(NULL AS VARCHAR(200)), 69),
    ('steam-deck-oled', 'Steam Deck OLED', 'Valve', 'gaming', 'Портативный игровой ПК: библиотека Steam в руках, OLED 7,4".', 54990, 0, CAST(NULL AS VARCHAR(200)), 74),
    ('meta-quest-3', 'Meta Quest 3', 'Meta', 'gaming', 'VR-шлем смешанной реальности, 128 ГБ.', 49990, 10, CAST(NULL AS VARCHAR(200)), 65),
    ('logitech-g-pro-x', 'Мышь Logitech G Pro X Superlight', 'Logitech', 'gaming', 'Беспроводная игровая мышь весом 63 г, сенсор HERO 25K.', 11990, 15, CAST(NULL AS VARCHAR(200)), 61),
    ('razer-blackwidow', 'Клавиатура Razer BlackWidow V4', 'Razer', 'gaming', 'Механическая игровая клавиатура с RGB-подсветкой.', 13990, 0, CAST(NULL AS VARCHAR(200)), 54),
    ('hyperx-cloud-3', 'Гарнитура HyperX Cloud III', 'HyperX', 'gaming', 'Игровая гарнитура с объёмным звуком и съёмным микрофоном.', 8990, 10, CAST(NULL AS VARCHAR(200)), 57),
    ('apple-pencil-pro', 'Apple Pencil Pro', 'Apple', 'accessories', 'Стилус с жестом сжатия, тактильным откликом и гироскопом.', 11990, 0, CAST(NULL AS VARCHAR(200)), 55),
    ('magsafe-charger', 'Зарядка MagSafe', 'Apple', 'accessories', 'Магнитная беспроводная зарядка для iPhone до 25 Вт.', 4490, 0, CAST(NULL AS VARCHAR(200)), 58),
    ('mx-master-3s', 'Мышь Logitech MX Master 3S', 'Logitech', 'accessories', 'Эргономичная мышь для работы с тихими кнопками.', 8990, 10, CAST(NULL AS VARCHAR(200)), 53),
    ('magic-keyboard', 'Apple Magic Keyboard', 'Apple', 'accessories', 'Беспроводная клавиатура с Touch ID для Mac.', 13990, 0, CAST(NULL AS VARCHAR(200)), 42),
    ('samsung-t7-ssd', 'SSD Samsung T7 1 ТБ', 'Samsung', 'accessories', 'Портативный SSD со скоростью до 1050 МБ/с.', 8490, 12, CAST(NULL AS VARCHAR(200)), 49)
) AS v(slug, name, brand, category, description, price, discount, image, popularity)
JOIN categories c ON c.slug = v.category
WHERE NOT EXISTS (SELECT 1 FROM app_seed WHERE name = 'catalog-v2') AND NOT EXISTS (SELECT 1 FROM products p WHERE p.slug = v.slug);

INSERT INTO inventory (product_id, sku, quantity, min_level)
SELECT p.id, v.sku, v.quantity, v.min_level FROM (VALUES
    ('iphone-16-pro-max', 'SZ-0020', 6, 3),
    ('iphone-15', 'SZ-0021', 15, 5),
    ('iphone-16e', 'SZ-0022', 12, 4),
    ('galaxy-s25-ultra', 'SZ-0023', 7, 3),
    ('galaxy-a55', 'SZ-0024', 20, 5),
    ('galaxy-z-flip6', 'SZ-0025', 5, 2),
    ('galaxy-z-fold6', 'SZ-0026', 3, 2),
    ('pixel-9-pro', 'SZ-0027', 6, 3),
    ('redmi-note-14-pro', 'SZ-0028', 25, 6),
    ('oneplus-13', 'SZ-0029', 6, 3),
    ('nothing-phone-3a', 'SZ-0030', 10, 4),
    ('honor-magic7-pro', 'SZ-0031', 5, 2),
    ('macbook-pro-14-m4', 'SZ-0032', 5, 2),
    ('macbook-air-15-m3', 'SZ-0033', 6, 2),
    ('asus-rog-zephyrus-g14', 'SZ-0034', 4, 2),
    ('dell-xps-13', 'SZ-0035', 4, 2),
    ('lenovo-legion-5', 'SZ-0036', 5, 2),
    ('hp-pavilion-15', 'SZ-0037', 8, 3),
    ('acer-aspire-5', 'SZ-0038', 9, 3),
    ('surface-laptop-7', 'SZ-0039', 3, 2),
    ('ipad-10', 'SZ-0040', 14, 4),
    ('ipad-pro-m4', 'SZ-0041', 4, 2),
    ('ipad-mini-7', 'SZ-0042', 7, 3),
    ('galaxy-tab-s10', 'SZ-0043', 5, 2),
    ('xiaomi-pad-7', 'SZ-0044', 10, 3),
    ('apple-watch-ultra-2', 'SZ-0045', 5, 2),
    ('apple-watch-se', 'SZ-0046', 12, 4),
    ('galaxy-watch-ultra', 'SZ-0047', 5, 2),
    ('garmin-forerunner-265', 'SZ-0048', 6, 2),
    ('xiaomi-smart-band-9', 'SZ-0049', 40, 10),
    ('huawei-watch-gt-5', 'SZ-0050', 8, 3),
    ('airpods-4', 'SZ-0051', 20, 6),
    ('airpods-max', 'SZ-0052', 4, 2),
    ('sony-wf-1000xm5', 'SZ-0053', 8, 3),
    ('jbl-flip-6', 'SZ-0054', 18, 5),
    ('jbl-charge-5', 'SZ-0055', 10, 3),
    ('marshall-emberton-2', 'SZ-0056', 6, 2),
    ('bose-qc-ultra', 'SZ-0057', 4, 2),
    ('homepod-mini', 'SZ-0058', 10, 3),
    ('ps5-slim', 'SZ-0059', 10, 3),
    ('ps5-dualsense', 'SZ-0060', 30, 8),
    ('ps-portal', 'SZ-0061', 6, 2),
    ('xbox-series-x', 'SZ-0062', 6, 2),
    ('xbox-series-s', 'SZ-0063', 10, 3),
    ('xbox-controller', 'SZ-0064', 25, 6),
    ('switch-oled', 'SZ-0065', 9, 3),
    ('switch-lite', 'SZ-0066', 12, 4),
    ('steam-deck-oled', 'SZ-0067', 5, 2),
    ('meta-quest-3', 'SZ-0068', 5, 2),
    ('logitech-g-pro-x', 'SZ-0069', 15, 4),
    ('razer-blackwidow', 'SZ-0070', 8, 3),
    ('hyperx-cloud-3', 'SZ-0071', 12, 4),
    ('apple-pencil-pro', 'SZ-0072', 10, 3),
    ('magsafe-charger', 'SZ-0073', 20, 5),
    ('mx-master-3s', 'SZ-0074', 12, 4),
    ('magic-keyboard', 'SZ-0075', 6, 2),
    ('samsung-t7-ssd', 'SZ-0076', 14, 4)
) AS v(slug, sku, quantity, min_level)
JOIN products p ON p.slug = v.slug
WHERE NOT EXISTS (SELECT 1 FROM app_seed WHERE name = 'catalog-v2') AND NOT EXISTS (SELECT 1 FROM inventory i WHERE i.product_id = p.id)
  AND NOT EXISTS (SELECT 1 FROM inventory i WHERE i.sku = v.sku);

-- photos: runs on every start, but only fills a missing photo or replaces an old placeholder name (*.png);
-- a photo uploaded in the admin panel (/uploads/...) is never touched
UPDATE products SET image = slug || '.jpg'
WHERE slug IN ('acer-aspire-5', 'airpods-4', 'airpods-max', 'airpods-pro-2', 'airtag', 'apple-watch-se', 'apple-watch-series-10', 'apple-watch-ultra-2', 'asus-rog-zephyrus-g14', 'bose-qc-ultra', 'charger-20w', 'dell-xps-13', 'galaxy-a55', 'galaxy-buds-3-pro', 'galaxy-s25', 'galaxy-s25-ultra', 'galaxy-tab-s10', 'galaxy-watch-7', 'galaxy-watch-ultra', 'galaxy-z-flip6', 'galaxy-z-fold6', 'garmin-forerunner-265', 'homepod-mini', 'huawei-watch-gt-5', 'hyperx-cloud-3', 'ipad-10', 'ipad-air', 'ipad-mini-7', 'ipad-pro-m4', 'iphone-15', 'iphone-16', 'iphone-16-case', 'iphone-16-pro', 'iphone-16-pro-max', 'iphone-16e', 'jbl-charge-5', 'lenovo-legion-5', 'macbook-air-m4', 'macbook-pro-14-m4', 'magic-keyboard', 'nothing-phone-3a', 'oneplus-13', 'pixel-9', 'pixel-9-pro', 'ps-portal', 'ps5-dualsense', 'ps5-slim', 'razer-blackwidow', 'redmi-note-14-pro', 'samsung-t7-ssd', 'steam-deck-oled', 'surface-laptop-7', 'switch-lite', 'switch-oled', 'usb-c-cable-1m', 'xbox-series-s', 'xbox-series-x', 'xiaomi-14t', 'xiaomi-pad-7', 'xiaomi-smart-band-9',
    'ideapad-slim-5', 'hp-pavilion-15', 'macbook-air-15-m3', 'honor-magic7-pro', 'sony-wh-1000xm5', 'sony-wf-1000xm5', 'jbl-flip-6', 'marshall-emberton-2', 'screen-protector', 'power-bank', 'magsafe-charger', 'apple-pencil-pro', 'xbox-controller', 'meta-quest-3', 'logitech-g-pro-x', 'mx-master-3s')
  AND (image IS NULL OR (image NOT LIKE '/%' AND image NOT LIKE '%.jpg'));

INSERT INTO app_seed (name)
SELECT 'catalog-v2' WHERE NOT EXISTS (SELECT 1 FROM app_seed WHERE name = 'catalog-v2');
