package views;

import controllers.LoginMenuController;
import models.App;
import models.Result;
import models.enums.LoginMenuCommands;
import models.enums.Menu;

public class LoginMenu implements AppMenu {
    LoginMenuController loginMenuController = new LoginMenuController();

    public LoginMenu() {
    }

    @Override
    public void run() {
        while (App.getCurrentMenu() == Menu.LoginMenu) {
            String input = AppView.getInput();

            if (LoginMenuCommands.Login.matches(input)) {
                Result result = loginMenuController.login(input);
                System.out.println(result.message());
                if (result.success()) {
                    App.setCurrentMenu(Menu.Dashboard);
                }
            } else if (LoginMenuCommands.ForgetPassword.matches(input)) {
                Result result = loginMenuController.forgetPassword(input);
                System.out.println(result.message());
            } else if (LoginMenuCommands.GoToSignUp.matches(input)) {
                System.out.println("you are now in signup menu!");
                App.setCurrentMenu(Menu.SignUpMenu);
            } else if (LoginMenuCommands.Exit.matches(input)) {
                App.setCurrentMenu(Menu.Exit);
            } else {
                System.out.println("invalid command!");
            }
        }
    }
}
