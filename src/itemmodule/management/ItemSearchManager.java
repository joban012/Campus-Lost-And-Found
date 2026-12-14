package itemmodule.management;

import java.util.ArrayList;
import java.util.List;
import itemmodule.Item;
import itemmodule.ItemCategory;
import itemmodule.ItemStatus;

public class ItemSearchManager {

    public Item searchById(List<Item> items, String itemId) {
        if (items == null || itemId == null || itemId.trim().isEmpty()) {
            return null;
        }

        for (Item item : items) {
            if (item.getItemId() != null && item.getItemId().equalsIgnoreCase(itemId.trim())) {
                return item;
            }
        }

        return null;
    }

    public List<Item> searchByName(List<Item> items, String name) {
        List<Item> result = new ArrayList<>();

        if (items == null || name == null || name.trim().isEmpty()) {
            return result;
        }

        String keyword = name.trim().toLowerCase();
        for (Item item : items) {
            if (item.getItemName() != null &&
                item.getItemName().toLowerCase().contains(keyword)) {
                result.add(item);
            }
        }

        return result;
    }

    public List<Item> filterByStatus(List<Item> items, ItemStatus status) {
        List<Item> result = new ArrayList<>();

        if (items == null || status == null) {
            return result;
        }

        for (Item item : items) {
            if (item.getStatus() == status) {
                result.add(item);
            }
        }

        return result;
    }

    public List<Item> filterByCategory(List<Item> items, ItemCategory category) {
        List<Item> result = new ArrayList<>();

        if (items == null || category == null) {
            return result;
        }

        for (Item item : items) {
            if (item.getCategory() == category) {
                result.add(item);
            }
        }

        return result;
    }
}
