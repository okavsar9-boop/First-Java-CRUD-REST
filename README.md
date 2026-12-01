# First Java CRUD – REST API Extension

Customer CRUD application built with **Java 17 + Spring Boot 3**. It has a web interface (Thymeleaf) and a JSON REST API; both use the same service and the same database, so a customer created in the GUI is immediately visible through the API and vice versa.

| | |
|---|---|
| **Student ID** | `74026` |
| **Repository** | https://github.com/okavsar9-boop/First-Java-CRUD-REST |

## Running the application

Requirements: **JDK 17 or newer** (no Maven installation needed – the Maven wrapper is included).

```bash
git clone https://github.com/okavsar9-boop/First-Java-CRUD-REST.git
cd First-Java-CRUD-REST
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

| URL | What |
|---|---|
| http://localhost:8080/customers | Web interface (list, search, add, edit, delete) |
| http://localhost:8080/api/customers | REST API |
| http://localhost:8080/swagger-ui.html | Interactive API documentation (Swagger UI) |

Run the automated tests (21 tests: every endpoint, every status code, GUI ↔ API consistency):

```bash
./mvnw test
```

## Architecture

```
Browser (HTML form) ──► CustomerViewController ─┐
                                                ├─► CustomerService ─► CustomerRepository ─► H2 database
REST client (JSON)  ──► CustomerRestController ─┘        (rules)         (Spring Data JPA)
```

| Package / class | Responsibility |
|---|---|
| `web.api.CustomerRestController` | REST endpoints under `/api/customers` |
| `web.api.InfoController` | `GET /api/info` |
| `web.api.ApiExceptionHandler` | Converts exceptions into JSON errors with the right status code |
| `web.gui.CustomerViewController` | Server-rendered web pages |
| `service.CustomerService` | Business logic shared by GUI and API (validation of duplicates, not-found handling) |
| `repository.CustomerRepository` | Database access, including the name-search query |
| `model.Customer` | JPA entity (table `customers`) |
| `model.CustomerRequest` | Input data (first name, last name, email) with validation rules |
| `config.SampleDataLoader` | Inserts 5 sample customers (ids 1–5) at start-up |

**Data storage:** customers are stored in an in-memory **H2** database accessed through JPA/Hibernate. The database is recreated with the sample data on every start. To keep data between restarts, set `spring.datasource.url=jdbc:h2:file:./data/customers` in `application.properties`.

**Validation (API and GUI):** first name and last name are required (max 100 characters); email is required, must be a valid address (max 254) and must be unique (case-insensitive).

## REST API

Base URL `http://localhost:8080`. Requests and responses use JSON (`Content-Type: application/json`). No authentication.

| Method | Endpoint | Description | Success | Errors |
|---|---|---|---|---|
| GET | `/api/customers` | All customers | `200 OK` | – |
| GET | `/api/customers?name=John` | Customers whose first name, last name or full name contains the text (case-insensitive) | `200 OK` (empty list if none) | – |
| GET | `/api/customers/{id}` | One customer | `200 OK` | `404` unknown id, `400` id not a number |
| POST | `/api/customers` | Create a customer | `201 Created` + `Location` header | `400` invalid/malformed body, `409` email already used |
| PUT | `/api/customers/{id}` | Update a customer | `200 OK` | `400`, `404`, `409` |
| DELETE | `/api/customers/{id}` | Delete a customer | `204 No Content` | `404` |
| GET | `/api/info` | Student ID, application name, version | `200 OK` | – |
| GET | `/api/customers/statistics` | Added by the team partner (see below) | `200 OK` | – |

Customer JSON:

```json
{ "id": 1, "firstName": "John", "lastName": "Smith", "email": "john.smith@example.com" }
```

Request body for POST/PUT (the `id` is never accepted from the client):

```json
{ "firstName": "Eva", "lastName": "Zielinska", "email": "eva.z@example.com" }
```

Error response (same shape for every error):

```json
{
  "timestamp": "2026-11-28T08:38:11.830196Z",
  "status": 404,
  "error": "Not Found",
  "message": "Customer with id 999 was not found",
  "path": "/api/customers/999"
}
```

Validation errors (`400`) additionally contain `"fieldErrors": { "email": "Email must be a valid address", ... }`.

### Example requests (curl)

```bash
# list all / filter by name / one customer
curl -i http://localhost:8080/api/customers
curl -i "http://localhost:8080/api/customers?name=john"
curl -i http://localhost:8080/api/customers/1

# create (201 Created)
curl -i -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Eva","lastName":"Zielinska","email":"eva.z@example.com"}'

# update (200 OK)
curl -i -X PUT http://localhost:8080/api/customers/6 \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Eva","lastName":"Zielinska-Nowak","email":"eva.z@example.com"}'

# delete (204 No Content)
curl -i -X DELETE http://localhost:8080/api/customers/6

# error: unknown customer (404 Not Found)
curl -i http://localhost:8080/api/customers/999

# application information
curl -i http://localhost:8080/api/info
```

## Screenshots (`doc/`)

The requests below were executed against the running application; the output is the real response of the server.

| Requirement | Screenshot |
|---|---|
| Application running locally (web GUI) | [doc/01-application-running-gui.jpg](doc/01-application-running-gui.jpg) |
| Swagger UI | [doc/02-swagger-ui.jpg](doc/02-swagger-ui.jpg) |
| GET all / GET by id | [doc/03-get-all-200.jpg](doc/03-get-all-200.jpg), [doc/04-get-by-id-200.jpg](doc/04-get-by-id-200.jpg) |
| POST (201 Created) | [doc/05-post-201.jpg](doc/05-post-201.jpg) |
| PUT (200 OK) | [doc/06-put-200.jpg](doc/06-put-200.jpg) |
| DELETE (204 No Content) | [doc/07-delete-204.jpg](doc/07-delete-204.jpg) |
| Filtering customers (`?name=john`) | [doc/08-filter-by-name.jpg](doc/08-filter-by-name.jpg) |
| Error responses (404 and 400) | [doc/09-error-404-and-400.jpg](doc/09-error-404-and-400.jpg) |
| `GET /api/info` | [doc/10-api-info.jpg](doc/10-api-info.jpg) |
| Statistics endpoint (`GET /api/customers/statistics`, 200) | [doc/11-customers-statistics.jpg](doc/11-customers-statistics.jpg) |

![GUI](doc/01-application-running-gui.jpg)

## Team collaboration – statistics endpoint

`GET /api/customers/statistics` returns `totalCustomers` and `contributorStudentId` and was implemented by my partner (student ID 64613) through a Pull Request that is now merged. Its literal path takes precedence over `/api/customers/{id}`, and `totalCustomers` is counted from the database on every request.

- Partner's Pull Request (statistics endpoint in this repository): [Pull Request #1 (merged)](https://github.com/okavsar9-boop/First-Java-CRUD-REST/pull/1)
- My equivalent Pull Request in my partner's repository: [Pull Request #1 (merged)](https://github.com/vistula-team-project-64613/First-Java-CRUD-REST/pull/1)
