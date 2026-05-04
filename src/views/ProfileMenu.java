package views;

import controllers.ProfileMenuController;
import models.App;
import models.Result;
import models.User;
import models.enums.Menu;
import models.enums.ProfileMenuCommands;

import java.util.Scanner;

public class ProfileMenu implements AppMenu {
    private final ProfileMenuController profileMenuController;

    public ProfileMenu() {
        this.profileMenuController = new ProfileMenuController();
    }


    @Override
    public void run() {
        Result result;
        while (App.getCurrentMenu() == Menu.ProfileMenu) {
            String input = AppView.getInput();

            if (ProfileMenuCommands.ShowUserInfo.matches(input)) {
                showUserInfo();
            } else if (ProfileMenuCommands.ChangeCurrency.matches(input)) {
                result = profileMenuController.changeCurrency(input);
                System.out.println(result.message());
            } else if (ProfileMenuCommands.ChangeUsername.matches(input)) {
                result = profileMenuController.changeUsername(input);
                System.out.println(result.message());
            } else if (ProfileMenuCommands.ChangePassword.matches(input)) {
                result = profileMenuController.changePassword(input);
                System.out.println(result.message());
            } else if (ProfileMenuCommands.Back.matches(input)) {
                System.out.println("you are now in dashboard!");
                App.setCurrentMenu(Menu.Dashboard);
            } else if (ProfileMenuCommands.Exit.matches(input)) {
                App.setCurrentMenu(Menu.Exit);
            } else {
                System.out.println("invalid command!");
            }
        }
    }

    private void showUserInfo() {
        User loggedInUser = App.getLoggedInUser();
        System.out.println("username : " + loggedInUser.getUsername());
        System.out.println("password : " + loggedInUser.getPassword());
        System.out.println("currency : " + loggedInUser.getCurrency().getName());
        System.out.println("email : " + loggedInUser.getEmail());
        System.out.println("name : " + loggedInUser.getName());
    }
}
