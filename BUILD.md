# Building the application

Use JDK 11 and an installed Maven 3.9.x. The checked-in Maven wrapper is incomplete; use `mvn` rather than `./mvnw` until it is regenerated.

```sh
mvn clean package -DskipTests
jar tf target/JtSpringProject-0.0.1-SNAPSHOT.war
```

Verify that `views/index.jsp` and `views/userLogin.jsp` are present in the WAR. This packaging check skips tests, not test compilation. For full verification, configure a reachable MySQL database matching application.properties and run `mvn clean verify`.

Run the executable WAR with `java -jar target/JtSpringProject-0.0.1-SNAPSHOT.war`. Cloud database configuration and security hardening are separate follow-up tasks. Do not expose the application publicly before those fixes.
