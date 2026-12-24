
# Concurrent Order Engine (`v1.0-core`)

A multithreaded Java order-processing engine built to practice safe concurrency, shared-state synchronization, producer-consumer queues, and graceful pipeline shutdown before wiring a persistence layer.

## Key Concurrency Concepts Implemented
- **Mutual Exclusion & Critical Sections:** `ReentrantLock` with `try`/`finally` release guarantees in `InventoryService` to prevent race conditions and overselling.
- **Producer-Consumer & Backpressure:** Bounded `BlockingQueue` (`OrderQueue`) decoupling order submission from worker consumption.
- **Worker Execution & Thread Pools:** Fixed `ExecutorService` thread pool executing `Runnable` workers (`OrderProcessorWorker`).
- **Graceful Shutdown & Draining:** `POISON_PILL` sentinel injection paired with `executorService.shutdown()` and bounded `awaitTermination` inside `OrderProcessingPipeline`.
- **Thread-Safe Metrics:** Lock-free `AtomicInteger` counters tracking `processed` and `rejected` orders.
- **Interruption Handling:** Safe handling of `InterruptedException` across queue blocking operations and shutdown.

## Project Structure
```text
concurrent-order-engine/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/abdulla/orderengine/
    │   │       ├── example/       # Main.java stress simulation runner (2,000 orders)
    │   │       ├── inventory/     # Stock storage & lock-guarded reservation (InventoryService)
    │   │       ├── model/         # Order entity & lifecycle states (Order, OrderStatus)
    │   │       ├── pipeline/      # ExecutorService orchestration & shutdown (OrderProcessingPipeline)
    │   │       ├── queue/         # Bounded blocking queue wrapper (OrderQueue)
    │   │       └── work/          # Runnable worker logic (OrderProcessorWorker)
    │   └── resources/             # Configuration / future SQL & app properties
    └── test/                      # Unit & concurrency tests (planned)

```

## Data Flow

```text
[Main / Caller]
      │
      ├── 1. Seeds stock ──────────────────────────► inventory/ (InventoryService)
      │
      ├── 2. Submits Order ──────────────────────► pipeline/ (OrderProcessingPipeline)
      │                                                  │
      │                                                  ▼
      │                                            queue/ (OrderQueue)
      │                                                  │
      │                                                  ▼
      │                                            work/ (OrderProcessorWorker)
      │                                                  │
      │                          ┌───────────────────────┴───────────────────────┐
      │                          ▼                                               ▼
      │                  Checks & reserves stock                        Updates OrderStatus
      │               (inventory/InventoryService)                  (Reserved / Rejected)
      │                          │                                               │
      │                          └───────────────────────┬───────────────────────┘
      │                                                  ▼
      └── 3. Shuts down & verifies invariants ◄── Atomic counters & final stock state

```

1. **Seed & Submit (`Main` → `OrderProcessingPipeline`):** Initializes `OrderQueue`, `InventoryService`, and `OrderProcessingPipeline` (4 workers), seeds `SKU-1` (`500`) and `SKU-2` (`300`), and submits `2,000` orders.
2. **Queueing (`OrderProcessingPipeline` → `OrderQueue`):** Buffers orders with backpressure when queue capacity is reached.
3. **Consumption (`OrderQueue` → `OrderProcessorWorker`):** Worker threads pull orders and invoke `InventoryService` under lock protection.
4. **Shutdown & Verification (`Main`):** Calls `shutdown()` to inject `POISON_PILL` sentinels, drain the queue, wait for workers to finish, and verify:
* `processed + rejected == totalOrders`
* Remaining stock for every SKU is `>= 0`
* `(totalInitial - totalRemaining) == processed`



## Sample Output (`Main.java` Stress Simulation)

```text
Processed: 800 | Rejected: 1200
Remaining SKU-1: 0 | Remaining SKU-2: 0
RESULT: PASS

```

## Status & Next Milestone (`v2`)

* **`v1.0-core` (Current):** In-memory concurrent order processing engine verified with a 2,000-order simulation.
* **Planned (`v2`):**
* Add a JDBC `OrderRepository` (MySQL) for order persistence.
* Wrap inventory reservation and status updates inside a single database transaction.
* Add automated JUnit concurrency stress tests.



```


كده تمام، الصفحة الأولى للريبو على GitHub بقت نظيفة وجاهزة. بالتوفيق في اللي جاي يا عبد الله!
