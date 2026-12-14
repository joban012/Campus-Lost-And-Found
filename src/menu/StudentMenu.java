package menu;

import claim.ClaimRequest;
import itemmodule.Item;
import itemmodule.ItemStatus;
import model.Student;
import service.ClaimService;
import service.ItemService;
import service.UserService;
import utility.InputHelper;

import java.util.List;

public class StudentMenu {

    private final InputHelper input;
    private final Student loggedInStudent;
    private final UserService userService;
    private final ItemService itemService;
    private final ClaimService claimService;

    public StudentMenu(InputHelper input, Student loggedInStudent,
                       UserService userService, ItemService itemService, ClaimService claimService) {
        this.input = input;
        this.loggedInStudent = loggedInStudent;
        this.userService = userService;
        this.itemService = itemService;
        this.claimService = claimService;
    }

    public void show() {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n==========================================");
            System.out.println("               STUDENT MENU               ");
            System.out.println("==========================================");
            System.out.println("1. Report a Lost Item");
            System.out.println("2. Report a Found Item");
            System.out.println("3. View Lost Items");
            System.out.println("4. View Found Items");
            System.out.println("5. Search for an Item");
            System.out.println("6. Submit a Claim");
            System.out.println("7. View My Claims");
            System.out.println("8. Update My Profile");
            System.out.println("9. Logout");

            int choice = input.readIntInRange("Enter your choice (1-9): ", 1, 9);

            switch (choice) {
                case 1:
                    reportItem(ItemStatus.LOST);
                    break;
                case 2:
                    reportItem(ItemStatus.FOUND);
                    break;
                case 3:
                    System.out.println("\n--- ALL LOST ITEMS ---");
                    itemService.displayLostItems();
                    break;
                case 4:
                    System.out.println("\n--- ALL FOUND ITEMS ---");
                    itemService.displayFoundItems();
                    break;
                case 5:
                    ItemMenuHelper.handleSearchMenu(input, itemService);
                    break;
                case 6:
                    submitClaim();
                    break;
                case 7:
                    viewMyClaims();
                    break;
                case 8:
                    updateMyProfile();
                    break;
                case 9:
                    System.out.println("Logging out...");
                    loggedIn = false;
                    break;
            }
        }
    }

    private void reportItem(ItemStatus status) {
        System.out.println("\n--- REPORT " + status + " ITEM ---");
        try {
            Item item = ItemMenuHelper.readNewItemDetails(
                    input, itemService, status, loggedInStudent.getUserId());
            if (status == ItemStatus.LOST) {
                itemService.reportLostItem(item);
            } else {
                itemService.reportFoundItem(item);
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Error reporting item: " + e.getMessage());
        }
    }

    private void submitClaim() {
        System.out.println("\n--- SUBMIT A CLAIM ---");
        List<Item> foundItems = itemService.getFoundItems();
        if (foundItems.isEmpty()) {
            System.out.println("There are currently no FOUND items available to claim.");
            return;
        }

        itemService.displayItemList(foundItems, "No found items available.");

        String itemId = input.readNonEmptyString("Enter the Item ID you want to claim: ");
        Item targetItem = itemService.searchItemById(itemId);
        if (targetItem == null) {
            System.out.println("Item not found with ID: " + itemId);
            return;
        }
        if (targetItem.getStatus() != ItemStatus.FOUND) {
            System.out.println("Only FOUND items can be claimed. Current status: " + targetItem.getStatus());
            return;
        }

        String description = input.readNonEmptyString(
                "Describe why this item belongs to you (unique marks, contents, serial no, etc.): ");
        String claimId = claimService.generateClaimId();

        try {
            ClaimRequest claim = new ClaimRequest(claimId, loggedInStudent, targetItem, description);
            claimService.submitClaim(claim);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Unable to submit claim: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Error submitting claim: " + e.getMessage());
        }
    }

    private void viewMyClaims() {
        System.out.println("\n--- MY CLAIMS ---");
        List<ClaimRequest> myClaims = claimService.getClaimsByUserId(loggedInStudent.getUserId());
        if (myClaims.isEmpty()) {
            System.out.println("You have not submitted any claims yet.");
            return;
        }
        for (ClaimRequest claim : myClaims) {
            System.out.println(claim);
        }
    }

    private void updateMyProfile() {
        System.out.println("\n--- UPDATE MY PROFILE ---");
        System.out.println("Press Enter to keep the current value.");

        String name = input.readOptionalString("Name [" + loggedInStudent.getName() + "]: ");
        String email = input.readOptionalString("Email [" + loggedInStudent.getEmail() + "]: ");
        String phone = input.readOptionalString("Phone [" + loggedInStudent.getPhoneNumber() + "]: ");
        String password = input.readOptionalString("New Password [hidden]: ");
        String course = input.readOptionalString("Course [" + loggedInStudent.getCourse() + "]: ");
        String yearInput = input.readOptionalString("Year [" + loggedInStudent.getYear() + "]: ");

        String oldName = loggedInStudent.getName();
        String oldEmail = loggedInStudent.getEmail();
        String oldPhone = loggedInStudent.getPhoneNumber();
        String oldPassword = loggedInStudent.getPassword();
        String oldCourse = loggedInStudent.getCourse();
        int oldYear = loggedInStudent.getYear();

        try {
            if (!name.isEmpty()) loggedInStudent.setName(name);
            if (!email.isEmpty()) loggedInStudent.setEmail(email);
            if (!phone.isEmpty()) loggedInStudent.setPhoneNumber(phone);
            if (!password.isEmpty()) {
                if (password.length() < 4) {
                    throw new IllegalArgumentException("Password must be at least 4 characters.");
                }
                loggedInStudent.setPassword(password);
            }
            if (!course.isEmpty()) loggedInStudent.setCourse(course);
            if (!yearInput.isEmpty()) {
                loggedInStudent.setYear(Integer.parseInt(yearInput));
            }

            userService.updateUser(loggedInStudent);
        } catch (NumberFormatException e) {
            restoreProfile(oldName, oldEmail, oldPhone, oldPassword, oldCourse, oldYear);
            System.out.println("Invalid year entered. Profile update cancelled.");
        } catch (RuntimeException e) {
            restoreProfile(oldName, oldEmail, oldPhone, oldPassword, oldCourse, oldYear);
            System.out.println("Profile update failed: " + e.getMessage());
        }
    }

    private void restoreProfile(String name, String email, String phone,
                                String password, String course, int year) {
        loggedInStudent.setName(name);
        loggedInStudent.setEmail(email);
        loggedInStudent.setPhoneNumber(phone);
        loggedInStudent.setPassword(password);
        loggedInStudent.setCourse(course);
        loggedInStudent.setYear(year);
    }
}
