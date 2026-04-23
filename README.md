# Multi-format User Data service with pluggable Datastores

Spring Boot service that imports user data in `JSON`, `XML`, or `CSV`, persists it through a domain repository, and exports stored users as `JSON`.

The project supports multiple datastore implementations:

- Apache Geode / GemFire through REST
- H2 in-memory database through Spring Data JPA

## Overview

This project demonstrates:

- multi-format input handling
- clean layered architecture
- repository pattern for datastore access
- Strategy and Factory patterns for parser selection
- plug-and-play datastore design using Spring profiles
- SOLID principles in practical code
- automated tests across parser, service, controller, and repository layers

## Request Flow

1. `UserController` receives the HTTP request.
2. `UserService` coordinates parsing, validation, and persistence.
3. `ParserFactory` selects the correct parser.
4. `JsonParser`, `XmlParser`, or `CsvParser` converts raw input into a `User`.
5. `UserService` calls `UserRepository`.
6. Active Spring profile selects either `GemfireUserRepository` or `H2UserRepository`.

## Main Components

- `src/main/java/com/example/ubstestapplication/controller/UserController.java`
  Exposes import and export APIs.
- `src/main/java/com/example/ubstestapplication/service/UserService.java`
  Contains business flow and validation.
- `src/main/java/com/example/ubstestapplication/parser/*`
  Contains parser strategies for JSON, XML, and CSV.
- `src/main/java/com/example/ubstestapplication/factory/ParserFactory.java`
  Resolves the parser for the requested input type.
- `src/main/java/com/example/ubstestapplication/repository/UserRepository.java`
  Domain-level persistence contract.
- `src/main/java/com/example/ubstestapplication/repository/GemfireUserRepository.java`
  GemFire / Geode REST implementation.
- `src/main/java/com/example/ubstestapplication/repository/H2UserRepository.java`
  H2 / JPA implementation.

## Design Patterns

### Repository Pattern

Used to hide datastore implementation details from the service layer.

`UserService` depends on:

```java
UserRepository
```

It does not depend on:

- GemFire
- H2
- JPA
- RestTemplate
- REST URLs

### Strategy Pattern

Used for format-specific parsing.

Implementations:

- `JsonParser`
- `XmlParser`
- `CsvParser`

### Factory Pattern

Used to select the right parser at runtime.

Class:

- `ParserFactory`

## SOLID Principles

- `Single Responsibility`
  Each class has one primary reason to change.
- `Open/Closed`
  New parsers or repositories can be added without rewriting service logic.
- `Liskov Substitution`
  `GemfireUserRepository` and `H2UserRepository` can both be used as `UserRepository`.
- `Interface Segregation`
  `UserRepository` and `ParserStrategy` expose small focused contracts.
- `Dependency Inversion`
  Business logic depends on abstractions, not infrastructure details.

## Tech Stack

- Java 21
- Spring Boot 3.5.13
- Maven
- Spring Web
- Spring Data JPA
- H2
- Jackson
- JAXB
- OpenCSV
- Apache Geode / GemFire REST API
- JUnit 5

## API Endpoints

### Import User

```text
POST /api/users/import/{type}
```

Supported `{type}` values:

- `json`
- `xml`
- `csv`

### Export Users

```text
GET /api/users
```

## Example Requests

### JSON

```bash
curl -X POST http://localhost:9090/api/users/import/json \
  -H "Content-Type: application/json" \
  -d '{
    "username": "ahello123",
    "email": "hello@abc.com",
    "address": {
      "street": "123 Hello Street",
      "city": "Pune",
      "country": "India"
    }
  }'
```

### XML

```bash
curl -X POST http://localhost:9090/api/users/import/xml \
  -H "Content-Type: application/xml" \
  -d '<user>
        <username>ahello123</username>
        <email>hello@abc.com</email>
        <address>
          <street>123 Hello Street</street>
          <city>Pune</city>
          <country>India</country>
        </address>
      </user>'
```

### CSV

```bash
curl -X POST http://localhost:9090/api/users/import/csv \
  -H "Content-Type: text/csv" \
  -d 'username,email,street,city,country
ahello123,hello@abc.com,123 Hello Street,Pune,India'
```

### Export

```bash
curl http://localhost:9090/api/users
```

## Configuration

Configuration files:

- `src/main/resources/application.properties`
- `src/main/resources/application-h2.properties`
- `src/main/resources/application-gemfire.properties`
- `src/main/resources/application-local.properties`

H2 is the default datastore profile.

### Run With H2

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2 -Dspring-boot.run.arguments=--server.port=9090
```

### Run With GemFire / Geode

Start Geode first:

```text
start locator --name=locator1
start server --name=server1 --locators=localhost[10334] --start-rest-api=true --http-service-port=8080 --server-port=40404
create region --name=users --type=PARTITION
```

Then run:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=gemfire -Dspring-boot.run.arguments=--server.port=9090
```

## Testing

Run:

```bash
./mvnw test
```

Current coverage includes:

- parser tests
- factory test
- service tests
- controller tests
- GemFire repository tests
- H2 repository tests
