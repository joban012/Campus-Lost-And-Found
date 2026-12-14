package menu;

import itemmodule.Item;
import itemmodule.ItemCategory;
import itemmodule.ItemStatus;
import itemmodule.Location;
import service.ItemService;

import java.util.List;
import java.util.Scanner;

public class ItemMenuHelper {

    private Scanner scanner = new Scanner(System.in);
    private ItemService itemService = new ItemService();

    public void viewAllItems() {
        itemService.displayItems();
    }

    public void searchItemByName() {
        System.out.print("Enter item name: ");
        String name = scanner.nextLine();

        List<Item> items = itemService.searchItemByName(name);

        if (items.isEmpty()) {
            System.out.println("No items found.");
        } else {
            for (Item item : items) {
                System.out.println(item);
            }
        }
    }

    public void reportFoundItem() {
        try {
            System.out.print("Enter Item ID: ");
            String id = scanner.nextLine();

            System.out.print("Enter Item Name: ");
            String name = scanner.nextLine();

            System.out.print("Enter Description: ");
            String description = scanner.nextLine();

            System.out.println("Available Categories:");

            for (ItemCategory category : ItemCategory.values()) {
                System.out.println(category);
            }

            System.out.print("Enter Category: ");
            ItemCategory category = ItemCategory.valueOf(scanner.nextLine().toUpperCase());

            System.out.print("Enter Place: ");
            String place = scanner.nextLine();

            System.out.print("Enter Landmark: ");
            String landmark = scanner.nextLine();

            System.out.print("Enter Date: ");
            String date = scanner.nextLine();

            Location location = new Location(place, landmark);

            Item item = new Item(
                    id,
                    name,
                    description,
                    category,
                    ItemStatus.FOUND,
                    location,
                    date);

            itemService.addItem(item);

            System.out.println("Found item reported successfully!");

        } catch (Exception e) {
            System.out.println("Unable to report item.");
            e.printStackTrace();
        }
    }
}