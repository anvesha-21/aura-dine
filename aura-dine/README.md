# Aura Dine

**Aura Dine** is a 100% pure-vegetarian fine-dining restaurant management system. It covers customer accounts with VIP tiers, a live five-table floor grid, and a zero-wait digital menu with cart and instant ordering.

Visual theme: Obsidian black, charcoal surfaces, culinary orange for actions, metallic gold for headings, borders and VIP badges, and crisp white sections for contrast.

---

## Tech Stack

| Layer        | Technology                                                       |
|--------------|------------------------------------------------------------------|
| Language     | Java 8+ (lambdas, streams, `java.time`)                          |
| Web tier     | Servlets 4.0 (`javax.servlet`), JSP 2.3, JSP Expression Language not used so that all JSP scripting elements are visible |
| IoC / DI     | Spring Framework 5.3 (`spring-context`), `@Service`, `@Autowired`, `@ComponentScan` |
| Build        | Maven, packaged as a WAR                                         |
| Frontend     | HTML5, CSS3, Bootstrap 5.3 (CDN), vanilla JavaScript             |
| Server       | Apache Tomcat 9 (or any Servlet 4.0 / JSP 2.3 container)         |

---

## Features

**Customer authentication**
- Sign-up validations: name at most 20 characters, password at least 8 characters, phone number exactly 10 digits and unique.
- Auto-generated customer IDs starting at `CUST-101`.
- Login and logout through `HttpSession`. Session ID rotates on login to prevent session fixation.
- A remember-me cookie (`auraDineLastPhone`) pre-fills the phone number on the login page.
- An `AuthFilter` protects member-only paths (`/cart`, `/order`, `/tables`, `/vip`).

**VIP classification (inheritance and streams)**
- `Customer` is the base class and `VIPCustomer extends Customer` with a `VipTier` (GOLD, PLATINUM).
- Tiers are awarded automatically from lifetime spend: Gold at ₹5,000 and Platinum at ₹15,000.
- VIP discounts apply at checkout: Gold 5%, Platinum 10%.
- `VipTier.forSpend()` and `CustomerService.getVipMembers()` use Java 8 streams and lambdas to filter and sort members.

**Live table reservation**
- Five physical tables are held in an `int[]` array, where `0 = Available` and `1 = Occupied`.
- The floor grid shows green and gold tiles for available tables and orange and red tiles for occupied ones.
- Ordering reserves a table automatically. Staff can release it when the guests leave.

**Zero-wait ordering**
- Pure-vegetarian menu with category filters (client-side JavaScript).
- Session-based cart: add, change quantity (up to 20), remove and clear.
- Checkout reserves the chosen table, applies the VIP discount, records spend and shows a confirmation.

---

## Architecture

The project follows MVC with a Spring-managed service layer.

```
Browser ──HTTP──► Servlets (Controllers)  ──► Spring Services (@Service)  ──► In-memory state
                       │                             │
                       ▼                             ▼
                 JSP Views (WEB-INF/views)     POJOs (model package)
```

- **Model**: POJOs with private fields, default constructors and getters/setters (`Customer`, `VIPCustomer`, `VipTier`, `MenuItem`, `CartItem`, `Order`).
- **View**: JSPs in `WEB-INF/views` (protected from direct browser access) plus public pages at the root. Shared `header.jspf` and `footer.jspf` partials.
- **Controller**: Servlets extend `BaseServlet`. Because Tomcat creates servlets, not Spring, `BaseServlet.init()` calls `autowireBean(this)` on the Spring context so `@Autowired` fields are injected.
- **Service**: Spring `@Service` beans hold the business rules (`CustomerService`, `TableService`, `MenuService`, `OrderService`).
- **Bootstrapping**: `AppContextListener` creates an `AnnotationConfigApplicationContext` from `AppConfig` on startup and stores it in the ServletContext under `auraDineContext`.

### JSP building blocks demonstrated

| Element | Where to find it |
|---------|------------------|
| Declarative `<%! %>` | `index.jsp` (`greeting()`, constants), `menu.jsp` (`cartTotal()`) |
| Scriptlet `<% %>`    | `index.jsp`, `login.jsp`, `menu.jsp`, `tables.jsp`, `vip.jsp` |
| Expression `<%= %>`  | Throughout all views |
| Directives and includes | `<%@ page %>`, `<%@ include %>` of the header and footer partials |

