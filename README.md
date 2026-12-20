# SmartZone — интернет-магазин электроники

Финальный проект по Java: **Spring Boot 3, Spring Security, JdbcTemplate, H2, Thymeleaf, HTML/CSS/JS**.

**Репозиторий GitHub:** https://github.com/turdumatovashamsiya-prog/smartzone

**Автор:** Turdumatova Shamsiia, группа COMCEH25, Ala-Too International University.

## Предметная область

SmartZone продаёт смартфоны, ноутбуки, планшеты, часы, аудио и аксессуары в Кыргызстане (цены в сомах).

- **Покупатель** регистрируется по e-mail. Он смотрит каталог и акции, добавляет товары в корзину и избранное,
  применяет промокод и оформляет заказ. В личном кабинете он видит свои заказы и их статусы, может отменить новый
  заказ, сохраняет адреса доставки, меняет личные данные и пароль, оставляет отзывы на купленные товары.
- **Администратор** входит через отдельную вкладку «Администратор». Он управляет товарами (цена, скидка, фото),
  категориями, складом, заказами и их статусами, промокодами и клиентами. Ещё ему доступны дашборд и аналитика
  продаж; все цифры считаются SQL-запросами по базе.

Интерфейс есть на русском (по умолчанию), кыргызском и английском (`?lang=ru|ky|en`), со светлой и тёмной темой.

## Запуск

Нужен JDK 17 или новее. Maven ставить не обязательно: в проекте есть Maven Wrapper.

```bash
mvn spring-boot:run
```

или без установленного Maven:

```bash
./mvnw spring-boot:run
```

Сайт открывается на http://localhost:8080, первой показывается страница входа.
В IntelliJ IDEA: Open → `pom.xml` → Open as Project, затем запустите `SmartZoneApplication`.

База H2 хранится в файле `./data/smartzone.mv.db` и сохраняет данные между перезапусками.
Чтобы начать с чистой базы, остановите приложение и удалите папку `data/`.

Тесты запускаются так:

```bash
./mvnw test
```

## Учётные записи

| Роль          | E-mail               | Пароль        | Куда попадает после входа |
|---------------|----------------------|---------------|---------------------------|
| Администратор | `admin@smartzone.kg` | `Admin#2026`  | `/admin`                  |
| Покупатель    | `client@example.com` | `Client#2026` | `/` (магазин)             |
| Покупатель    | `aida@example.com`   | `Client#2026` | `/`                       |
| Покупатель    | `timur@example.com`  | `Client#2026` | `/`                       |

Покупателей и 18 демо-заказов создаёт `DataInitializer`, когда `smartzone.demo.enabled=true`.
Регистрация всегда создаёт роль `USER`. Покупатель, который входит на вкладке «Администратор», получает отказ,
а запрос покупателя к `/admin/**` возвращает 403.

Промокоды: `NEWYEAR10` (−10 %, до 10.01.2027) и `WELCOME500` (−500 сом).

## Файлы конфигурации и базы

| Файл | Назначение |
|------|------------|
| `src/main/resources/application.properties` | порт, H2, кодировка, администратор, демо-режим, папка загрузок |
| `src/main/resources/schema.sql` | все таблицы (`CREATE TABLE IF NOT EXISTS`), связи и ограничения |
| `src/main/resources/data.sql` | начальные данные: 7 категорий, 76 товаров (в том числе 13 игровых), склад, 2 промокода. Блок `catalog-v2` добавляет новые товары и в уже существующую базу, не трогая старые данные |
| `src/test/resources/application-test.properties` | тесты работают на отдельной H2 в памяти |

## Архитектура

```
controller (+ controller.admin)   веб-слой: принимает запрос, вызывает сервис, выбирает шаблон
        ↓
service                           бизнес-логика, валидация, собственные исключения (@Service, @Transactional)
        ↓
dao (интерфейсы)                  абстракция операций с базой: CrudDao<T, ID>, ProductDao, OrderDao…
        ↓
dao.jdbc (реализации)             JdbcTemplate + RowMapper
        ↓
H2
```

