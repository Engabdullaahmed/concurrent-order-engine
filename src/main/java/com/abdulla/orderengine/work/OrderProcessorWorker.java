    package com.abdulla.orderengine.work;

    import com.abdulla.orderengine.inventory.InventoryService;
    import com.abdulla.orderengine.model.Order;
    import com.abdulla.orderengine.model.OrderStatus;
    import com.abdulla.orderengine.pipeline.OrderProcessingPipeline;
    import com.abdulla.orderengine.queue.OrderQueue;

    public class OrderProcessorWorker implements Runnable  {

        // like an persone at stay at factory production line
        // at his front production line order queue (orderqueu)
        // and at his back production line inventory service  (inventoryService)
        // at upove head screen of setting and monitoring the production line (orderProcessingPipeline)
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
