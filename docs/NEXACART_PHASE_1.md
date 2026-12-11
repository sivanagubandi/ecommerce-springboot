# NexaCart — Phase 1 static audit and implementation architecture

Baseline: 059769711a25a10c495db4a0d578084283c8c8a5, from fix/stage-1-war-build. Scope: repository tree, Maven, CI, configuration, customer/admin controllers, cart controller and entities, DAOs, product service, selected JSPs and security integration tests. Static review only; no live database access, exhaustive browser testing or new vulnerability scan. Findings below distinguish confirmed code defects from risks and planned functionality.

## Confirmed findings
| ID | Priority | Evidence | Acceptance criterion |
|---|---|---|---|
| NC-001 | P0 | CartController stores shoppingCart in HttpSession | Cart survives logout, new session, restart and different device; isolated per authenticated customer |
| NC-002 | P0 | pom.xml uses Boot 2.7.18, javax APIs and Hibernate 5 integration | Migrate coherently to a release with verified current support; pass dependency and container scans |
| NC-003 | P1 | cartProductDao.getProductByCartID selects product WHERE id rather than product_id | Typed association query returns correct products on both databases |
| NC-004 | P1 | cartProductDao.getCartProducts uses HQL CART_PRODUCT, while entity name is CartProduct | Typed HQL query tested against real DB |
| NC-005 | P1 | CartProduct lacks quantity; Cart customer association is many-to-one without unique constraint | Positive quantity and exactly one active cart per customer enforced in DB |
| NC-006 | P1 | SecurityConfiguration redirects every successful login to the corresponding portal regardless of actual role | Role-aware login destination and clear account-switch flow; admin/customer isolation |
| NC-007 | P1 | AdminController category mutations accept unvalidated names; categoryDao deletes directly | Reject blank/oversized/duplicate names; handle referenced categories gracefully |
| NC-008 | P1 | ProductService update constructs detached replacement; POST update does not check existence | Update managed entity, return 404 for missing ID; preserve unrelated associations |
| NC-009 | P1 | UserController registration check then insert is non-atomic | Duplicate concurrent registration handled as validation error |
| NC-010 | P1 | UserController loads entire product list; no search/filter/pagination | Bounded paginated queries, validated sort and search |
| NC-011 | P1 | buy.jsp explicitly has no order placement/payment | Transactional demo checkout with stock validation and order history |
| NC-012 | P2 | index.jsp nested HTML documents, missing logo asset in tree, old Perishable Shop branding, mixed Thymeleaf/JSP attributes, multiple CDN libraries | Valid accessible responsive NexaCart UI, local assets and no broken navigation |
| NC-013 | P2 | displayCustomers.jsp has Delete header without action | Remove misleading header or implement authorized audited action |
| NC-014 | P1 | ci.yml only triggers push on main/fix/** and PR to main; feature branch excluded | CI runs on feature branch and PR to repair branch |
| NC-015 | P1 | Docker smoke checks only login/register; MockMvc security tests do not render browser pages | Browser journeys for customer/admin, XSS, CRUD, cart and checkout |
| NC-016 | P1 | application.properties defaults to Hibernate update | Versioned additive migrations, schema validation, backup/restore rehearsal |

## Risks to verify
Foreign key conflicts on product deletion, stale stock and concurrent updates, duplicate category records, registration race behavior, all JSP escaping contexts, third-party image availability and rights, actual PostgreSQL schema and sequence ownership, historical credential exposure, dependency scan coverage (including WAR libraries, frontend and runtime image), login rate limiting, CSRF for SPA, accessibility and mobile layout. No SQL injection exploit established: inspected userDao uses bound parameters. Do not claim the previous scanner pass proves security. Remove tracked compiled test class and obsolete Jenkins/wrapper artifacts after verification.

## Target architecture
Single deployable modular monolith: React + TypeScript + Vite frontend built into Spring Boot static assets, same-origin JSON REST API /api/v1, Spring Security session cookies (HttpOnly, Secure, SameSite) and CSRF tokens for mutations. No cross-origin JWT/localStorage requirement. Java 17 baseline; choose supported Boot version and required JDK after checking official lifecycle and compatibility. Spring Data JPA or JPA EntityManager, DTOs, Bean Validation, service-level transactions, consistent error responses. PostgreSQL primary, retain MySQL compatibility where tested. Docker multi-stage Node/Maven build, Render free tier, Aiven existing DB. Avoid extra paid infrastructure. Original NexaCart branding, navy/amber, no Amazon assets.

Modules: auth/accounts, catalog/categories/images, cart, wishlist, addresses, orders/inventory, reviews, admin analytics. Public read-only catalog; authenticated customer mutations; admin-only management. API DTOs never expose password hashes or accept customer identity/role from request body. Use parameter binding and allowlisted sort keys. Use original/licensed product images, fallback and lazy loading.

Data: preserve existing customer/category/product IDs and sequence. Inspect live schema read-only before migration. Reuse cart/cart_product only after checking existing rows and constraints; add quantity, unique customer cart, foreign keys and indexes. Add wishlist(customer,product), address, orders, order_item with price/name snapshots, inventory changes and review constraints. Money uses exact decimal or integer minor units with explicit INR conversion; existing integer prices must not be silently rescaled. Checkout locks inventory or uses atomic conditional updates, creates order and items, clears cart in one transaction; idempotency key prevents duplicate orders. Simulated payment only. No destructive DDL or production credentials in CI.

## Delivery gates
1. Enable feature CI, capture baseline, add failing regression tests for confirmed bugs.
2. Supported framework migration in one coherent commit; verify Jakarta, Hibernate, security and ID generation against disposable copy of schema.
3. Persistent cart and CRUD fixes; test ownership, concurrency, logout/relogin and restart.
4. Catalog REST API, React shell, original branding, accessible responsive UI, search/filter/pagination and licensed images.
5. Wishlist, addresses, simulated checkout, order history, inventory and reviews.
6. Admin dashboard with actual aggregates, CRUD and order state transitions.
7. Full unit/integration/browser/security tests, dependency and image scan, documentation and reproducible demo seed.
8. Backup Aiven, rehearse additive migrations on disposable DB, review PR into repair branch, deploy only after explicit approval and green checks. Keep existing URL, environment variables and database; rollback plan must account for schema compatibility. Main remains untouched.

No live deployment or data migration in Phase 1. Existing live service is an unsupported-framework synthetic-data demo, not production-ready. Resume claims must match implemented and verified functionality.
