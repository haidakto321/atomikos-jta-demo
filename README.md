# Spring Boot + Atomikos JTA Demo

This project demonstrates how to use **Atomikos JTA** to manage distributed transactions across two databases in a Spring Boot application.

## Use case

`DemoApplication.main` runs `ProcessService.execute`, which does two steps in **one JTA transaction**:

1. **Step 1:** Save a user to **Database 1** (PostgreSQL or Oracle).
2. **Step 2:** Save an audit log to **Database 2** (PostgreSQL).

`AuditLogService` intentionally throws an exception **after** step 2 saves. Atomikos then **rolls back both databases**, so neither row is committed. This demonstrates **atomicity** across two databases using two-phase commit (2PC).

To see the happy path (commit to both databases), comment out the `throw` line in `AuditLogService`.

## Project layout

```
com.example.demo
├── DemoApplication.java        # runs the demo transaction at startup
├── config
│   ├── JtaConfig.java                  # Atomikos transaction manager beans
│   ├── Database1ConfigPostgresql.java  # XA datasource + JPA for database 1
│   ├── Database1ConfigOracle.java      # Oracle alternative (commented out)
│   └── Database2Config.java            # XA datasource + JPA for database 2
├── db1                         # entity + repository for database 1
├── db2                         # entity + repository for database 2
└── service                     # UserService, AuditLogService, ProcessService
```

## 1. Switching Database 1 between PostgreSQL and Oracle

- If Database 1 is **Oracle**: comment out `Database1ConfigPostgresql`, uncomment `Database1ConfigOracle`, and use the Oracle URL in `application.properties`.
- If Database 1 is **PostgreSQL**: the default; nothing to do.

## 2. Configure databases in `application.properties`

```properties
spring.datasource.db1.url=jdbc:postgresql://localhost:5432/postgres1
spring.datasource.db1.username=postgres
spring.datasource.db1.password=...

spring.datasource.db2.url=jdbc:postgresql://localhost:5432/postgres2
spring.datasource.db2.username=postgres
spring.datasource.db2.password=...
```

Note for PostgreSQL: XA (two-phase commit) requires `max_prepared_transactions > 0` on the server, e.g. `postgres -c max_prepared_transactions=100`.

## 3. Dependencies

```gradle
dependencies {
    // PostgreSQL driver
    implementation 'org.postgresql:postgresql:42.7.8'

    // Oracle driver (only if using Oracle)
    runtimeOnly 'com.oracle.database.jdbc:ojdbc11:23.26.0.0.0'

    // Atomikos dependency (Spring Boot 3.4+ starter)
    implementation 'com.atomikos:transactions-spring-boot3.4-starter:6.0.1'
}
```

## 4. Running the project

1. Configure `application.properties` for your databases.
2. Comment/uncomment the correct config class for Database 1.
3. Run:

```bash
./gradlew bootRun
```

Expected: the app starts, runs one transaction, and the log shows `rollback() done` with `STATUS_ROLLEDBACK`. Both `users` and `audit_log` tables stay empty - that is the demo working.
