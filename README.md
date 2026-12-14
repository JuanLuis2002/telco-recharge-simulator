# telco-recharge-simulator

Technical interview challenge — **Analista de Desarrollo de Sistemas**, telecom sector.

A Spring Boot REST service that simulates prepaid line recharges (USD balance and data
packages) and network usage (calls, SMS, navigation), charging each operation against a
configurable tariff table.

> Versión en español: [`README_ES.md`](README_ES.md)

---

## What you receive

| Item | Detail |
|------|--------|
| Language | Java 21 (LTS) |
| Framework | Spring Boot 4.1.x (Spring Framework 7, Jakarta EE 11, Jackson 3) |
| Build | Maven (`./mvnw`) |
| Persistence | SQLite file (`./data/telco.db` locally, `/app/data/telco.db` in Docker) |
| Packaging | Multi-stage `Dockerfile` + `docker-compose.yml` with a named volume |
| Scope | Backend REST only — the frontend is yours |

Seeded data is available as soon as the application starts.

## Your assignment

1. **Find and fix the defects.** The service is not correct. There are at least four
   realistic, subtle defects spread across business logic, SQLite schema/queries,
   concurrency/transactions and input validation. Reproduce them, fix them, and prove
   each fix.
2. **Run and show it.** `docker compose up --build` must work, and `./mvnw test` must pass.
3. **Build the frontend.** Deliver a small UI over this API — customer lookup by id,
   document number or msisdn, recharge form (USD / MB / GB) and usage simulation
   (minutes, SMS, MB), showing the resulting balance.

Quality of the fix matters more than the volume of code: money must be handled correctly,
concurrent requests must not lose updates, and rejected operations must be recorded in a
consistent way.

## Run it

```bash
./mvnw test                # test suite
./mvnw spring-boot:run     # http://localhost:8080
```

```bash
docker compose up --build  # http://localhost:8080
docker compose down -v     # also drops the SQLite volume
```

## API

| Method | Path | Purpose |
|--------|------|---------|
| `GET` | `/api/customers/{customerId}` | customer with its lines and balances |
| `GET` | `/api/customers?documentNumber=…` | customer lookup by document number |
| `GET` | `/api/customers?msisdn=…` | customer lookup by line |
| `POST` | `/api/lines/{msisdn}/recharges` | recharge `BALANCE_USD`, `DATA_MB` or `DATA_GB` |
| `GET` | `/api/lines/{msisdn}/recharges` | recharge history |
| `POST` | `/api/lines/{msisdn}/transactions/simulate` | simulate `CALL_MIN`, `SMS`, `NAVIGATION_MB` |
| `GET` | `/api/lines/{msisdn}/transactions` | usage history |
| `GET` | `/api/tariffs` | configured tariffs |

### curl examples

```bash
# Customer with its lines and balances
curl -s localhost:8080/api/customers/1 | jq

# Lookup by document number or by line
curl -s "localhost:8080/api/customers?documentNumber=04512345-7" | jq
curl -s "localhost:8080/api/customers?msisdn=50370001111" | jq

# Recharge 5 USD
curl -s -X POST localhost:8080/api/lines/50370001111/recharges \
  -H 'Content-Type: application/json' \
  -d '{"rechargeType":"BALANCE_USD","amountInput":5.00}' | jq

# Recharge 2 GB (1 GB = 1024 MB)
curl -s -X POST localhost:8080/api/lines/50370001111/recharges \
  -H 'Content-Type: application/json' \
  -d '{"rechargeType":"DATA_GB","amountInput":2}' | jq

# Simulate 3 minutes of a call
curl -s -X POST localhost:8080/api/lines/50370001111/transactions/simulate \
  -H 'Content-Type: application/json' \
  -d '{"transactionType":"CALL_MIN","quantity":3}' | jq

# Simulate 1 SMS
curl -s -X POST localhost:8080/api/lines/50370001111/transactions/simulate \
  -H 'Content-Type: application/json' \
  -d '{"transactionType":"SMS","quantity":1}' | jq

# Simulate 150 MB of navigation
curl -s -X POST localhost:8080/api/lines/50370001111/transactions/simulate \
  -H 'Content-Type: application/json' \
  -d '{"transactionType":"NAVIGATION_MB","quantity":150}' | jq

# History
curl -s localhost:8080/api/lines/50370001111/recharges | jq
curl -s localhost:8080/api/lines/50370001111/transactions | jq
```

