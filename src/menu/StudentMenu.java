package menu;

import model.User;
import itemmodule.Item;
import claim.ClaimRequest;
import service.ItemService;
import service.ClaimService;

import java.util.Scanner;
import java.util.List;

public class StudentMenu {

    private Scanner scanner = new Scanner(System.in);
    private User student;

    private ItemMenuHelper itemMenuHelper = new ItemMenuHelper();
    private ItemService itemService = new ItemService();
    private ClaimService claimService;

    public StudentMenu(User student, ClaimService claimService) {
        this.student = student;
        this.claimService = claimService;
    }

    public void displayMenu() {

        int choice;

        do {
            System.out.println("\n===== STUDENT MENU =====");
            System.out.println("1. View All Items");
            System.out.println("2. Search Item");
            System.out.println("3. Report Found Item");
            System.out.println("4. Submit Claim");
            System.out.println("5. View My Claims");
            System.out.println("6. Logout");

            System.out.print("Enter choice: ");
            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {

                case 1:
                    itemMenuHelper.viewAllItems();
                    break;

                case 2:
                    itemMenuHelper.searchItemByName();
                    break;

                case 3:
                    itemMenuHelper.reportFoundItem();
                    break;

                case 4:
                    submitClaim();
                    break;

                case 5:
                    viewMyClaims();
                    break;

                case 6:
                    System.out.println("Logged out successfully.");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 6);
    }

    private void submitClaim() {

        try {
            System.out.print("Enter Claim ID: ");
            String claimId = scanner.nextLine();

            System.out.print("Enter Item ID: ");
            String itemId = scanner.nextLine();

            Item item = itemService.searchItemById(itemId);

            if (item == null) {
                System.out.println("Item not found.");
                return;
            }

            System.out.print("Enter proof/details for your claim: ");
            String description = scanner.nextLine();

            ClaimRequest claim = new ClaimRequest(
                    claimId,
                    student,
                    item,
                    description);

            claimService.submitClaim(claim);

            System.out.println("Claim submitted successfully!");

        } catch (Exception e) {
            System.out.println("Unable to submit claim.");
            e.printStackTrace();
        }
    }

    private void viewMyClaims() {

        List<ClaimRequest> claims = claimService.viewAllClaims();

        boolean found = false;

        for (ClaimRequest claim : claims) {

            if (claim.getClaimant().getUserId()
                    .equals(student.getUserId())) {

                System.out.println(claim);
                found = true;
            }
        }

        if (!found) {
            System.out.println("You have not submitted any claims.");
        }
    }
}