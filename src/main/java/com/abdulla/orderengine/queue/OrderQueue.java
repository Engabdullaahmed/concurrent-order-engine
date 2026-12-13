package com.abdulla.orderengine.queue;

import com.abdulla.orderengine.model.Order;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;

public class OrderQueue {

    BlockingQueue<Order> queue; // we use it for thread safe queue implementation, so that multiple threads can add and take orders from the queue without any issues.
    int size;
    public  OrderQueue(int size){
    {
        this.size = size;
        queue = new LinkedBlockingDeque<>(size);
    }
}
    public void addOrder(Order order) {
        try { queue.put(order); }
        // we use put method instead of add method because put method will block the thread if the queue is full,

        catch (InterruptedException e) { Thread.currentThread().interrupt(); }

    }

    public Order takeOrder() {
        try { return queue.take(); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return null;
    }
}
