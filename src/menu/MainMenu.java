package menu;

import model.User;
import service.UserService;
import service.ItemService;
import service.ClaimService;

import java.util.Scanner;
import java.util.List;

public class MainMenu {

    private Scanner scanner = new Scanner(System.in);

    private UserService userService = new UserService();
    private ItemService itemService = new ItemService();

    // One shared ClaimService for both menus
    private ClaimService claimService = new ClaimService();

    public void displayMenu() {

        int choice;

        do {
            System.out.println("\n===== CAMPUS LOST AND FOUND =====");
            System.out.println("1. Register User");
            System.out.println("2. Student Menu");
            System.out.println("3. Admin Menu");
            System.out.println("4. View All Users");
            System.out.println("5. View All Items");
            System.out.println("6. Search Item");
            System.out.println("7. Exit");

            System.out.print("Enter choice: ");
            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {

                case 1:
                    registerUser();
                    break;

                case 2:
                    studentMenu();
                    break;

                case 3:
                    adminMenu();
                    break;

                case 4:
                    userService.displayUsers();
                    break;

                case 5:
                    itemService.displayItems();
                    break;

                case 6:
                    searchItem();
                    break;

                case 7:
                    System.out.println("Thank you for using Campus Lost and Found!");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 7);
    }

    private void registerUser() {

        System.out.print("Enter User ID: ");
        String id = scanner.nextLine();

        System.out.print("Enter Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter Email: ");
        String email = scanner.nextLine();

        System.out.print("Enter Phone Number: ");
        String phone = scanner.nextLine();

        User user = new User(id, name, email, phone);

        userService.registerUser(user);

        System.out.println("User registered successfully!");
    }

    private void studentMenu() {

        System.out.print("Enter Student User ID: ");
        String id = scanner.nextLine();

        User student = userService.searchUserById(id);

        if (student == null) {
            System.out.println("User not found. Please register first.");
            return;
        }

        StudentMenu menu = new StudentMenu(student, claimService);
        menu.displayMenu();
    }

    private void adminMenu() {

        System.out.print("Enter Admin User ID: ");
        String id = scanner.nextLine();

        User admin = userService.searchUserById(id);

        if (admin == null) {
            System.out.println("Admin not found.");
            return;
        }

        AdminMenu menu = new AdminMenu(admin, claimService);
        menu.displayMenu();
    }

    private void searchItem() {

        System.out.print("Enter item name: ");
        String name = scanner.nextLine();

        List<itemmodule.Item> items = itemService.searchItemByName(name);

        if (items.isEmpty()) {
            System.out.println("No items found.");
        } else {
            for (itemmodule.Item item : items) {
                System.out.println(item);
            }
        }
    }
}