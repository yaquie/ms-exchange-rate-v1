# ms-exchange-rate-v1

The microservice allows the exchange rate to be changed between different currencies.

## Technologies

- Quarkus 3.15.1
- Java 17
- Maven 3.8.6+ (tested with 3.9.13)
- Quarkus REST (JAX-RS) + Jackson
- Hibernate ORM with Panache
- H2 Database (in-memory)
- MicroProfile Fault Tolerance (Circuit Breaker + Fallback)
- Quarkus Cache (Caffeine)
- MicroProfile REST Client
- Lombok

## Requirements

- JDK 17 or higher
- Maven 3.8.6 or higher

## Endpoints

| Method | Path | Description |
|---|---|---|
| GET | `/exchange/currency` | Converts an amount between currencies (body: `RequestCoin`) |
| GET | `/exchange/transaccion/{id}` | Gets a transaction by id |
| POST | `/exchange/transaccion` | Saves a transaction |

### Example: convert currency

```bash
curl -X GET http://localhost:7888/exchange/currency \
  -H "Content-Type: application/json" \
  -d '{"amount": 100, "originalCurrency": "USD", "targetCurrency": "PEN", "cuppon": "ABC"}'
```

### Example: get transaction

```bash
curl http://localhost:7888/exchange/transaccion/1
```

### Example: save transaction

```bash
curl -X POST http://localhost:7888/exchange/transaccion \
  -H "Content-Type: application/json" \
  -d '{"amount": 100, "totalAmount": 376.0, "originalCurrency": "USD", "targetCurrency": "PEN", "exchangeRate": 3.76}'
```

## Running locally

### Development mode (live reload)

```bash
mvn quarkus:dev
```

- App: http://localhost:7888
- Dev UI: http://localhost:7888/q/dev

### Compile and run the packaged jar

```bash
mvn clean package
java -jar target/quarkus-app/quarkus-run.jar
```

### Run tests

```bash
mvn test
```

## External dependency

The `/exchange/currency` endpoint calls an external exchange rates API. By default it expects it at:

```
http://localhost:9797/api/exchange/rates
```

To change it, edit `quarkus.rest-client.exchange-rates-api.url` in `ms.exchange.rate/src/main/resources/application.properties`.

If the external API is down, the circuit breaker opens and the fallback responds with `503 Service Unavailable` and headers `code: EX0002`.

## Configuration

Main properties live in `ms.exchange.rate/src/main/resources/application.properties`:

| Property | Default | Description |
|---|---|---|
| `quarkus.http.port` | `7888` | HTTP port |
| `quarkus.datasource.jdbc.url` | `jdbc:h2:mem:dbtest` | H2 in-memory DB |
| `quarkus.cache.caffeine.cacheExchangeRates.expire-after-write` | `60s` | Cache TTL |
| `quarkus.rest-client.exchange-rates-api.url` | `http://localhost:9797` | External rates API |
| `rate.cuppon` | `ABC` | Valid coupon code |
| `rate.cuppon.discount` | `0.005` | Coupon discount rate |
