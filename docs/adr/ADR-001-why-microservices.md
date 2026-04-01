# ADR-001: Migrating the Shopizer Monolith to Microservices Architecture

## Status
Accepted

## Context
Shopizer is a Java/Spring Boot monolith with approximately 60 tables in a single database. All 
business domains (catalog, order, customer, merchant) are tightly coupled through the shared 
database and direct Java method calls between services.

## Decision
We will use the Strangler Fig pattern for the gradual extraction of services, beginning with the 
modules that have the lowest coupling.

## Rationale
- Each service can be scaled independently (e.g., the catalog is read 100x more often than 
  orders are created).
- Independent deployment cycles per team or domain.
- Fault Isolation, a failure in the payment service will not bring down the entire catalog.

## Consequences
- Complexity: A distributed system introduces new challenges such as eventual consistency, 
  network latency, and the need for distributed tracing.
- Requires an API Gateway and service discovery infrastructure.
- Data Integrity: Each service will have its own dedicated database (Database per Service pattern).