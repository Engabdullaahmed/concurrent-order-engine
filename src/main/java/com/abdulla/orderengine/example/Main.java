package com.abdulla.orderengine.example;

import com.abdulla.orderengine.inventory.InventoryService;
import com.abdulla.orderengine.model.Order;
import com.abdulla.orderengine.pipeline.OrderProcessingPipeline;
import com.abdulla.orderengine.queue.OrderQueue;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main() {


        OrderQueue orderQueue = new OrderQueue(10);
        InventoryService inventoryService = new InventoryService();


        OrderProcessingPipeline orderProcessingPipeline = new OrderProcessingPipeline(orderQueue, inventoryService, 5);

        // handle the orders and inventory
        inventoryService.addProduct("product1", 10);
        inventoryService.addProduct("product3", 20);

        // add some orders to the queue
        orderProcessingPipeline.submitOrder(new Order(151,"product1", 15,null));
        orderProcessingPipeline.submitOrder(new Order(152,"product2", 3,null));
        orderProcessingPipeline.submitOrder(new Order(153,"product3", 7,null));



        orderProcessingPipeline.shutdown();
        // just count the processed and rejected orders which that have done depening on the orderprocessingPipeline class and invertoryService class
        System.out.println("Processed: " + orderProcessingPipeline.getProcessedCount());
        System.out.println("Rejected: " + orderProcessingPipeline.getRejectedCount());

        System.out.println("Available stock for product1: " + inventoryService.getAvailableStock("product1"));




    }
}
