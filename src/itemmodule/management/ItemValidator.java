package itemmodule.management;

import java.util.List;
import itemmodule.Item;

public class ItemValidator {

    public void validateItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }

        if (item.getItemId() == null || item.getItemId().trim().isEmpty()) {
            throw new IllegalArgumentException("Item ID is required.");
        }

        if (item.getItemName() == null || item.getItemName().trim().isEmpty()) {
            throw new IllegalArgumentException("Item name is required.");
        }

        if (item.getDescription() == null || item.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Item description is required.");
        }

        if (item.getCategory() == null) {
            throw new IllegalArgumentException("Item category is required.");
        }

        if (item.getStatus() == null) {
            throw new IllegalArgumentException("Item status is required.");
        }

        if (item.getDate() == null || item.getDate().trim().isEmpty()) {
            throw new IllegalArgumentException("Item date is required.");
        }
    }

    public boolean isDuplicateId(List<Item> items, String itemId) {
        if (items == null || itemId == null) {
            return false;
        }

        for (Item item : items) {
            if (item.getItemId() != null && item.getItemId().equalsIgnoreCase(itemId.trim())) {
                return true;
            }
        }

        return false;
    }
}
