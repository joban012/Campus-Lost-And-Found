package service;

import itemmodule.Item;
import itemmodule.ItemCategory;
import itemmodule.ItemStatus;
import itemmodule.Location;
import utility.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemService {

    public void addItem(Item item) {
        String sql = "INSERT INTO items (item_id, item_name, description, category, status, place, landmark, date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, item.getItemId());
            ps.setString(2, item.getItemName());
            ps.setString(3, item.getDescription());
            ps.setString(4, item.getCategory().name());
            ps.setString(5, item.getStatus().name());
            ps.setString(6, item.getLocation().getPlace());
            ps.setString(7, item.getLocation().getLandmark());
            ps.setString(8, item.getDate());

            ps.executeUpdate();

            System.out.println("Item added successfully!");

        } catch (SQLException e) {
            System.out.println("Error adding item: " + e.getMessage());
        }
    }

    public Item searchItemById(String itemId) {
        String sql = "SELECT * FROM items WHERE item_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, itemId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return createItem(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching item: " + e.getMessage());
        }

        return null;
    }

    public void displayItems() {
        List<Item> items = getAllItems();

        if (items.isEmpty()) {
            System.out.println("No items found.");
            return;
        }

        for (Item item : items) {
            System.out.println(item);
        }
    }

    public List<Item> searchItemByName(String itemName) {
        List<Item> items = new ArrayList<>();

        String sql = "SELECT * FROM items WHERE item_name LIKE ?";

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + itemName + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(createItem(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching items: " + e.getMessage());
        }

        return items;
    }

    public List<Item> getAllItems() {
        List<Item> items = new ArrayList<>();

        String sql = "SELECT * FROM items";

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                items.add(createItem(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving items: " + e.getMessage());
        }

        return items;
    }

    private Item createItem(ResultSet rs) throws SQLException {
        Location location = new Location(
                rs.getString("place"),
                rs.getString("landmark"));

        return new Item(
                rs.getString("item_id"),
                rs.getString("item_name"),
                rs.getString("description"),
                ItemCategory.valueOf(rs.getString("category")),
                ItemStatus.valueOf(rs.getString("status")),
                location,
                rs.getString("date"));
    }
}