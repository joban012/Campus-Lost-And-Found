package menu;

import claim.ClaimRequest;
import itemmodule.ItemStatus;
import model.Admin;
import service.ClaimService;
import service.ItemService;
import service.UserService;
import utility.InputHelper;

import java.util.List;

public class AdminMenu {

    private final InputHelper input;
    private final Admin loggedInAdmin;
    private final UserService userService;
    private final ItemService itemService;
    private final ClaimService claimService;

    public AdminMenu(InputHelper input, Admin loggedInAdmin,
                     UserService userService, ItemService itemService, ClaimService claimService) {
        this.input = input;
        this.loggedInAdmin = loggedInAdmin;
        this.userService = userService;
        this.itemService = itemService;
        this.claimService = claimService;
    }

    public void show() {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n==========================================");
            System.out.println("         ADMIN MENU (" + loggedInAdmin.getName() + ")");
            System.out.println("==========================================");
            System.out.println("1. View All Users");
            System.out.println("2. View All Lost Items");
            System.out.println("3. View All Found Items");
            System.out.println("4. Search Items");
            System.out.println("5. View All Claims");
            System.out.println("6. Approve a Claim");
            System.out.println("7. Reject a Claim");
            System.out.println("8. Update Item Status");
            System.out.println("9. Generate Item Report");
            System.out.println("10. Logout");

            int choice = input.readIntInRange("Enter your choice (1-10): ", 1, 10);

            try {
                switch (choice) {
                case 1:
                    System.out.println("\n--- ALL REGISTERED USERS ---");
                    userService.displayUsers();
                    break;
                case 2:
                    System.out.println("\n--- ALL LOST ITEMS ---");
                    itemService.displayLostItems();
                    break;
                case 3:
                    System.out.println("\n--- ALL FOUND ITEMS ---");
                    itemService.displayFoundItems();
                    break;
                case 4:
                    ItemMenuHelper.handleSearchMenu(input, itemService);
                    break;
                case 5:
                    viewAllClaims();
                    break;
                case 6:
                    approveClaim();
                    break;
                case 7:
                    rejectClaim();
                    break;
                case 8:
                    updateItemStatus();
                    break;
                case 9:
                    itemService.generateItemReport();
                    break;
                case 10:
                    System.out.println("Logging out...");
                    loggedIn = false;
                    break;
                }
            } catch (Exception e) {
                System.out.println("ADMIN OPTION FAILED: " + e.getMessage());
                e.printStackTrace(System.out);
            }
            if (loggedIn) {
                System.out.println("\nOption finished. Returning to Admin Menu...");
            }
        }
    }

    private void viewAllClaims() {
        System.out.println("\n--- ALL CLAIMS ---");
        List<ClaimRequest> claims = claimService.viewAllClaims();
        for (ClaimRequest claim : claims) {
            System.out.println(claim);
        }
    }

    private void approveClaim() {
        System.out.println("\n--- APPROVE A CLAIM ---");
        String claimId = input.readNonEmptyString("Enter Claim ID to approve: ");
        try {
            claimService.approveClaim(claimId);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Cannot approve claim: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Error approving claim: " + e.getMessage());
        }
    }

    private void rejectClaim() {
        System.out.println("\n--- REJECT A CLAIM ---");
        String claimId = input.readNonEmptyString("Enter Claim ID to reject: ");
        try {
            claimService.rejectClaim(claimId);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Cannot reject claim: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Error rejecting claim: " + e.getMessage());
        }
    }

    private void updateItemStatus() {
        System.out.println("\n--- UPDATE ITEM STATUS ---");
        String itemId = input.readNonEmptyString("Enter Item ID: ");
        if (itemService.searchItemById(itemId) == null) {
            System.out.println("Item not found with ID: " + itemId);
            return;
        }
        ItemStatus newStatus = ItemMenuHelper.readStatus(input);
        itemService.updateItemStatus(itemId, newStatus);
    }
}
