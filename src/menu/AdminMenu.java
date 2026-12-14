package menu;

import model.User;
import service.UserService;
import service.ItemService;
import service.ClaimService;
import claim.ClaimRequest;

import java.util.Scanner;
import java.util.List;

public class AdminMenu {

    private Scanner scanner = new Scanner(System.in);

    private User admin;
    private UserService userService = new UserService();
    private ItemService itemService = new ItemService();
    private ItemMenuHelper itemMenuHelper = new ItemMenuHelper();
    private ClaimService claimService;

    public AdminMenu(User admin, ClaimService claimService) {
        this.admin = admin;
        this.claimService = claimService;
    }

    public void displayMenu() {

        int choice;

        do {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. View All Users");
            System.out.println("2. View All Items");
            System.out.println("3. Search Item");
            System.out.println("4. View All Claims");
            System.out.println("5. Approve Claim");
            System.out.println("6. Reject Claim");
            System.out.println("7. Remove User");
            System.out.println("8. Logout");

            System.out.print("Enter choice: ");
            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {

                case 1:
                    userService.displayUsers();
                    break;

                case 2:
                    itemService.displayItems();
                    break;

                case 3:
                    itemMenuHelper.searchItemByName();
                    break;

                case 4:
                    viewAllClaims();
                    break;

                case 5:
                    approveClaim();
                    break;

                case 6:
                    rejectClaim();
                    break;

                case 7:
                    removeUser();
                    break;

                case 8:
                    System.out.println("Admin logged out.");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 8);
    }

    private void viewAllClaims() {

        List<ClaimRequest> claims = claimService.viewAllClaims();

        if (claims.isEmpty()) {
            System.out.println("No claims available.");
        } else {
            for (ClaimRequest claim : claims) {
                System.out.println(claim);
            }
        }
    }

    private void approveClaim() {

        System.out.print("Enter Claim ID: ");
        String claimId = scanner.nextLine();

        try {
            claimService.approveClaim(claimId);
            System.out.println("Claim approved successfully!");

        } catch (Exception e) {
            System.out.println("Unable to approve claim.");
            e.printStackTrace();
        }
    }

    private void rejectClaim() {

        System.out.print("Enter Claim ID: ");
        String claimId = scanner.nextLine();

        try {
            claimService.rejectClaim(claimId);
            System.out.println("Claim rejected successfully!");

        } catch (Exception e) {
            System.out.println("Unable to reject claim.");
            e.printStackTrace();
        }
    }

    private void removeUser() {

        System.out.print("Enter User ID to remove: ");
        String userId = scanner.nextLine();

        userService.removeUser(userId);

        System.out.println("User removal request completed.");
    }
}