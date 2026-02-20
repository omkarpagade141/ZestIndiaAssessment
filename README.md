# Products API

Spring Boot API for products and items with JWT auth. Roles: USER (read products/items), ADMIN (full CRUD).

**Run:** `./mvnw spring-boot:run` — uses H2 by default so no DB setup. For MySQL use profile `prod` (or `mysql` if you have it) and have `assessment_db` with user `root`/`root` on 3306.

Seeded users on first run: `admin` / `admin123`, `user` / `user123`. Or register: `POST /api/v1/auth/register` with `{"username","password","role"}` (role optional, default USER). Login: `POST /api/v1/auth/login` with `{"username","password"}`. Use the returned `accessToken` in header `Authorization: Bearer <token>` for product endpoints.

Base URL: `http://localhost:8080/api/v1`. Products: `GET /products` (paginated), `GET /products/{id}`, `GET /products/{id}/items`; create/update/delete are ADMIN-only. Docs and try-it UI: `http://localhost:8080/swagger-ui.html`.

**Tests:** `./mvnw test` (H2, no MySQL). **Docker:** `docker-compose up --build` runs app + DB.

Quick test with curl: register or login, then pass the token:
```bash
curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d '{"username":"admin","password":"admin123"}'
# copy accessToken from response, then:
curl -H "Authorization: Bearer YOUR_TOKEN" "http://localhost:8080/api/v1/products?page=0&size=5"
```
