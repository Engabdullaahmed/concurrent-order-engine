package com.abdulla.orderengine.inventory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class InventoryService {
    private final ReentrantLock lock = new ReentrantLock();
    private Map<String , Integer> inventory = new HashMap<>();
    public void addProduct(String productId, int quantity) {
        inventory.put(productId, quantity);
    }
    public boolean reserverstock(int quantity,String productId)
    {
        lock.lock();
        try {
            if (inventory.containsKey(productId) && inventory.get(productId) >= quantity) {
                inventory.put(productId, inventory.get(productId) - quantity);
                return true;
            }
            return false;
        }
        finally {
            lock.unlock();
        }
    }
    public int getAvailableStock(String productId)
    {
        // we use getOrDefalt not to throw null pointer exception if productId is not present in the inventory
        return inventory.getOrDefault(productId, 0);
    }

}