### Implicit objects used

- `request`: attributes forwarded from servlets, parameters and cookies (`login.jsp`).
- `response`: custom header in `index.jsp`.
- `session`: `isNew()` for welcome messages and the logged-in customer (all pages).
- `out`: `out.println` for a render-time comment in `index.jsp`.
- `application`: fetches the Spring context and application name.

---

## Project Structure

```
aura-dine/
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/auradine/
    │   ├── config/      AppConfig.java, AppContextListener.java
    │   ├── controller/  BaseServlet, AuthServlet, MenuServlet, CartServlet,
    │   │                OrderServlet, TableServlet, VipServlet
    │   ├── filter/      AuthFilter.java
    │   ├── model/       Customer, VIPCustomer, VipTier, MenuItem, CartItem, Order
    │   ├── service/     CustomerService, TableService, MenuService, OrderService
    │   └── util/        HtmlUtil.java
    └── webapp/
        ├── WEB-INF/
        │   ├── web.xml
        │   └── views/   menu.jsp, tables.jsp, order.jsp, vip.jsp,
        │                partials/header.jspf, partials/footer.jspf
        ├── index.jsp, login.jsp, signup.jsp
        ├── css/style.css
        ├── js/app.js
        └── img/dishes/  dish photos (see below)
```

---

## Setup and Running

### Prerequisites
- JDK 8 or newer (JDK 11 or 17 recommended)
- Apache Maven 3.6+
- Apache Tomcat 9.x (Servlet 4.0 / JSP 2.3)

### 1. Add dish photos
The menu references images in `src/main/webapp/img/dishes/`:
`paneer-tikka.jpg`, `dal-makhani.jpg`, `risotto.jpg`, `biryani.jpg`, `kebab.jpg`, `broccoli.jpg`, `naan.jpg`, `kulfi.jpg`.

Download high-resolution food photography from [Unsplash](https://unsplash.com) (search for the dish name), save each one under the matching filename, and place it in that folder. Until then, each card shows a gold dish-name tile instead of a broken image. Respect the Unsplash licence terms when you use the photos.

### 2. Build the WAR
```bash
mvn clean package
```
This produces `target/aura-dine.war`.

### 3. Deploy
Either copy the WAR into Tomcat's `webapps/` folder:
```bash
cp target/aura-dine.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/startup.sh
```
Or run it from an IDE such as Eclipse or IntelliJ by adding Tomcat as a server and deploying the module.

### 4. Open the app
Visit **http://localhost:8080/aura-dine/**

Sign up with a 10-digit phone number and an 8+ character password. Customer IDs are issued from `CUST-101` upward.

---

## Routes

| Path | Method | Purpose | Access |
|------|--------|---------|--------|
| `/index.jsp` | GET | Home page | Public |
| `/login.jsp`, `/signup.jsp` | GET | Auth forms | Public |
| `/auth` | POST | `action=signup` or `action=login` | Public |
| `/auth?action=logout` | GET | End session | Public |
| `/menu` | GET | Browse the menu | Public |
| `/cart` | POST | `add`, `update`, `remove`, `clear` | Member |
| `/order` | POST | Place order (`table` parameter) | Member |
| `/tables` | GET | Floor grid | Member |
| `/tables` | POST | `reserve` or `release` a table | Member |
| `/vip` | GET | VIP dashboard | Member |

---

## Notes and Limitations

This is a demonstration-grade application with the following known limits:

- **Storage is in memory.** Customers, orders and table states reset when the server restarts. Replace the `synchronized` collections in the services with a JPA/Hibernate repository and a database for production.
- **Passwords are stored in plain text.** Hash them with BCrypt (`spring-security-crypto` provides this) before any real use.
- **No CSRF protection.** Add a token to forms, or Spring Security, before exposing the app publicly.
- **Single-node state.** The table grid and order list live in one JVM. Clustering would need a shared store.
- **Currency** is set to Indian Rupees (₹). Change `HtmlUtil.money()` to use another currency.

---

## Pushing to GitHub

```bash
cd aura-dine
git init
git add .
git commit -m "Initial commit: Aura Dine restaurant management system"
git branch -M main
git remote add origin https://github.com/<your-username>/aura-dine.git
git push -u origin main
```

---

## Licence

Application code is provided for educational and demonstration purposes. Photography is subject to the [Unsplash Licence](https://unsplash.com/license).