## Seed data

| msisdn | customer | line | balance_usd | data_mb |
|--------|----------|------|-------------|---------|
| `50370001111` | Ana Rivera (`04512345-7`, ACTIVE) | ACTIVE, primary | 10.50 | 2048 |
| `50370002222` | Ana Rivera (`04512345-7`, ACTIVE) | SUSPENDED | 2.00 | 512 |
| `50370003333` | Carlos Mejia (`06123456-3`, ACTIVE) | ACTIVE, primary | 0.75 | 100 |
| `50370004444` | Lucia Pineda (`07234567-1`, BLOCKED) | ACTIVE, primary | 5.00 | 1024 |
| `50370005555` | Carlos Mejia (`06123456-3`, ACTIVE) | ACTIVE | no balance record | — |

Tariffs: `CALL_MIN` **$0.15** per minute, `SMS` **$0.05** each, `NAVIGATION_MB`
**$0.01** per megabyte consumed outside the data package.

## Project layout

```
src/main/java/com/telco/recharge
├── config/      SQLite DataSource and settings
├── domain/      records and enums of the model
├── repository/  JDBC repositories
├── service/     recharge and usage simulation rules
├── support/     small helpers
└── web/         controllers, DTOs and error handling
src/main/resources/db
├── schema.sql   tables and indexes
└── data.sql     idempotent seed data
```

## Deliverables

- Fixes applied on your own fork, with the tests that prove them.
- The frontend, with instructions to run it next to this service.
- A short note describing what you found, how you reproduced each defect and what you changed.

Do not rewrite the project from scratch: work on top of it, keeping the API contract.

## Nota de defectos

Trabajo aplicado en la rama `develop` del fork.

### Error 1 — Conversion GB → MB incorrecta (negocio)

- **Que:** En recargas `DATA_GB` se multiplicaba por 1000 en lugar de 1024.
- **Repro:** `POST /api/lines/50370001111/recharges` con `{"rechargeType":"DATA_GB","amountInput":2}` (esperaba 2048 MB).
- **Fix:** Multiplicar por `1024` en `RechargeService`.
- **Prueba:** `convertsGigabytesUsing1024Megabytes`.

### Error 2 — Tarifa inactiva tomada como vigente (SQLite / consulta)

- **Que:** `RateTariffRepository` no filtraba `active = 1`; para `CALL_MIN` tomaba la fila inactiva a $0.50 en vez de $0.15.
- **Repro:** Simular llamada y comparar el cobro contra el tarifario activo.
- **Fix:** `WHERE … AND active = 1`.
- **Prueba:** `consumesMinutesFromTheBalance`.

### Error 3 — Perdida de updates concurrentes (concurrencia)

- **Que:** Credito/debito con leer–calcular–escribir; dos recargas a la vez podian pisarse. SQLite tambien fallaba con `SQLITE_BUSY`.
- **Repro:** Dos `POST` de +5 USD en paralelo; el saldo debia subir +10.
- **Fix:** Updates atomicos (`creditBalance` / `debitIfSufficient`), WAL + `busy_timeout`, pool de 1 writer y reintento ante busy.
- **Prueba:** `concurrentUsdRechargesDoNotLoseUpdates`.

### Error 4 — Validacion debil de montos (validaciones)

- **Que:** Se aceptaban `amountInput` / `quantity` menores o iguales a 0.
- **Repro:** Recarga o simulacion con `-5` o `0` (debia responder 400).
- **Fix:** `@Positive` en los DTOs.
- **Pruebas:** `rejectsNonPositiveAmount`, `rejectsNonPositiveQuantity`.

### Error 5 — Operaciones REJECTED no persistian (transacciones)

- **Que:** Sin saldo suficiente la simulacion respondia `REJECTED` pero no quedaba en el historial.
- **Repro:** Simular consumo que exceda el saldo y consultar `/transactions`.
- **Fix:** Persistir tambien el registro `REJECTED` en `UsageSimulationService`.
- **Prueba:** `recordsRejectedUsageWhenBalanceIsInsufficient`.

