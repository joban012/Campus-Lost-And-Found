import menu.MainMenu;
import service.AuthenticationService;
import service.ClaimService;
import service.ItemService;
import service.UserService;
import utility.DatabaseInitializer;
import utility.InputHelper;

public class Main {
    public static void main(String[] args) {
        DatabaseInitializer.initializeDatabase();
        InputHelper input = new InputHelper();
        UserService userService = new UserService();
        AuthenticationService authService = new AuthenticationService(userService);
        ItemService itemService = new ItemService();
        ClaimService claimService = new ClaimService();
        MainMenu mainMenu = new MainMenu(input, userService, authService, itemService, claimService);
        mainMenu.start();
    }
}
