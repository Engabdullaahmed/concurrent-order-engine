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
