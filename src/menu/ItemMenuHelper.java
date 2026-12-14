package menu;

import itemmodule.Item;
import itemmodule.ItemCategory;
import itemmodule.ItemStatus;
import itemmodule.Location;
import service.ItemService;
import utility.InputHelper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ItemMenuHelper {

    public static Item readNewItemDetails(InputHelper input, ItemService itemService,
                                          ItemStatus status, String reportedByUserId) {
        String suggestedId = itemService.generateItemId();
        String enteredId = input.readOptionalString(
                "Enter Item ID (press Enter for auto-generated " + suggestedId + "): ");
        String itemId = enteredId.isEmpty() ? suggestedId : enteredId;

        String name = input.readNonEmptyString("Enter Item Name: ");
        String description = input.readNonEmptyString("Enter Description: ");
        ItemCategory category = readCategory(input);

        String place = input.readNonEmptyString("Enter Location / Place (e.g., Library, Block B): ");
        String landmark = input.readNonEmptyString("Enter Landmark (e.g., Near Reading Hall): ");

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        String enteredDate = input.readOptionalString(
                "Enter Date (dd-MM-yyyy, press Enter for today " + today + "): ");
        String date = enteredDate.isEmpty() ? today : enteredDate;

        Location location = new Location(place, landmark);
        return new Item(itemId, name, description, category, status, location, date, reportedByUserId);
    }

    public static ItemCategory readCategory(InputHelper input) {
        ItemCategory[] categories = ItemCategory.values();
        System.out.println("Select Category:");
        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + ". " + categories[i]);
        }
        int choice = input.readIntInRange("Choose category (1-" + categories.length + "): ", 1, categories.length);
        return categories[choice - 1];
    }

    public static ItemStatus readStatus(InputHelper input) {
        ItemStatus[] statuses = ItemStatus.values();
        System.out.println("Select Status:");
        for (int i = 0; i < statuses.length; i++) {
            System.out.println((i + 1) + ". " + statuses[i]);
        }
        int choice = input.readIntInRange("Choose status (1-" + statuses.length + "): ", 1, statuses.length);
        return statuses[choice - 1];
    }

    public static void handleSearchMenu(InputHelper input, ItemService itemService) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- SEARCH / FILTER ITEMS ---");
            System.out.println("1. Search by Item ID");
            System.out.println("2. Search by Item Name");
            System.out.println("3. Filter by Category");
            System.out.println("4. Filter by Status");
            System.out.println("5. Back");

            int choice = input.readIntInRange("Enter your choice (1-5): ", 1, 5);
            switch (choice) {
                case 1:
                    String id = input.readNonEmptyString("Enter Item ID: ");
                    Item found = itemService.searchItemById(id);
                    if (found != null) {
                        System.out.println("----------------------------------");
                        System.out.println(found);
                        System.out.println("----------------------------------");
                    } else {
                        System.out.println("No item found with ID: " + id);
                    }
                    break;
                case 2:
                    String name = input.readNonEmptyString("Enter Item Name keyword: ");
                    List<Item> byName = itemService.searchItemByName(name);
                    itemService.displayItemList(byName, "No matching items found.");
                    break;
                case 3:
                    ItemCategory category = readCategory(input);
                    List<Item> byCategory = itemService.filterByCategory(category);
                    itemService.displayItemList(byCategory, "No items found in category: " + category);
                    break;
                case 4:
                    ItemStatus status = readStatus(input);
                    List<Item> byStatus = itemService.filterByStatus(status);
                    itemService.displayItemList(byStatus, "No items found with status: " + status);
                    break;
                case 5:
                    back = true;
                    break;
            }
        }
    }
}