Остальные пакеты:
- `model` — сущности;
- `dto` — формы и отчёты;
- `exception` — собственные исключения;
- `security` — Spring Security, BCrypt, обработчики входа;
- `config` — начальные данные и раздача загруженных фото.

Все зависимости внедряются через конструктор (Constructor Injection), полей с `@Autowired` нет.

### Сущности и связи

| Связь | Где |
|-------|-----|
| 1:N | `User` → `Order`, `User` → `Address`, `Category` → `Product`, `Order` → `OrderItem`, `Order` → `OrderStatusChange` |
| N:M | `Order` ↔ `Product` через `order_items`; `User` ↔ `Product` через `reviews` (класс `Review`), `wishlist_items` и `cart_items` |

Поля сущностей `private`. Сеттеры проверяют значения (например, `Product.setStock(-1)` и `Review.setRating(6)`
выбрасывают исключение). В классах переопределены `equals`, `hashCode` и `toString`.
Переходы статусов заказа описаны в enum `OrderStatus` (`canChangeTo`, `next`, `isFinal`).

### Важные бизнес-правила

- Остаток уменьшается атомарно: `UPDATE … SET quantity = quantity - ? WHERE quantity >= ?`. Два покупателя не
  смогут купить одну и ту же последнюю единицу.
- При отмене заказа товары возвращаются на склад ровно один раз. Это гарантирует флаг `orders.stock_restored`:
  `UPDATE orders SET stock_restored = TRUE WHERE id = ? AND stock_restored = FALSE`.
- Статус меняется только по шагам: Новый → Подтверждён → Отправлен → Доставлен. Отменить заказ можно до доставки.
  Покупатель отменяет заказ только в статусе «Новый».
- Промокод не суммируется со скидкой на товар. Доставка бесплатная от 50 000 сом, иначе 300 сом.
- Отзыв может оставить только тот, кто купил товар; один отзыв на товар, повторная отправка обновляет его.
- Категорию с товарами удалить нельзя. Товар, который уже есть в заказах, не удаляется, а скрывается.
- Отменённые заказы не входят в выручку и аналитику.

## Endpoint'ы

### Вход и регистрация (открыты всем)

| Метод | URL | Описание |
|-------|-----|----------|
| GET | `/login`, `/login?portal=admin` | вход покупателя / администратора |
| POST | `/login` | проверка e-mail и пароля (Spring Security) |
| GET, POST | `/register` | регистрация покупателя |
| POST | `/logout` | выход |
| GET | `/access-denied` | страница 403 |

### Магазин (после входа)

| Метод | URL | Описание |
|-------|-----|----------|
| GET | `/` | главная |
| GET | `/catalog` | каталог: фильтры `category`, `brands`, `q`, `minPrice`, `maxPrice`, `sort` |
| GET | `/deals` | товары со скидкой |
| GET | `/product/{slug}` | карточка товара, рейтинг и отзывы |
| POST | `/product/{slug}/review` | отзыв и оценка (только купившим) |
| GET | `/info/{topic}` | «О нас», «Контакты», доставка и др. |
| POST | `/subscribe` | подписка на новости |

### Корзина и заказ (роль USER)

| Метод | URL | Описание |
|-------|-----|----------|
| GET | `/cart` | корзина |
| POST | `/cart/add`, `/cart/update`, `/cart/remove` | изменить корзину |
| POST | `/cart/promo`, `/cart/promo/remove` | промокод |
| GET, POST | `/checkout` | оформление заказа |
| GET | `/checkout/success/{number}` | заказ принят |

### Личный кабинет (роль USER)

