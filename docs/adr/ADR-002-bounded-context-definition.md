# ADR-002: Identification of Bounded Contexts and Microservice Extraction Order

## Status

Accepted

## Context

An ArchUnit analysis of the Shopizer monolith revealed 106 violations of layered architecture rules — direct calls from API controllers to the `sm-core` service layer, bypassing the Facade layer. The analysis was conducted in the `DependencyAnalysisTest` class using ArchUnit 1.3.0.

Before extracting any service, it is necessary to define:

1. Which services exist as logical bounded contexts
   2. Which `sm-core` services cross context boundaries (cross-domain coupling)
   3. The order of extraction (from lowest to highest coupling)

## Decision

### 9 Bounded Contexts

| Microservice           | Controllers in Monolith                                                                                                                           | Estimated Violations | Complexity |
| ---------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------- | ---------- |
| `notification-service` | *(email calls outside API layer)*                                                                                                                 | 0 direct             | easy       |
| `identity-service`     | `SecurityApi`                                                                                                                                     | ~5                   | easy       |
| `system-service`       | `SystemRESTController`                                                                                                                            | ~2                   | easy       |
| `merchant-service`     | `StoreContactRESTController`, `ContactApi`                                                                                                        | ~8                   | easy       |
| `catalog-service`      | `ProductApi`, `ProductGroupApi`, `ProductImageApi`, `ProductManufacturerApi`, `ProductRelationshipApi`, `ProductReviewApi`, `ProductVariationApi` | ~32                  | medium     |
| `payment-service`      | `PaymentApi`                                                                                                                                      | ~6                   | medium     |
| `shipping-service`     | `OrderShippingApi`, `ShippingConfigurationApi`                                                                                                    | ~12                  | medium     |
| `customer-service`     | `CustomerReviewApi`, `ShoppingCartApi`                                                                                                            | ~4 direct*           | hard       |
| `order-service`        | `OrderApi`, `OrderPaymentApi`, `OrderTotalApi`                                                                                                    | ~37                  | hard       |

*`customer-service` has few direct violations but is the most critical because it is used by 6 other contexts.

### Cross-domain coupling points

The following `sm-core` services are used across multiple bounded contexts and represent the most critical migration points:

**`CustomerService`** (critical — used in 6 contexts):

* `order-service`, `shipping-service`, `customer-service`, `cart` (ShoppingCartApi),
  `OrderPaymentApi`, `OrderTotalApi`
  * Solution: `customer-service` must be extracted before `order-service` and
    `shipping-service`. Other contexts communicate with it exclusively via REST API,
    never through direct Java calls.

**`PricingService`** (used in 3 contexts):

* `catalog-service` (ProductVariationApi), `order-service` (OrderTotalApi,
  OrderPaymentApi), `shipping-service` (OrderShippingApi)
  * Solution: `PricingService` remains in `catalog-service` as the canonical owner.
    `order-service` and `shipping-service` call it via REST API.

**`PaymentService`** (used in 2 contexts):

* `payment-service` (PaymentApi), `order-service` (OrderPaymentApi)
  * Solution: `PaymentService` belongs to `payment-service`. `order-service` invokes
    it either synchronously via REST or asynchronously via an event bus.

**`ShoppingCartService`** (used in 2 contexts):

* `order-service` (OrderApi, OrderPaymentApi), `ShoppingCartApi`
  * Solution: Cart is part of the `order-service` bounded context — cart and order
    share the same lifecycle (cart → placed → fulfilled).

### Extraction Order

We use the Strangler Fig pattern. The order is determined by coupling: first
extract services that have no incoming dependencies from other contexts.

```
Phase 1: notification-service   (no coupling, async event consumer)
Phase 2: identity-service       (JWT centralization, Spring Security + OAuth2)
Phase 3: system-service         (ModuleConfiguration, isolated)
Phase 4: merchant-service       (MerchantStore — ubiquitous entity, must precede core domain)
Phase 5: catalog-service        (ProductService family + PricingService owner)
Phase 6: payment-service        (PaymentService owner)
Phase 7: shipping-service       (depends on customer and catalog — both must be done)
Phase 8: customer-service       (must precede order-service — blocks Phase 9)
Phase 9: order-service          (final, most complex — depends on all others)
```

### Service Ownership by Entity

| Entity / Service        | Owning Microservice | Access by Other Contexts        |
| ----------------------- | ------------------- | ------------------------------- |
| `CustomerService`       | `customer-service`  | REST API call                   |
| `PricingService`        | `catalog-service`   | REST API call                   |
| `PaymentService`        | `payment-service`   | REST API call                   |
| `ShoppingCartService`   | `order-service`     | internal (same bounded context) |
| `MerchantStore`         | `merchant-service`  | snapshot at creation (no FK)    |
| `Product` data in order | `catalog-service`   | snapshot at checkout            |

## Rationale

**Why CustomerService must be a separate service before order-service:**
The Order context directly depends on `CustomerService.getByNick()` in 4 places
(`OrderApi`, `OrderPaymentApi`, `OrderShippingApi`, `OrderTotalApi`).
As long as `CustomerService` lives inside the monolith, it is impossible to extract
`order-service` without pulling the entire customer logic along — which would
violate bounded context boundaries.

**Why cart belongs to order-service, not a separate cart-service:**
`ShoppingCartService` is used exclusively in the ordering process
(`OrderApi.checkout()`, `OrderPaymentApi.init()`). Cart is a transient state
before order — same lifecycle, same owning team, same database.
Separating it would introduce distributed transactions without benefits.

**Why PricingService belongs to catalog-service:**
Pricing is intrinsically tied to the product — variants, attributes, and prices
change together. `ProductVariationApi.calculateVariant()` confirms this explicitly:
pricing depends on product attributes that belong to the catalog context.

**Why we use the snapshot pattern for MerchantStore and Product in Order:**
The alternative is an FK reference to another service’s database — a direct
violation of the Database per Service pattern. A snapshot at order creation
preserves historical accuracy (price and name at purchase time) and eliminates
runtime dependencies on catalog-service and merchant-service.

## Consequences

**Positive:**

* Each service can be deployed and scaled independently.
  * Failure isolation — failure of `payment-service` does not affect `catalog-service`.
  * Clear ownership for each entity eliminates race conditions and duplicate writes.

**Negative / Risks:**

* 9 services = 9 CI/CD pipelines, 9 Docker images, 9 databases.
  * Eventual consistency between `catalog-service` and snapshots in `order-service`
    — acceptable because order history must not change retroactively.
  * `customer-service` becomes a single point of failure for order and shipping flows
    — requires high availability and circuit breaker pattern (Resilience4j).
  * Cross-service transactions (checkout flow) must use the Saga pattern instead of ACID transactions.

## References

* ArchUnit analysis: `sm-shop/src/test/java/com/salesmanager/test/shop/common/DependencyAnalysisTest.java`
  * ADR-001: Migration of Shopizer monolith to microservices architecture
  * Martin Fowler — Strangler Fig Application
  * Sam Newman — Building Microservices, Ch. 4 (Decomposing the Monolith)
  * Database per Service pattern: microservices.io/patterns/data/database-per-service.html
