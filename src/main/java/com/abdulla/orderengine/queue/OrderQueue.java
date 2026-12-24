package com.abdulla.orderengine.queue;

import com.abdulla.orderengine.model.Order;
import com.abdulla.orderengine.model.OrderStatus;

import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;

public class OrderQueue {

    private final BlockingQueue<Order> queue; // we use it for thread safe queue implementation, so that multiple threads can add and take orders from the queue without any issues.
    private final int size;
    // check if i finish all order or not and deal with that as object
    // like marker to tell the worker that there is no more order to process and he can stop processing and exit the thread
    public static final Order POISON_PILL = new Order(0L, "POISON_PILL", 0, OrderStatus.Rejected);

    public OrderQueue(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Queue size must be greater than 0");
        }
        this.size = size;
        queue = new LinkedBlockingDeque<>(size);

    }

    public void addOrder(Order order) {
        Objects.requireNonNull(order, "Order must not be null");
        try {
            queue.put(order);
        }
        // we use put method instead of add method because put method will block the thread if the queue is full,

        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

    }

    public Order takeOrder() {
        try {
            return queue.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return null;
    }

    public int getSize() {
        return size;
    }

    public static boolean isPoisonPill(Order order) {
        return order == POISON_PILL;
    }
    
}
