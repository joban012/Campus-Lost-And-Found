import menu.MainMenu;
import menu.InputHelper;
import service.UserService;
import service.AuthenticationService;
import service.ItemService;
import service.ClaimService;

public class Main {

    public static void main(String[] args) {

        InputHelper input = new InputHelper();
        UserService userService = new UserService();
        AuthenticationService authenticationService = new AuthenticationService(userService);
        ItemService itemService = new ItemService();
        ClaimService claimService = new ClaimService();

        MainMenu mainMenu = new MainMenu(
                input,
                userService,
                authenticationService,
                itemService,
                claimService);

        mainMenu.run();
    }
}