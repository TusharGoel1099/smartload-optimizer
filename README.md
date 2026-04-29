# SmartLoad Optimization API

A stateless REST service that finds the **optimal combination of shipping orders** for a truck,
maximizing carrier payout while respecting weight, volume, hazmat, and route constraints.

**Algorithm:** Multi-Dimensional 0/1 Knapsack via Bitmask Dynamic Programming — O(n · 2ⁿ), supports up to 22 orders, runs in < 800ms.

---

## How to Run

```bash
git clone <your-repo-url>
cd smartload-optimizer
docker compose up --build
```

Service will be available at **http://localhost:8080**

> First build downloads Maven dependencies (~2 min). Subsequent builds use Docker layer cache and are fast.

---

## Health Check

```bash
curl http://localhost:8080/actuator/health
```

Expected response:
```json
{"status":"UP"}
```

---

## Example Request

```bash
curl -X POST http://localhost:8080/api/v1/load-optimizer/optimize \
  -H "Content-Type: application/json" \
  -d @sample-request.json
```

Expected response:
```json
{
  "truck_id": "truck-123",
  "selected_order_ids": ["ord-001", "ord-002"],
  "total_payout_cents": 430000,
  "total_weight_lbs": 30000,
  "total_volume_cuft": 2100,
  "utilization_weight_percent": 68.18,
  "utilization_volume_percent": 70.0
}
```

> `ord-003` is excluded because it is **hazmat** and cannot be combined with non-hazmat orders.

---

## API Reference

### `POST /api/v1/load-optimizer/optimize`

| Field | Type | Description |
|---|---|---|
| `truck.id` | string | Truck identifier |
| `truck.max_weight_lbs` | int | Max weight capacity in pounds |
| `truck.max_volume_cuft` | int | Max volume capacity in cubic feet |
| `orders[].id` | string | Unique order identifier |
| `orders[].payout_cents` | long | Carrier payout in cents (integer, never float) |
| `orders[].weight_lbs` | int | Order weight in pounds |
| `orders[].volume_cuft` | int | Order volume in cubic feet |
| `orders[].origin` | string | Pickup city |
| `orders[].destination` | string | Delivery city |
| `orders[].pickup_date` | date | Format: `yyyy-MM-dd` |
| `orders[].delivery_date` | date | Format: `yyyy-MM-dd` |
| `orders[].is_hazmat` | boolean | Hazmat flag (default: false) |

### HTTP Status Codes

| Code | Meaning |
|---|---|
| `200` | Optimization successful |
| `400` | Invalid input (bad dates, duplicate IDs, missing fields) |
| `413` | Payload too large (> 22 orders) |
| `500` | Internal server error |

---

## Design Patterns Used

| Pattern | Where | Why |
|---|---|---|
| **Strategy** | `OptimizationStrategy` interface + `BitmaskDpOptimizer` / `BacktrackingOptimizer` | Swap algorithms without touching service/controller |
| **Factory** | `OptimizerFactory` | Selects strategy based on order count (n ≤ 22 → bitmask, else backtracking) |
| **Chain of Responsibility** | `ValidationHandler` chain | Extensible validation: payload size → duplicate IDs → date logic |
| **Null Object** | `OptimizationResult.empty()` | Avoids null propagation in service |
| **Builder** | `OptimizeResponse`, `OptimizationResult` | Readable, immutable construction |
| **Mapper** | `DomainMapper` | Clean DTO ↔ domain separation |

---

## Algorithm: Bitmask Dynamic Programming

```
State:    dp[mask] = { payout, weight, volume }
          mask is an integer bitmask — bit i = order[i] is selected

Base:     dp[0b000] = { 0, 0, 0 }

Transition:
  for each mask (0 → 2^n):
    for each order i not in mask:
      if weight + order.weight ≤ maxWeight AND volume + order.volume ≤ maxVolume:
        newMask = mask | (1 << i)
        if newPayout > dp[newMask].payout → update

Answer:   mask with highest payout across all valid states
```

**Complexity:** Time O(n · 2ⁿ), Space O(2ⁿ). For n=22: ~88M ops, ~80MB — runs in < 800ms.

**Pre-processing steps before DP:**
1. Drop orders that individually exceed truck capacity (reduces n)
2. Group by `(origin, destination)` lane — DP runs per group
3. Split each group by hazmat flag — prevents illegal mixed loads

---

## Project Structure

```
src/main/java/com/smartload/
├── SmartLoadApplication.java
├── controller/        LoadOptimizerController.java
├── service/           LoadOptimizerService.java (interface)
│   └── impl/          LoadOptimizerServiceImpl.java
├── optimizer/         OptimizationStrategy.java, OptimizationResult.java, OptimizerFactory.java
│   └── impl/          BitmaskDpOptimizer.java, BacktrackingOptimizer.java
├── compatibility/     CompatibilityFilter.java (interface)
│   └── impl/          LaneCompatibilityFilter.java
├── validation/        ValidationHandler.java, ValidationResult.java
│   └── handlers/      PayloadSizeValidationHandler.java,
│                      DuplicateOrderIdValidationHandler.java,
│                      OrderDateValidationHandler.java
├── domain/            Truck.java, Order.java, LaneKey.java
├── dto/
│   ├── request/       OptimizeRequest.java, TruckRequest.java, OrderRequest.java
│   └── response/      OptimizeResponse.java, ErrorResponse.java
├── mapper/            DomainMapper.java
├── exception/         GlobalExceptionHandler.java, InvalidInputException.java,
│                      PayloadTooLargeException.java
└── config/            ValidationChainConfig.java
```

---

## Tech Stack

- **Java 17** + **Spring Boot 3.2**
- **Lombok** — boilerplate reduction
- **Bean Validation (Jakarta)** — field-level validation
- **Spring Actuator** — health endpoint
- **Docker** — multi-stage build (Maven builder → slim JRE Alpine runtime)