### Error 6 — Calculo de cobro con `double` (negocio / dinero)

- **Que:** `ChargeCalculator` multiplicaba con `double` y generaba ruido de punto flotante.
- **Repro:** Cargos de SMS/llamadas; saldos con residuos tipo `10.149999…`.
- **Fix:** `BigDecimal` + `setScale(4, HALF_UP)` en cobro y lecturas de saldo.
- **Prueba:** `completesAnSmsAndChargesTheTariff`.

## Documentacion interactiva (Scalar)

Con la API levantada:

- Scalar (probar endpoints): `http://localhost:8080/scalar`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

En la VPS: `http://213.199.47.230:8080/scalar`

## API desplegada (VPS)

URL base: `http://213.199.47.230:8080`

| Método | Endpoint | Qué hace | Cuerpo JSON |
|--------|----------|----------|-------------|
| `GET` | `/api/customers/{customerId}` | Devuelve un cliente con sus líneas y saldos | — (sin cuerpo) |
| `GET` | `/api/customers?documentNumber=…` | Busca cliente por número de documento | — (query param) |
| `GET` | `/api/customers?msisdn=…` | Busca cliente por línea (msisdn) | — (query param) |
| `POST` | `/api/lines/{msisdn}/recharges` | Recarga saldo USD o paquete de datos | ver abajo |
| `GET` | `/api/lines/{msisdn}/recharges` | Historial de recargas de una línea | — (sin cuerpo) |
| `POST` | `/api/lines/{msisdn}/transactions/simulate` | Simula llamada / SMS / datos y cobra | ver abajo |
| `GET` | `/api/lines/{msisdn}/transactions` | Historial de consumo de una línea | — (sin cuerpo) |
| `GET` | `/api/tariffs` | Lista el tarifario configurado | — (sin cuerpo) |

### JSON de recarga (`POST /api/lines/{msisdn}/recharges`)

```json
{ "rechargeType": "BALANCE_USD", "amountInput": 5.00 }
```

```json
{ "rechargeType": "DATA_MB", "amountInput": 500 }
```

```json
{ "rechargeType": "DATA_GB", "amountInput": 2 }
```

`rechargeType`: `BALANCE_USD` | `DATA_MB` | `DATA_GB`  
`amountInput`: número (monto USD, MB o GB; `1 GB = 1024 MB`)

### JSON de simulación de consumo (`POST /api/lines/{msisdn}/transactions/simulate`)

```json
{ "transactionType": "CALL_MIN", "quantity": 3 }
```

```json
{ "transactionType": "SMS", "quantity": 1 }
```

```json
{ "transactionType": "NAVIGATION_MB", "quantity": 150 }
```

`transactionType`: `CALL_MIN` | `SMS` | `NAVIGATION_MB`  
`quantity`: número (minutos, cantidad de SMS o MB)

### Ejemplos contra la VPS

```bash
curl -s http://213.199.47.230:8080/api/customers/1

curl -s "http://213.199.47.230:8080/api/customers?documentNumber=04512345-7"

curl -s "http://213.199.47.230:8080/api/customers?msisdn=50370001111"

curl -s -X POST http://213.199.47.230:8080/api/lines/50370001111/recharges \
  -H "Content-Type: application/json" \
  -d "{\"rechargeType\":\"BALANCE_USD\",\"amountInput\":5.00}"

curl -s -X POST http://213.199.47.230:8080/api/lines/50370001111/transactions/simulate \
  -H "Content-Type: application/json" \
  -d "{\"transactionType\":\"CALL_MIN\",\"quantity\":3}"

curl -s http://213.199.47.230:8080/api/tariffs
```

## Frontend (Vue + Vuetify)

La UI vive en la carpeta `frontend/`.

```bash
cd frontend
npm install
npm run dev
```

Con Docker (API + frontend):

```bash
SERVER_PORT=8080 FRONTEND_PORT=3000 docker compose up --build
```

- API: `http://213.199.47.230:8080`
- Frontend: `http://213.199.47.230:3000`

Detalle: [`frontend/README.md`](frontend/README.md).
