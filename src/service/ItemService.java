package service;

import itemmodule.Item;
import itemmodule.ItemCategory;
import itemmodule.ItemStatus;
import itemmodule.Location;
import itemmodule.management.ItemReport;
import itemmodule.management.ItemSearchManager;
import itemmodule.management.ItemValidator;
import utility.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ItemService {

    private final ItemValidator validator = new ItemValidator();
    private final ItemSearchManager searchManager = new ItemSearchManager();
    private final ItemReport itemReport = new ItemReport();

    public void addItem(Item item) {
        validator.validateItem(item);

        if (validator.isDuplicateId(getAllItems(), item.getItemId())) {
            throw new IllegalArgumentException("Item ID already exists: " + item.getItemId());
        }

        String sql = "INSERT INTO items "
                + "(item_id, item_name, description, category, status, place, landmark, date, reported_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, item.getItemId().trim());
            ps.setString(2, item.getItemName().trim());
            ps.setString(3, item.getDescription().trim());
            ps.setString(4, item.getCategory().name());
            ps.setString(5, item.getStatus().name());

            if (item.getLocation() != null) {
                ps.setString(6, item.getLocation().getPlace());
                ps.setString(7, item.getLocation().getLandmark());
            } else {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
            }

            ps.setString(8, item.getDate().trim());

            if (item.getReportedBy() != null && !item.getReportedBy().trim().isEmpty()) {
                ps.setString(9, item.getReportedBy().trim());
            } else {
                ps.setNull(9, Types.VARCHAR);
            }

            ps.executeUpdate();
            System.out.println("Item added successfully!");

        } catch (SQLException e) {
            throw new RuntimeException("Error adding item: " + e.getMessage(), e);
        }
    }

    public void reportLostItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        item.setStatus(ItemStatus.LOST);
        addItem(item);
    }

    public void reportFoundItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        item.setStatus(ItemStatus.FOUND);
        addItem(item);
    }

    public Item searchItemById(String itemId) {
        if (itemId == null || itemId.trim().isEmpty()) {
            return null;
        }
        return searchManager.searchById(getAllItems(), itemId);
    }

    public List<Item> searchItemByName(String itemName) {
        return searchManager.searchByName(getAllItems(), itemName);
    }

    public List<Item> filterByCategory(ItemCategory category) {
        return searchManager.filterByCategory(getAllItems(), category);
    }

    public List<Item> filterByStatus(ItemStatus status) {
        return searchManager.filterByStatus(getAllItems(), status);
    }

    public List<Item> getLostItems() {
        return filterByStatus(ItemStatus.LOST);
    }

    public List<Item> getFoundItems() {
        return filterByStatus(ItemStatus.FOUND);
    }

    public void displayItems() {
        displayItemList(getAllItems(), "No items found.");
    }

    public void displayLostItems() {
        displayItemList(getLostItems(), "No lost items found.");
    }

    public void displayFoundItems() {
        displayItemList(getFoundItems(), "No found items found.");
    }

    public void displayItemList(List<Item> items, String emptyMessage) {
        if (items == null || items.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (Item item : items) {
            System.out.println("----------------------------------");
            System.out.println(item);
        }
        System.out.println("----------------------------------");
    }

    public boolean updateItem(Item item) {
        validator.validateItem(item);

        String sql = "UPDATE items SET item_name = ?, description = ?, category = ?, "
                + "status = ?, place = ?, landmark = ?, date = ? WHERE item_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, item.getItemName().trim());
            ps.setString(2, item.getDescription().trim());
            ps.setString(3, item.getCategory().name());
            ps.setString(4, item.getStatus().name());

            if (item.getLocation() != null) {
                ps.setString(5, item.getLocation().getPlace());
                ps.setString(6, item.getLocation().getLandmark());
            } else {
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.VARCHAR);
            }

            ps.setString(7, item.getDate().trim());
            ps.setString(8, item.getItemId().trim());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Item updated successfully!");
                return true;
            } else {
                System.out.println("Item not found.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error updating item: " + e.getMessage());
            return false;
        }
    }

    public boolean updateItemStatus(String itemId, ItemStatus newStatus) {
        if (itemId == null || itemId.trim().isEmpty()) {
            throw new IllegalArgumentException("Item ID cannot be empty.");
        }
        if (newStatus == null) {
            throw new IllegalArgumentException("Item status cannot be null.");
        }

        String sql = "UPDATE items SET status = ? WHERE item_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newStatus.name());
            ps.setString(2, itemId.trim());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Item status updated to " + newStatus + "!");
                return true;
            } else {
                System.out.println("Item not found.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error updating item status: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteItem(String itemId) {
        if (itemId == null || itemId.trim().isEmpty()) {
            throw new IllegalArgumentException("Item ID cannot be empty.");
        }

        String sql = "DELETE FROM items WHERE item_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, itemId.trim());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Item deleted successfully!");
                return true;
            } else {
                System.out.println("Item not found.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error deleting item: " + e.getMessage());
            return false;
        }
    }

    public void generateItemReport() {
        itemReport.displaySummary(getAllItems());
    }

    public List<Item> getAllItems() {
        List<Item> items = new ArrayList<>();

        String sql = "SELECT * FROM items ORDER BY item_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                items.add(createItem(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error while retrieving items: " + e.getMessage(), e);
        }

        return items;
    }

    public String generateItemId() {
        int maxNumber = 100;
        String sql = "SELECT item_id FROM items WHERE item_id LIKE 'I%'";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("item_id");
                if (id != null && id.length() > 1) {
                    try {
                        int num = Integer.parseInt(id.substring(1));
                        if (num > maxNumber) {
                            maxNumber = num;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error generating item ID: " + e.getMessage());
        }
        return "I" + (maxNumber + 1);
    }

    private Item createItem(ResultSet rs) throws SQLException {
        String place = rs.getString("place");
        String landmark = rs.getString("landmark");
        Location location = (place != null || landmark != null) ? new Location(place, landmark) : null;

        return new Item(
                rs.getString("item_id"),
                rs.getString("item_name"),
                rs.getString("description"),
                ItemCategory.valueOf(rs.getString("category")),
                ItemStatus.valueOf(rs.getString("status")),
                location,
                rs.getString("date"),
                rs.getString("reported_by"));
    }
}
