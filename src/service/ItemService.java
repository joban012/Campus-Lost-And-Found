package service;

import java.util.ArrayList;
import itemmodule.Item;

public class ItemService {

    private ArrayList<Item> items;

    public ItemService() {
        items = new ArrayList<>();
    }

    public boolean addItem(Item item) {

        if (item == null) {
            return false;
        }

        if (searchItemById(item.getItemId()) != null) {
            System.out.println("Item already exists!");
            return false;
        }

        items.add(item);

        System.out.println("Item added successfully!");
        return true;
    }

    public Item searchItemById(String itemId) {

        for (Item item : items) {

            if (item.getItemId().equals(itemId)) {
                return item;
            }
        }

        return null;
    }

    public void displayItems() {

        if (items.isEmpty()) {
            System.out.println("No items available.");
            return;
        }

        for (Item item : items) {
            System.out.println(item);
        }
    }

    public void searchItemByName(String name) {

        boolean found = false;

        for (Item item : items) {

            if (item.getItemName().equalsIgnoreCase(name)) {
                System.out.println(item);
                found = true;
            }
        }

        if (!found) {
            System.out.println("Item not found!");
        }
    }

    public ArrayList<Item> getAllItems() {
        return new ArrayList<>(items);
    }
}