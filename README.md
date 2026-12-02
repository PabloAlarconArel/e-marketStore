# E-marketStore

E-MarketStore is an e-commerce backend application built using microservices architecture with Spring Boot.

the application is divided into independent services, each responsible for a specific business domain:

 * AuthService: Handles user registration, authentication, and authorization using JWT.
 * ProductService: Manages product information and catalog operations.
 * OrderService: Handles order creation.
 * InventoryService:Manages stock availability and inventory reservations.

The services communicate through REST APIs and Asynchronous messaging, allowing the application to process business 
operations while maintaining separation of responsibilities.



## Features

* User registration and authentication.
* JWT-based authentication and authorization.
* Role-based access control (ADMIN, CUSTOMER, SERVICE).
* Product Management.
* Order Management.
* Inventory management.
* Stock reservation and confirmation.
* Asynchronous communication using AWS SNS and SQS.
* API Gateway for centralized request routing.
* Docker containerization.



## Tech Stack

### Backend
 - Java 21
 - Spring Boot
 - Spring Security
 - Spring Web/ WebFlux
 - Spring Data R2DBC
 - Spring Data MongoDB
 - JWT

### Databases
 - PostgreSQL
 - MongoDB

### Cloud & Messaging
 - AWS SNS
 - AWS SQS
 - API Gateway
 - Floci (AWS emulator)

### DevOps & Tools
 - Docker
 - Docker Compose
 - Maven
 - Git / GitHub
 - Postman
 - Intellij IDEA



## Architecture

MarketStore uses Docker and Docker Compose to manage its application infrastructure.

The local development environment includes:

 * Containerized Spring Boot microservices.
 * PostgreSQL for order and inventory persistence.
 * MongoDB for authentication and product data.
 * Floci for local AWS service emulation.
 * A shared Docker network for inter-service communication.

Infrastructure resources and messaging components are initialized through automated scripts, reducing the need for manual configuration.

Environment variables are used to configure service connections, database credentials, and messaging endpoints.

![MarketStore Architecture](docs/architecture/DiagramE-marketStore.png)

## Structure project

```bash
e-marketStore/
│
├───AuthService/
│
├───infrastructure/
│   ├───docker/
│   │   ├───init/
│   │   │    ├───mongodb/
│   │   │    └───postgres/
│   │   │
│   │   └───docker-compose.yml
│   │
│   └───floci/
│       └───init/
│           └───ready.d/
│
├───InventoryService/
│
├───OrderService/
│
├───ProductService/
│
├───.gitignore
│
└───README.md

```

## Prerequisites

### Required software

| Tool           | Version                   | Purpose                                            |
|----------------|---------------------------|----------------------------------------------------|
| Java JDK       | `21`                      | Compile and run the microservices.                 |
| Maven          | `3.9+`                    | Dependency management and project builds.          |
| Docker Desktop | `Recent version`          | Run the application and infrastructure containers. |
| Docker Compose | `V2`                      | Orchestrate the local environment.                 |
| Git            | `Recent version` | Clone and manage the repository                    |




## Getting Started

1.Clone repository

```bash
git clone https://github.com/PabloAlarconArel/e-marketStore.git
```

2.Navigate to project

```bash
cd e-marketStore
```

3.Configure environment variables

Create the required .env files using the provided .env.example templates.
Each microservice and infrastructure component may require its own environment configuration.

4.Start infrastructure

```bash
docker compose up -d --build
```

## Inter-Service Communication

E-marketStore uses synchronous REST communication and asynchronous event-driven messaging to coordinate 
operations between its microservices

### Synchronous Communication(REST)

REST APIs are used when a microservice requires an immediate response from another service.

For example, OrderService communicate with AuthService to retrieve product information during order creation

The process includes:

1. Receiving an order request.
2. Retrieving product information from ProductService.
3. Calculating the order total.
4. Processing and saving the order.

### Asynchronous Communication(SNS & SQS)

E-marketStore uses an event-driven architecture to coordinate order processing and 
inventory reservations.

the workflow is:

1. OrderService creates an order with PENDING status.
2. OrderService publishes an event to the marketstore-order-events SNSN topic.
3. SNS deliver the events to the marketstore-inventory-queue SQS queue.
4. InventoryService consumes the message and processes the stock reservation.
5. InventoryService publishes the processing result to the marketstore-inventory-events SNS topic.
6. SNS delivers the result to the marketstore-order-queue SQS queue.
7. OrderService consumes the result and updates the order status.

The final order status depends on the inventory processing result, such as 
CONFIRMED or REJECTED.

## API Documentation

E-marketStore exposes REST endpoints through its microservices. A local API Gateway, provided
by Floci, acts as the centralized entry point for accessing the application.


### API Gateway

| Route                     | Target Service   |
|---------------------------|------------------|
| `/api/auth/{proxy+}`      | AuthService      |
| `/api/products/{proxy+}`  | ProductService   |
| `/api/orders/{proxy+}`    | OrderService     |
| `/api/inventory/{proxy+}` | InventoryService |


Example request:

```bash
POST <API_GATEWAY_ENDPOINT>.execute-api.localhost.floci.io:4566/api/auth/login
```

Replace <API_GATEWAY_ENDPOINT>with the local endpoint generated by Floci.


### AuthService
| Method | Endpoint                  | Description                             |
|--------|---------------------------|-----------------------------------------|
| POST   | `/api/auth/register`      | Register a new user.                    |
| POST   | `/api/auth/login`         | Authenticate a user and generate a JWT. |
| POST   | `/api/auth/service-token` | Generate a service token, if enabled.   |

### OrderService
| Method | Endpoint                            | Description                     |
|--------|-------------------------------------|---------------------------------|
| POST   | `/api/orders`                       | Create a new order.             |
| GET    | `/api/orders`                       | Retrieve orders.                |
| GET    | `/api/orders/{id}`                  | Retrieve an order by ID.        |
| GET    | `/api/orders/customer/{customerId}` | Retrieve orders by customer ID. |

### ProductService
| Method | Endpoint                    | Description                     |
|--------|-----------------------------|---------------------------------|
| GET    | `/api/products`             | Retrieve products.              |
| GET    | `/api/products/code/{code}` | Retrieve a product by its code. |
| POST   | `/api/products`             | Create product.                 |
| PUT    | `/api/products/{id}`        | Update product.                 |
| DELETE | `/api/products/{id}`        | Delete product.                 |

### InventoryService
| Method | Endpoint                   | Description                          |
|--------|----------------------------|--------------------------------------|
| GET    | `/api/inventory/{skuCode}` | Retrieve a inventory by its skucode. |
| POST   | `/api/inventory`           | Create inventory.                    |
| PUT    | `/api/inventory/{id}`      | Update inventory.                    |

The inventory Service exposes endpoints for inventory management and stock queries.

Refer to te service controllers for the complete list of available operations.


## License

This project is licensed under the MIT License.
