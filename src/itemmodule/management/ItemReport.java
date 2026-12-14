package itemmodule.management;

import java.util.List;
import itemmodule.Item;
import itemmodule.ItemCategory;
import itemmodule.ItemStatus;

public class ItemReport {

    public void displaySummary(List<Item> items) {
        if (items == null || items.isEmpty()) {
            System.out.println("No items available to generate a report.");
            return;
        }

        System.out.println("========== ITEM SUMMARY REPORT ==========");
        System.out.println("Total Items: " + items.size());

        System.out.println("\n--- By Status ---");
        for (ItemStatus status : ItemStatus.values()) {
            int count = 0;
            for (Item item : items) {
                if (item.getStatus() == status) {
                    count++;
                }
            }
            System.out.println(status + ": " + count);
        }

        System.out.println("\n--- By Category ---");
        for (ItemCategory category : ItemCategory.values()) {
            int count = 0;
            for (Item item : items) {
                if (item.getCategory() == category) {
                    count++;
                }
            }
            System.out.println(category + ": " + count);
        }
        System.out.println("=========================================");
    }
}
