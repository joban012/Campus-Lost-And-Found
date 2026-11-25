import service.UserService;
import service.ItemService;
import claim.ClaimService;

public class Main {

    public static void main(String[] args) {

        UserService userService = new UserService();
        ItemService itemService = new ItemService();
        ClaimService claimService = new ClaimService();

        System.out.println("================================");
        System.out.println("    CAMPUS LOST AND FOUND");
        System.out.println("================================");

        System.out.println("User Management: Ready");
        System.out.println("Item Management: Ready");
        System.out.println("Claim Management: Ready");

        System.out.println("\nApplication started successfully!");
    }
}