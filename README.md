# Spring Boot + Atomikos JTA Demo

This project demonstrates how to use **Atomikos JTA** to manage distributed transactions across two databases in a Spring Boot application.

# Use case explanation
The process executes in **two steps**:

0. For simple demo, process got executed directly in main file: **processService.execute**.
1. **Step 1:** Save data to **Database 1** (PostgreSQL or Oracle).
2. **Step 2:** Save data to **Database 2** (PostgreSQL).

If an error occurs in **Step 2**, Atomikos ensures that the data saved in **Step 1** is **rolled back automatically**. This guarantees **atomicity** across both databases using a two-phase commit (2PC).

## 1. Switching Between PostgreSQL and Oracle for Database 1

The project includes two configuration classes for Database 1:

- `Database1ConfigPostgresql.java` (for PostgreSQL)
- `Database1ConfigOracle.java` (for Oracle)

**To switch:**
- If Database 1 is **Oracle**, comment out `Database1ConfigPostgresql` and uncomment `Database1ConfigOracle`.
- If Database 1 is **PostgreSQL**, do the opposite.

Ensure `@EnableJpaRepositories` points to the correct package for your entities.

---

## 2. Configure Databases in `application.properties`

## 3. Dependencies
Add these to `build.gradle`:
```gradle
dependencies {
    // PostgreSQL driver
    implementation 'org.postgresql:postgresql:42.7.8'

    // Oracle driver (only if using Oracle)
    runtimeOnly 'com.oracle.database.jdbc:ojdbc11:23.26.0.0.0'

    // Atomikos dependency
    implementation("com.atomikos:transactions-spring-boot3-starter:6.0.0")
}
```

---

---

## 4. Running the Project
1. Configure `application.yml` for your databases.
2. Comment/uncomment the correct config class for Database 1.
3. Run:
```bash
./gradlew bootRun
```

---

## Notes
