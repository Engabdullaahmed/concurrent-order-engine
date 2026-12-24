# Concurrent Order & Notification Processing Engine

A Java-based concurrent backend engine built to practice and demonstrate core multithreading, synchronization, and producer-consumer patterns.

## Project Structure

- **`model`**: Core domain entities (`Order`, `OrderStatus`).
- **`inventory`**: Thread-safe inventory management (`InventoryService`) protected by `ReentrantLock` to prevent race conditions during stock reservation.
- **`queue`**: Bounded `BlockingQueue` wrapper (`OrderQueue`) implementing the Producer-Consumer pattern with backpressure and safe interruption handling.
- **`work`**: Background worker (`OrderProcessorWorker` implementing `Runnable`) that consumes orders, reserves inventory, and updates order statuses.

## Concurrency Concepts Covered (In Progress)

- Mutual Exclusion & Critical Sections (`ReentrantLock` with `try/finally`)
- Producer-Consumer & Backpressure (`BlockingQueue`)
- Thread Interruption Handling (`InterruptedException`)
- Worker Execution & Thread Pools (`ExecutorService` — *upcoming*)
- Atomic Metrics, Async Notifications & Coordination Primitives — *upcoming*

# Concurrent Order Engine

A multithreaded Java order-processing engine built to practice safe concurrency, shared-state synchronization, producer-consumer queues, and clean pipeline lifecycle management before wiring a persistence layer.

## Project Idea

The engine simulates high-volume order handling where multiple orders arrive and need stock verification and reservation without race conditions or overselling:

- **Shared Inventory Guarding:** Protects stock mutations using `ReentrantLock` with `try`/`finally` release guarantees.
- **Decoupled Ingestion:** Buffers incoming orders in a bounded blocking queue (`OrderQueue`) so producers and workers stay decoupled.
- **Worker Execution:** Processes orders concurrently via `Runnable` workers (`OrderProcessorWorker`) and updates outcomes (`Reserved` / `Rejected`).
- **Controlled Shutdown:** Coordinates submission, atomic counters (`processed` / `rejected`), and executor termination inside `OrderProcessingPipeline`.

## Project Structure

```text
concurrent-order-engine/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   ├── com/abdulla/orderengine/
    │   │   │   ├── inventory/     # Stock storage & lock-guarded reservation (InventoryService)
    │   │   │   ├── model/         # Order entity & lifecycle states (Order, OrderStatus)
    │   │   │   ├── pipeline/      # ExecutorService orchestration & counters (OrderProcessingPipeline)
    │   │   │   ├── queue/         # Bounded blocking queue wrapper (OrderQueue)
    │   │   │   └── work/          # Runnable worker logic (OrderProcessorWorker)
    │   │   └── org/example/
    │   │       └── Main.java      # Current runner / demo entry point (seed inventory & submit orders)
    │   └── resources/             # Configuration / future SQL & app properties
    └── test/                      # Unit & concurrency tests
```

## Data Flow (Where It Starts & Where It Goes)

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
      └── 3. Shuts down & reads metrics ◄──── Atomic counters & final stock state
```

1. **Seed & Submit (`Main` → `OrderProcessingPipeline`):** Initializes `OrderQueue`, `InventoryService`, and `OrderProcessingPipeline`, loads initial product quantities, and submits `Order` objects.
2. **Queueing (`OrderProcessingPipeline` → `OrderQueue`):** Enqueues orders with backpressure when capacity is reached.
3. **Consumption (`OrderQueue` → `OrderProcessorWorker`):** Worker threads pull orders and invoke `InventoryService` under lock protection.
4. **Resolution & Reporting (`OrderProcessorWorker` → `OrderProcessingPipeline` / `Main`):** Marks each order as `Reserved` or `Rejected`, increments atomic counters, and prints final counts and remaining stock after `shutdown()`.

## Planned Next Milestone

- Add a JDBC `OrderRepository` (MySQL) for order persistence.
- Wrap inventory reservation and status updates inside a single database transaction.
- Verify `awaitTermination` ordering so summary counters always reflect completed workers.
