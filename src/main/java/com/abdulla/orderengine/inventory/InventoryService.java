package com.abdulla.orderengine.inventory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class InventoryService {
    private final ReentrantLock lock = new ReentrantLock();
    private final Map<String, Integer> inventory = new HashMap<>();

    public void addProduct(String productId, int quantity) {
        if (productId == null || productId.isEmpty() || quantity <= 0) { // hanlde some edge cases
            throw new IllegalArgumentException("Invalid product ID or quantity");
        }
        lock.lock();
        try {
            inventory.put(productId, quantity);
        } finally {
            lock.unlock();
        }
    }

    // just reserver the stock if available and return true if reserved else return false
    public boolean reserverstock(int quantity, String productId) {
        if (productId == null || productId.isEmpty() || quantity <= 0) { // hanlde some edge cases
            return false;
        }
        lock.lock();
        try {
            if (inventory.containsKey(productId) && inventory.get(productId) >= quantity) {
                inventory.put(productId, inventory.get(productId) - quantity);
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    // just release the stock and return true if released else return false
    public boolean releaseStock(int quantity, String productId) {
        if (productId == null || productId.isEmpty() || quantity <= 0) { // hanlde some edge cases
            return false;
        }
        lock.lock();
        try {
            Integer stock = inventory.get(productId);
            if (stock == null) {
                return false;
            }
            try {
                int updatedStock = Math.addExact(stock, quantity); // check for integer overflow
                inventory.put(productId, updatedStock);
                return true;
            } catch (ArithmeticException e) {
                return false;
            }
        } finally {
            lock.unlock();
        }
    }

    public int getAvailableStock(String productId) {
        if (productId == null || productId.isEmpty()) { // hanlde some edge cases
            return 0;
        }
        lock.lock();
        try {

            return inventory.getOrDefault(productId, 0);
        } finally {
            lock.unlock();
        }
        // we use getOrDefalt not to throw null pointer exception if productId is not present in the inventory
    }

}
