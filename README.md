# NBLB (No Bite Left Behind)

Multi-module Java (Spring Boot) microservices project.

## Overview

This repository contains multiple Spring Boot services organized as modules:

- `auth-service` — authentication service
- `discovery` — service discovery (Eureka/Consul style)
- `gateway` — API gateway
- `order-service` — order management
- `payment` — payment processing

Each module is a Maven module with its own `pom.xml`.

## Prerequisites

- JDK 17 or newer installed and JAVA_HOME configured
- Maven (or use bundled wrappers `mvnw` / `mvnw.cmd`)

## Run (examples)
./mvnw clean spring-boot:run -DskipTests

You can run each service individually. Replace `<module>` with the module folder name.

```powershell
# PowerShell (from a module directory)
cd .\order-service
.\mvnw.cmd spring-boot:run

# Or from repository root if Maven is installed globally
cd ..
mvn -pl order-service -am spring-boot:run
```

```bash
# Git Bash (from a module directory)
cd order-service
./mvnw spring-boot:run
```

Notes:
- `-pl` is used with `mvn` from the repository root, not with per-module wrappers.
- Start order for this project: `discovery` first, then `auth-service`, `order-service`, `payment`, and `gateway`.

If the project uses a discovery server, start `discovery` first, then other services.

## Contact

If you need more detailed README content (architecture diagram, env variables, CI steps, or Docker instructions), tell me which services you want documented and I will expand this file.
