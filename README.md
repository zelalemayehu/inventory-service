# Inventory Service

Spring Boot 4.2.0 · Java 21 · Maven · PostgreSQL · springdoc-openapi (Swagger UI)

Features
- **Register product** – `POST /api/products` (starts with 0 stock)
- **Buy product / GRN** – `POST /api/grns` → increases stock
- **Stock out / GIN** – `POST /api/gins` → decreases stock (409 when stock is insufficient)
- **Stock** – `GET /api/stocks`, `GET /api/stocks/product/{id}`, `GET /api/stocks/product/{id}/movements`

## Data model

```
Product 1──1 Stock 1──* StockMovement *──1 Grn 1──* GrnItem *──1 Product
                              │
                              └──────* ──1 Gin 1──* GinItem *──1 Product
```
- `Stock`: quantity on hand, weighted-average cost, reorder level, version.
- `StockMovement`: ledger row per GRN line (IN) / GIN line (OUT) with `balanceAfter`, linked to its `Grn` or `Gin`.

## Configuration (environment variables)

| Variable | Default | Notes |
|---|---|---|
| `DB_HOST` | `localhost` | |
| `DB_PORT` | `5432` | |
| `DB_NAME` | `inventory_db` | |
| `DB_USERNAME` | `postgres` | |
| `DB_PASSWORD` | *(none – required)* | app will not start without it |
| `SERVER_PORT` | `8080` | |
| `JPA_DDL_AUTO` | `update` | use `validate`/`none` in production |
| `JPA_SHOW_SQL` | `false` | |
| `SWAGGER_ENABLED` | `true` | set `false` in production |
| `JWT_SECRET` | *(none – required)* | at least 32 characters; keep it secret |
| `JWT_EXPIRATION_MINUTES` | `60` | token lifetime |
| `ADMIN_USERNAME` | `admin` | first admin, created only when no users exist |
| `ADMIN_PASSWORD` | *(none – required)* | at least 8 characters |

## Authentication & roles

`POST /api/auth/login` returns a JWT; send it as `Authorization: Bearer <token>`.

| Action | ADMIN | STOCK_USER |
|---|---|---|
| View products, stock, GRN, GIN | yes | yes |
| Record GRN / GIN | yes | yes |
| Register products | yes | no |
| Manage users (`/api/users`) | yes | no |

In Swagger UI, log in via `POST /api/auth/login`, click **Authorize** and paste the token.

## Run

```bash
cp .env.example .env          # edit DB_PASSWORD
docker compose up -d          # local PostgreSQL (optional)

export DB_PASSWORD=change_me
export JWT_SECRET=replace-with-a-random-string-of-at-least-32-characters
export ADMIN_PASSWORD=change_me_too
mvn spring-boot:run
```

Swagger UI: http://localhost:8080/swagger-ui.html  ·  OpenAPI JSON: http://localhost:8080/v3/api-docs

## Example flow

```bash
# 0. log in (first admin comes from ADMIN_USERNAME / ADMIN_PASSWORD)
TOKEN=$(curl -s -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"change_me_too"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')
# add  -H "Authorization: Bearer $TOKEN"  to every call below

# 1. register product
curl -X POST localhost:8080/api/products -H 'Content-Type: application/json' \
  -d '{"sku":"SKU-001","name":"USB Cable","unitPrice":4.50,"reorderLevel":10}'

# 2. receive stock (GRN)
curl -X POST localhost:8080/api/grns -H 'Content-Type: application/json' \
  -d '{"supplier":"ACME","items":[{"productId":1,"quantity":100,"unitCost":2.80}]}'

# 3. issue stock (GIN)
curl -X POST localhost:8080/api/gins -H 'Content-Type: application/json' \
  -d '{"recipient":"Customer A","reason":"Sale","items":[{"productId":1,"quantity":30}]}'

# 4. check stock (quantity 70, averageCost 2.8)
curl localhost:8080/api/stocks/product/1

# 5. see the ledger (GRN IN 100, GIN OUT 30)
curl localhost:8080/api/stocks/product/1/movements
```
