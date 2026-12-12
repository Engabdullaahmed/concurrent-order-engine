package com.abdulla.orderengine.queue;

import com.abdulla.orderengine.model.Order;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;

public class OrderQueue {

    BlockingQueue<Order> queue;
    int size;
    public  OrderQueue(int size){
    {
        this.size = size;
        queue = new LinkedBlockingDeque<>(size);
    }
}
    public void addOrder(Order order) {
        try { queue.put(order); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

    }

    public Order takeOrder() {
        try { return queue.take(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return null;
    }
}
