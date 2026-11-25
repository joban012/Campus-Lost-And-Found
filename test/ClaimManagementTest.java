package claim;

import model.User;
import itemmodule.Item;
import itemmodule.ItemCategory;
import itemmodule.ItemStatus;

public class ClaimManagementTest {

    public static void main(String[] args) {

        ClaimService service = new ClaimService();

        // Create a student
        User student = new User(
                "U101",
                "Rahul",
                "rahul@gmail.com",
                "9876543210"
        );

        // Create two items
        Item item1 = new Item(
                "I101",
                "Laptop",
                "Black Dell Laptop",
                ItemCategory.ELECTRONICS,
                ItemStatus.FOUND,
                null,
                "25-11-2026"
        );

        Item item2 = new Item(
                "I102",
                "Notebook",
                "Blue notebook",
                ItemCategory.BOOKS,
                ItemStatus.FOUND,
                null,
                "25-11-2026"
        );

        // Create two claims
        ClaimRequest claim1 = new ClaimRequest(
                "C101", student, item1,
                "The laptop belongs to me."
        );

        ClaimRequest claim2 = new ClaimRequest(
                "C102", student, item2,
                "This is my notebook."
        );

        // TEST 1: Submit claims
        System.out.println("\n--- TEST 1: SUBMIT CLAIMS ---");

        service.submitClaim(claim1);
        service.submitClaim(claim2);

        // TEST 2: Search claim
        System.out.println("\n--- TEST 2: SEARCH CLAIM ---");

        ClaimRequest result = service.searchClaimById("C101");

        if (result != null) {
            System.out.println(result);
        } else {
            System.out.println("Claim not found.");
        }

        // TEST 3: View all claims
        System.out.println("\n--- TEST 3: VIEW ALL CLAIMS ---");

        for (ClaimRequest claim : service.viewAllClaims()) {
            System.out.println(claim);
        }

        // TEST 4: Approve claim
        System.out.println("\n--- TEST 4: APPROVE CLAIM ---");

        service.approveClaim("C101");
        
        System.out.println("Updated Status: "
                + service.searchClaimById("C101").getStatus());

        System.out.println("Updated Item Status: "+ item1.getStatus());

        // TEST 5: Reject claim
        System.out.println("\n--- TEST 5: REJECT CLAIM ---");

        service.rejectClaim("C102");

        System.out.println("Updated Status: "
                + service.searchClaimById("C102").getStatus());

        // TEST 6: Duplicate claim ID
        System.out.println("\n--- TEST 6: DUPLICATE CLAIM ---");

        try {
            ClaimRequest duplicate = new ClaimRequest(
                    "C101", student, item1,
                    "Duplicate claim."
            );

            service.submitClaim(duplicate);

        } catch (IllegalArgumentException e) {
            System.out.println("Expected error: " + e.getMessage());
        }

        // TEST 7: Invalid claim
        System.out.println("\n--- TEST 7: INVALID CLAIM ---");

        try {
            service.submitClaim(null);

        } catch (IllegalArgumentException e) {
            System.out.println("Expected error: " + e.getMessage());
        }

        // TEST 8: Prevent multiple approvals for the same item
        System.out.println("\n--- TEST 8: MULTIPLE CLAIMS FOR SAME ITEM ---");
        try {
            ClaimRequest secondClaim = new ClaimRequest(
                "C103",
                student,
                item1,
                "I also claim this laptop."
            );
            service.submitClaim(secondClaim);
            service.approveClaim("C103");
        } catch (IllegalStateException e) {
            System.out.println("Expected error: " + e.getMessage());
        }
        System.out.println("\n--- ALL TESTS COMPLETED ---");
    }
}