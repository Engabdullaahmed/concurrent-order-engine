    package com.abdulla.orderengine.work;

    import com.abdulla.orderengine.inventory.InventoryService;
    import com.abdulla.orderengine.model.Order;
    import com.abdulla.orderengine.model.OrderStatus;
    import com.abdulla.orderengine.pipeline.OrderProcessingPipeline;
    import com.abdulla.orderengine.queue.OrderQueue;

    public class OrderProcessorWorker implements Runnable  {

        OrderQueue orderQueue;
        InventoryService inventoryService;
        OrderProcessingPipeline orderProcessingPipeline;

        public OrderProcessorWorker(OrderQueue orderQueue, InventoryService inventoryService, OrderProcessingPipeline orderProcessingPipeline) {
            this.orderQueue = orderQueue;
            this.inventoryService = inventoryService;
            this.orderProcessingPipeline = orderProcessingPipeline;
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
                        orderProcessingPipeline.incrementProcessed();
                    }
                    else {
                        order.setStatus(OrderStatus.Rejected);
                        orderProcessingPipeline.incrementRejected();
                    }
                }
            }
        }
    }