| Метод | URL | Описание |
|-------|-----|----------|
| GET | `/account` | профиль: личные данные и смена пароля |
| POST | `/account/profile` | сохранить личные данные |
| POST | `/account/password` | смена пароля |
| GET | `/account/orders` | история заказов |
| GET | `/account/orders/{number}` | детали, статус, история статусов |
| POST | `/account/orders/{number}/cancel` | отмена нового заказа |
| GET, POST | `/account/addresses` | адреса доставки |
| POST | `/account/addresses/{id}/default`, `/account/addresses/{id}/delete` | основной адрес / удалить |
| GET | `/account/reviews` | мои отзывы |
| POST | `/account/reviews/{id}/delete` | удалить отзыв |
| GET | `/wishlist` | избранное |
| POST | `/wishlist/toggle` | добавить или убрать из избранного |

### Админ-панель (роль ADMIN)

| Метод | URL | Описание |
|-------|-----|----------|
| GET | `/admin` | дашборд: выручка, заказы, клиенты, товары, график, статусы, последние заказы |
| GET | `/admin/analytics?days=7\|30\|90\|365` | аналитика: выручка по дням и месяцам, топ товаров, категории |
| GET | `/admin/products?q=&category=` | товары |
| GET | `/admin/products/new`, `/admin/products/{id}/edit` | форма товара |
| POST | `/admin/products/save` | создать или изменить (с загрузкой фото) |
| POST | `/admin/products/{id}/price` | быстро изменить цену и скидку |
| POST | `/admin/products/{id}/delete` | удалить (или скрыть, если товар есть в заказах) |
| GET | `/admin/categories` | категории |
| POST | `/admin/categories/save`, `/admin/categories/{id}/delete` | CRUD категорий |
| GET | `/admin/inventory?low=true` | склад, фильтр «заканчивается» |
| POST | `/admin/inventory/{id}`, `/admin/inventory/{id}/receive` | задать остаток и минимум / приёмка |
| GET | `/admin/orders?status=&q=` | заказы |
| GET | `/admin/orders/{id}` | заказ |
| POST | `/admin/orders/{id}/status` | сменить статус (отмена возвращает товар на склад) |
| GET | `/admin/customers?q=`, `/admin/customers/{id}` | клиенты и их заказы |
| POST | `/admin/customers/{id}/enabled` | заблокировать / разблокировать |
| GET | `/admin/discounts`, `/admin/discounts/new`, `/admin/discounts/{id}/edit` | промокоды |
| POST | `/admin/discounts/save`, `/admin/discounts/{id}/delete` | CRUD промокодов |
| GET | `/admin/settings` | настройки администратора |
| POST | `/admin/settings/password` | сменить пароль администратора |

## Тесты

`./mvnw test` запускает 25 тестов:

| Класс | Что проверяет |
|-------|---------------|
| `DomainModelTest` | переходы статусов, инкапсуляция и валидация в сеттерах, `equals`/`hashCode` |
| `PricingServiceTest` | скидка на товар, доставка, промокоды (процент и сумма) |
| `ShopFlowIntegrationTest` | регистрация; заказ уменьшает склад; отмена возвращает его ровно один раз; переходы статусов; покупатель видит только свои заказы; отзывы только от покупателей; аналитика без отменённых заказов |
| `SecurityAndPagesTest` | вход открывается первым; вход по e-mail; редирект по роли; клиенту отказано во входе администратора; 403 на `/admin` для клиента; все страницы админки открываются |

## Фотографии товаров

Фото лежат в `src/main/resources/static/images/products/`. Источники:
- часть снимков взята с Wikimedia Commons под свободными лицензиями (CC BY, CC BY-SA, CC0), автор и лицензия каждого указаны в
  [`static/images/products/CREDITS.md`](src/main/resources/static/images/products/CREDITS.md);
- часть фото взята из каталогов производителей и магазинов (учебный проект, не для коммерческого использования);
- для нескольких товаров изображения нарисованы самим проектом.

Администратор может загрузить своё фото в «Админ → Товары → Изменить».

Подготовка к защите — в [DEFENSE.md](DEFENSE.md), загрузка на GitHub — в [GITHUB.md](GITHUB.md).
