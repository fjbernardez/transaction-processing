# transaction-processing-service

## Overview
Spring Boot service (Java 17) to ingest and query pending transactions, persist them in PostgreSQL, enforce idempotency through Redis, and provide a Spring Batch skeleton job to process pending records.

## Running locally
1. Start infra:
```bash
docker compose up -d
```
2. Run app:
```bash
./mvnw spring-boot:run
```
On Windows:
```powershell
.\mvnw.cmd spring-boot:run
```

## Endpoints
Create transaction:
```bash
curl -X POST "http://localhost:8080/transactions" \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: demo-key-001" \
  -d '{
    "externalReference": "order-123",
    "amount": 100.50,
    "currency": "USD"
  }'
```

List pending transactions:
```bash
curl "http://localhost:8080/transactions?page=0&size=20&status=PENDING&sort=createdAt,desc"
```

## Environment variables
- `APP_PORT=8080`
- `POSTGRES_HOST=localhost`
- `POSTGRES_PORT=5432`
- `POSTGRES_DB=txdb`
- `POSTGRES_USER=txuser`
- `POSTGRES_PASSWORD=txpass`
- `REDIS_HOST=localhost`
- `REDIS_PORT=6379`
- `IDEMPOTENCY_TTL_SECONDS=86400`
- `BATCH_CHUNK_SIZE=100`
- `BATCH_ENABLED=false`

BigQuery (`gcp` profile):
- `GCP_PROJECT_ID`
- `BIGQUERY_DATASET`
- `BIGQUERY_TABLE`
- `GOOGLE_APPLICATION_CREDENTIALS`

## Redis idempotency notes
- Key format: `idem:txn:{idempotencyKey}`
- Values:
  - `IN_PROGRESS`
  - `DONE:{transactionId}`
- TTL controlled by `IDEMPOTENCY_TTL_SECONDS`.
- Redis is used for idempotency/coordination, not GET response caching.

## Batch notes
- Job name: `processPendingTransactionsJob`
- Step: `processPendingTransactionsStep`
- Reads `PENDING` transactions, marks `PROCESSING`, then `PROCESSED` (stub flow).
- Chunk/page size via `BATCH_CHUNK_SIZE`.
- Job auto-run controlled by `BATCH_ENABLED`.

## BigQuery profile usage
The BigQuery client bean is created only when profile `gcp` is active.

Linux/macOS:
```bash
SPRING_PROFILES_ACTIVE=gcp ./mvnw spring-boot:run
```
Windows PowerShell:
```powershell
$env:SPRING_PROFILES_ACTIVE="gcp"; .\mvnw.cmd spring-boot:run
```

## Local infra
- App port: `8080`
- PostgreSQL: `5432`
- Redis: `6379`
- Docker network: `tx-net`
- Named volumes: `postgres-data`, `redis-data`
