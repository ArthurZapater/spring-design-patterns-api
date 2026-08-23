# Spring Design Patterns API

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-brightgreen)
![Maven](https://img.shields.io/badge/Maven-3.9-blue)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

A REST API for customer management built with Spring Boot, featuring automatic address lookup through the [ViaCEP](https://viacep.com.br) public service. The project was built to practice **Gang of Four design patterns** in a real Spring application.

---

## Features

- Full CRUD for customers
- Automatic address resolution — send a postal code (CEP), get the full address back
- Address caching: a CEP already stored is reused instead of hitting the external API again
- Interactive API documentation with Swagger UI
- Consistent error responses following [RFC 7807 (Problem Details)](https://datatracker.ietf.org/doc/html/rfc7807)

---

## Design Patterns

This is the core purpose of the project — each pattern maps to a concrete piece of the code:

| Pattern | Where | Why |
|---|---|---|
| **Strategy** | `ClienteService` (interface) + `ClienteServiceImpl` | Business rules live behind an interface, so alternative implementations can be swapped without touching the controller |
| **Facade** | `ClienteServiceImpl` | Hides the coordination between the database and the ViaCEP API behind a single, clean method call |
| **Singleton** | Spring-managed beans (`@Service`, `@Repository`, `@RestController`) | Spring's IoC container creates and shares one instance of each component |

---

## Tech Stack

| Technology | Role |
|---|---|
| **Java 21** | Language runtime |
| **Spring Boot 4.1.1** | Application framework and embedded server |
| **Spring Web MVC** | Exposes the HTTP endpoints |
| **Spring Data JPA** | Object-relational mapping and repository layer |
| **H2 Database** | In-memory database for development |
| **OpenFeign** | Declarative HTTP client for the ViaCEP integration |
| **springdoc-openapi 3.1.0** | Generates OpenAPI spec and serves Swagger UI |
| **Maven** | Build and dependency management |

---

## Getting Started

### Prerequisites

- JDK 21 or newer
- No Maven installation required — the project ships with the Maven Wrapper

### Run

```bash
git clone https://github.com/ArthurZapater/spring-design-patterns-api.git
cd spring-design-patterns-api
./mvnw spring-boot:run
```

On Windows (CMD/PowerShell), use `mvnw.cmd spring-boot:run`.

The application starts on **http://localhost:8080**.

### Explore the API

| Resource | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI spec (JSON) | http://localhost:8080/v3/api-docs |

> **Note:** the H2 database runs in memory, so all data is cleared when the application stops.

---

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/clientes` | List all customers |
| `GET` | `/clientes/{id}` | Get a customer by ID |
| `POST` | `/clientes` | Create a customer |
| `PUT` | `/clientes/{id}` | Update an existing customer |
| `DELETE` | `/clientes/{id}` | Delete a customer |

---

## Usage Example

### Create a customer

Only `nome` and the `cep` are required — the rest of the address is fetched automatically.

```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Arthur",
    "endereco": { "cep": "01310930" }
  }'
```

**Response — `200 OK`**

```json
{
  "id": 1,
  "nome": "Arthur",
  "endereco": {
    "cep": "01310-930",
    "logradouro": "Avenida Paulista",
    "bairro": "Bela Vista",
    "localidade": "São Paulo",
    "uf": "SP",
    "estado": "São Paulo",
    "regiao": "Sudeste",
    "ddd": "11"
  }
}
```

### How it works

```
POST /clientes
      │
      ▼
ClienteRestController  ──►  ClienteServiceImpl
                                  │
                                  ├──►  Is this CEP already stored?
                                  │        ├── yes ──►  reuse it
                                  │        └── no  ──►  ViaCepService (OpenFeign) ──► viacep.com.br
                                  │
                                  └──►  ClienteRepository ──► H2 Database
```

---

## Error Handling

All errors return an RFC 7807 `ProblemDetail` payload, handled centrally in `ApiExceptionHandler`.

| Status | Situation | Example message |
|---|---|---|
| `400` | Malformed JSON body | *The request body is not valid JSON. Check that all braces are properly closed.* |
| `400` | Invalid postal code | *Invalid CEP. Provide an 8-digit numeric postal code, without a hyphen.* |
| `404` | Customer does not exist | *Customer not found for ID 999.* |
| `502` | ViaCEP unreachable | *The CEP lookup service (ViaCEP) is currently unavailable.* |

**Example — `404 Not Found`**

```json
{
  "title": "Cliente não encontrado",
  "detail": "Cliente não encontrado para o ID 999.",
  "status": 404,
  "instance": "/clientes/999"
}
```

---

## Project Structure

```
src/main/java/one/digitalinnovation/gof/
├── config/          # OpenAPI/Swagger configuration
├── controler/       # REST controllers (HTTP layer)
├── exception/       # Custom exceptions and global handler
├── model/           # JPA entities and repositories
└── service/         # Business rules (Strategy) and ViaCEP client
    └── impl/        # Service implementation (Facade)
```

---

## Acknowledgements

Built as part of the [Digital Innovation One (DIO)](https://www.dio.me) bootcamp, based on the *Design Patterns with Java* lab.

---

## License

Released under the MIT License.
