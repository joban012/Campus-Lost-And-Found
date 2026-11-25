package claim;

import model.User;
import itemmodule.Item;

public class ClaimRequest {
    private String claimId;
    private User claimant;
    private Item item;
    private String description;
    private ClaimStatus status;

    public ClaimRequest() {
        this.status = ClaimStatus.PENDING;
    }

    public ClaimRequest(String claimId, User claimant, Item item, String description) {

        if (claimId == null || claimId.trim().isEmpty()) {
            throw new IllegalArgumentException("Claim ID cannot be empty.");
        }

        if (claimant == null) {
            throw new IllegalArgumentException("Claimant cannot be null.");
        }

        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }

        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Claim description cannot be empty.");
        }

        this.claimId = claimId;
        this.claimant = claimant;
        this.item = item;
        this.description = description;
        this.status = ClaimStatus.PENDING;
    }

    public String getClaimId() {
        return claimId;
    }

    public void setClaimId(String claimId) {
        if (claimId == null || claimId.trim().isEmpty()) {
            throw new IllegalArgumentException("Claim ID cannot be empty.");
        }
        this.claimId = claimId;
    }

    public User getClaimant() {
        return claimant;
    }

    public void setClaimant(User claimant) {
        if (claimant == null) {
            throw new IllegalArgumentException("Claimant cannot be null.");
        }
        this.claimant = claimant;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        this.item = item;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Claim description cannot be empty.");
        }
        this.description = description;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public void setStatus(ClaimStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Claim status cannot be null.");
        }
        this.status = status;
    }

    @Override
    public String toString() {
        return "========== CLAIM INFORMATION ==========\n" +
                "Claim ID: " + claimId + "\n" +
                "Claimant: " + (claimant != null ? claimant.getName() : "Not assigned") + "\n" +
                "Item ID: " + (item != null ? item.getItemId() : "Not assigned") + "\n" +
                "Item Name: " + (item != null ? item.getItemName() : "Not assigned") + "\n" +
                "Description: " + description + "\n" +
                "Status: " + status + "\n" +
                "=======================================";
    }
}