import menu.MainMenu;
import utility.DatabaseInitializer;

public class Main {

    public static void main(String[] args) {

        DatabaseInitializer.initializeDatabase();

        MainMenu mainMenu = new MainMenu();

        mainMenu.displayMenu();
    }
}