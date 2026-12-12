package com.abdulla.orderengine.work;

import com.abdulla.orderengine.inventory.InventoryService;
import com.abdulla.orderengine.model.Order;
import com.abdulla.orderengine.model.OrderStatus;
import com.abdulla.orderengine.queue.OrderQueue;

public class OrderProcessorWorker implements Runnable  {

    OrderQueue orderQueue;
    InventoryService inventoryService;

    public OrderProcessorWorker(OrderQueue orderQueue, InventoryService inventoryService) {
        this.orderQueue = orderQueue;
        this.inventoryService = inventoryService;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted())
        {
            Order order = orderQueue.takeOrder();
            if(order == null)
            {
                break;
            }
            else {
                if(inventoryService.reserverstock(order.getQuantity(), order.getProductId()))
                {
                    order.setStatus(OrderStatus.Reserved);
                }
                else {
                    order.setStatus(OrderStatus.Rejected);
                }
            }
        }
    }
}
