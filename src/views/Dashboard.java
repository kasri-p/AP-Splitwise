package views;

import controllers.DashboardController;
import models.App;
import models.Group;
import models.Result;
import models.User;
import models.enums.DashboardCommands;
import models.enums.GroupType;
import models.enums.Menu;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.*;

public class Dashboard implements AppMenu {
    private final DashboardController dashboardController;

    public Dashboard() {
        this.dashboardController = new DashboardController();
    }

    @Override
    public void run() {

        while (App.getCurrentMenu() == Menu.Dashboard) {
            String input = AppView.getInput();

            if (DashboardCommands.CreateGroup.matches(input)) {
                Result result = dashboardController.createGroup(input);
                System.out.println(result.message());
            } else if (DashboardCommands.ShowMyGroups.matches(input)) {
                showMyGroups();
            } else if (DashboardCommands.AddUser.matches(input)) {
                Result result = dashboardController.addUserToGroup(input);
                System.out.println(result.message());
            } else if (DashboardCommands.AddExpense.matches(input)) {
                handleAddExpense(input);
            } else if (DashboardCommands.ShowBalance.matches(input)) {
                Result result = dashboardController.showBalance(input);
                System.out.println(result.message());
            } else if (DashboardCommands.SettleUp.matches(input)) {
                Result result = dashboardController.settleUp(input);
                System.out.println(result.message());
            } else if (DashboardCommands.GoToProfileMenu.matches(input)) {
                System.out.println("you are now in profile menu!");
                App.setCurrentMenu(Menu.ProfileMenu);
            } else if (DashboardCommands.Logout.matches(input)) {
                App.logout();
                System.out.println("user logged out successfully.you are now in login menu!");
                App.setCurrentMenu(Menu.LoginMenu);
            } else if (DashboardCommands.Exit.matches(input)) {
                App.setCurrentMenu(Menu.Exit);
            } else {
                System.out.println("invalid command!");
            }
        }
    }

    private void showMyGroups() {
        List<Group> userGroups = dashboardController.getUserGroups();

        if (userGroups.isEmpty()) {
            System.out.println();
            return;
        }

        for (Group group : userGroups) {
            String type = getTypeStr(group.getType());
            System.out.println("group name : " + group.getName());
            System.out.println("id : " + group.getId());
            System.out.println("type : " + type);
            System.out.println("creator : " + group.getCreator().getName());
            System.out.println("members :");

            for (User member : group.getMembers()) {
                System.out.println(member.getName());
            }

            System.out.println("--------------------");
        }
    }

    private String getTypeStr(GroupType groupType) {
        return switch (groupType) {
            case HOME -> "Home";
            case TRIP -> "Trip";
            case ZAN_O_BACHE -> "Zan-o-Bache";
            case OTHER -> "Other";
            default -> "nothing";
        };
    }

    private void handleAddExpense(String input) {
        // Use regex to extract the number of users parameter
        Pattern pattern = Pattern.compile(DashboardCommands.AddExpense.getRegex());
        Matcher matcher = pattern.matcher(input);

        if (!matcher.find()) {
            System.out.println("invalid command!");
            return;
        }

        // Extract number of users directly from the regex match
        int numberOfUsers;
        try {
            numberOfUsers = Integer.parseInt(matcher.group(4));
        } catch (NumberFormatException e) {
            System.out.println("invalid command!");
            return;
        }

        // Validate number of users
        if (numberOfUsers <= 0) {
            System.out.println("invalid command!");
            return;
        }

        // Read user details
        List<String> userDetails = new ArrayList<>();
        for (int i = 0; i < numberOfUsers; i++) {
            userDetails.add(AppView.getInput());
        }

        // Pass input and user details to controller
        Result result = dashboardController.addExpense(input, userDetails);
        System.out.println(result.message());
    }
}