# Banking Lab

Pet project for practicing Java backend infrastructure topics:

- Docker and Docker Compose
- PostgreSQL
- Redis
- RabbitMQ
- Kafka
- MongoDB
- Kubernetes

## Current API

Run locally:

```bash
mvn spring-boot:run
```

Create an account:

```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d "{\"ownerName\":\"Aruzhan Karimova\",\"iban\":\"KZ86125KZT5004100100\"}"
```

List accounts:

```bash
curl http://localhost:8080/api/accounts
```

## Kafka example

When an account is created, `banking-lab-app` publishes `AccountCreatedEvent` to Kafka topic `account-events`.
The separate `audit-service` consumes the same topic and writes the event to its logs.

Run Kafka and the app:

```bash
docker compose up --build
```

Create an account and watch audit-service logs:

```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d "{\"ownerName\":\"Aruzhan Karimova\",\"iban\":\"KZ86125KZT5004100100\"}"

docker compose logs -f audit-service
```
