package models;

import models.enums.GroupType;
import models.enums.Menu;

import java.util.ArrayList;
import java.util.List;

/*
Explanation:
- In out app, we need somewhere to keep our general data like list of users and list of groups and logged-in user etc.
- This class is the place for that.
- Put your general data here and use them in your code.
- you should put some functions here to manage your data too.
*/

public class App {
    // Static data structures to store users
    private static List<Group> groups = new ArrayList<>();
    private static List<User> users = new ArrayList<>();
    private static User loggedInUser = null;
    private static Menu currentMenu;

    public static void registerUser(User user) {
        users.add(user);
    }

    public static boolean isUsernameTaken(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return true;
            }
        }
        return false;
    }

    public static User findUser(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    public static User getLoggedInUser() {
        return loggedInUser;
    }

    public static void setLoggedInUser(User user) {
        loggedInUser = user;
    }

    public static void logout() {
        loggedInUser = null;
    }

    public static Menu getCurrentMenu() {
        return currentMenu;
    }

    public static void setCurrentMenu(Menu menu) {
        currentMenu = menu;
    }

    public static void addGroup(Group group) {
        groups.add(group);
    }

    public static Group findGroupById(int id) {
        for (Group group : groups) {
            if (group.getId() == id) {
                return group;
            }
        }
        return null;
    }

    public static int getNextGroupId() {
        return groups.size() + 1;
    }

}