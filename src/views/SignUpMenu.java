package views;

import models.App;
import models.Result;
import models.enums.Menu;
import models.enums.SignUpMenuCommands;
import controllers.SignUpMenuController;


public class SignUpMenu implements AppMenu {
    private final SignUpMenuController signUpMenuController;

    public SignUpMenu() {
        this.signUpMenuController = new SignUpMenuController();
    }

    @Override
    public void run() {

        while (App.getCurrentMenu() == Menu.SignUpMenu) {
            String input = AppView.getInput();

            if (SignUpMenuCommands.Register.matches(input)) {
                Result result = signUpMenuController.register(input);
                System.out.println(result.message());

                if (result.success()) {
                    App.setCurrentMenu(Menu.LoginMenu);
                }
            } else if (SignUpMenuCommands.GoToLogin.matches(input)) {
                System.out.println("you are now in login menu!");
                App.setCurrentMenu(Menu.LoginMenu);
            } else if (SignUpMenuCommands.Exit.matches(input)) {
                App.setCurrentMenu(Menu.Exit);
            } else {
                System.out.println("invalid command!");
            }
        }
    }
}
