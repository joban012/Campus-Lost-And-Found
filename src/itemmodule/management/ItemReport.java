package itemmodule.management;

import java.util.List;
import itemmodule.Item;
import itemmodule.ItemStatus;

public class ItemReport {

    public void displaySummary(List<Item> items) {
        if (items == null) {
            System.out.println("No items available.");
            return;
        }

        System.out.println("===== ITEM SUMMARY =====");
        System.out.println("Total Items: " + items.size());

        for (ItemStatus status : ItemStatus.values()) {
            int count = 0;

            for (Item item : items) {
                if (item.getStatus() == status) {
                    count++;
                }
            }

            System.out.println(status + ": " + count);
        }
    }
}
