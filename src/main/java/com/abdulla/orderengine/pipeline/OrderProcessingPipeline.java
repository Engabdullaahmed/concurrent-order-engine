package com.abdulla.orderengine.pipeline;

import com.abdulla.orderengine.inventory.InventoryService;
import com.abdulla.orderengine.model.Order;
import com.abdulla.orderengine.queue.OrderQueue;
import com.abdulla.orderengine.work.OrderProcessorWorker;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderProcessingPipeline {

    // Orchestrator mastero deal with all process and compine all classes
    private final AtomicInteger processedCount = new AtomicInteger(0);
    private final AtomicInteger rejectedCount = new AtomicInteger(0);

    private final OrderQueue orderQueue;
    private final InventoryService inventoryService;
    private final ExecutorService executorService;
    private final int countOfWorkers;


    public OrderProcessingPipeline(OrderQueue orderQueue, InventoryService inventoryService, int countOfWorkers) {
        this.orderQueue = orderQueue;
        this.inventoryService = inventoryService;
        if (countOfWorkers <= 0) {
            throw new IllegalArgumentException("countOfWorkers must be greater than 0");
        }
        this.countOfWorkers = countOfWorkers;
        this.executorService = Executors.newFixedThreadPool(countOfWorkers);

        for (int i = 0; i < countOfWorkers; i++) {
            executorService.submit(new OrderProcessorWorker(orderQueue, inventoryService, this));
        }

    }

    public void submitOrder(Order order) {
        orderQueue.addOrder(order);

    }

    public void shutdown() {
        for (int i = 0; i < countOfWorkers; i++) {
            orderQueue.addOrder(OrderQueue.POISON_PILL);
        }
        executorService.shutdown();

        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow(); // must close if not closed after 5 seconds
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public void incrementProcessed() {
        processedCount.incrementAndGet();
    }

    public void incrementRejected() {
        rejectedCount.incrementAndGet();
    }

    public int getProcessedCount() {
        return processedCount.get();
    }

    public int getRejectedCount() {
        return rejectedCount.get();
    }

}