package itemmodule.management;

import java.util.ArrayList;
import java.util.List;
import itemmodule.Item;
import itemmodule.ItemStatus;

public class ItemSearchManager {

    public List<Item> searchByName(List<Item> items, String name) {
        List<Item> result = new ArrayList<>();

        if (items == null || name == null || name.trim().isEmpty()) {
            return result;
        }

        for (Item item : items) {
            if (item.getItemName() != null &&
                item.getItemName().toLowerCase().contains(name.toLowerCase())) {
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
}