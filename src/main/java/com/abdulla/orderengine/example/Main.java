package com.abdulla.orderengine.example;

import com.abdulla.orderengine.inventory.InventoryService;
import com.abdulla.orderengine.model.Order;
import com.abdulla.orderengine.model.OrderStatus;
import com.abdulla.orderengine.pipeline.OrderProcessingPipeline;
import com.abdulla.orderengine.queue.OrderQueue;

import java.util.Map;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main() {

        Map<String, Integer> initialStock = Map.of(
                "SKU-1", 500,
                "SKU-2", 300
        );
        InventoryService inventoryService = new InventoryService();
        initialStock.forEach(inventoryService::addProduct);


        int workers = 4;
        int totalOrders = 2000;
        String[] skus = {"SKU-1", "SKU-2"};

        OrderQueue orderQueue = new OrderQueue(10);

        OrderProcessingPipeline orderProcessingPipeline = new OrderProcessingPipeline(orderQueue, inventoryService, workers);

        for (int i = 0; i < totalOrders; i++) {
            String sku = skus[i % skus.length]; // switch between SKU-1 and SKU-2 for each order
            Order order = new Order(i + 1, sku, 1, OrderStatus.PENDING);
            orderProcessingPipeline.submitOrder(order);
        }

        orderProcessingPipeline.shutdown();

        int processed = orderProcessingPipeline.getProcessedCount();
        int rejected = orderProcessingPipeline.getRejectedCount();

        int remainingSku1 = inventoryService.getAvailableStock("SKU-1");
        int remainingSku2 = inventoryService.getAvailableStock("SKU-2");
        int totalRemaining = remainingSku1 + remainingSku2;


        int totalInitial = initialStock.values().stream().mapToInt(Integer::intValue).sum();

        System.out.println("Processed: " + processed + " | Rejected: " + rejected);
        System.out.println("Remaining SKU-1: " + remainingSku1 + " | Remaining SKU-2: " + remainingSku2);

        boolean countsMatch = (processed + rejected) == totalOrders;
        boolean stockNonNegative = remainingSku1 >= 0 && remainingSku2 >= 0;
        boolean exactConservation = (totalInitial - totalRemaining) == processed;

        if (countsMatch && stockNonNegative && exactConservation) {
            System.out.println("RESULT: PASS");
        } else {
            System.out.println("RESULT: FAIL");
            throw new IllegalStateException("Validation failed: countsMatch=" + countsMatch
                    + ", stockNonNegative=" + stockNonNegative
                    + ", exactConservation=" + exactConservation);
        }


    }
}
