package menu;

import model.Admin;
import model.Student;
import service.AuthenticationService;
import service.ClaimService;
import service.ItemService;
import service.UserService;
import utility.InputHelper;

public class MainMenu {

    private final InputHelper input;
    private final UserService userService;
    private final AuthenticationService authService;
    private final ItemService itemService;
    private final ClaimService claimService;

    public MainMenu(InputHelper input, UserService userService, AuthenticationService authService,
                    ItemService itemService, ClaimService claimService) {
        this.input = input;
        this.userService = userService;
        this.authService = authService;
        this.itemService = itemService;
        this.claimService = claimService;
    }

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println("\n==========================================");
            System.out.println("       CAMPUS LOST AND FOUND SYSTEM       ");
            System.out.println("==========================================");
            System.out.println("1. Student Login");
            System.out.println("2. Student Registration");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");

            int choice = input.readIntInRange("Enter your choice (1-4): ", 1, 4);

            switch (choice) {
                case 1:
                    handleStudentLogin();
                    break;
                case 2:
                    handleStudentRegistration();
                    break;
                case 3:
                    handleAdminLogin();
                    break;
                case 4:
                    System.out.println("Thank you for using Campus Lost and Found System. Goodbye!");
                    running = false;
                    break;
            }
        }
    }

    private void handleStudentLogin() {
        System.out.println("\n--- STUDENT LOGIN ---");
        String identifier = input.readNonEmptyString("Enter User ID or Email: ");
        String password = input.readNonEmptyString("Enter Password: ");

        Student student = authService.loginStudent(identifier, password);
        if (student == null) {
            System.out.println("Invalid student credentials. Please try again.");
            return;
        }

        System.out.println("Welcome, " + student.getName() + "!");
        StudentMenu studentMenu = new StudentMenu(input, student, userService, itemService, claimService);
        studentMenu.show();
    }

    private void handleStudentRegistration() {
        System.out.println("\n--- STUDENT REGISTRATION ---");
        try {
            String suggestedId = userService.generateStudentUserId();
            String enteredUserId = input.readOptionalString(
                    "Enter User ID (press Enter for auto-generated " + suggestedId + "): ");
            String userId = enteredUserId.isEmpty() ? suggestedId : enteredUserId;

            String name = input.readNonEmptyString("Enter Full Name: ");
            String email = input.readNonEmptyString("Enter Email: ");
            String phone = input.readNonEmptyString("Enter Phone Number (10 digits): ");
            String password = input.readNonEmptyString("Create Password (min 4 characters): ");
            String studentId = input.readNonEmptyString("Enter Student ID (Roll/Reg No): ");
            String course = input.readNonEmptyString("Enter Course (e.g., B.Tech CSE): ");
            int year = input.readIntInRange("Enter Year of Study (1-10): ", 1, 10);

            Student student = new Student(userId, name, email, phone, password, studentId, course, year);
            authService.registerStudent(student);
            System.out.println("Registration complete! Your User ID is: " + student.getUserId());
        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Error during registration: " + e.getMessage());
        }
    }

    private void handleAdminLogin() {
        System.out.println("\n--- ADMIN LOGIN ---");
        String identifier = input.readNonEmptyString("Enter Admin User ID or Email: ");
        String password = input.readNonEmptyString("Enter Password: ");

        Admin admin = authService.loginAdmin(identifier, password);
        if (admin == null) {
            System.out.println("Invalid admin credentials. Please try again.");
            return;
        }

        System.out.println("Welcome, Admin " + admin.getName() + "!");
        AdminMenu adminMenu = new AdminMenu(input, admin, userService, itemService, claimService);
        adminMenu.show();
    }
}
