# Shipping Service

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.x-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.x-purple.svg)](https://kotlinlang.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

## 📋 Overview

This service acts as a downstream consumer of the Order Service. Its primary mission is to transform a confirmed
financial commitment (an Order) into a physical logistics operation (a Shipment).

## 🎯 Responsibilities

- **Consuming Order Events**: Listening for order events to trigger shipping workflows.
- **Shipment Persistence**: Managing a dedicated database for shipment history and item details.
- **Integrity Enforcement**: Ensuring that shipping-specific invariants are met.

## 🏗️ Layered Architecture

![Layered Architecture](docs/diagrams/generated/layered-architecture.png)

## 📦 Domain Modeling:

The internal architecture follows the same Domain-Driven Design principles used in the Order Service. It utilizes
Aggregates (specifically the `Shipment` aggregate) to maintain consistency boundaries, along with Entities and Value
Objects to encapsulate business logic.

## 🛡️ Anti-Corruption Layer (ACL)

The Shipping Service implements a strict **Anti-Corruption Layer (ACL)** to protect the integrity of its domain.

Because this service consumes events emitted by the Order Bounded Context, there is a risk that the Shipping domain
models could become "polluted" by the concepts and data structures of the upstream system. The ACL acts as a defensive
boundary that:
- **Translates Models**: Converts upstream order events into internal Shipment domain entities.
- **Decouples Domains**: Ensures that if the Order Service changes its database schema or event payload, only the ACL 
needs to be updated, leaving the core shipping business logic untouched.
- **Enforces Invariants**: Validates that incoming data meets the specific requirements for fulfillment before it
enters the inner domain layer.

## 🧑‍💻 Local Development

For active development, you can run the service directly in IntelliJ on **port 8083**:

```bash
# Clone the repository
git clone https://github.com/Rodwan-Bakkar/shipping-svc.git
cd shipping-svc
# Start only PostgreSQL (no shipping-svc container)
docker-compose up -d shipping-db
```

Then in **IntelliJ IDEA**:

1. Open `shipping-svc` project
2. Run the application
3. Access at: http://localhost:8083

> **_NOTE:_**  Ensure the Order Service infrastructure is up. It provisions the Kafka Broker required for event
> consumption
