package service;

import claim.ClaimRequest;
import claim.ClaimStatus;
import itemmodule.Item;
import itemmodule.ItemCategory;
import itemmodule.ItemStatus;
import itemmodule.Location;
import model.Admin;
import model.Student;
import model.User;
import utility.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages claim submissions, lookups, approvals, and rejections in MySQL.
 */
public class ClaimService {

    private static final String BASE_CLAIM_SELECT =
            "SELECT c.claim_id, c.description AS claim_description, c.status AS claim_status, "
            + "u.user_id, u.name, u.email, u.phone_number, u.role, "
            + "u.student_id, u.course, u.year, u.admin_id, u.designation, "
            + "i.item_id, i.item_name, i.description AS item_description, i.category, "
            + "i.status AS item_status, i.place, i.landmark, i.date, i.reported_by "
            + "FROM claims c "
            + "JOIN users u ON c.user_id = u.user_id "
            + "JOIN items i ON c.item_id = i.item_id ";

    public String generateClaimId() {
        int maxNumber = 100;
        String sql = "SELECT claim_id FROM claims WHERE claim_id LIKE 'C%'";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("claim_id");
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
            System.out.println("Error generating claim ID: " + e.getMessage());
        }
        return "C" + (maxNumber + 1);
    }

    public void submitClaim(ClaimRequest claim) {
        if (claim == null) {
            throw new IllegalArgumentException("Claim cannot be null.");
        }
        if (claim.getClaimId() == null || claim.getClaimId().trim().isEmpty()) {
            throw new IllegalArgumentException("Claim ID cannot be empty.");
        }
        if (claim.getClaimant() == null || claim.getClaimant().getUserId() == null
                || claim.getClaimant().getUserId().trim().isEmpty()) {
            throw new IllegalArgumentException("Claimant information is required.");
        }
        if (claim.getItem() == null || claim.getItem().getItemId() == null
                || claim.getItem().getItemId().trim().isEmpty()) {
            throw new IllegalArgumentException("Item information is required.");
        }
        if (claim.getDescription() == null || claim.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Claim description cannot be empty.");
        }

        String claimId = claim.getClaimId().trim();
        String userId = claim.getClaimant().getUserId().trim();
        String itemId = claim.getItem().getItemId().trim();

        try (Connection con = DatabaseConnection.getConnection()) {
            if (claimExists(con, claimId)) {
                throw new IllegalArgumentException("Claim ID already exists.");
            }
            if (!userExists(con, userId)) {
                throw new IllegalArgumentException("Claimant user not found in database.");
            }

            ItemStatus currentItemStatus = getItemStatus(con, itemId);
            if (currentItemStatus == null) {
                throw new IllegalArgumentException("Item not found in database.");
            }
            if (currentItemStatus == ItemStatus.CLAIMED || currentItemStatus == ItemStatus.RETURNED) {
                throw new IllegalStateException("This item has already been claimed.");
            }
            if (currentItemStatus != ItemStatus.FOUND) {
                throw new IllegalStateException("Claims can only be submitted for FOUND items.");
            }
            if (hasApprovedClaimForItem(con, itemId)) {
                throw new IllegalStateException("An approved claim already exists for this item.");
            }
            if (hasPendingClaimByUserForItem(con, userId, itemId)) {
                throw new IllegalStateException("You already have a pending claim for this item.");
            }

            String insertSql = "INSERT INTO claims (claim_id, user_id, item_id, description, status) "
                    + "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setString(1, claimId);
                ps.setString(2, userId);
                ps.setString(3, itemId);
                ps.setString(4, claim.getDescription().trim());
                ps.setString(5, claim.getStatus().name());
                ps.executeUpdate();
            }

            System.out.println("Claim submitted successfully! Claim ID: " + claimId);

        } catch (SQLException e) {
            throw new RuntimeException("Database error while submitting claim: " + e.getMessage(), e);
        }
    }

    /**
     * Approves a pending claim and updates the item's status to CLAIMED inside a single transaction.
     */
    public void approveClaim(String claimId) {
        if (claimId == null || claimId.trim().isEmpty()) {
            throw new IllegalArgumentException("Claim ID cannot be empty.");
        }

        String trimmedId = claimId.trim();
        Connection con = null;

        try {
            con = DatabaseConnection.getConnection();
            con.setAutoCommit(false);

            String selectSql = "SELECT c.status AS claim_status, c.item_id, i.status AS item_status "
                    + "FROM claims c JOIN items i ON c.item_id = i.item_id "
                    + "WHERE c.claim_id = ? FOR UPDATE";

            String itemId;
            ClaimStatus claimStatus;
            ItemStatus itemStatus;

            try (PreparedStatement ps = con.prepareStatement(selectSql)) {
                ps.setString(1, trimmedId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        throw new IllegalArgumentException("Claim not found.");
                    }
                    claimStatus = ClaimStatus.valueOf(rs.getString("claim_status"));
                    itemId = rs.getString("item_id");
                    itemStatus = ItemStatus.valueOf(rs.getString("item_status"));
                }
            }

            if (claimStatus != ClaimStatus.PENDING) {
                con.rollback();
                throw new IllegalStateException("Claim has already been processed.");
            }
            if (itemStatus == ItemStatus.CLAIMED || itemStatus == ItemStatus.RETURNED) {
                con.rollback();
                throw new IllegalStateException("This item has already been claimed.");
            }
            if (hasApprovedClaimForItem(con, itemId)) {
                con.rollback();
                throw new IllegalStateException("Another claim for this item has already been approved.");
            }

            String updateClaimSql = "UPDATE claims SET status = 'APPROVED' WHERE claim_id = ?";
            try (PreparedStatement ps = con.prepareStatement(updateClaimSql)) {
                ps.setString(1, trimmedId);
                ps.executeUpdate();
            }

            String updateItemSql = "UPDATE items SET status = 'CLAIMED' WHERE item_id = ?";
            try (PreparedStatement ps = con.prepareStatement(updateItemSql)) {
                ps.setString(1, itemId);
                ps.executeUpdate();
            }

            con.commit();
            System.out.println("Claim approved and item marked as CLAIMED successfully!");

        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw new RuntimeException("Database error while approving claim: " + e.getMessage(), e);
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public void rejectClaim(String claimId) {
        if (claimId == null || claimId.trim().isEmpty()) {
            throw new IllegalArgumentException("Claim ID cannot be empty.");
        }

        String trimmedId = claimId.trim();
        ClaimRequest claim = searchClaimById(trimmedId);
        if (claim == null) {
            throw new IllegalArgumentException("Claim not found.");
        }
        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new IllegalStateException("Claim has already been processed.");
        }

        String sql = "UPDATE claims SET status = 'REJECTED' WHERE claim_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, trimmedId);
            ps.executeUpdate();
            System.out.println("Claim rejected successfully!");
        } catch (SQLException e) {
            throw new RuntimeException("Database error while rejecting claim: " + e.getMessage(), e);
        }
    }

    public List<ClaimRequest> viewAllClaims() {
        List<ClaimRequest> claims = new ArrayList<>();
        String sql = BASE_CLAIM_SELECT + "ORDER BY c.created_at DESC, c.claim_id ASC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                claims.add(mapResultSetToClaim(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error while retrieving claims: " + e.getMessage(), e);
        }

        if (claims.isEmpty()) {
            System.out.println("No claims available.");
        }
        return claims;
    }

    public List<ClaimRequest> getClaimsByUserId(String userId) {
        List<ClaimRequest> claims = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) {
            return claims;
        }

        String sql = BASE_CLAIM_SELECT + "WHERE c.user_id = ? ORDER BY c.created_at DESC, c.claim_id ASC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, userId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    claims.add(mapResultSetToClaim(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving user claims: " + e.getMessage());
        }

        return claims;
    }

    public ClaimRequest searchClaimById(String claimId) {
        if (claimId == null || claimId.trim().isEmpty()) {
            throw new IllegalArgumentException("Claim ID cannot be empty.");
        }

        String sql = BASE_CLAIM_SELECT + "WHERE c.claim_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, claimId.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToClaim(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching claim: " + e.getMessage());
        }

        return null;
    }

    private ClaimRequest mapResultSetToClaim(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        User claimant;
        if ("Student".equalsIgnoreCase(role)) {
            claimant = new Student(
                    rs.getString("user_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone_number"),
                    rs.getString("student_id"),
                    rs.getString("course"),
                    rs.getInt("year"));
        } else if ("Admin".equalsIgnoreCase(role)) {
            claimant = new Admin(
                    rs.getString("user_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone_number"),
                    rs.getString("admin_id"),
                    rs.getString("designation"));
        } else {
            claimant = new User(
                    rs.getString("user_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone_number"));
        }

        String place = rs.getString("place");
        String landmark = rs.getString("landmark");
        Location location = (place != null || landmark != null) ? new Location(place, landmark) : null;

        Item item = new Item(
                rs.getString("item_id"),
                rs.getString("item_name"),
                rs.getString("item_description"),
                ItemCategory.valueOf(rs.getString("category")),
                ItemStatus.valueOf(rs.getString("item_status")),
                location,
                rs.getString("date"),
                rs.getString("reported_by"));

        ClaimRequest claim = new ClaimRequest(
                rs.getString("claim_id"),
                claimant,
                item,
                rs.getString("claim_description"));
        claim.setStatus(ClaimStatus.valueOf(rs.getString("claim_status")));
        return claim;
    }

    private boolean claimExists(Connection con, String claimId) throws SQLException {
        String sql = "SELECT 1 FROM claims WHERE claim_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean userExists(Connection con, String userId) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE user_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private ItemStatus getItemStatus(Connection con, String itemId) throws SQLException {
        String sql = "SELECT status FROM items WHERE item_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ItemStatus.valueOf(rs.getString("status"));
                }
                return null;
            }
        }
    }

    private boolean hasApprovedClaimForItem(Connection con, String itemId) throws SQLException {
        String sql = "SELECT 1 FROM claims WHERE item_id = ? AND status = 'APPROVED'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean hasPendingClaimByUserForItem(Connection con, String userId, String itemId) throws SQLException {
        String sql = "SELECT 1 FROM claims WHERE user_id = ? AND item_id = ? AND status = 'PENDING'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
