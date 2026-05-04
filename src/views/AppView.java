package views;

import models.App;
import models.enums.Menu;

import java.util.Scanner;

public class AppView {
    private static final Scanner scanner = new Scanner(System.in);

    public AppView() {
        App.setCurrentMenu(Menu.SignUpMenu);
    }

    public static void run() {
        do {
            App.getCurrentMenu().run();
        } while (App.getCurrentMenu() != Menu.Exit);
    }

    public static String getInput() {
        return scanner.nextLine().trim();
    }
}