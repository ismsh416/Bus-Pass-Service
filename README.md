# Bus-Pass-Service

Spring Boot service, written in Groovy, that issues bus passes. It finds [Customer-Service](https://github.com/ismsh416/Customer-Service) through Eureka and checks that the customer exists before creating a pass.

## Endpoint

`POST /pass`

```json
{ "customerId": 1 }
```

| Status | Meaning |
|---|---|
| 201 | Pass created, valid for 30 days |
| 400 | `customerId` is missing |
| 404 | Customer not found |
| 502 | Customer-Service could not be reached |

## Requirements

- Java 17
- PostgreSQL on `localhost:5432` with a database named `IJSOL`
- [service-registry](https://github.com/ismsh416/service-registry) running on port 8761
- Customer-Service running

The service does not create its tables, so run this once:

```sql
CREATE SEQUENCE pass_seq;
CREATE TABLE pass (
    pass_id      BIGINT PRIMARY KEY,
    pass_uid     VARCHAR(255),
    renewal_date TIMESTAMP,
    expire_date  TIMESTAMP,
    status       VARCHAR(255),
    customer_id  BIGINT
);
```

## Run

```bash
export DB_PASSWORD=your-password
./gradlew bootRun
```

The service starts on port 8081.

## Test

`./gradlew test` runs all tests. `BusPassServiceApplicationTests` needs PostgreSQL. To run only the unit tests:

```bash
./gradlew test --tests '*PassServiceTests'
```
