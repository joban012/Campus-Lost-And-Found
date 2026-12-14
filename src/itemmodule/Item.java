package itemmodule;

public class Item {
    private String itemId;
    private String itemName;
    private String description;
    private ItemCategory category;
    private ItemStatus status;
    private Location location;
    private String date;
    private String reportedBy;

    public Item() {
    }

    public Item(String itemId, String itemName, String description, ItemCategory category, ItemStatus status,
            Location location, String date) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.description = description;
        this.category = category;
        this.status = status;
        this.location = location;
        this.date = date;
    }

    public Item(String itemId, String itemName, String description, ItemCategory category, ItemStatus status,
            Location location, String date, String reportedBy) {
        this(itemId, itemName, description, category, status, location, date);
        this.reportedBy = reportedBy;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ItemCategory getCategory() {
        return category;
    }

    public void setCategory(ItemCategory category) {
        this.category = category;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(String reportedBy) {
        this.reportedBy = reportedBy;
    }

    @Override
    public String toString() {
        String locationStr = (location != null) ? location.toString() : "Place: N/A\nLandmark: N/A";
        return "Item Information:\n" +
                "Item ID: " + itemId + "\n" +
                "Item Name: " + itemName + "\n" +
                "Description: " + description + "\n" +
                "Category: " + category + "\n" +
                "Status: " + status + "\n" +
                "Location:\n" + locationStr + "\n" +
                "Date: " + date +
                (reportedBy != null ? "\nReported By: " + reportedBy : "");
    }
}
